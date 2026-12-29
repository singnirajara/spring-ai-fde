package spring.ai.fde.repository;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import spring.ai.fde.claims.ClaimRecord;
import spring.ai.fde.claims.PolicyRecord;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ClaimsDataRepository {

    private static final Logger logger = LoggerFactory.getLogger(ClaimsDataRepository.class);

    private final Map<String, ClaimRecord> claims = new ConcurrentHashMap<>();
    private final Map<String, PolicyRecord> policies = new ConcurrentHashMap<>();

    public ClaimsDataRepository(@Value("${app.claims.data-dir}") String dataDir,
                                JsonMapper jsonMapper) throws IOException {
        Path root = Path.of(dataDir);
        loadClaims(root.resolve("claims.json"), jsonMapper);
        loadPolicies(root.resolve("policies.json"), jsonMapper);
    }

    private void loadClaims(Path file, JsonMapper jsonMapper) throws IOException {
        if (!Files.exists(file)) return;
        List<ClaimRecord> list = jsonMapper.readValue(file.toFile(), new TypeReference<>() {});
        for (ClaimRecord claim : list) {
            if (claim == null || claim.claimId() == null || claim.claimId().isBlank()) {
                logger.warn("Skipping invalid claim entry in {}: {}", file, claim);
                continue;
            }
            claims.put(claim.claimId().trim(), claim);
        }
        logger.info("Loaded claims={}, policies={}, samplePolicyKeys={}",
                claims.size(), policies.size(), policies.keySet().stream().limit(10).toList());
    }

    private void loadPolicies(Path file, JsonMapper mapper) {
        logger.info("Checking policies file: path={}, exists={}", file.toAbsolutePath(), Files.exists(file));
        if (!Files.exists(file)) {
            return;
        }

        List<PolicyRecord> list = mapper.readValue(file.toFile(), new TypeReference<>() {});
        int skipped = 0;
        for (PolicyRecord policy : list) {
            if (policy == null || policy.policyId() == null || policy.policyId().isBlank()) {
                skipped++;
                logger.warn("Skipping policy with missing policyId: {}", policy);
                continue;
            }
            policies.put(policy.policyId().trim(), policy);
        }
        logger.info("Policies load complete: loaded={}, skipped={}", policies.size(), skipped);
    }
    @PostConstruct
    void logLoadedState() {
        logger.info("Loaded claims={}, policies={}, samplePolicyKeys={}",
                claims.size(),
                policies.size(),
                policies.keySet().stream().limit(10).toList());
    }
    public ClaimRecord getClaim(String claimId) {
        return claims.get(claimId);
    }

    public PolicyRecord getPolicy(String policyId) {
        return policies.get(policyId);
    }

    public List<ClaimRecord> allClaims() {
        return List.copyOf(claims.values());
    }
}