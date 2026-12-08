package br.com.servicehub.service;

import br.com.servicehub.dto.AvaliacaoRequest;
import br.com.servicehub.dto.AvaliacaoResponse;
import br.com.servicehub.dto.OrdemRequest;
import br.com.servicehub.dto.OrdemResponse;
import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.exception.DadosInvalidosException;
import br.com.servicehub.exception.RecursoNaoEncontradoException;
import br.com.servicehub.exception.RegraNegocioException;
import br.com.servicehub.exception.TransicaoInvalidaException;
import br.com.servicehub.model.Avaliacao;
import br.com.servicehub.model.OrdemServico;
import br.com.servicehub.model.Servico;
import br.com.servicehub.model.StatusOrdem;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.AvaliacaoRepository;
import br.com.servicehub.repository.OrdemServicoFiltros;
import br.com.servicehub.repository.OrdemServicoRepository;
import br.com.servicehub.repository.ServicoRepository;
import br.com.servicehub.repository.UsuarioRepository;
import br.com.servicehub.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Ordens de serviço: contratação, máquina de estados e avaliação.
 * Toda checagem de "quem pode" usa o usuário do token, nunca um id vindo do corpo.
 */
@Service
public class OrdemServicoService {

    private final OrdemServicoRepository ordens;
    private final ServicoRepository servicos;
    private final UsuarioRepository usuarios;
    private final AvaliacaoRepository avaliacoes;

    public OrdemServicoService(OrdemServicoRepository ordens, ServicoRepository servicos,
                               UsuarioRepository usuarios, AvaliacaoRepository avaliacoes) {
        this.ordens = ordens;
        this.servicos = servicos;
        this.usuarios = usuarios;
        this.avaliacoes = avaliacoes;
    }

    /** POST /service-requests (RN06 e RN07). */
    @Transactional
    public OrdemResponse criar(OrdemRequest dados, UsuarioAutenticado quem) {
        if (quem.isAdmin()) {
            throw new AccessDeniedException("ADMIN não abre ordens de serviço.");
        }
        Servico servico = servicos.findById(dados.serviceId())
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Serviço com id " + dados.serviceId() + " não encontrado."));
        if (!servico.isAtivo()) {
            throw new RegraNegocioException("O serviço está inativo e não pode ser contratado.");
        }
        if (servico.pertenceA(quem.getId())) {
            throw new RegraNegocioException("Você não pode contratar o próprio serviço.");
        }
        Usuario cliente = usuarios.findById(quem.getId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));

        OrdemServico ordem = new OrdemServico();
        ordem.setService(servico);
        ordem.setClient(cliente);
        ordem.setStatus(StatusOrdem.PENDING);
        ordem.setScheduledAt(dados.scheduledAt());
        ordem.setNotes(TextoSeguro.limpar(dados.notes()));
        ordem.setTotalPrice(servico.getPrice()); // RN07: preço congelado na contratação

        return OrdemResponse.from(ordens.save(ordem));
    }

    /**
     * GET /service-requests: só as ordens em que o usuário participa (RN13); ADMIN vê todas.
     * role=client → só as que ele abriu; role=provider → só as dos serviços dele.
     */
    @Transactional(readOnly = true)
    public PaginaResponse<OrdemResponse> listar(UsuarioAutenticado quem, StatusOrdem status, String papel,
                                                Pageable pagina) {
        Specification<OrdemServico> filtro;
        if (papel == null || papel.isBlank()) {
            filtro = quem.isAdmin() ? OrdemServicoFiltros.todas() : OrdemServicoFiltros.participante(quem.getId());
        } else if (papel.equalsIgnoreCase("client")) {
            filtro = OrdemServicoFiltros.comoCliente(quem.getId());
        } else if (papel.equalsIgnoreCase("provider")) {
            filtro = OrdemServicoFiltros.comoPrestador(quem.getId());
        } else {
            throw new DadosInvalidosException("role", "O filtro role deve ser client ou provider.");
        }
        if (status != null) {
            filtro = filtro.and(OrdemServicoFiltros.comStatus(status));
        }
        return PaginaResponse.de(ordens.findAll(filtro, Paginacao.limitar(pagina)), OrdemResponse::from);
    }

    @Transactional(readOnly = true)
    public OrdemResponse buscar(Long id, UsuarioAutenticado quem) {
        OrdemServico ordem = encontrar(id);
        exigirParticipante(ordem, quem);
        return OrdemResponse.from(ordem);
    }

    /**
     * PATCH /service-requests/{id}/status (RN08), na ordem do Mapa:
     * 1) quem não tem relação com a ordem recebe 403 antes de qualquer coisa;
     * 2) transição fora da máquina de estados → 409;
     * 3) transição válida, mas feita pela pessoa errada → 403.
     */
    @Transactional
    public OrdemResponse alterarStatus(Long id, StatusOrdem novo, UsuarioAutenticado quem) {
        OrdemServico ordem = encontrar(id);
        exigirParticipante(ordem, quem);

        StatusOrdem atual = ordem.getStatus();
        if (!atual.podeMudarPara(novo)) {
            throw new TransicaoInvalidaException(atual, novo);
        }

        boolean ehPrestador = ordem.ehPrestador(quem.getId());
        boolean ehCliente = ordem.ehCliente(quem.getId());
        boolean permitido = switch (novo) {
            // aceitar, iniciar e concluir: só o prestador dono do serviço
            case ACCEPTED, IN_PROGRESS, COMPLETED -> ehPrestador || quem.isAdmin();
            // cancelar: quem abriu a ordem ou o prestador
            case CANCELLED -> ehPrestador || ehCliente || quem.isAdmin();
            case PENDING -> false;
        };
        if (!permitido) {
            throw new AccessDeniedException("Só o prestador do serviço pode mudar a ordem para " + novo + ".");
        }

        ordem.setStatus(novo);
        return OrdemResponse.from(ordens.saveAndFlush(ordem));
    }

    /** POST /service-requests/{id}/reviews (RN09). */
    @Transactional
    public AvaliacaoResponse avaliar(Long id, AvaliacaoRequest dados, UsuarioAutenticado quem) {
        OrdemServico ordem = encontrar(id);
        if (!ordem.ehCliente(quem.getId())) {
            throw new AccessDeniedException("Só quem abriu a ordem pode avaliá-la.");
        }
        if (ordem.getStatus() != StatusOrdem.COMPLETED) {
            throw new RegraNegocioException("Só é possível avaliar uma ordem concluída (COMPLETED).");
        }
        if (avaliacoes.existsByRequestId(ordem.getId())) {
            throw new RegraNegocioException("Esta ordem já foi avaliada.");
        }

        Avaliacao avaliacao = new Avaliacao();
        avaliacao.setRequest(ordem);
        avaliacao.setReviewer(ordem.getClient());
        avaliacao.setRating(dados.rating().shortValue());
        avaliacao.setComment(TextoSeguro.limpar(dados.comment()));

        return AvaliacaoResponse.from(avaliacoes.save(avaliacao));
    }

    // ----------------- auxiliares -----------------

    /** RN13: só o cliente da ordem, o prestador do serviço ou um ADMIN. */
    private void exigirParticipante(OrdemServico ordem, UsuarioAutenticado quem) {
        if (!quem.isAdmin() && !ordem.ehCliente(quem.getId()) && !ordem.ehPrestador(quem.getId())) {
            throw new AccessDeniedException("Você não participa desta ordem de serviço.");
        }
    }

    private OrdemServico encontrar(Long id) {
        return ordens.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ordem de serviço com id " + id + " não encontrada."));
    }
}
