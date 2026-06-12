package com.dealership.builder;

/**
 * Represents a single tire.
 *
 * @param brand e.g., "Michelin", "Pirelli"
 * @param size  e.g., "245/40R18"
 */
public record Tire(String brand, String size) {

    public Tire {
        if (brand == null || brand.isBlank()) {
            throw new IllegalArgumentException("Tire brand must not be blank");
        }
        if (size == null || size.isBlank()) {
            throw new IllegalArgumentException("Tire size must not be blank");
        }
    }

    @Override
    public String toString() {
        return brand + " " + size;
    }
}
