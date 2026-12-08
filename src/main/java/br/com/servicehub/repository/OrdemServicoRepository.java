package br.com.servicehub.repository;

import br.com.servicehub.model.OrdemServico;
import br.com.servicehub.model.StatusOrdem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long>, JpaSpecificationExecutor<OrdemServico> {

    /** Ordens ainda em andamento de um serviço (RN10). */
    boolean existsByServiceIdAndStatusIn(Long serviceId, Collection<StatusOrdem> status);

    /** Ordens em andamento em que o usuário participa, como cliente ou como prestador (RN10). */
    @Query("""
            select count(o) > 0 from OrdemServico o
             where o.status in :status
               and (o.client.id = :usuarioId or o.service.provider.id = :usuarioId)
            """)
    boolean existeOrdemAtivaDoUsuario(@Param("usuarioId") Long usuarioId,
                                      @Param("status") Collection<StatusOrdem> status);
}
