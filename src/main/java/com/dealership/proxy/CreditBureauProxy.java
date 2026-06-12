package com.dealership.proxy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.regex.Pattern;

/**
 * <b>Proxy Pattern</b> — protective proxy that guards the real
 * {@link ICreditBureau} implementation.
 * <p>
 * Before delegating to the real service it:
 * <ol>
 *   <li>Validates that the SSN matches the format {@code XXX-XX-XXXX}</li>
 *   <li>Logs a timestamp for auditing</li>
 * </ol>
 * </p>
 * <p>
 * <strong>DIP adherence:</strong> This proxy depends on the
 * {@link ICreditBureau} interface, not on {@link EquifaxCreditBureau}
 * directly.  Any implementation can be injected at construction time.
 * </p>
 * <p>
 * <strong>SRP adherence:</strong> This class is solely responsible for
 * access control and logging around credit-bureau calls.
 * </p>
 */
public class CreditBureauProxy implements ICreditBureau {

    private static final Logger log = LoggerFactory.getLogger(CreditBureauProxy.class);

    /**
     * SSN format: exactly XXX-XX-XXXX (digits and dashes).
     */
    private static final Pattern SSN_PATTERN = Pattern.compile("^\\d{3}-\\d{2}-\\d{4}$");

    private final ICreditBureau realBureau;

    /**
     * @param realBureau the real credit bureau to delegate to (injected via DIP)
     */
    public CreditBureauProxy(ICreditBureau realBureau) {
        if (realBureau == null) {
            throw new IllegalArgumentException("Real credit bureau must not be null");
        }
        this.realBureau = realBureau;
    }

    @Override
    public CreditCheckResult checkCredit(String ssn) {
        // ── Step 1: Validate SSN format ─────────────────────────────
        if (ssn == null || !SSN_PATTERN.matcher(ssn).matches()) {
            log.error("PROXY BLOCKED: Invalid SSN format — '{}'", ssn);
            throw new IllegalArgumentException(
                    "Invalid SSN format. Expected XXX-XX-XXXX, got: " + ssn);
        }

        // ── Step 2: Audit-log with timestamp ────────────────────────
        Instant now = Instant.now();
        log.info("PROXY: Credit check requested at {} for SSN ***-**-{}", now, ssn.substring(7));

        // ── Step 3: Delegate to real service ────────────────────────
        return realBureau.checkCredit(ssn);
    }
}
