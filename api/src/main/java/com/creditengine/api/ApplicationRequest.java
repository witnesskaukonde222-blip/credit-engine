package com.creditengine.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.UUID;

public record ApplicationRequest(
        @NotNull UUID customerId,
        @Positive double amount,
        @NotBlank String currency,
        @Positive int termDays,
        String disbursementRail
) {}
