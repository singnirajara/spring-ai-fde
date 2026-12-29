package spring.ai.fde.claims;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ClaimRecordTest {

    @Test
    void mapsTheClaimsDataFieldsToTriageProperties() {
        JsonMapper mapper = JsonMapper.builder().build();
        ClaimRecord claim = mapper.readValue("""
                {
                  "claim_id": "CLM-1007",
                  "policy_id": "POL-2007",
                  "claim_type": "baggage",
                  "story": "Phone dropped in the hotel shower",
                  "amount_claimed": 1099.0
                }
                """, ClaimRecord.class);

        assertEquals(1099.0, claim.claimedAmount());
        assertEquals("baggage", claim.category());
        assertEquals("Phone dropped in the hotel shower", claim.description());
    }
}
