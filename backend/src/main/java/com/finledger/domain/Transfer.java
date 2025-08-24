package com.finledger.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transfers", uniqueConstraints = {
        @UniqueConstraint(name="uk_transfers_idempotency", columnNames = {"idempotencyKey"})
})
public class Transfer {

    @Id
    @GeneratedValue
    private UUID id;

    @NotNull
    private UUID debitAccountId;

    @NotNull
    private UUID creditAccountId;

    @NotNull
    private BigDecimal amount;

    private String currency = "BRL";

    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;

    private String idempotencyKey;

    private Instant createdAt = Instant.now();

    public enum Status { PENDING, COMPLETED, FAILED }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getDebitAccountId() { return debitAccountId; }
    public void setDebitAccountId(UUID debitAccountId) { this.debitAccountId = debitAccountId; }
    public UUID getCreditAccountId() { return creditAccountId; }
    public void setCreditAccountId(UUID creditAccountId) { this.creditAccountId = creditAccountId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
