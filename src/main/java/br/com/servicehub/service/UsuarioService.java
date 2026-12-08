package br.com.servicehub.service;

import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.dto.UsuarioResponse;
import br.com.servicehub.dto.UsuarioUpdateRequest;
import br.com.servicehub.exception.RecursoNaoEncontradoException;
import br.com.servicehub.exception.RegraNegocioException;
import br.com.servicehub.model.Papel;
import br.com.servicehub.model.StatusOrdem;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.OrdemServicoRepository;
import br.com.servicehub.repository.ServicoRepository;
import br.com.servicehub.repository.UsuarioRepository;
import br.com.servicehub.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/** Perfil do próprio usuário e gestão de usuários pelo ADMIN. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final ServicoRepository servicos;
    private final OrdemServicoRepository ordens;

    public UsuarioService(UsuarioRepository usuarios, ServicoRepository servicos, OrdemServicoRepository ordens) {
        this.usuarios = usuarios;
        this.servicos = servicos;
        this.ordens = ordens;
    }

    @Transactional(readOnly = true)
    public PaginaResponse<UsuarioResponse> listar(Pageable pagina) {
        return PaginaResponse.de(usuarios.findAll(Paginacao.limitar(pagina)), UsuarioResponse::from);
    }

    @Transactional(readOnly = true)
    public UsuarioResponse buscar(Long id, UsuarioAutenticado quem) {
        exigirProprioOuAdmin(id, quem);
        return UsuarioResponse.from(encontrar(id));
    }

    @Transactional
    public UsuarioResponse atualizar(Long id, UsuarioUpdateRequest dados, UsuarioAutenticado quem) {
        exigirProprioOuAdmin(id, quem);
        Usuario usuario = encontrar(id);
        usuario.setFullName(dados.fullName().trim());
        usuario.setPhone(dados.phone() == null || dados.phone().isBlank() ? null : dados.phone().trim());
        usuario.setBio(TextoSeguro.limpar(dados.bio()));
        usuario.setAvatarUrl(dados.avatarUrl() == null || dados.avatarUrl().isBlank() ? null : dados.avatarUrl().trim());
        return UsuarioResponse.from(usuarios.saveAndFlush(usuario));
    }

    /** DELETE /users/{id}: exclusão lógica (o histórico de ordens e avaliações continua). */
    @Transactional
    public void excluir(Long id, UsuarioAutenticado quem) {
        Usuario usuario = encontrar(id);
        desativar(usuario, quem);
    }

    @Transactional
    public UsuarioResponse alterarPapel(Long id, Papel novoPapel, UsuarioAutenticado quem) {
        Usuario usuario = encontrar(id);
        if (usuario.getId().equals(quem.getId())) {
            throw new RegraNegocioException("Você não pode alterar o próprio papel.");
        }
        if (usuario.getRole() == Papel.ADMIN && novoPapel != Papel.ADMIN && ehUltimoAdmin(usuario)) {
            throw new RegraNegocioException("Não é possível rebaixar o último ADMIN ativo.");
        }
        usuario.setRole(novoPapel);
        return UsuarioResponse.from(usuarios.saveAndFlush(usuario));
    }

    @Transactional
    public UsuarioResponse alterarAtivo(Long id, boolean ativo, UsuarioAutenticado quem) {
        Usuario usuario = encontrar(id);
        if (ativo) {
            usuario.setActive(true);
            return UsuarioResponse.from(usuarios.saveAndFlush(usuario));
        }
        desativar(usuario, quem);
        return UsuarioResponse.from(usuario);
    }

    // ----------------- regras -----------------

    /** RN13: cada um só mexe no próprio perfil; ADMIN mexe em todos. */
    private void exigirProprioOuAdmin(Long id, UsuarioAutenticado quem) {
        if (!quem.isAdmin() && !id.equals(quem.getId())) {
            throw new AccessDeniedException("Você só pode acessar o próprio perfil.");
        }
    }

    /** RN10 + RN11: bloqueios da desativação e efeito em cascata nos serviços. */
    private void desativar(Usuario usuario, UsuarioAutenticado quem) {
        if (usuario.getId().equals(quem.getId())) {
            throw new RegraNegocioException("Você não pode desativar a própria conta.");
        }
        if (usuario.getRole() == Papel.ADMIN && ehUltimoAdmin(usuario)) {
            throw new RegraNegocioException("Não é possível desativar o último ADMIN ativo.");
        }
        if (ordens.existeOrdemAtivaDoUsuario(usuario.getId(), StatusOrdem.ativos())) {
            throw new RegraNegocioException(
                    "O usuário tem ordens em andamento (PENDING, ACCEPTED ou IN_PROGRESS) e não pode ser desativado.");
        }
        usuario.setActive(false);
        usuarios.saveAndFlush(usuario);
        servicos.desativarTodosDoPrestador(usuario.getId(), LocalDateTime.now());
    }

    private boolean ehUltimoAdmin(Usuario usuario) {
        return usuario.isAtivo() && usuarios.countByRoleAndActiveTrue(Papel.ADMIN) <= 1;
    }

    private Usuario encontrar(Long id) {
        return usuarios.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário com id " + id + " não encontrado."));
    }
}
