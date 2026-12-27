package spring.ai.fde.claims;

import com.fasterxml.jackson.annotation.JsonAlias;

public record ClaimRecord(
        @JsonAlias({"claim_id", "id"}) String claimId,
        @JsonAlias({"policy_id"}) String policyId,
        @JsonAlias({"claimed_amount", "amount", "amount_claimed"}) Double claimedAmount,
        @JsonAlias({"claim_type"}) String category,
        @JsonAlias({"description", "story", "summary"}) String description,
        @JsonAlias({"expected_decision"}) String expectedDecision
) {}




