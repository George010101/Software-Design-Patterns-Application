package com.dealership.decorator;

import com.dealership.builder.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pricing Decorators — Decorator Pattern Tests")
class PricingDecoratorTest {

    private Car car;

    @BeforeEach
    void setUp() {
        car = new CarBuilder()
                .model("Test Car")
                .engine(new Engine("V6", 300))
                .chassis(new Chassis("Sedan", "Steel"))
                .tires(new Tire("Michelin", "245/40R18"))
                .interiorPackage(new InteriorPackage("Standard", "Basic"))
                .baseMsrp(50_000.00)
                .build();
    }

    // ── Base MSRP ───────────────────────────────────────────────────

    @Nested
    @DisplayName("BaseMsrpPricing")
    class BaseMsrpTests {

        @Test
        @DisplayName("Returns the car's base MSRP unchanged")
        void returnsBaseMsrp() {
            PricingComponent base = new BaseMsrpPricing(car);
            assertEquals(50_000.00, base.getPrice(), 0.01);
        }

        @Test
        @DisplayName("Description includes model and price")
        void descriptionIncludesModel() {
            PricingComponent base = new BaseMsrpPricing(car);
            assertTrue(base.getDescription().contains("Test Car"));
            assertTrue(base.getDescription().contains("50,000"));
        }

        @Test
        @DisplayName("Null car is rejected")
        void nullCarRejected() {
            assertThrows(IllegalArgumentException.class, () -> new BaseMsrpPricing(null));
        }
    }

    // ── Trade-In Discount ───────────────────────────────────────────

    @Nested
    @DisplayName("TradeInDiscount")
    class TradeInTests {

        @Test
        @DisplayName("Subtracts $5,000 flat")
        void flatDiscount() {
            PricingComponent pricing = new TradeInDiscount(new BaseMsrpPricing(car));
            assertEquals(45_000.00, pricing.getPrice(), 0.01);
        }

        @Test
        @DisplayName("Description mentions trade-in")
        void description() {
            PricingComponent pricing = new TradeInDiscount(new BaseMsrpPricing(car));
            assertTrue(pricing.getDescription().contains("Trade-In Discount"));
        }
    }

    // ── Luxury Tax ──────────────────────────────────────────────────

    @Nested
    @DisplayName("LuxuryTax")
    class LuxuryTaxTests {

        @Test
        @DisplayName("Adds 8% to current price")
        void addsEightPercent() {
            PricingComponent pricing = new LuxuryTax(new BaseMsrpPricing(car));
            assertEquals(54_000.00, pricing.getPrice(), 0.01);
        }
    }

    // ── Dealership Markup ───────────────────────────────────────────

    @Nested
    @DisplayName("DealershipMarkup")
    class DealershipMarkupTests {

        @Test
        @DisplayName("Adds 15% to current price")
        void addsFifteenPercent() {
            PricingComponent pricing = new DealershipMarkup(new BaseMsrpPricing(car));
            assertEquals(57_500.00, pricing.getPrice(), 0.01);
        }
    }

    // ── Stacking ────────────────────────────────────────────────────

    @Nested
    @DisplayName("Stacking decorators")
    class StackingTests {

        @Test
        @DisplayName("TradeIn → LuxuryTax → DealerMarkup on $50k")
        void stackOrder1() {
            PricingComponent pricing = new BaseMsrpPricing(car);
            pricing = new TradeInDiscount(pricing);     // 50000 - 5000 = 45000
            pricing = new LuxuryTax(pricing);           // 45000 * 1.08 = 48600
            pricing = new DealershipMarkup(pricing);    // 48600 * 1.15 = 55890

            assertEquals(55_890.00, pricing.getPrice(), 0.01);
        }

        @Test
        @DisplayName("DealerMarkup → LuxuryTax → TradeIn (different order)")
        void stackOrder2() {
            PricingComponent pricing = new BaseMsrpPricing(car);
            pricing = new DealershipMarkup(pricing);    // 50000 * 1.15 = 57500
            pricing = new LuxuryTax(pricing);           // 57500 * 1.08 = 62100
            pricing = new TradeInDiscount(pricing);     // 62100 - 5000 = 57100

            assertEquals(57_100.00, pricing.getPrice(), 0.01);
        }

        @Test
        @DisplayName("Order matters — different stacking produces different totals")
        void orderMatters() {
            PricingComponent order1 = new DealershipMarkup(
                    new LuxuryTax(new TradeInDiscount(new BaseMsrpPricing(car))));

            PricingComponent order2 = new TradeInDiscount(
                    new LuxuryTax(new DealershipMarkup(new BaseMsrpPricing(car))));

            assertNotEquals(order1.getPrice(), order2.getPrice(), 0.01);
        }

        @Test
        @DisplayName("Null wrapped component is rejected")
        void nullWrapped() {
            assertThrows(IllegalArgumentException.class, () -> new TradeInDiscount(null));
            assertThrows(IllegalArgumentException.class, () -> new LuxuryTax(null));
            assertThrows(IllegalArgumentException.class, () -> new DealershipMarkup(null));
        }
    }
}
