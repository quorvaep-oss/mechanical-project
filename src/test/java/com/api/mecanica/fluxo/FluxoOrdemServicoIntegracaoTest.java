package com.api.mecanica.fluxo;

import com.api.mecanica.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Teste de ponta a ponta com banco real (Testcontainers) e segurança ativa:
 * login -> cliente -> veículos -> composição -> catálogo/estoque -> OS -> orçamento
 * -> aprovação -> execução pelo mecânico -> baixa de estoque -> conclusão -> pagamento -> entrega.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class FluxoOrdemServicoIntegracaoTest {

    private static final String ADMIN_EMAIL = "admin@teste.local";
    private static final String ADMIN_SENHA = "admin12345";

    @Autowired
    private MockMvc mvc;

    @Test
    void semTokenRetorna401() throws Exception {
        mvc.perform(get("/clientes")).andExpect(status().isUnauthorized());
    }

    @Test
    void loginComSenhaErradaRetorna401() throws Exception {
        mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'email':'%s','senha':'errada'}", ADMIN_EMAIL)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void mecanicoNaoPodeCadastrarCliente() throws Exception {
        String admin = login(ADMIN_EMAIL, ADMIN_SENHA);
        criarMecanico(admin, "mec.permissao@teste.local");
        String mecanico = login("mec.permissao@teste.local", "senha12345");

        mvc.perform(autenticado(post("/clientes"), mecanico)
                        .content(json("{'tipoPessoa':'PF','nome':'X','cpfCnpj':'11144477735'}")))
                .andExpect(status().isForbidden());
    }

    @Test
    void fluxoCompletoDaOrdemDeServico() throws Exception {
        String admin = login(ADMIN_EMAIL, ADMIN_SENHA);

        // cadastros
        long clienteId = id(enviar(admin, post("/clientes"), status().isCreated(), """
                {'tipoPessoa':'PF','nome':'João Caminhoneiro','cpfCnpj':'529.982.247-25','telefone':'47999990000'}
                """));
        long cavaloId = id(enviar(admin, post("/veiculos"), status().isCreated(), """
                {'clienteId':%d,'tipo':'CAVALO_MECANICO','placa':'ABC1D23','marca':'Scania','modelo':'R 450',
                 'anoFabricacao':2020,'anoModelo':2021,'eixos':3,'kmAtual':100000}
                """, clienteId));
        long carretaId = id(enviar(admin, post("/veiculos"), status().isCreated(), """
                {'clienteId':%d,'tipo':'SEMIRREBOQUE','placa':'XYZ2E34','marca':'Randon','modelo':'Graneleiro','eixos':3}
                """, clienteId));
        long composicaoId = id(enviar(admin, post("/composicoes"), status().isCreated(), """
                {'clienteId':%d,'tipo':'CARRETA','unidades':[{'veiculoId':%d,'posicao':1},{'veiculoId':%d,'posicao':2}]}
                """, clienteId, cavaloId, carretaId));

        long servicoId = id(enviar(admin, post("/servicos"), status().isCreated(), """
                {'descricao':'Troca de lonas de freio (eixo)','categoria':'FREIOS','tempoPadraoHoras':2.5,'valorPadrao':300.00}
                """));
        long pecaId = id(enviar(admin, post("/pecas"), status().isCreated(), """
                {'codigo':'LONA-TESTE','descricao':'Lona de freio','unidade':'JG','precoCusto':50,'precoVenda':80,'estoqueMinimo':2}
                """));
        enviar(admin, post("/estoque/entradas"), status().isCreated(), "{'pecaId':%d,'quantidade':10}", pecaId);

        long mecanicoId = criarMecanico(admin, "mecanico.fluxo@teste.local");

        // abertura da OS com a composição inteira
        String os = enviar(admin, post("/ordens-servico"), status().isCreated(), """
                {'clienteId':%d,'composicaoId':%d,'queixaCliente':'Freio puxando para a direita',
                 'veiculos':[{'veiculoId':%d,'kmEntrada':100500,'nivelCombustivel':'MEIO'}]}
                """, clienteId, composicaoId, cavaloId);
        long osId = id(os);
        long carretaNaOs = numero(os, "$.veiculos[1].id");

        // orçamento: serviço + 4 jogos de lona na carreta
        String base = "/ordens-servico/" + osId + "/orcamentos";
        long orcamentoId = id(enviar(admin, post(base), status().isCreated(), "{}"));
        String orc = base + "/" + orcamentoId;
        long itemServicoId = numero(enviar(admin, post(orc + "/itens-servico"), status().isCreated(),
                "{'osVeiculoId':%d,'servicoId':%d}", carretaNaOs, servicoId), "$.itensServico[0].id");
        long itemPecaId = numero(enviar(admin, post(orc + "/itens-peca"), status().isCreated(),
                "{'osVeiculoId':%d,'pecaId':%d,'quantidade':4}", carretaNaOs, pecaId), "$.itensPeca[0].id");
        enviar(admin, post(orc + "/enviar"), status().isOk(), "{}");
        enviar(admin, post(orc + "/resposta"), status().isOk(), "{'aprovarTodos':true}");

        mvc.perform(autenticado(get("/ordens-servico/" + osId), admin))
                .andExpect(jsonPath("$.status").value("APROVADA"))
                .andExpect(jsonPath("$.valorTotal").value(620.0));

        // execução pelo mecânico
        enviar(admin, patch("/ordens-servico/%d/itens-servico/%d/mecanico".formatted(osId, itemServicoId)),
                status().isOk(), "{'mecanicoId':%d}", mecanicoId);
        String mecanico = login("mecanico.fluxo@teste.local", "senha12345");
        mvc.perform(autenticado(get("/mecanicos/me/itens"), mecanico))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].itemId").value(itemServicoId));
        enviar(mecanico, post("/ordens-servico/%d/itens-servico/%d/iniciar".formatted(osId, itemServicoId)),
                status().isOk(), "{}");
        enviar(mecanico, post("/ordens-servico/%d/itens-peca/%d/aplicar".formatted(osId, itemPecaId)),
                status().isOk(), "{}");
        enviar(mecanico, post("/ordens-servico/%d/itens-servico/%d/concluir".formatted(osId, itemServicoId)),
                status().isOk(), "{}");

        mvc.perform(autenticado(get("/pecas/" + pecaId), admin))
                .andExpect(jsonPath("$.quantidadeEstoque").value(6.0));

        // conclusão, pagamento dividido e entrega
        enviar(admin, post("/ordens-servico/%d/concluir".formatted(osId)), status().isOk(), "{}");
        enviar(admin, post("/ordens-servico/%d/pagamentos".formatted(osId)), status().isCreated(),
                "{'forma':'PIX','valor':200}");
        enviar(admin, post("/ordens-servico/%d/pagamentos".formatted(osId)), status().isCreated(),
                "{'forma':'CARTAO_CREDITO','valor':420,'parcelas':3}");
        mvc.perform(autenticado(get("/ordens-servico/" + osId), admin))
                .andExpect(jsonPath("$.status").value("FATURADA"))
                .andExpect(jsonPath("$.saldoAPagar").value(0.0));
        enviar(admin, post("/ordens-servico/%d/entregar".formatted(osId)), status().isOk(), "{}");

        // histórico da carreta mostra o serviço e a peça
        mvc.perform(autenticado(get("/veiculos/%d/historico".formatted(carretaId)), admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudo[0].status").value("ENTREGUE"))
                .andExpect(jsonPath("$.conteudo[0].servicos[0].status").value("CONCLUIDO"))
                .andExpect(jsonPath("$.conteudo[0].pecas[0].aplicada").value(true));

        // a mesma unidade pode abrir uma nova OS depois da entrega
        enviar(admin, post("/ordens-servico"), status().isCreated(), """
                {'clienteId':%d,'veiculos':[{'veiculoId':%d}],'queixaCliente':'Revisão'}
                """, clienteId, carretaId);
    }

    // ===== helpers =====

    private String login(String email, String senha) throws Exception {
        String resposta = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content(json("{'email':'%s','senha':'%s'}", email, senha)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(resposta, "$.token");
    }

    private long criarMecanico(String tokenAdmin, String email) throws Exception {
        return id(enviar(tokenAdmin, post("/usuarios"), status().isCreated(),
                "{'nome':'Mecânico Teste','email':'%s','senha':'senha12345','perfil':'MECANICO'}", email));
    }

    private String enviar(String token, MockHttpServletRequestBuilder req, ResultMatcher esperado,
                          String corpo, Object... args) throws Exception {
        return mvc.perform(autenticado(req, token).content(json(corpo, args)))
                .andExpect(esperado)
                .andReturn().getResponse().getContentAsString();
    }

    private static MockHttpServletRequestBuilder autenticado(MockHttpServletRequestBuilder req, String token) {
        return req.header("Authorization", "Bearer " + token).contentType(MediaType.APPLICATION_JSON);
    }

    /** Permite escrever o JSON com aspas simples no teste (mais legível). */
    private static String json(String template, Object... args) {
        return template.formatted(args).replace('\'', '"');
    }

    private static long id(String json) {
        return numero(json, "$.id");
    }

    private static long numero(String json, String caminho) {
        Number valor = JsonPath.read(json, caminho);
        return valor.longValue();
    }
}
