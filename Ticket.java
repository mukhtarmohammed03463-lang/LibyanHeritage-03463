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
        VALID, USED, CANCELLED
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

    public String getTicketId() {
        return ticketId;
    }

    public void setTicketId(String ticketId) {
        this.ticketId = ticketId;
    }

    public String getQrCodeHash() {
        return qrCodeHash;
    }

    public void setQrCodeHash(String qrCodeHash) {
        this.qrCodeHash = qrCodeHash;
    }

    public HeritageSite getSite() {
        return site;
    }

    public void setSite(HeritageSite site) {
        this.site = site;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(LocalDate visitDate) {
        this.visitDate = visitDate;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public PricingStrategy getPricingStrategy() {
        return pricingStrategy;
    }

    public void setPricingStrategy(PricingStrategy pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
        if (pricingStrategy != null) {
            this.fee = pricingStrategy.calculateFee();
        }
    }

    public TicketStatus getStatus() {
        return status;
    }

    public void setStatus(TicketStatus status) {
        this.status = status;
    }
}
