package com.dealership.proxy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("CreditBureauProxy — Proxy Pattern Tests")
@ExtendWith(MockitoExtension.class)
class CreditBureauProxyTest {

    @Mock
    private ICreditBureau mockBureau;

    // ── Valid SSN ────────────────────────────────────────────────────

    @Nested
    @DisplayName("Valid SSN calls")
    class ValidSsn {

        @Test
        @DisplayName("Delegates to real bureau for valid SSN")
        void delegatesToReal() {
            CreditCheckResult expected = new CreditCheckResult(true, 750, "OK");
            when(mockBureau.checkCredit("123-45-6789")).thenReturn(expected);

            ICreditBureau proxy = new CreditBureauProxy(mockBureau);
            CreditCheckResult result = proxy.checkCredit("123-45-6789");

            assertEquals(expected, result);
            verify(mockBureau, times(1)).checkCredit("123-45-6789");
        }

        @Test
        @DisplayName("Returns exact result from real bureau")
        void returnsExactResult() {
            CreditCheckResult expected = new CreditCheckResult(false, 580, "Denied");
            when(mockBureau.checkCredit("000-00-0000")).thenReturn(expected);

            ICreditBureau proxy = new CreditBureauProxy(mockBureau);
            CreditCheckResult result = proxy.checkCredit("000-00-0000");

            assertFalse(result.approved());
            assertEquals(580, result.creditScore());
        }
    }

    // ── Invalid SSN ─────────────────────────────────────────────────

    @Nested
    @DisplayName("Invalid SSN — proxy blocks the call")
    class InvalidSsn {

        @ParameterizedTest(name = "Rejected SSN: \"{0}\"")
        @NullAndEmptySource
        @ValueSource(strings = {
                "123456789",          // no dashes
                "12-345-6789",        // wrong grouping
                "123-45-678",         // too short
                "123-45-67890",       // too long
                "abc-de-fghi",        // letters
                "123-45-678X",        // trailing letter
                "not-a-ssn"           // nonsense
        })
        void rejectsInvalidFormats(String ssn) {
            ICreditBureau proxy = new CreditBureauProxy(mockBureau);

            assertThrows(IllegalArgumentException.class,
                    () -> proxy.checkCredit(ssn));

            // Real bureau should NEVER be called
            verifyNoInteractions(mockBureau);
        }
    }

    // ── Constructor validation ──────────────────────────────────────

    @Test
    @DisplayName("Null real bureau is rejected")
    void nullBureauRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new CreditBureauProxy(null));
    }

    // ── Integration with real Equifax mock ───────────────────────────

    @Nested
    @DisplayName("Integration with EquifaxCreditBureau")
    class Integration {

        @Test
        @DisplayName("End-to-end: proxy → Equifax for high-score SSN")
        void highScoreApproved() {
            ICreditBureau bureau = new CreditBureauProxy(new EquifaxCreditBureau());
            CreditCheckResult result = bureau.checkCredit("123-45-9999");
            // 9999 → maps to high score (near 850)
            assertTrue(result.approved());
            assertTrue(result.creditScore() >= 650);
        }

        @Test
        @DisplayName("End-to-end: proxy → Equifax for low-score SSN")
        void lowScoreDenied() {
            ICreditBureau bureau = new CreditBureauProxy(new EquifaxCreditBureau());
            CreditCheckResult result = bureau.checkCredit("123-45-0100");
            // 0100 → maps to low score (near 300)
            assertFalse(result.approved());
            assertTrue(result.creditScore() < 650);
        }
    }
}
