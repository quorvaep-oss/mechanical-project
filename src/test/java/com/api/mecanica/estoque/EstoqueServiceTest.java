package com.api.mecanica.estoque;

import com.api.mecanica.estoque.dto.AjusteEstoqueRequest;
import com.api.mecanica.estoque.dto.EntradaEstoqueRequest;
import com.api.mecanica.estoque.dto.MovimentacaoResponse;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EstoqueServiceTest {

    @Mock
    private PecaRepository pecaRepository;
    @Mock
    private MovimentacaoEstoqueRepository movimentacaoRepository;
    @Mock
    private UsuarioService usuarioService;
    @Mock
    private UsuarioLogado usuarioLogado;

    @InjectMocks
    private EstoqueService service;

    private Peca peca;

    @BeforeEach
    void setUp() {
        peca = new Peca();
        peca.setId(1L);
        peca.setCodigo("FILTRO-01");
        peca.entrada(new BigDecimal("5"));

        when(pecaRepository.findByIdParaAtualizacao(1L)).thenReturn(Optional.of(peca));
        when(usuarioLogado.id()).thenReturn(99L);
        when(usuarioService.buscarEntidade(99L)).thenReturn(new Usuario("Fulano", "f@x.com", "hash", Perfil.ADMIN));
        when(movimentacaoRepository.save(any(MovimentacaoEstoque.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void entradaSomaAoSaldoERegistraMovimentacao() {
        MovimentacaoResponse mov = service.registrarEntrada(new EntradaEstoqueRequest(1L, new BigDecimal("3"), "NF 123"));

        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("8");
        assertThat(mov.tipo()).isEqualTo(TipoMovimentacao.ENTRADA);
        assertThat(mov.saldoAnterior()).isEqualByComparingTo("5");
        assertThat(mov.saldoPosterior()).isEqualByComparingTo("8");
    }

    @Test
    void saidaSemSaldoNaoRegistraMovimentacao() {
        assertThatThrownBy(() -> service.registrarSaida(1L, new BigDecimal("6"), 10L, "OS teste"))
                .isInstanceOf(RegraNegocioException.class);

        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("5");
        verify(movimentacaoRepository, never()).save(any());
    }

    @Test
    void saidaGuardaItemDaOs() {
        MovimentacaoEstoque mov = service.registrarSaida(1L, new BigDecimal("2"), 10L, "OS teste");

        assertThat(mov.getItemPecaId()).isEqualTo(10L);
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("3");
    }

    @Test
    void ajusteRegistraADiferencaAbsoluta() {
        MovimentacaoResponse mov = service.ajustar(new AjusteEstoqueRequest(1L, new BigDecimal("2"), "Inventário"));

        assertThat(mov.tipo()).isEqualTo(TipoMovimentacao.AJUSTE);
        assertThat(mov.quantidade()).isEqualByComparingTo("3");
        assertThat(peca.getQuantidadeEstoque()).isEqualByComparingTo("2");
    }

    @Test
    void ajusteParaOMesmoSaldoEhRejeitado() {
        assertThatThrownBy(() -> service.ajustar(new AjusteEstoqueRequest(1L, new BigDecimal("5"), "x")))
                .isInstanceOf(RegraNegocioException.class);
    }
}
