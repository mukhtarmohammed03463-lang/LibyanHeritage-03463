package com.mycompany.libyanheritageproject;

import java.sql.SQLException;

/**
 * Represents gate personnel responsible for verifying tickets and controlling site entry.
 *
 * @author Student 03463
 */
public class GateStaff extends User {

    private String gateId;

    /**
     * Creates a gate staff member assigned to a specific gate.
     *
     * @param userId   staff member ID
     * @param fullName staff full name
     * @param gateId   assigned entrance gate label
     */
    public GateStaff(String userId, String fullName, String gateId) {
        super(userId, fullName);
        this.gateId = gateId;
    }

    /**
     * Verifies a ticket in the database and records visitor entry if valid.
     *
     * @param dao      database access object
     * @param ticketId ticket ID or QR reference to verify
     * @return confirmation message on successful entry
     * @throws InvalidTicketException    if the ticket is invalid, used, cancelled, or not for today
     * @throws CapacityExceededException if the site is full for the day
     * @throws SQLException              if a database error occurs
     */
    public String verifyTicketEntry(HeritageDAO dao, String ticketId)
            throws InvalidTicketException, CapacityExceededException, SQLException {
        return dao.verifyAndUseTicket(ticketId);
    }

    /**
     * Returns the assigned gate identifier or label.
     *
     * @return gate ID string
     */
    public String getGateId() {
        return gateId;
    }

    /**
     * Updates the assigned gate identifier or label.
     *
     * @param gateId new gate ID string
     */
    public void setGateId(String gateId) {
        this.gateId = gateId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRole() {
        return "حارس بوابة (" + gateId + ")";
    }
}
