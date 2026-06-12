package com.dealership.builder;

/**
 * Represents a car chassis / body style.
 *
 * @param style e.g., "Sedan", "SUV", "Coupe"
 * @param material e.g., "Steel", "Aluminum", "Carbon Fiber"
 */
public record Chassis(String style, String material) {

    public Chassis {
        if (style == null || style.isBlank()) {
            throw new IllegalArgumentException("Chassis style must not be blank");
        }
        if (material == null || material.isBlank()) {
            throw new IllegalArgumentException("Chassis material must not be blank");
        }
    }

    @Override
    public String toString() {
        return style + " (" + material + ")";
    }
}
