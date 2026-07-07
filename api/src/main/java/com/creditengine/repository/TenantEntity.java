package com.creditengine.repository;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tenant")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "institution_type", nullable = false, length = 16)
    private String institutionType;

    @Column(name = "rbz_license_number", unique = true, length = 64)
    private String rbzLicenseNumber;

    @Column(name = "interest_rate_cap", nullable = false, precision = 6, scale = 4)
    private BigDecimal interestRateCap = new BigDecimal("0.0850");

    @Column(name = "max_loan_usd", nullable = false, precision = 18, scale = 4)
    private BigDecimal maxLoanUsd = new BigDecimal("10000");

    @Column(name = "status", nullable = false, length = 16)
    private String status = "ONBOARDING";

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
