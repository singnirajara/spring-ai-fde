package spring.ai.fde.claims;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;
import spring.ai.fde.repository.ClaimsDataRepository;

import java.util.Collections;

@Component
public class ClaimPolicyTools {
    private static final Logger logger = LoggerFactory.getLogger(ClaimPolicyTools.class);

    private final ClaimsDataRepository repository;

    public ClaimPolicyTools(ClaimsDataRepository repository) {
        this.repository = repository;
    }

    @Tool(description = "Fetch policy terms (deductible, coverageCap, active) by policyId")
    public PolicyRecord lookupPolicy(String policyId) {

        PolicyRecord policy = repository.getPolicy(policyId);
        if (policy == null) {
            return new PolicyRecord(policyId, "", "", Collections.emptyList(),"false",null);
        }
        logger.info("lookupPolicy policyId={} active={}", policy.policyId(),policy.isActive());
        return policy;
    }

    @Tool(description = "Compute deterministic payout after deductible and coverage cap")
    public double computePayout(double claimedAmount, double deductible, double coverageCap) {
        double afterDeductible = Math.max(0.0, claimedAmount - deductible);
        return Math.min(afterDeductible, coverageCap);
    }
}