package com.dealership.decorator;

import com.dealership.builder.Car;

/**
 * <b>Concrete Component</b> — returns the car's base MSRP with no adjustments.
 * <p>
 * <strong>SRP adherence:</strong> This class is solely responsible for
 * providing the starting price — it knows nothing about car assembly
 * or financing.
 * </p>
 */
public class BaseMsrpPricing implements PricingComponent {

    private final Car car;

    public BaseMsrpPricing(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("Car must not be null");
        }
        this.car = car;
    }

    @Override
    public double getPrice() {
        return car.getBaseMsrp();
    }

    @Override
    public String getDescription() {
        return String.format("Base MSRP for %s: $%,.2f", car.getModel(), car.getBaseMsrp());
    }
}
