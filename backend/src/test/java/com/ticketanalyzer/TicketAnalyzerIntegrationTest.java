package com.ticketanalyzer;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ticketanalyzer.dto.AnalysisRequest;
import com.ticketanalyzer.enums.Impact;
import com.ticketanalyzer.enums.Urgency;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TicketAnalyzerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mockMvc.perform(get("/api/tickets/assigned"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status", is(401)));
    }

    @Test
    void aliceSeesOnlyHerAssignedTickets() throws Exception {
        mockMvc.perform(get("/api/tickets/assigned")
                        .with(httpBasic("alice", "agent123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(7)));
    }

    @Test
    void bobCannotAccessAlicesTicket() throws Exception {
        mockMvc.perform(get("/api/tickets/1")
                        .with(httpBasic("bob", "agent123")))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullAnalyzeSaveRetrieveAndResetFlow() throws Exception {
        AnalysisRequest request = new AnalysisRequest(
                "Production SSO Login Returning HTTP 500",
                "Users across all regions cannot sign in via corporate SSO.",
                "Authentication & Identity",
                Impact.ENTERPRISE_WIDE,
                Urgency.CRITICAL,
                "invalid_signature on JWK kid=prod-2026-12"
        );
        String body = objectMapper.writeValueAsString(request);

        // 1. Preview analysis (not saved)
        mockMvc.perform(post("/api/tickets/1/analyze")
                        .with(httpBasic("alice", "agent123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calculatedPriority", is("P1")))
                .andExpect(jsonPath("$.suggestedPriority", is("P1")))
                .andExpect(jsonPath("$.saved", is(false)))
                .andExpect(jsonPath("$.probableRootCauses").isNotEmpty())
                .andExpect(jsonPath("$.recommendedActions").isNotEmpty());

        // 2. Save analysis
        mockMvc.perform(post("/api/tickets/1/save-analysis")
                        .with(httpBasic("alice", "agent123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved", is(true)))
                .andExpect(jsonPath("$.calculatedPriority", is("P1")));

        // 3. Retrieve saved analysis
        mockMvc.perform(get("/api/tickets/1/analysis")
                        .with(httpBasic("alice", "agent123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saved", is(true)))
                .andExpect(jsonPath("$.providerUsed", is("mock")));

        // 4. Reset analysis without deleting the ticket
        mockMvc.perform(delete("/api/tickets/1/analysis")
                        .with(httpBasic("alice", "agent123")))
                .andExpect(status().isNoContent());

        // 5. Original ticket still exists
        mockMvc.perform(get("/api/tickets/1")
                        .with(httpBasic("alice", "agent123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hasSavedAnalysis", is(false)));
    }

    @Test
    void validationRejectsBlankTitle() throws Exception {
        AnalysisRequest badRequest = new AnalysisRequest(
                "",
                "Missing title test",
                "Database",
                Impact.DEPARTMENT,
                Urgency.HIGH,
                ""
        );

        mockMvc.perform(post("/api/tickets/1/analyze")
                        .with(httpBasic("alice", "agent123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.title").exists());
    }
}
