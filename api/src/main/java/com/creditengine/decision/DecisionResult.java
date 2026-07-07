package com.creditengine.decision;

import com.creditengine.domain.DecisionOutcome;

import java.util.List;
import java.util.UUID;

public record DecisionResult(
        UUID applicationId,
        DecisionOutcome outcome,
        int score,
        double probabilityOfDefault,
        String modelVersion,
        List<String> reasonCodes,
        long decisionTimeMillis
) {
}
