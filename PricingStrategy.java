package com.mycompany.libyanheritageproject;

/**
 * Defines the contract for ticket fee calculation based on visitor nationality.
 *
 * @author Student 03463
 */
public interface PricingStrategy {

    /**
     * Calculates the entry fee in Libyan Dinars (LYD).
     *
     * @return ticket price in LYD
     */
    double calculateFee();

    /**
     * Returns the Arabic display label for the visitor pricing category.
     *
     * @return pricing category label
     */
    String getCategoryName();

    /**
     * Returns the visitor identification value (National ID or Passport Number).
     *
     * @return identity document number
     */
    String getIdentityNumber();
}
