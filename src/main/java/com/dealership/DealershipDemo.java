package com.dealership;

import com.dealership.builder.*;
import com.dealership.decorator.*;
import com.dealership.proxy.*;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <b>Demo / Main Class</b> — showcases the complete workflow:
 * <ol>
 *   <li>Build a car using the <b>Builder</b> pattern</li>
 *   <li>Apply dynamic pricing layers using the <b>Decorator</b> pattern</li>
 *   <li>Run a credit check through the <b>Proxy</b> pattern</li>
 * </ol>
 */
public class DealershipDemo {

    private static final Logger log = LoggerFactory.getLogger(DealershipDemo.class);

    public static void main(String[] args) {

        System.out.println("=".repeat(70));
        System.out.println("   CUSTOM CAR CONFIGURATOR & DEALERSHIP ENGINE — DEMO");
        System.out.println("=".repeat(70));

        // ─────────────────────────────────────────────────────────────
        // STEP 1 — Build a Car  (Builder Pattern)
        // ─────────────────────────────────────────────────────────────
        System.out.println("\n── STEP 1: Build a Car (Builder Pattern) ──────────────────────────\n");

        Car car = new CarBuilder()
                .model("2026 Apex GT Sport")
                .engine(new Engine("V6 Twin-Turbo", 365))
                .chassis(new Chassis("Coupe", "Aluminum"))
                .tires(new Tire("Michelin", "245/40R18"))
                .interiorPackage(new InteriorPackage(
                        "Premium Leather",
                        "Heated seats, Panoramic sunroof, 12-speaker audio, Navigation"))
                .baseMsrp(48_500.00)
                .build();

        System.out.println("Built car: " + car);
        System.out.println("Car ready? " + car.isReady());

        // Also demonstrate an incomplete car
        System.out.println("\n── Building an INCOMPLETE car (no tires) ──");
        Car incomplete = new CarBuilder()
                .model("Incomplete Prototype")
                .engine(new Engine("I4 Turbo", 200))
                .chassis(new Chassis("Sedan", "Steel"))
                .baseMsrp(30_000.00)
                .build();

        System.out.println("Incomplete car ready? " + incomplete.isReady());

        // ─────────────────────────────────────────────────────────────
        // STEP 2 — Apply Pricing Layers  (Decorator Pattern)
        // ─────────────────────────────────────────────────────────────
        System.out.println("\n── STEP 2: Apply Pricing Layers (Decorator Pattern) ──────────────\n");

        PricingComponent pricing = new BaseMsrpPricing(car);
        System.out.printf("  Base MSRP:           $%,.2f%n", pricing.getPrice());

        pricing = new TradeInDiscount(pricing);         // −$5,000
        System.out.printf("  After Trade-In:      $%,.2f%n", pricing.getPrice());

        pricing = new LuxuryTax(pricing);               // +8%
        System.out.printf("  After Luxury Tax:    $%,.2f%n", pricing.getPrice());

        pricing = new DealershipMarkup(pricing);         // +15%
        System.out.printf("  After Dealer Markup: $%,.2f%n", pricing.getPrice());

        System.out.println("\nFull pricing breakdown:");
        System.out.println(pricing.getDescription());

        // Demonstrate a different stacking order
        System.out.println("\n── Alternate stacking: Markup → Tax → Trade-In ──\n");
        PricingComponent alt = new BaseMsrpPricing(car);
        alt = new DealershipMarkup(alt);
        alt = new LuxuryTax(alt);
        alt = new TradeInDiscount(alt);
        System.out.printf("  Final (alt order):   $%,.2f%n", alt.getPrice());
        System.out.println(alt.getDescription());

        // ─────────────────────────────────────────────────────────────
        // STEP 3 — Financing / Credit Check  (Proxy Pattern)
        // ─────────────────────────────────────────────────────────────
        System.out.println("\n── STEP 3: Credit Check (Proxy Pattern) ───────────────────────────\n");

        // DIP: we program against ICreditBureau, not EquifaxCreditBureau
        ICreditBureau bureau = new CreditBureauProxy(new EquifaxCreditBureau());

        // Good SSN — high score (last 4 = 8901 → high mock score)
        String goodSsn = "123-45-8901";
        System.out.println("Checking SSN: " + goodSsn);
        CreditCheckResult result1 = bureau.checkCredit(goodSsn);
        System.out.println("Result: " + result1);

        // Good SSN — low score (last 4 = 1234 → lower mock score)
        String lowSsn = "987-65-1234";
        System.out.println("\nChecking SSN: " + lowSsn);
        CreditCheckResult result2 = bureau.checkCredit(lowSsn);
        System.out.println("Result: " + result2);

        // Invalid SSN — proxy blocks the call
        System.out.println("\nChecking INVALID SSN: 'not-a-ssn'");
        try {
            bureau.checkCredit("not-a-ssn");
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked by proxy: " + e.getMessage());
        }

        System.out.println("\n" + "=".repeat(70));
        System.out.println("   DEMO COMPLETE");
        System.out.println("=".repeat(70));
    }
}
