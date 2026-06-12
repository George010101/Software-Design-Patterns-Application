package com.dealership.builder;

/**
 * Represents an interior trim / package.
 *
 * @param name     e.g., "Premium Leather"
 * @param features e.g., "Heated seats, Sunroof, Navigation"
 */
public record InteriorPackage(String name, String features) {

    public InteriorPackage {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Interior package name must not be blank");
        }
        if (features == null || features.isBlank()) {
            throw new IllegalArgumentException("Interior features must not be blank");
        }
    }

    @Override
    public String toString() {
        return name + " [" + features + "]";
    }
}
