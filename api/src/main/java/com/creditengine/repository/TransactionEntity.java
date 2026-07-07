package com.creditengine.repository;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transaction_record",
       uniqueConstraints = @UniqueConstraint(columnNames = {"wallet_id", "external_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TransactionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Column(name = "external_id", nullable = false, length = 128)
    private String externalId;

    @Column(name = "posted_at", nullable = false)
    private Instant postedAt;

    @Column(name = "direction", nullable = false, length = 3)
    private String direction;

    @Column(name = "amount", nullable = false, precision = 18, scale = 4)
    private BigDecimal amount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @Column(name = "counterparty_name", length = 128)
    private String counterpartyName;

    @Column(name = "category", nullable = false, length = 32)
    private String category;

    @Column(name = "ingested_at", nullable = false)
    private Instant ingestedAt = Instant.now();
}
