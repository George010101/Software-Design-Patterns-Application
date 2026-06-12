package com.dealership.builder;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("CarBuilder — Builder Pattern Tests")
class CarBuilderTest {

    private final Engine defaultEngine = new Engine("V6", 300);
    private final Chassis defaultChassis = new Chassis("Sedan", "Steel");
    private final Tire defaultTire = new Tire("Michelin", "245/40R18");
    private final InteriorPackage defaultInterior =
            new InteriorPackage("Standard", "Cloth seats, AM/FM radio");

    // ── Helper: fully configured builder ────────────────────────────

    private CarBuilder completeBuilder() {
        return new CarBuilder()
                .model("Test Model")
                .engine(defaultEngine)
                .chassis(defaultChassis)
                .tires(defaultTire)
                .interiorPackage(defaultInterior)
                .baseMsrp(35_000);
    }

    // ── Complete car ────────────────────────────────────────────────

    @Nested
    @DisplayName("Complete car builds")
    class CompleteBuild {

        @Test
        @DisplayName("Should be ready when all components are present")
        void readyWhenComplete() {
            Car car = completeBuilder().build();
            assertTrue(car.isReady());
            assertEquals("Test Model", car.getModel());
            assertEquals(defaultEngine, car.getEngine());
            assertEquals(defaultChassis, car.getChassis());
            assertEquals(4, car.getTires().size());
            assertEquals(defaultInterior, car.getInteriorPackage());
            assertEquals(35_000, car.getBaseMsrp());
        }

        @Test
        @DisplayName("Tires list should be immutable")
        void tiresImmutable() {
            Car car = completeBuilder().build();
            assertThrows(UnsupportedOperationException.class,
                    () -> car.getTires().add(new Tire("Pirelli", "225/45R17")));
        }
    }

    // ── Incomplete cars ─────────────────────────────────────────────

    @Nested
    @DisplayName("Incomplete car builds")
    class IncompleteBuild {

        @Test
        @DisplayName("Not ready when engine is missing")
        void missingEngine() {
            Car car = new CarBuilder()
                    .model("X")
                    .chassis(defaultChassis)
                    .tires(defaultTire)
                    .interiorPackage(defaultInterior)
                    .baseMsrp(10_000)
                    .build();
            assertFalse(car.isReady());
        }

        @Test
        @DisplayName("Not ready when chassis is missing")
        void missingChassis() {
            Car car = new CarBuilder()
                    .model("X")
                    .engine(defaultEngine)
                    .tires(defaultTire)
                    .interiorPackage(defaultInterior)
                    .baseMsrp(10_000)
                    .build();
            assertFalse(car.isReady());
        }

        @Test
        @DisplayName("Not ready when tires are fewer than 4")
        void fewerTires() {
            Car car = new CarBuilder()
                    .model("X")
                    .engine(defaultEngine)
                    .chassis(defaultChassis)
                    .addTire(defaultTire)
                    .addTire(defaultTire)
                    .interiorPackage(defaultInterior)
                    .baseMsrp(10_000)
                    .build();
            assertFalse(car.isReady());
            assertEquals(2, car.getTires().size());
        }

        @Test
        @DisplayName("Not ready when interior package is missing")
        void missingInterior() {
            Car car = new CarBuilder()
                    .model("X")
                    .engine(defaultEngine)
                    .chassis(defaultChassis)
                    .tires(defaultTire)
                    .baseMsrp(10_000)
                    .build();
            assertFalse(car.isReady());
        }
    }

    // ── Validation / edge cases ─────────────────────────────────────

    @Nested
    @DisplayName("Validation and edge cases")
    class Validation {

        @Test
        @DisplayName("Cannot add more than 4 tires")
        void cannotExceedFourTires() {
            CarBuilder builder = new CarBuilder().tires(defaultTire);
            assertThrows(IllegalStateException.class,
                    () -> builder.addTire(defaultTire));
        }

        @Test
        @DisplayName("Negative MSRP is rejected")
        void negativeMsrp() {
            assertThrows(IllegalArgumentException.class,
                    () -> new CarBuilder().baseMsrp(-1));
        }

        @Test
        @DisplayName("Engine with blank type is rejected")
        void blankEngineType() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Engine("", 100));
        }

        @Test
        @DisplayName("Engine with non-positive HP is rejected")
        void nonPositiveHp() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Engine("V8", 0));
        }

        @Test
        @DisplayName("Chassis with blank fields is rejected")
        void blankChassis() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Chassis("", "Steel"));
            assertThrows(IllegalArgumentException.class,
                    () -> new Chassis("Sedan", ""));
        }

        @Test
        @DisplayName("Tire with blank fields is rejected")
        void blankTire() {
            assertThrows(IllegalArgumentException.class,
                    () -> new Tire("", "245/40R18"));
            assertThrows(IllegalArgumentException.class,
                    () -> new Tire("Michelin", ""));
        }

        @Test
        @DisplayName("InteriorPackage with blank fields is rejected")
        void blankInterior() {
            assertThrows(IllegalArgumentException.class,
                    () -> new InteriorPackage("", "features"));
            assertThrows(IllegalArgumentException.class,
                    () -> new InteriorPackage("Premium", ""));
        }
    }
}
