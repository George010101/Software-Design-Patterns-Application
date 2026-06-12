package com.dealership.builder;

import java.util.Collections;
import java.util.List;

/**
 * Immutable product built by {@link CarBuilder}.
 * <p>
 * A Car can only be obtained through the builder, which enforces the
 * completeness constraint (1 Engine, 1 Chassis, 4 Tires, 1 Interior Package)
 * before the car is marked "ready".
 * </p>
 */
public final class Car {

    private final String model;
    private final Engine engine;
    private final Chassis chassis;
    private final List<Tire> tires;
    private final InteriorPackage interiorPackage;
    private final double baseMsrp;
    private final boolean ready;

    /* package-private — only CarBuilder creates instances */
    Car(String model,
        Engine engine,
        Chassis chassis,
        List<Tire> tires,
        InteriorPackage interiorPackage,
        double baseMsrp,
        boolean ready) {
        this.model = model;
        this.engine = engine;
        this.chassis = chassis;
        this.tires = tires == null ? List.of() : Collections.unmodifiableList(tires);
        this.interiorPackage = interiorPackage;
        this.baseMsrp = baseMsrp;
        this.ready = ready;
    }

    // ── Getters ──────────────────────────────────────────────────────

    public String getModel()                { return model; }
    public Engine getEngine()               { return engine; }
    public Chassis getChassis()             { return chassis; }
    public List<Tire> getTires()            { return tires; }
    public InteriorPackage getInteriorPackage() { return interiorPackage; }
    public double getBaseMsrp()             { return baseMsrp; }

    /**
     * A car is "ready" only when all mandatory components are installed:
     * 1 Engine, 1 Chassis, 4 Tires, and 1 Interior Package.
     */
    public boolean isReady()                { return ready; }

    @Override
    public String toString() {
        return String.format(
                "Car{model='%s', engine=%s, chassis=%s, tires=%d, interior=%s, baseMSRP=$%,.2f, ready=%s}",
                model, engine, chassis, tires.size(), interiorPackage, baseMsrp, ready);
    }
}
