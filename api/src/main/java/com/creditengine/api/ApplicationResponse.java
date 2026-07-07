package com.creditengine.api;

import com.creditengine.domain.DecisionOutcome;
import java.util.List;
import java.util.UUID;

public record ApplicationResponse(
        UUID applicationId,
        UUID loanId,
        DecisionOutcome decision,
        int score,
        double probabilityOfDefault,
        String modelVersion,
        List<String> reasonCodes,
        long decisionTimeMillis
) {}
