package com.dealership.decorator;

/**
 * <b>Abstract Decorator</b> — wraps another {@link PricingComponent}
 * and delegates pricing calls, allowing subclasses to add adjustments.
 * <p>
 * Supports the <b>Open/Closed Principle</b>: new adjustments are created
 * by extending this class rather than modifying existing pricing logic.
 * </p>
 */
public abstract class PricingDecorator implements PricingComponent {

    protected final PricingComponent wrapped;

    protected PricingDecorator(PricingComponent wrapped) {
        if (wrapped == null) {
            throw new IllegalArgumentException("Wrapped pricing component must not be null");
        }
        this.wrapped = wrapped;
    }
}
