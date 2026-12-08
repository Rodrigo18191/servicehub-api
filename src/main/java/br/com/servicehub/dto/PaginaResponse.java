package br.com.servicehub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.function.Function;

/**
 * Formato de página do contrato: { "content": [...], "page": { size, number, totalElements, totalPages } }.
 * Montado à mão para não depender do formato interno do Spring Data.
 */
@Schema(name = "Pagina")
public record PaginaResponse<T>(List<T> content, Info page) {

    public record Info(int size, int number, long totalElements, int totalPages) {
    }

    public static <E, T> PaginaResponse<T> de(Page<E> pagina, Function<E, T> conversor) {
        List<T> itens = pagina.getContent().stream().map(conversor).toList();
        return new PaginaResponse<>(itens,
                new Info(pagina.getSize(), pagina.getNumber(), pagina.getTotalElements(), pagina.getTotalPages()));
    }
}
