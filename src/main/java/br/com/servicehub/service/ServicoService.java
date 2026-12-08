package br.com.servicehub.service;

import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.dto.ServicoRequest;
import br.com.servicehub.dto.ServicoResponse;
import br.com.servicehub.dto.ServicoUpdateRequest;
import br.com.servicehub.exception.RecursoNaoEncontradoException;
import br.com.servicehub.exception.RegraNegocioException;
import br.com.servicehub.model.CategoriaServico;
import br.com.servicehub.model.Servico;
import br.com.servicehub.model.StatusOrdem;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.OrdemServicoRepository;
import br.com.servicehub.repository.ServicoFiltros;
import br.com.servicehub.repository.ServicoRepository;
import br.com.servicehub.repository.UsuarioRepository;
import br.com.servicehub.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Regras do catálogo de serviços. O controller só delega para cá.
 * Refatorado a partir do CRUD do checkpoint: saiu a regra de nome único (o Mapa não pede)
 * e entraram dono do serviço, exclusão lógica e visibilidade de inativos.
 */
@Service
public class ServicoService {

    private final ServicoRepository servicos;
    private final UsuarioRepository usuarios;
    private final OrdemServicoRepository ordens;

    public ServicoService(ServicoRepository servicos, UsuarioRepository usuarios, OrdemServicoRepository ordens) {
        this.servicos = servicos;
        this.usuarios = usuarios;
        this.ordens = ordens;
    }

    /** GET /services: só ativos (RN12), com filtros opcionais. */
    @Transactional(readOnly = true)
    public PaginaResponse<ServicoResponse> listar(CategoriaServico categoria, Long providerId, BigDecimal minPrice,
                                                  BigDecimal maxPrice, String busca, Pageable pagina) {
        Specification<Servico> filtro = ServicoFiltros.somenteAtivos();
        if (categoria != null) {
            filtro = filtro.and(ServicoFiltros.daCategoria(categoria));
        }
        if (providerId != null) {
            filtro = filtro.and(ServicoFiltros.doPrestador(providerId));
        }
        if (minPrice != null) {
            filtro = filtro.and(ServicoFiltros.precoMinimo(minPrice));
        }
        if (maxPrice != null) {
            filtro = filtro.and(ServicoFiltros.precoMaximo(maxPrice));
        }
        if (busca != null && !busca.isBlank()) {
            filtro = filtro.and(ServicoFiltros.tituloContem(busca));
        }
        return PaginaResponse.de(servicos.findAll(filtro, Paginacao.limitar(pagina)), ServicoResponse::from);
    }

    @Transactional(readOnly = true)
    public ServicoResponse buscar(Long id, Optional<UsuarioAutenticado> quem) {
        return ServicoResponse.from(encontrarVisivel(id, quem));
    }

    /** POST /services: o prestador é sempre o usuário do token (RN04). */
    @Transactional
    public ServicoResponse criar(ServicoRequest dados, UsuarioAutenticado quem) {
        Usuario prestador = usuarios.findById(quem.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        Servico servico = new Servico();
        servico.setTitle(dados.title().trim());
        servico.setDescription(TextoSeguro.limpar(dados.description()));
        servico.setPrice(dados.price());
        servico.setCategory(dados.category());
        servico.setProvider(prestador);

        return ServicoResponse.from(servicos.save(servico));
    }

    @Transactional
    public ServicoResponse atualizar(Long id, ServicoUpdateRequest dados, UsuarioAutenticado quem) {
        Servico servico = encontrarVisivel(id, Optional.of(quem));
        exigirDonoOuAdmin(servico, quem);

        boolean vaiDesativar = Boolean.FALSE.equals(dados.active()) && servico.isAtivo();
        if (vaiDesativar) {
            exigirSemOrdensAtivas(servico);
        }

        servico.setTitle(dados.title().trim());
        servico.setDescription(TextoSeguro.limpar(dados.description()));
        servico.setPrice(dados.price());
        servico.setCategory(dados.category());
        if (dados.active() != null) {
            servico.setActive(dados.active());
        }
        return ServicoResponse.from(servicos.saveAndFlush(servico));
    }

    /** DELETE /services/{id}: exclusão lógica. */
    @Transactional
    public void excluir(Long id, UsuarioAutenticado quem) {
        Servico servico = encontrarVisivel(id, Optional.of(quem));
        exigirDonoOuAdmin(servico, quem);
        exigirSemOrdensAtivas(servico);
        servico.setActive(false);
        servicos.saveAndFlush(servico);
    }

    // ----------------- regras -----------------

    /**
     * RN12: serviço inativo responde 404 para o público; o dono e o ADMIN continuam vendo.
     * Usado também pela listagem de avaliações do serviço.
     */
    @Transactional(readOnly = true)
    public Servico encontrarVisivel(Long id, Optional<UsuarioAutenticado> quem) {
        Servico servico = servicos.findById(id)
                .orElseThrow(() -> naoEncontrado(id));
        if (servico.isAtivo()) {
            return servico;
        }
        boolean podeVerInativo = quem.map(u -> u.isAdmin() || servico.pertenceA(u.getId())).orElse(false);
        if (!podeVerInativo) {
            throw naoEncontrado(id);
        }
        return servico;
    }

    /** RN05: só o dono ou um ADMIN altera ou desativa. */
    private void exigirDonoOuAdmin(Servico servico, UsuarioAutenticado quem) {
        if (!quem.isAdmin() && !servico.pertenceA(quem.getId())) {
            throw new AccessDeniedException("Só o prestador dono do serviço ou um ADMIN pode alterá-lo.");
        }
    }

    /** RN10: serviço com ordens em andamento não pode ser desativado. */
    private void exigirSemOrdensAtivas(Servico servico) {
        if (ordens.existsByServiceIdAndStatusIn(servico.getId(), StatusOrdem.ativos())) {
            throw new RegraNegocioException(
                    "O serviço tem ordens em andamento (PENDING, ACCEPTED ou IN_PROGRESS) e não pode ser desativado.");
        }
    }

    private static RecursoNaoEncontradoException naoEncontrado(Long id) {
        return new RecursoNaoEncontradoException("Serviço com id " + id + " não encontrado.");
    }
}
