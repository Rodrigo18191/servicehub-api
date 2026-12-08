package br.com.servicehub.repository;

import br.com.servicehub.model.CategoriaServico;
import br.com.servicehub.model.Servico;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

/**
 * Filtros da listagem pública de serviços (GET /services).
 * Cada método devolve um pedaço de WHERE; o service junta os que vierem preenchidos.
 */
public final class ServicoFiltros {

    private ServicoFiltros() {
    }

    public static Specification<Servico> somenteAtivos() {
        return (root, query, cb) -> cb.isTrue(root.<Boolean>get("active"));
    }

    public static Specification<Servico> daCategoria(CategoriaServico categoria) {
        return (root, query, cb) -> cb.equal(root.get("category"), categoria);
    }

    public static Specification<Servico> doPrestador(Long providerId) {
        return (root, query, cb) -> cb.equal(root.get("provider").get("id"), providerId);
    }

    public static Specification<Servico> precoMinimo(BigDecimal minimo) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.<BigDecimal>get("price"), minimo);
    }

    public static Specification<Servico> precoMaximo(BigDecimal maximo) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.<BigDecimal>get("price"), maximo);
    }

    /** Busca no título sem diferenciar maiúsculas. */
    public static Specification<Servico> tituloContem(String texto) {
        String padrao = "%" + texto.trim().toLowerCase() + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.<String>get("title")), padrao);
    }
}
