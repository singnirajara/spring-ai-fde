package spring.ai.fde.claims;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PolicyRecord(
        @JsonAlias({"policy_id", "policyId", "id"}) String policyId,
        @JsonAlias({"customer_id", "customerId"}) String customerId,
        String plan,
        @JsonAlias({"add_ons", "addOns"}) List<String> addOns,
        String status,
        TripInfo trip
) {

    public boolean isActive() {
        return "active".equalsIgnoreCase(status);
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TripInfo(
            String destination,
            @JsonAlias({"departs_on", "departsOn"}) String departsOn,
            @JsonAlias({"returns_on", "returnsOn"}) String returnsOn,
            @JsonAlias({"trip_cost", "tripCost"}) Double tripCost
    ) {}
}