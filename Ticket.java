package com.mycompany.libyanheritageproject;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents a visit ticket issued for a specific heritage site and visitor category.
 *
 * @author Student 03463
 */
public class Ticket {

    /**
     * Lifecycle states of a visit ticket.
     */
    public enum TicketStatus {
        /** Ticket has been issued and is valid for entry. */
        VALID,
        /** Ticket has already been scanned at the gate. */
        USED,
        /** Ticket has been cancelled and cannot be used. */
        CANCELLED
    }

    private String ticketId;
    private String qrCodeHash;
    private HeritageSite site;
    private LocalDate visitDate;
    private double fee;
    private PricingStrategy pricingStrategy;
    private TicketStatus status;

    /**
     * Issues a new valid ticket and computes its fee using the supplied pricing strategy.
     *
     * @param site      target heritage site
     * @param visitDate scheduled date of visit
     * @param strategy  pricing strategy based on visitor nationality
     */
    public Ticket(HeritageSite site, LocalDate visitDate, PricingStrategy strategy) {
        this.ticketId = "TICK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.site = site;
        this.visitDate = visitDate;
        this.pricingStrategy = strategy;
        this.fee = strategy.calculateFee();
        this.qrCodeHash = "QR-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        this.status = TicketStatus.VALID;
    }

    /**
     * Validates that the ticket is active and transitions its state to USED.
     *
     * @throws InvalidTicketException if the ticket was already used or cancelled
     */
    public synchronized void validateAndUse() throws InvalidTicketException {
        if (this.status == TicketStatus.USED) {
            throw new InvalidTicketException("التذكرة " + ticketId + " مستخدمة مسبقاً ولا يمكن الدخول بها مجدداً.");
        }
        if (this.status == TicketStatus.CANCELLED) {
            throw new InvalidTicketException("التذكرة " + ticketId + " ملغاة.");
        }
        this.status = TicketStatus.USED;
    }

    /**
     * Returns the unique ticket identifier.
     *
     * @return ticket ID
     */
    public String getTicketId() {
        return ticketId;
    }

    /**
     * Updates the unique ticket identifier.
     *
     * @param ticketId new ticket ID
     */
    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    /**
     * Returns the generated QR reference code for the ticket.
     *
     * @return QR code hash
     */
    public String getQrCodeHash() {
        return qrCodeHash;
    }

    /**
     * Updates the QR reference code for the ticket.
     *
     * @param qrCodeHash new QR code hash
     */
    public void setQrCodeHash(String qrCodeHash) {
        this.qrCodeHash = qrCodeHash;
    }

    /**
     * Returns the heritage site associated with this ticket.
     *
     * @return target HeritageSite
     */
    public HeritageSite getSite() {
        return site;
    }

    /**
     * Updates the heritage site associated with this ticket.
     *
     * @param site new target HeritageSite
     */
    public void setSite(HeritageSite site) {
        this.site = site;
    }

    /**
     * Returns the scheduled visit date of the ticket.
     *
     * @return visit date
     */
    public LocalDate getVisitDate() {
        return visitDate;
    }

    /**
     * Updates the scheduled visit date of the ticket.
     *
     * @param visitDate new visit date
     */
    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    /**
     * Returns the calculated entry fee in Libyan Dinars.
     *
     * @return entry fee in LYD
     */
    public double getFee() {
        return fee;
    }

    /**
     * Updates the ticket entry fee.
     *
     * @param fee new fee amount in LYD
     */
    public void setFee(double fee) {
        this.fee = fee;
    }

    /**
     * Returns the pricing strategy applied to this ticket.
     *
     * @return PricingStrategy instance
     */
    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    /**
     * Updates the pricing strategy and recalculates the ticket fee accordingly.
     *
     * @param pricingStrategy new PricingStrategy instance
     */
    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
        if (pricingStrategy != null) {
            this.fee = pricingStrategy.calculateFee();
        }
    }

    /**
     * Returns the current lifecycle status of the ticket.
     *
     * @return TicketStatus value
     */
    public TicketStatus getStatus() {
        return status;
    }

    /**
     * Updates the lifecycle status of the ticket.
     *
     * @param status new TicketStatus value
     */
    public void setStatus(TicketStatus status) {
        this.status = status;
    }
}
