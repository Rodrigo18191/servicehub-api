package br.com.servicehub.dto;

import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Usuario;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

/** Usuário como sai da API. Nunca tem senha nem hash (RN02). */
@Schema(name = "UsuarioResponse")
public record UsuarioResponse(
        Long id,
        String fullName,
        String email,
        Papel role,
        String phone,
        String bio,
        String avatarUrl,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static UsuarioResponse from(Usuario u) {
        return new UsuarioResponse(u.getId(), u.getFullName(), u.getEmail(), u.getRole(), u.getPhone(),
                u.getBio(), u.getAvatarUrl(), u.getActive(), u.getCreatedAt(), u.getUpdatedAt());
    }
}
