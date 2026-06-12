package com.dealership.decorator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <b>Concrete Decorator</b> — subtracts a flat $5,000 trade-in discount.
 */
public class TradeInDiscount extends PricingDecorator {

    private static final Logger log = LoggerFactory.getLogger(TradeInDiscount.class);
    private static final double DISCOUNT = 5_000.00;

    public TradeInDiscount(PricingComponent wrapped) {
        super(wrapped);
    }

    @Override
    public double getPrice() {
        double adjusted = wrapped.getPrice() - DISCOUNT;
        log.info("TradeInDiscount applied: -${} → ${}", String.format("%,.2f", DISCOUNT), String.format("%,.2f", adjusted));
        return adjusted;
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription()
                + String.format("\n  → Trade-In Discount: -$%,.2f", DISCOUNT);
    }
}
