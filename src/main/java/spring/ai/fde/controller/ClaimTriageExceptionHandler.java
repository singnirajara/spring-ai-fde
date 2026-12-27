package spring.ai.fde.controller;

import com.openai.errors.OpenAIInvalidDataException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice(assignableTypes = ClaimController.class)
public class ClaimTriageExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(ClaimTriageExceptionHandler.class);

    @ExceptionHandler(OpenAIInvalidDataException.class)
    public ResponseEntity<ApiError> handleProviderResponseFailure(OpenAIInvalidDataException exception) {
        logger.warn("Claims triage provider returned an invalid or interrupted response", exception);
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ApiError(
                        "CLAIMS_PROVIDER_ERROR",
                        "The claims triage provider returned an invalid or interrupted response. Please retry."
                ));
    }

    public record ApiError(String error, String message) {}
}
