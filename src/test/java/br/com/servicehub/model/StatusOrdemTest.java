package br.com.servicehub.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StatusOrdemTest {

    @Test
    @DisplayName("RN08 - caminho feliz: PENDING → ACCEPTED → IN_PROGRESS → COMPLETED")
    void caminhoFeliz() {
        assertThat(StatusOrdem.PENDING.podeMudarPara(StatusOrdem.ACCEPTED)).isTrue();
        assertThat(StatusOrdem.ACCEPTED.podeMudarPara(StatusOrdem.IN_PROGRESS)).isTrue();
        assertThat(StatusOrdem.IN_PROGRESS.podeMudarPara(StatusOrdem.COMPLETED)).isTrue();
    }

    @Test
    @DisplayName("RN08 - cancelar só enquanto não iniciada")
    void cancelamento() {
        assertThat(StatusOrdem.PENDING.podeMudarPara(StatusOrdem.CANCELLED)).isTrue();
        assertThat(StatusOrdem.ACCEPTED.podeMudarPara(StatusOrdem.CANCELLED)).isTrue();
        assertThat(StatusOrdem.IN_PROGRESS.podeMudarPara(StatusOrdem.CANCELLED)).isFalse();
    }

    @Test
    @DisplayName("RN08 - COMPLETED e CANCELLED são terminais")
    void terminais() {
        for (StatusOrdem destino : StatusOrdem.values()) {
            assertThat(StatusOrdem.COMPLETED.podeMudarPara(destino)).isFalse();
            assertThat(StatusOrdem.CANCELLED.podeMudarPara(destino)).isFalse();
        }
    }

    @Test
    @DisplayName("RN08 - não pula etapas nem volta")
    void naoPulaNemVolta() {
        assertThat(StatusOrdem.PENDING.podeMudarPara(StatusOrdem.COMPLETED)).isFalse();
        assertThat(StatusOrdem.PENDING.podeMudarPara(StatusOrdem.IN_PROGRESS)).isFalse();
        assertThat(StatusOrdem.ACCEPTED.podeMudarPara(StatusOrdem.PENDING)).isFalse();
        assertThat(StatusOrdem.PENDING.podeMudarPara(StatusOrdem.PENDING)).isFalse();
    }
}
