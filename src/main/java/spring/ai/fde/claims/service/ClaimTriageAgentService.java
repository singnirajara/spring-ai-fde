package spring.ai.fde.claims.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;
import spring.ai.fde.claims.ClaimDecision;
import spring.ai.fde.claims.ClaimPolicyTools;
import spring.ai.fde.claims.ClaimRecord;
import spring.ai.fde.repository.ClaimsDataRepository;

import java.util.List;

@Service
public class ClaimTriageAgentService {

    private final ChatClient chatClient;
    private final ClaimsDataRepository repository;

    public ClaimTriageAgentService(ChatClient.Builder builder,
                                   ClaimPolicyTools policyTools,
                                   ClaimsDataRepository repository) {
        this.chatClient = builder
                .defaultTools(policyTools)
                .build();
        this.repository = repository;
    }

    public ClaimDecision triage(String claimId) {
        ClaimRecord claim = repository.getClaim(claimId);
        if (claim == null) {
            throw new IllegalArgumentException("Unknown claimId: " + claimId);
        }
        if (claim.claimedAmount() == null) {
            throw new IllegalStateException("Claim has no claimed amount: " + claimId);
        }

        List<Message> messages = List.of(
                new SystemMessage("""
                    You are an insurance claims triage agent.
                    Rules:
                    1. Always call lookupPolicy before deciding.
                    2. Always call computePayout for monetary amounts; never calculate manually.
                    3. If policy is inactive or fraud/ambiguity indicators are strong, use NEEDS_REVIEW or REJECT.
                    4. Return a concise, auditable rationale.
                    """),
                new UserMessage("""
                    Triage this claim:
                    claimId=%s, policyId=%s, claimedAmount=%.2f, category=%s
                    description=%s
                    """.formatted(
                        claim.claimId(),
                        claim.policyId(),
                        claim.claimedAmount(),
                        claim.category(),
                        claim.description()
                ))
        );

        return chatClient.prompt()
                .messages(messages)
                .call()
                .entity(ClaimDecision.class);
    }
}