package br.com.servicehub.service;

import br.com.servicehub.Fixtures;
import br.com.servicehub.dto.AvaliacaoRequest;
import br.com.servicehub.dto.OrdemRequest;
import br.com.servicehub.dto.OrdemResponse;
import br.com.servicehub.exception.RegraNegocioException;
import br.com.servicehub.exception.TransicaoInvalidaException;
import br.com.servicehub.model.Avaliacao;
import br.com.servicehub.model.OrdemServico;
import br.com.servicehub.model.Papel;
import br.com.servicehub.model.Servico;
import br.com.servicehub.model.StatusOrdem;
import br.com.servicehub.model.Usuario;
import br.com.servicehub.repository.AvaliacaoRepository;
import br.com.servicehub.repository.OrdemServicoRepository;
import br.com.servicehub.repository.ServicoRepository;
import br.com.servicehub.repository.UsuarioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrdemServicoServiceTest {

    @Mock
    private OrdemServicoRepository ordens;
    @Mock
    private ServicoRepository servicos;
    @Mock
    private UsuarioRepository usuarios;
    @Mock
    private AvaliacaoRepository avaliacoes;

    @InjectMocks
    private OrdemServicoService service;

    private final Usuario prestador = Fixtures.usuario(7L, Papel.PROVIDER);
    private final Usuario cliente = Fixtures.usuario(9L, Papel.CLIENT);
    private final Servico servico = Fixtures.servico(12L, prestador, "150.00");

    // ----------------------------- RN06 / RN07 -----------------------------

    @Test
    @DisplayName("RN07 - totalPrice copia o preço do serviço na criação e não muda depois")
    void precoCongelado() {
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));
        when(usuarios.findById(9L)).thenReturn(Optional.of(cliente));
        when(ordens.save(any(OrdemServico.class))).thenAnswer(i -> i.getArgument(0));

        OrdemResponse ordem = service.criar(new OrdemRequest(12L, null, "Apto 302"), Fixtures.logado(9L, Papel.CLIENT));
        servico.setPrice(new BigDecimal("999.00")); // prestador reajusta depois

        assertThat(ordem.status()).isEqualTo(StatusOrdem.PENDING);
        assertThat(ordem.totalPrice()).isEqualByComparingTo("150.00");
    }

    @Test
    @DisplayName("RN06 - ninguém contrata o próprio serviço (409)")
    void naoContrataProprioServico() {
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));

        assertThatThrownBy(() -> service.criar(new OrdemRequest(12L, null, null), Fixtures.logado(7L, Papel.PROVIDER)))
                .isInstanceOf(RegraNegocioException.class);
        verify(ordens, never()).save(any());
    }

    @Test
    @DisplayName("RN06 - serviço inativo não pode ser contratado (409)")
    void servicoInativo() {
        servico.setActive(false);
        when(servicos.findById(12L)).thenReturn(Optional.of(servico));

        assertThatThrownBy(() -> service.criar(new OrdemRequest(12L, null, null), Fixtures.logado(9L, Papel.CLIENT)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("RN06 - ADMIN não abre ordens (403)")
    void adminNaoContrata() {
        assertThatThrownBy(() -> service.criar(new OrdemRequest(12L, null, null), Fixtures.logado(1L, Papel.ADMIN)))
                .isInstanceOf(AccessDeniedException.class);
    }

    // ----------------------------- RN08 -----------------------------

    @Test
    @DisplayName("RN08 - prestador aceita, inicia e conclui")
    void prestadorConduzOrdem() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.PENDING);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));
        when(ordens.saveAndFlush(ordem)).thenReturn(ordem);

        var prestadorLogado = Fixtures.logado(7L, Papel.PROVIDER);
        assertThat(service.alterarStatus(31L, StatusOrdem.ACCEPTED, prestadorLogado).status()).isEqualTo(StatusOrdem.ACCEPTED);
        assertThat(service.alterarStatus(31L, StatusOrdem.IN_PROGRESS, prestadorLogado).status()).isEqualTo(StatusOrdem.IN_PROGRESS);
        assertThat(service.alterarStatus(31L, StatusOrdem.COMPLETED, prestadorLogado).status()).isEqualTo(StatusOrdem.COMPLETED);
    }

    @Test
    @DisplayName("RN08 - ordem concluída não volta a PENDING (409 invalid-transition)")
    void concluidaNaoVolta() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.COMPLETED);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));

        assertThatThrownBy(() -> service.alterarStatus(31L, StatusOrdem.PENDING, Fixtures.logado(7L, Papel.PROVIDER)))
                .isInstanceOf(TransicaoInvalidaException.class)
                .hasMessage("Não é possível mudar de COMPLETED para PENDING.");
    }

    @Test
    @DisplayName("RN08 - cliente não aceita a própria ordem (403)")
    void clienteNaoAceita() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.PENDING);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));

        assertThatThrownBy(() -> service.alterarStatus(31L, StatusOrdem.ACCEPTED, Fixtures.logado(9L, Papel.CLIENT)))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    @DisplayName("RN08 - cliente pode cancelar enquanto não iniciada")
    void clienteCancela() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.ACCEPTED);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));
        when(ordens.saveAndFlush(ordem)).thenReturn(ordem);

        assertThat(service.alterarStatus(31L, StatusOrdem.CANCELLED, Fixtures.logado(9L, Papel.CLIENT)).status())
                .isEqualTo(StatusOrdem.CANCELLED);
    }

    @Test
    @DisplayName("RN13 - quem não participa da ordem recebe 403 antes da transição ser avaliada")
    void estranho() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.COMPLETED);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));

        assertThatThrownBy(() -> service.alterarStatus(31L, StatusOrdem.PENDING, Fixtures.logado(50L, Papel.CLIENT)))
                .isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> service.buscar(31L, Fixtures.logado(50L, Papel.CLIENT)))
                .isInstanceOf(AccessDeniedException.class);
    }

    // ----------------------------- RN09 -----------------------------

    @Test
    @DisplayName("RN09 - quem abriu a ordem avalia depois de COMPLETED")
    void avalia() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.COMPLETED);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));
        when(avaliacoes.existsByRequestId(31L)).thenReturn(false);
        when(avaliacoes.save(any(Avaliacao.class))).thenAnswer(i -> i.getArgument(0));

        var r = service.avaliar(31L, new AvaliacaoRequest(5, "Pontual"), Fixtures.logado(9L, Papel.CLIENT));

        assertThat(r.rating()).isEqualTo(5);
        assertThat(r.reviewerId()).isEqualTo(9L);
        assertThat(r.serviceId()).isEqualTo(12L);
    }

    @Test
    @DisplayName("RN09 - ordem não concluída não pode ser avaliada (409)")
    void avaliarNaoConcluida() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.IN_PROGRESS);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));

        assertThatThrownBy(() -> service.avaliar(31L, new AvaliacaoRequest(5, null), Fixtures.logado(9L, Papel.CLIENT)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("RN09 - uma única avaliação por ordem (409)")
    void avaliacaoDuplicada() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.COMPLETED);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));
        when(avaliacoes.existsByRequestId(31L)).thenReturn(true);

        assertThatThrownBy(() -> service.avaliar(31L, new AvaliacaoRequest(4, null), Fixtures.logado(9L, Papel.CLIENT)))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    @DisplayName("RN09 - o prestador não avalia a própria ordem (403)")
    void prestadorNaoAvalia() {
        OrdemServico ordem = Fixtures.ordem(31L, servico, cliente, StatusOrdem.COMPLETED);
        when(ordens.findById(31L)).thenReturn(Optional.of(ordem));

        assertThatThrownBy(() -> service.avaliar(31L, new AvaliacaoRequest(5, null), Fixtures.logado(7L, Papel.PROVIDER)))
                .isInstanceOf(AccessDeniedException.class);
    }
}
