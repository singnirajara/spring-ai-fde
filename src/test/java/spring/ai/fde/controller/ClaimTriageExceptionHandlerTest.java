package spring.ai.fde.controller;

import com.openai.errors.OpenAIInvalidDataException;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import spring.ai.fde.claims.service.ClaimTriageAgentService;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClaimTriageExceptionHandlerTest {

    @Test
    void returnsGatewayErrorWhenProviderResponseIsInterrupted() throws Exception {
        ClaimTriageAgentService agentService = mock(ClaimTriageAgentService.class);
        when(agentService.triage("CLM-1009"))
                .thenThrow(new OpenAIInvalidDataException("Error reading response"));
        MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ClaimController(agentService))
                .setControllerAdvice(new ClaimTriageExceptionHandler())
                .build();

        mockMvc.perform(post("/api/claims/triage")
                        .contentType(APPLICATION_JSON)
                        .content("{\"claimId\":\"CLM-1009\"}"))
                .andExpect(status().isBadGateway())
                .andExpect(content().json("""
                        {
                          "error": "CLAIMS_PROVIDER_ERROR",
                          "message": "The claims triage provider returned an invalid or interrupted response. Please retry."
                        }
                        """));
    }
}
