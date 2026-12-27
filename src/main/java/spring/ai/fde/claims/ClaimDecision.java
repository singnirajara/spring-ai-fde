package spring.ai.fde.claims;

public record ClaimDecision(
        String claimId,
        String decision,          // APPROVE, NEEDS_REVIEW, REJECT
        double approvedPayout,
        String rationale
) {}
