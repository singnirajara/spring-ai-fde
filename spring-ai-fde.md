# Spring AI FDE

## Project overview

Spring AI FDE is a Spring Boot REST application that uses an OpenRouter-hosted chat model to triage insurance claims. It loads claim and policy records from JSON files, provides the model with claim details and policy tools, and returns a structured decision with a rationale and payout.

## High-level design

```text
HTTP client
    |
    +-- POST /api/claims/triage
    |       |
    |   ClaimController
    |       |
    |   ClaimTriageAgentService ------ ChatClient ------ OpenRouter
    |       |                              |
    |   ClaimsDataRepository          ClaimPolicyTools
    |       |                         - lookupPolicy
    |   claims.json / policies.json   - computePayout
    |
    +-- GET /api/chat
```

- **ClaimsDataRepository** loads claims and policies into in-memory maps at startup. The files are read from the configured data directory.
- **ClaimController** accepts a claim ID and delegates triage to **ClaimTriageAgentService**.
- **ClaimTriageAgentService** looks up the claim, builds the LLM prompt, and converts the model response to a `ClaimDecision`.
- **ClaimPolicyTools** exposes policy lookup and a deterministic payout calculation to the model.
- **ClaimTriageExceptionHandler** returns a structured `502 Bad Gateway` response when the model provider returns an invalid or interrupted response.
- **ChatController** provides a simple chat route. Currently, it uses a hard-coded prompt; the supplied `message` query parameter is not yet used.

## Tech stack

- Java 25
- Spring Boot 4.2.1
- Spring AI 2.1.1
- Spring MVC / REST
- OpenRouter through Spring AI's OpenAI-compatible model integration
- Maven Wrapper
- JSON files for claim and policy data; no database is configured
- JUnit and Spring Boot test dependencies

## Run the application

### Prerequisites

- JDK 25
- An OpenRouter API key
- Claim and policy JSON files named `claims.json` and `policies.json`

### Configure and start (PowerShell)

From the project directory:

```powershell
$env:OPENROUTER_API_KEY = "<your-openrouter-api-key>"

# Optional: defaults to openrouter/free. Set a model ID available to your OpenRouter account.
$env:OPENROUTER_MODEL = "<openrouter-model-id>"

# Optional: defaults to .\data, relative to the application working directory.
$env:CLAIMS_DATA_DIR = "D:\path\to\your\data"

.\mvnw.cmd spring-boot:run
```

The configured data directory must contain both `claims.json` and `policies.json`. Claim records support the dataset field names `claim_id`, `policy_id`, `amount_claimed`, `claim_type`, and `story` (along with supported aliases).

By default, the server listens on port `8080`.

### Run tests

```powershell
.\mvnw.cmd test
```

## API

### Triage a claim

```http
POST http://localhost:8080/api/claims/triage
Content-Type: application/json
```

Request:

```json
{
  "claimId": "CLM-1007"
}
```

The response contains `claimId`, `decision`, `approvedPayout`, and `rationale`.

### Chat

```http
GET http://localhost:8080/api/chat?message=Hello
```

The route currently responds using a hard-coded prompt rather than the `message` query parameter.
