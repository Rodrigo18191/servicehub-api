package br.com.servicehub.service;

import br.com.servicehub.Fixtures;
import br.com.servicehub.exception.RegraNegocioException;
import br.com.servicehub.model.Papel;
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
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private ServicoRepository servicos;
    @Mock
    private OrdemServicoRepository ordens;

    @InjectMocks
    private UsuarioService service;

    @Test
    @DisplayName("RN13 - usuário comum não vê o perfil de outra pessoa (403)")
    void naoVeOutroPerfil() {
        assertThatThrownBy(() -> service.buscar(2L, Fixtures.logado(1L, Papel.CLIENT)))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("RN13 - o próprio usuário e o ADMIN veem o perfil")
    void proprioEAdmin() {
        when(usuarios.findById(2L)).thenReturn(Optional.of(Fixtures.usuario(2L, Papel.CLIENT)));

        assertThat(service.buscar(2L, Fixtures.logado(2L, Papel.CLIENT)).id()).isEqualTo(2L);
        assertThat(service.buscar(2L, Fixtures.logado(1L, Papel.ADMIN)).id()).isEqualTo(2L);
    }

    @Test
    @DisplayName("RN10 - usuário com ordens em andamento não pode ser excluído (409)")
    void excluirComOrdemAtiva() {
        Usuario alvo = Fixtures.usuario(7L, Papel.PROVIDER);
        when(usuarios.findById(7L)).thenReturn(Optional.of(alvo));
        when(ordens.existeOrdemAtivaDoUsuario(eq(7L), anyCollection())).thenReturn(true);

        assertThatThrownBy(() -> service.excluir(7L, Fixtures.logado(1L, Papel.ADMIN)))
                .isInstanceOf(RegraNegocioException.class);
        assertThat(alvo.isAtivo()).isTrue();
    }

    @Test
    @DisplayName("RN11 - desativar o usuário desativa os serviços dele")
    void desativarCascata() {
        Usuario alvo = Fixtures.usuario(7L, Papel.PROVIDER);
        when(usuarios.findById(7L)).thenReturn(Optional.of(alvo));
        when(ordens.existeOrdemAtivaDoUsuario(eq(7L), anyCollection())).thenReturn(false);

        service.excluir(7L, Fixtures.logado(1L, Papel.ADMIN));

        assertThat(alvo.isAtivo()).isFalse();
        verify(servicos).desativarTodosDoPrestador(eq(7L), any());
    }

    @Test
    @DisplayName("ADMIN não desativa a própria conta (409)")
    void naoDesativaASiMesmo() {
        when(usuarios.findById(1L)).thenReturn(Optional.of(Fixtures.usuario(1L, Papel.ADMIN)));

        assertThatThrownBy(() -> service.excluir(1L, Fixtures.logado(1L, Papel.ADMIN)))
                .isInstanceOf(RegraNegocioException.class);
        verify(servicos, never()).desativarTodosDoPrestador(any(), any());
    }

    @Test
    @DisplayName("RN03 - não é possível rebaixar o último ADMIN (409)")
    void ultimoAdmin() {
        when(usuarios.findById(2L)).thenReturn(Optional.of(Fixtures.usuario(2L, Papel.ADMIN)));
        when(usuarios.countByRoleAndActiveTrue(Papel.ADMIN)).thenReturn(1L);

        assertThatThrownBy(() -> service.alterarPapel(2L, Papel.CLIENT, Fixtures.logado(1L, Papel.ADMIN)))
                .isInstanceOf(RegraNegocioException.class);
    }
}
