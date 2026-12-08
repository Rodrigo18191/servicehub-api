package br.com.servicehub.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Ordem de serviço: um usuário (cliente) contrata um serviço (tabela "service_requests").
 */
@Entity
@Table(name = "service_requests")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "service_id", nullable = false)
    private Servico service;

    /** Quem abriu a ordem (contratante). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false)
    private Usuario client;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusOrdem status = StatusOrdem.PENDING;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Column(columnDefinition = "TEXT")
    private String notes;

    /** Preço congelado no momento da contratação (RN07). */
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2, updatable = false)
    private BigDecimal totalPrice;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void aoCriar() {
        LocalDateTime agora = LocalDateTime.now();
        this.createdAt = agora;
        this.updatedAt = agora;
        if (this.status == null) {
            this.status = StatusOrdem.PENDING;
        }
    }

    @PreUpdate
    protected void aoAtualizar() {
        this.updatedAt = LocalDateTime.now();
    }

    /** O usuário abriu esta ordem? */
    public boolean ehCliente(Long usuarioId) {
        return client != null && client.getId() != null && client.getId().equals(usuarioId);
    }

    /** O usuário é o prestador dono do serviço contratado? */
    public boolean ehPrestador(Long usuarioId) {
        return service != null && service.pertenceA(usuarioId);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Servico getService() { return service; }
    public void setService(Servico service) { this.service = service; }

    public Usuario getClient() { return client; }
    public void setClient(Usuario client) { this.client = client; }

    public StatusOrdem getStatus() { return status; }
    public void setStatus(StatusOrdem status) { this.status = status; }

    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(LocalDateTime scheduledAt) { this.scheduledAt = scheduledAt; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
