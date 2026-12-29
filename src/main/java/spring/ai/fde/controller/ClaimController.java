package spring.ai.fde.controller;

import org.springframework.web.bind.annotation.*;
import spring.ai.fde.claims.ClaimDecision;
import spring.ai.fde.claims.domain.request.TriageRequest;
import spring.ai.fde.claims.service.ClaimTriageAgentService;

@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimTriageAgentService agentService;

    public ClaimController(ClaimTriageAgentService agentService) {
        this.agentService = agentService;
    }

    @PostMapping("/triage")
    public ClaimDecision triage(@RequestBody TriageRequest claimRequest) {
        return agentService.triage(claimRequest.claimId());
    }
}