package com.creditengine.api;

import com.creditengine.decision.DecisionResult;
import com.creditengine.decision.HybridDecisionService;
import com.creditengine.domain.DecisionOutcome;
import com.creditengine.repository.LoanRepository;
import com.creditengine.service.AuditService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ApplicationController.class)
class ApplicationControllerTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @MockBean HybridDecisionService decisionService;
    @MockBean LoanRepository loanRepository;
    @MockBean AuditService auditService;

    @Test
    void apply_returnApproveDecision() throws Exception {
        UUID appId = UUID.randomUUID();
        when(decisionService.decide(any())).thenReturn(
                new DecisionResult(appId, DecisionOutcome.APPROVE, 742, 0.042,
                        "v20260601", List.of(), 13L));

        Map<String, Object> request = Map.of(
                "customerId", UUID.randomUUID().toString(),
                "amount", 300,
                "currency", "USD",
                "termDays", 30
        );

        mvc.perform(post("/api/v1/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("APPROVE"))
                .andExpect(jsonPath("$.score").value(742));
    }

    @Test
    void apply_returnDeclineWhenRulesFail() throws Exception {
        UUID appId = UUID.randomUUID();
        when(decisionService.decide(any())).thenReturn(
                new DecisionResult(appId, DecisionOutcome.DECLINE, 0, 1.0,
                        "rules-only", List.of("KYC_NOT_VERIFIED"), 2L));

        Map<String, Object> request = Map.of(
                "customerId", UUID.randomUUID().toString(),
                "amount", 100,
                "currency", "USD",
                "termDays", 14
        );

        mvc.perform(post("/api/v1/applications")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.decision").value("DECLINE"))
                .andExpect(jsonPath("$.reasonCodes[0]").value("KYC_NOT_VERIFIED"));
    }
}
