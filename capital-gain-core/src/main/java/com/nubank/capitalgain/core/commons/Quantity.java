package com.nubank.capitalgain.core.commons;

/**
 * Represents a quantity of something.
 */
public record Quantity(int number) {

    public static final Quantity ZERO = new Quantity(0);

    /**
     * Constructor to create a quantity.
     *
     * @param number Quantity
     * @throws IllegalArgumentException if the quantity is negative.
     */
    public Quantity {
        if (number < 0) {
            throw new IllegalArgumentException("Quantity is negative!");
        }
    }

    /**
     * Constructor to create a zero quantity.
     */
    public Quantity() {
        this(0);
    }

    /**
     * Method to add a quantity.
     *
     * @return Quantity with the sum of the quantities.
     */
    public Quantity sum(Quantity quantity) {
        return new Quantity(number + quantity.number);
    }

    /**
     * Method to subtract a quantity.
     *
     * @return Quantity with the subtraction of the quantities.
     */
    public Quantity subtract(Quantity another) {
        return new Quantity(this.number - another.number);
    }

    /**
     * Verify if a quantity is greater than another.
     *
     * @param other Quantity to compare
     * @return true if greater; otherwise false
     */
    public boolean greaterThan(Quantity other) {
        return number > other.number;
    }
}