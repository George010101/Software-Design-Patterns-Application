package com.dealership.builder;

/**
 * Represents a car engine component.
 * <p>
 * This is a simple value object (record) holding engine specifications.
 * It has a Single Responsibility: describe engine attributes only.
 * </p>
 *
 * @param type        engine type (e.g., "V6 Twin-Turbo")
 * @param horsepower  engine horsepower
 */
public record Engine(String type, int horsepower) {

    public Engine {
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Engine type must not be blank");
        }
        if (horsepower <= 0) {
            throw new IllegalArgumentException("Horsepower must be positive");
        }
    }

    @Override
    public String toString() {
        return type + " (" + horsepower + " hp)";
    }
}
