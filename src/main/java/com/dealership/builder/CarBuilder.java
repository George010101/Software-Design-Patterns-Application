package com.dealership.builder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * <b>Builder Pattern</b> — constructs a {@link Car} step-by-step.
 * <p>
 * <strong>SRP adherence:</strong> solely responsible for assembling physical parts of a car.  
 * It knows nothing about pricing, financing, or credit checks.
 * </p>
 * <p>
 * Enforces the completeness rule: a car is only marked {@code ready}
 * when it has exactly 1 Engine, 1 Chassis, 4 Tires, and 1 Interior Package.
 * </p>
 */
public class CarBuilder {

    private static final Logger log = LoggerFactory.getLogger(CarBuilder.class);

    private static final int REQUIRED_TIRES = 4;

    private String model;
    private Engine engine;
    private Chassis chassis;
    private final List<Tire> tires = new ArrayList<>();
    private InteriorPackage interiorPackage;
    private double baseMsrp;

    // ── Fluent setters ───────────────────────────────────────────────

    public CarBuilder model(String model) {
        this.model = model;
        log.info("Set model: {}", model);
        return this;
    }

    public CarBuilder engine(Engine engine) {
        this.engine = engine;
        log.info("Installed engine: {}", engine);
        return this;
    }

    public CarBuilder chassis(Chassis chassis) {
        this.chassis = chassis;
        log.info("Installed chassis: {}", chassis);
        return this;
    }

    /**
     * Adds a single tire. Call four times (or use {@link #tires(Tire)}).
     */
    public CarBuilder addTire(Tire tire) {
        if (tires.size() >= REQUIRED_TIRES) {
            throw new IllegalStateException("Cannot add more than " + REQUIRED_TIRES + " tires");
        }
        tires.add(tire);
        log.info("Added tire {}/{}: {}", tires.size(), REQUIRED_TIRES, tire);
        return this;
    }
    /**
     * Convenience: adds 4 identical tires at once.
     */
    public CarBuilder tires(Tire tire) {
        for (int i = 0; i < REQUIRED_TIRES; i++) {
            addTire(tire);
        }
        return this;
    }

    public CarBuilder interiorPackage(InteriorPackage interiorPackage) {
        this.interiorPackage = interiorPackage;
        log.info("Installed interior: {}", interiorPackage);
        return this;
    }

    public CarBuilder baseMsrp(double baseMsrp) {
        if (baseMsrp < 0) {
            throw new IllegalArgumentException("Base MSRP must not be negative");
        }
        this.baseMsrp = baseMsrp;
        log.info("Set base MSRP: ${}", String.format("%,.2f", baseMsrp));
        return this;
    }

    // ── Build ────────────────────────────────────────────────────────

    /**
     * Builds the {@link Car}. The car is marked "ready" only when all
     * mandatory components are present.
     *
     * @return a new {@link Car} instance
     */
    public Car build() {
        boolean ready = isComplete();
        if (!ready) {
            log.warn("Building INCOMPLETE car — missing components detected");
            logMissing();
        } else {
            log.info("All components present — car is READY");
        }
        return new Car(model, engine, chassis, new ArrayList<>(tires), interiorPackage, baseMsrp, ready);
    }

    // ── Validation helpers ───────────────────────────────────────────

    private boolean isComplete() {
        return engine != null
                && chassis != null
                && tires.size() == REQUIRED_TIRES
                && interiorPackage != null;
    }

    private void logMissing() {
        if (engine == null)                       log.warn("  - Missing: Engine");
        if (chassis == null)                      log.warn("  - Missing: Chassis");
        if (tires.size() != REQUIRED_TIRES)       log.warn("  - Tires: {}/{}", tires.size(), REQUIRED_TIRES);
        if (interiorPackage == null)              log.warn("  - Missing: Interior Package");
    }
}
