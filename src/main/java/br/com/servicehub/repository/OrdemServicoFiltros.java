package br.com.servicehub.repository;

import br.com.servicehub.model.OrdemServico;
import br.com.servicehub.model.StatusOrdem;
import org.springframework.data.jpa.domain.Specification;

/**
 * Filtros de GET /service-requests. Um usuário comum só enxerga as ordens em que participa (RN13).
 */
public final class OrdemServicoFiltros {

    private OrdemServicoFiltros() {
    }

    /** Sem restrição (ponto de partida para o ADMIN). */
    public static Specification<OrdemServico> todas() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static Specification<OrdemServico> comoCliente(Long usuarioId) {
        return (root, query, cb) -> cb.equal(root.get("client").get("id"), usuarioId);
    }

    public static Specification<OrdemServico> comoPrestador(Long usuarioId) {
        return (root, query, cb) -> cb.equal(root.get("service").get("provider").get("id"), usuarioId);
    }

    public static Specification<OrdemServico> participante(Long usuarioId) {
        return comoCliente(usuarioId).or(comoPrestador(usuarioId));
    }

    public static Specification<OrdemServico> comStatus(StatusOrdem status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}
