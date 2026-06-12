package com.dealership.proxy;

/**
 * Value object returned by a credit check.
 *
 * @param approved    whether the applicant is approved for financing
 * @param creditScore the applicant's credit score
 * @param message     human-readable explanation
 */
public record CreditCheckResult(boolean approved, int creditScore, String message) {

    @Override
    public String toString() {
        return String.format("CreditCheckResult{approved=%s, score=%d, message='%s'}",
                approved, creditScore, message);
    }
}
