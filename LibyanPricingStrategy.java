package com.mycompany.libyanheritageproject;

/**
 * Subsidized ticket pricing strategy for Libyan citizens.
 *
 * @author Student 03463
 */
public class LibyanPricingStrategy implements PricingStrategy {

    private static final double LOCAL_FEE = 5.0;
    private String nationalId;

    /**
     * Initializes a pricing strategy for a Libyan citizen.
     *
     * @param nationalId citizen national ID number
     */
    public LibyanPricingStrategy(String nationalId) {
        this.nationalId = nationalId;
    }

    /**
     * Returns the citizen national ID.
     *
     * @return national ID string
     */
    public String getNationalId() {
        return nationalId;
    }

    /**
     * Updates the citizen national ID.
     *
     * @param nationalId new national ID value
     */
    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public double calculateFee() {
        return LOCAL_FEE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getCategoryName() {
        return "مواطن ليبي (سعر مدعوم)";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getIdentityNumber() {
        return nationalId;
    }
}
