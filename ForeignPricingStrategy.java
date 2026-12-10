package com.mycompany.libyanheritageproject;

/**
 * Standard international ticket pricing strategy for foreign tourists.
 *
 * @author Student 03463
 */
public class ForeignPricingStrategy implements PricingStrategy {

    private static final double FOREIGN_FEE = 40.0;
    private String passportNumber;

    /**
     * Initializes a pricing strategy for a foreign tourist.
     *
     * @param passportNumber visitor passport number
     */
    public ForeignPricingStrategy(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    /**
     * Returns the tourist passport number.
     *
     * @return passport number string
     */
    public String getPassportNumber() {
        return passportNumber;
    }

    /**
     * Updates the tourist passport number.
     *
     * @param passportNumber new passport number value
     */
    public void setPassportNumber(String passportNumber) {
        this.passportNumber = passportNumber;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double calculateFee() {
        return FOREIGN_FEE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCategoryName() {
        return "سائح أجنبي (سعر قياسي)";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getIdentityNumber() {
        return passportNumber;
    }
}
