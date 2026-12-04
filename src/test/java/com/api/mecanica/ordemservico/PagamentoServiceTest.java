package com.api.mecanica.ordemservico;

import com.api.mecanica.ordemservico.pagamento.FormaPagamento;
import com.api.mecanica.ordemservico.pagamento.Pagamento;
import com.api.mecanica.ordemservico.pagamento.PagamentoRepository;
import com.api.mecanica.ordemservico.pagamento.PagamentoService;
import com.api.mecanica.ordemservico.pagamento.dto.PagamentoRequest;
import com.api.mecanica.security.UsuarioLogado;
import com.api.mecanica.shared.exception.RegraNegocioException;
import com.api.mecanica.usuario.Perfil;
import com.api.mecanica.usuario.Usuario;
import com.api.mecanica.usuario.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PagamentoServiceTest {

    @Mock
    private PagamentoRepository repository;
    @Mock
    private OrdemServicoService ordemServicoService;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private UsuarioLogado usuarioLogado;

    @InjectMocks
    private PagamentoService service;

    private OrdemServico os;

    @BeforeEach
    void setUp() {
        os = OrdemServicoFixtures.osEm(StatusOS.CONCLUIDA);
        os.setValorTotal(new BigDecimal("1000.00"));

        when(ordemServicoService.buscarEntidade(1L)).thenReturn(os);
        when(usuarioLogado.id()).thenReturn(5L);
        when(usuarioService.buscarEntidade(5L)).thenReturn(new Usuario("Caixa", "c@x.com", "h", Perfil.RECEPCAO));
        when(repository.save(any(Pagamento.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void pagamentoParcialMantemOsConcluida() {
        service.registrar(1L, new PagamentoRequest(FormaPagamento.PIX, new BigDecimal("400"), null, null));

        assertThat(os.getStatus()).isEqualTo(StatusOS.CONCLUIDA);
        assertThat(os.getSaldoAPagar()).isEqualByComparingTo("600");
    }

    @Test
    void quitacaoFaturaAOs() {
        service.registrar(1L, new PagamentoRequest(FormaPagamento.PIX, new BigDecimal("400"), null, null));
        service.registrar(1L, new PagamentoRequest(FormaPagamento.CARTAO_CREDITO, new BigDecimal("600"), 3, null));

        assertThat(os.getStatus()).isEqualTo(StatusOS.FATURADA);
        assertThat(os.getDataFaturamento()).isNotNull();
    }

    @Test
    void naoAceitaValorMaiorQueOSaldo() {
        assertThatThrownBy(() -> service.registrar(1L,
                new PagamentoRequest(FormaPagamento.DINHEIRO, new BigDecimal("1000.01"), null, null)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void parcelamentoSoNoCartaoDeCredito() {
        assertThatThrownBy(() -> service.registrar(1L,
                new PagamentoRequest(FormaPagamento.PIX, new BigDecimal("100"), 2, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("cartão de crédito");
    }

    @Test
    void osNaoConcluidaNaoRecebePagamento() {
        OrdemServico emExecucao = OrdemServicoFixtures.osEm(StatusOS.EM_EXECUCAO);
        when(ordemServicoService.buscarEntidade(2L)).thenReturn(emExecucao);

        assertThatThrownBy(() -> service.registrar(2L,
                new PagamentoRequest(FormaPagamento.PIX, new BigDecimal("10"), null, null)))
                .isInstanceOf(RegraNegocioException.class);
    }
}
