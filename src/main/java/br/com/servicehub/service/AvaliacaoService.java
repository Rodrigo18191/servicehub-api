package br.com.servicehub.service;

import br.com.servicehub.dto.AvaliacaoResponse;
import br.com.servicehub.dto.PaginaResponse;
import br.com.servicehub.exception.RecursoNaoEncontradoException;
import br.com.servicehub.repository.AvaliacaoRepository;
import br.com.servicehub.security.UsuarioAutenticado;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Consultas públicas de avaliações. A criação fica no OrdemServicoService (depende da ordem). */
@Service
public class AvaliacaoService {

    private final AvaliacaoRepository avaliacoes;
    private final ServicoService servicoService;

    public AvaliacaoService(AvaliacaoRepository avaliacoes, ServicoService servicoService) {
        this.avaliacoes = avaliacoes;
        this.servicoService = servicoService;
    }

    @Transactional(readOnly = true)
    public AvaliacaoResponse buscar(Long id) {
        return avaliacoes.findById(id)
                .map(AvaliacaoResponse::from)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Avaliação com id " + id + " não encontrada."));
    }

    /** GET /services/{id}/reviews: 404 se o serviço não existe ou está inativo para quem pergunta. */
    @Transactional(readOnly = true)
    public PaginaResponse<AvaliacaoResponse> doServico(Long servicoId, Optional<UsuarioAutenticado> quem,
                                                       Pageable pagina) {
        servicoService.encontrarVisivel(servicoId, quem);
        return PaginaResponse.de(avaliacoes.findByRequest_Service_Id(servicoId, Paginacao.limitar(pagina)),
                AvaliacaoResponse::from);
    }
}
