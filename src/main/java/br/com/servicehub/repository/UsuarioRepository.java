package br.com.servicehub.repository;

import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    /** O e-mail já é gravado em minúsculas; a comparação ignora maiúsculas por segurança (RN01). */
    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    /** Quantos ADMIN ativos existem: impede remover/rebaixar o último. */
    long countByRoleAndActiveTrue(Papel role);
}
