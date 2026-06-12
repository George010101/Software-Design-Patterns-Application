package com.dealership.decorator;

/**
 * <b>Component</b> interface for the Decorator pattern.
 * <p>
 * Every pricing layer — base price and each adjustment — implements this
 * interface.  This supports the <b>Open/Closed Principle (OCP)</b>: new
 * pricing adjustments can be added without modifying existing classes.
 * </p>
 */
public interface PricingComponent {

    /**
     * @return the computed price after applying this layer's adjustment
     */
    double getPrice();

    /**
     * @return a human-readable description of the pricing breakdown
     */
    String getDescription();
}
