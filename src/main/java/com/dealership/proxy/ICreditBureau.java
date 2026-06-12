package com.dealership.proxy;

/**
 * <b>Abstraction</b> for credit-bureau services.
 * <p>
 * <strong>Dependency Inversion Principle (DIP):</strong> The financing
 * module depends on this interface — not on the concrete
 * {@link EquifaxCreditBureau} class.  This makes it trivial to swap
 * providers (e.g., TransUnion, Experian) or inject test doubles.
 * </p>
 */
public interface ICreditBureau {

    /**
     * Performs a credit check for the given SSN.
     *
     * @param ssn Social Security Number (format: XXX-XX-XXXX)
     * @return the result of the credit check
     */
    CreditCheckResult checkCredit(String ssn);
}
