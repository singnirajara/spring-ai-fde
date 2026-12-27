package spring.ai.fde.observability;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

public final class TriageLogContext {

    private static final Logger log = LoggerFactory.getLogger(TriageLogContext.class);
    public static final String CLAIM_ID_KEY = "claimId";

    private TriageLogContext() {}

    public static <T> T withClaim(String claimId, String stage, Supplier<T> action) {
        String previous = MDC.get(CLAIM_ID_KEY);
        MDC.put(CLAIM_ID_KEY, claimId);
        long startNs = System.nanoTime();
        try {
            log.debug("stage={} status=START", stage);
            T result = action.get();
            double seconds = (System.nanoTime() - startNs) / (double) TimeUnit.SECONDS.toNanos(1);
            log.info("stage={} status=OK elapsedSeconds={}", stage, String.format("%.3f", seconds));
            return result;
        } catch (RuntimeException ex) {
            double seconds = (System.nanoTime() - startNs) / (double) TimeUnit.SECONDS.toNanos(1);
            log.error("stage={} status=ERROR elapsedSeconds={} error={}",
                    stage, String.format("%.3f", seconds), ex.getMessage(), ex);
            throw ex;
        } finally {
            if (previous == null) {
                MDC.remove(CLAIM_ID_KEY);
            } else {
                MDC.put(CLAIM_ID_KEY, previous);
            }
        }
    }
}