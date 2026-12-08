package br.com.servicehub.model;

import java.util.EnumSet;
import java.util.Set;

/**
 * Máquina de estados da ordem de serviço (seção 4 do Mapa).
 *
 * <pre>
 * PENDING ──aceita──▶ ACCEPTED ──inicia──▶ IN_PROGRESS ──conclui──▶ COMPLETED
 *    │                   │
 *    └──── cancela ──────┴──▶ CANCELLED
 * </pre>
 *
 * COMPLETED e CANCELLED são terminais. Quem pode fazer cada transição é decidido
 * no OrdemServicoService; aqui fica só o "de onde para onde".
 */
public enum StatusOrdem {
    PENDING,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    /** Destinos permitidos a partir deste status. */
    public Set<StatusOrdem> destinosPermitidos() {
        return switch (this) {
            case PENDING -> EnumSet.of(ACCEPTED, CANCELLED);
            case ACCEPTED -> EnumSet.of(IN_PROGRESS, CANCELLED);
            case IN_PROGRESS -> EnumSet.of(COMPLETED);
            case COMPLETED, CANCELLED -> EnumSet.noneOf(StatusOrdem.class);
        };
    }

    public boolean podeMudarPara(StatusOrdem destino) {
        return destinosPermitidos().contains(destino);
    }

    /** Ordem "ativa": ainda não terminou. Bloqueia exclusão de usuário e de serviço (RN10). */
    public boolean ativa() {
        return this == PENDING || this == ACCEPTED || this == IN_PROGRESS;
    }

    /** Status considerados ativos, para consultas no repositório. */
    public static Set<StatusOrdem> ativos() {
        return EnumSet.of(PENDING, ACCEPTED, IN_PROGRESS);
    }
}
