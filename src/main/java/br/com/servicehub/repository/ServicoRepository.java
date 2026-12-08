package br.com.servicehub.repository;

import br.com.servicehub.model.Servico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

/**
 * Acesso à tabela "services". Os filtros da listagem são montados com Specification
 * (ServicoFiltros), sempre com parâmetros, nunca concatenando SQL.
 */
public interface ServicoRepository extends JpaRepository<Servico, Long>, JpaSpecificationExecutor<Servico> {

    /** Desativa todos os serviços de um prestador (RN11: desativar usuário desativa os serviços dele). */
    @Modifying
    @Query("update Servico s set s.active = false, s.updatedAt = :agora where s.provider.id = :providerId")
    int desativarTodosDoPrestador(@Param("providerId") Long providerId, @Param("agora") LocalDateTime agora);
}
