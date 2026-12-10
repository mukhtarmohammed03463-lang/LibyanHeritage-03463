package com.mycompany.libyanheritageproject;

import java.time.LocalDate;

/**
 * Represents a local or foreign visitor who books tickets to heritage sites.
 *
 * @author Student 03463
 */
public class Visitor extends User {

    private PricingStrategy pricingStrategy;

    /**
     * Creates a visitor linked to a nationality-based pricing strategy.
     *
     * @param userId          unique visitor ID
     * @param fullName        visitor full name
     * @param pricingStrategy strategy used to calculate ticket fees
     */
    public Visitor(String userId, String fullName, PricingStrategy pricingStrategy) {
        super(userId, fullName);
        this.pricingStrategy = pricingStrategy;
    }

    /**
     * Books a new visit ticket for the given heritage site and visit date.
     *
     * @param site target heritage site
     * @param date scheduled date of visit
     * @return newly created Ticket object
     */
    public Ticket bookTicket(HeritageSite site, LocalDate date) {
        return new Ticket(site, date, this.pricingStrategy);
    }

    /**
     * Returns the pricing strategy assigned to this visitor.
     *
     * @return active PricingStrategy instance
     */
    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    /**
     * Updates the pricing strategy for this visitor.
     *
     * @param pricingStrategy new PricingStrategy instance
     */
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRole() {
        return "زائر (" + pricingStrategy.getCategoryName() + ")";
    }
}
