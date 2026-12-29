package spring.ai.fde.claims.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import spring.ai.fde.claims.ClaimPolicyTools;
import spring.ai.fde.claims.ClaimRecord;
import spring.ai.fde.repository.ClaimsDataRepository;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ClaimTriageAgentServiceTest {

    @Test
    void rejectsClaimsWithoutAnAmountInsteadOfTreatingThemAsZero() {
        ChatClient.Builder builder = mock(ChatClient.Builder.class);
        ClaimPolicyTools policyTools = mock(ClaimPolicyTools.class);
        when(builder.defaultTools(any(Object[].class))).thenReturn(builder);
        when(builder.build()).thenReturn(mock(ChatClient.class));

        ClaimsDataRepository repository = mock(ClaimsDataRepository.class);
        when(repository.getClaim("CLM-MISSING-AMOUNT"))
                .thenReturn(new ClaimRecord("CLM-MISSING-AMOUNT", "POL-1", null, "baggage", "description", null));
        ClaimTriageAgentService service = new ClaimTriageAgentService(
                builder,
                policyTools,
                repository
        );

        assertThrows(IllegalStateException.class, () -> service.triage("CLM-MISSING-AMOUNT"));
    }
}
