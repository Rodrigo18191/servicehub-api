package br.com.servicehub.service;

import br.com.servicehub.Fixtures;
import br.com.servicehub.dto.ServicoRequest;
import br.com.servicehub.dto.ServicoResponse;
import br.com.servicehub.dto.ServicoUpdateRequest;
import br.com.servicehub.exception.RecursoNaoEncontradoException;
import br.com.servicehub.exception.RegraNegocioException;
import br.com.servicehub.model.CategoriaServico;
import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Servico;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.OrdemServicoRepository;
import br.com.servicehub.repository.ServicoRepository;
import br.com.servicehub.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServicoServiceTest {

    @Mock
    private ServicoRepository servicos;
    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private OrdemServicoRepository ordens;

    @InjectMocks
    private ServicoService service;

    private final Usuario prestador = Fixtures.usuario(7L, Papel.PROVIDER);

    @Test
    @DisplayName("RN04 - o prestador do serviço é o usuário do token")
    void prestadorVemDoToken() {
        when(usuarios.findById(7L)).thenReturn(Optional.of(prestador));
        when(servicos.save(any(Servico.class))).thenAnswer(i -> i.getArgument(0));

        ServicoResponse criado = service.criar(
                new ServicoRequest("Instalação elétrica", "<b>Tomadas</b>", new BigDecimal("150.00"),
                        CategoriaServico.ELETRICA),
                Fixtures.logado(7L, Papel.PROVIDER));

        assertThat(criado.providerId()).isEqualTo(7L);
        assertThat(criado.description()).isEqualTo("&lt;b&gt;Tomadas&lt;/b&gt;"); // sanitização
    }

    @Test
    @DisplayName("RN05 - quem não é dono nem ADMIN não altera o serviço (403)")
    void naoDonoNaoAltera() {
        Servico servico = Fixtures.servico(12L, prestador, "150.00");
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));

        ServicoUpdateRequest dados = new ServicoUpdateRequest("Outro título", null, new BigDecimal("10.00"),
                CategoriaServico.OUTROS, null);

        assertThatThrownBy(() -> service.atualizar(12L, dados, Fixtures.logado(99L, Papel.PROVIDER)))
                .isInstanceOf(AccessDeniedException.class);
        verify(servicos, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("RN05 - ADMIN pode alterar serviço de outra pessoa")
    void adminAltera() {
        Servico servico = Fixtures.servico(12L, prestador, "150.00");
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));
        when(servicos.saveAndFlush(servico)).thenReturn(servico);

        ServicoResponse r = service.atualizar(12L, new ServicoUpdateRequest("Novo título", null,
                new BigDecimal("180.00"), CategoriaServico.ELETRICA, null), Fixtures.logado(1L, Papel.ADMIN));

        assertThat(r.price()).isEqualByComparingTo("180.00");
    }

    @Test
    @DisplayName("RN10 - serviço com ordens em andamento não pode ser excluído (409)")
    void excluirComOrdemAtiva() {
        Servico servico = Fixtures.servico(12L, prestador, "150.00");
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));
        when(ordens.existsByServiceIdAndStatusIn(eq(12L), anyCollection())).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(12L, Fixtures.logado(7L, Papel.PROVIDER)))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(servico.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("RN10 - sem ordens ativas, excluir é exclusão lógica")
    void exclusaoLogica() {
        Servico servico = Fixtures.servico(12L, prestador, "150.00");
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));
        when(ordens.existsByServiceIdAndStatusIn(eq(12L), anyCollection())).thenReturn(false);

        service.excluir(12L, Fixtures.logado(7L, Papel.PROVIDER));

        assertThat(servico.isAtivo()).isFalse();
        verify(servicos, never()).delete(any(Servico.class));
    }

    @Test
    @DisplayName("RN12 - serviço inativo responde 404 ao público")
    void inativoPublico() {
        Servico servico = Fixtures.servico(12L, prestador, "150.00");
        servico.setActive(false);
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));

        assertThatThrownBy(() -> service.buscar(12L, Optional.empty()))
                .isInstanceOf(RecursoNaoEncontradoException.class);
        assertThatThrownBy(() -> service.buscar(12L, Optional.of(Fixtures.logado(50L, Papel.CLIENT))))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    @DisplayName("RN12 - dono e ADMIN continuam vendo o serviço inativo")
    void inativoDonoEAdmin() {
        Servico servico = Fixtures.servico(12L, prestador, "150.00");
        servico.setActive(false);
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));

        assertThat(service.buscar(12L, Optional.of(Fixtures.logado(7L, Papel.PROVIDER))).id()).isEqualTo(12L);
        assertThat(service.buscar(12L, Optional.of(Fixtures.logado(1L, Papel.ADMIN))).id()).isEqualTo(12L);
    }
}
