package br.com.servicehub.service;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

/** Listagens: no máximo 100 itens por página. Um size=500 vira 100, nunca erro. */
public final class Paginacao {

    public static final int TAMANHO_MAXIMO = 100;

    private Paginacao() {
    }

    public static Pageable limitar(Pageable pedido) {
        if (pedido.isUnpaged() || pedido.getPageSize() <= TAMANHO_MAXIMO) {
            return pedido;
        }
        return PageRequest.of(pedido.getPageNumber(), TAMANHO_MAXIMO, pedido.getSort());
    }
}
