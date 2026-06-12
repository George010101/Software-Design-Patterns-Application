package com.dealership.decorator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <b>Concrete Decorator</b> — adds a 15% dealership markup on the current price.
 */
public class DealershipMarkup extends PricingDecorator {

    private static final Logger log = LoggerFactory.getLogger(DealershipMarkup.class);
    private static final double RATE = 0.15;

    public DealershipMarkup(PricingComponent wrapped) {
        super(wrapped);
    }

    @Override
    public double getPrice() {
        double base = wrapped.getPrice();
        double adjusted = base * (1 + RATE);
        log.info("DealershipMarkup applied: +{}% on ${} → ${}", (int) (RATE * 100),
                String.format("%,.2f", base), String.format("%,.2f", adjusted));
        return adjusted;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription()
                + String.format("\n  → Dealership Markup: +%.0f%%", RATE * 100);
    }
}
