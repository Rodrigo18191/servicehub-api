package br.com.servicehub.repository;

import br.com.servicehub.model.Avaliacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AvaliacaoRepository extends JpaRepository<Avaliacao, Long> {

    /** Uma avaliação por ordem (RN09). */
    boolean existsByRequestId(Long requestId);

    /** Avaliações das ordens de um serviço (GET /services/{id}/reviews). */
    Page<Avaliacao> findByRequest_Service_Id(Long serviceId, Pageable pageable);
}
