package com.dealership.proxy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <b>Real Subject</b> — simulates calling the external Equifax API.
 * <p>
 * In production this would make an HTTP call; here it returns a mock
 * result for demonstration purposes.  The score is deterministically
 * derived from the SSN so tests are reproducible.
 * </p>
 */
public class EquifaxCreditBureau implements ICreditBureau {

    private static final Logger log = LoggerFactory.getLogger(EquifaxCreditBureau.class);
    private static final int APPROVAL_THRESHOLD = 650;

    @Override
    public CreditCheckResult checkCredit(String ssn) {
        log.info("EquifaxAPI: performing credit lookup for SSN {}", maskSsn(ssn));

        // Deterministic mock: derive score from last 4 digits of SSN
        int score = deriveMockScore(ssn);
        boolean approved = score >= APPROVAL_THRESHOLD;
        String message = approved
                ? "Congratulations! You are pre-approved for financing."
                : "Sorry, your credit score does not meet the minimum threshold.";

        CreditCheckResult result = new CreditCheckResult(approved, score, message);
        log.info("EquifaxAPI: result — {}", result);
        return result;
    }

    // ── Helpers ──────────────────────────────────────────────────────

    private int deriveMockScore(String ssn) {
        // Take last 4 digits, map to 300–850 range
        String digits = ssn.replaceAll("\\D", "");
        int last4 = Integer.parseInt(digits.substring(digits.length() - 4));
        return 300 + (int) ((last4 / 9999.0) * 550);
    }

    private String maskSsn(String ssn) {
        if (ssn == null || ssn.length() < 4) return "***";
        return "***-**-" + ssn.substring(ssn.length() - 4);
    }
}
