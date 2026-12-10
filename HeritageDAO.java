package com.mycompany.libyanheritageproject;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object handling SQL Server persistence for heritage sites, tickets, and maintenance reports.
 * Calculates daily visitor counts dynamically based on today's used tickets.
 *
 * @author Student 03463
 */
public class HeritageDAO {

    /**
     * Creates a new HeritageDAO instance for database operations.
     */
    public HeritageDAO() {
    }

    /**
     * Fetches all heritage sites along with today's actual visitor count
     * calculated dynamically from USED tickets for the current date.
     *
     * @return list of HeritageSite records
     * @throws SQLException if querying fails
     */
    public List<HeritageSite> getAllSites() throws SQLException {
        List<HeritageSite> sites = new ArrayList<>();
        String sql = "SELECT s.site_id, s.site_name, s.location, s.daily_capacity, "
                   + "COUNT(t.ticket_id) AS today_visitors_count "
                   + "FROM HeritageSites s "
                   + "LEFT JOIN Tickets t ON s.site_id = t.site_id "
                   + "AND t.status = 'USED' AND t.visit_date = ? "
                   + "GROUP BY s.site_id, s.site_name, s.location, s.daily_capacity "
                   + "ORDER BY s.site_id";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(LocalDate.now()));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    HeritageSite site = new HeritageSite(
                            rs.getString("site_id"),
                            rs.getString("site_name"),
                            rs.getString("location"),
                            rs.getInt("daily_capacity")
                    );
                    site.setCurrentVisitorsCount(rs.getInt("today_visitors_count"));
                    sites.add(site);
                }
            }
        }
        return sites;
    }

    /**
     * Inserts a new heritage site into the database.
     *
     * @param site HeritageSite to persist
     * @throws SQLException if insertion fails or site_id already exists
     */
    public void addSite(HeritageSite site) throws SQLException {
        String sql = "INSERT INTO HeritageSites (site_id, site_name, location, daily_capacity, current_visitors_count) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, site.getSiteId());
            stmt.setString(2, site.getName());
            stmt.setString(3, site.getLocation());
            stmt.setInt(4, site.getDailyCapacity());
            stmt.setInt(5, site.getCurrentVisitorsCount());
            stmt.executeUpdate();
        }
    }

    /**
     * Persists a booked visit ticket into the Tickets table.
     *
     * @param ticket  generated Ticket instance
     * @param visitor Visitor who booked the ticket
     * @throws SQLException if insertion fails
     */
    public void saveTicket(Ticket ticket, Visitor visitor) throws SQLException {
        String sql = "INSERT INTO Tickets (ticket_id, qr_code_hash, site_id, visitor_name, "
                   + "visitor_category, identity_number, visit_date, fee, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        PricingStrategy strategy = ticket.getPricingStrategy();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, ticket.getTicketId());
            stmt.setString(2, ticket.getQrCodeHash());
            stmt.setString(3, ticket.getSite().getSiteId());
            stmt.setString(4, visitor.getFullName());
            stmt.setString(5, strategy.getCategoryName());
            stmt.setString(6, strategy.getIdentityNumber());
            stmt.setDate(7, Date.valueOf(ticket.getVisitDate()));
            stmt.setDouble(8, ticket.getFee());
            stmt.setString(9, ticket.getStatus().name());
            stmt.executeUpdate();
        }
    }

    /**
     * Retrieves all issued tickets joined with their heritage site names for table display.
     *
     * @return list of row arrays containing ticket fields
     * @throws SQLException if querying fails
     */
    public List<Object[]> getAllTicketsTableData() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT t.ticket_id, t.qr_code_hash, s.site_name, t.visitor_name, "
                   + "t.visitor_category, t.identity_number, t.visit_date, t.fee, t.status "
                   + "FROM Tickets t INNER JOIN HeritageSites s ON t.site_id = s.site_id "
                   + "ORDER BY t.visit_date DESC, t.ticket_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("ticket_id"),
                    rs.getString("qr_code_hash"),
                    rs.getString("site_name"),
                    rs.getString("visitor_name"),
                    rs.getString("visitor_category"),
                    rs.getString("identity_number"),
                    rs.getDate("visit_date").toString(),
                    rs.getDouble("fee") + " د.ل",
                    rs.getString("status")
                });
            }
        }
        return rows;
    }

    /**
     * Validates a ticket by ticket ID or QR hash for today's date, marks it as USED,
     * and updates the site's daily visitor count atomically inside a database transaction.
     *
     * @param code ticket ID or QR code hash
     * @return entry confirmation message
     * @throws InvalidTicketException    if the ticket is missing, used, cancelled, or not for today
     * @throws CapacityExceededException if the target site has reached today's daily capacity
     * @throws SQLException              if a database error occurs
     */
    public String verifyAndUseTicket(String code)
            throws InvalidTicketException, CapacityExceededException, SQLException {

        LocalDate todayLocal = LocalDate.now();
        Date todaySql = Date.valueOf(todayLocal);

        String checkSql = "SELECT t.ticket_id, t.status, t.visit_date, t.visitor_name, t.visitor_category, "
                        + "s.site_id, s.site_name, s.daily_capacity, "
                        + "(SELECT COUNT(*) FROM Tickets t2 "
                        + " WHERE t2.site_id = s.site_id AND t2.status = 'USED' AND t2.visit_date = ?) AS today_visitors_count "
                        + "FROM Tickets t INNER JOIN HeritageSites s ON t.site_id = s.site_id "
                        + "WHERE t.ticket_id = ? OR t.qr_code_hash = ?";
        String updateTicketSql = "UPDATE Tickets SET status = 'USED' WHERE ticket_id = ?";
        String updateSiteSql = "UPDATE HeritageSites SET current_visitors_count = ? WHERE site_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setDate(1, todaySql);
                checkStmt.setString(2, code);
                checkStmt.setString(3, code);

                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (!rs.next()) {
                        throw new InvalidTicketException("التذكرة أو الرمز (" + code + ") غير موجود في السجلات.");
                    }

                    String actualTicketId = rs.getString("ticket_id");
                    String status = rs.getString("status");
                    LocalDate visitDate = rs.getDate("visit_date").toLocalDate();

                    if ("USED".equalsIgnoreCase(status)) {
                        throw new InvalidTicketException("التذكرة (" + actualTicketId + ") مستخدمة مسبقاً ولا يمكن الدخول بها مجدداً.");
                    }
                    if ("CANCELLED".equalsIgnoreCase(status)) {
                        throw new InvalidTicketException("التذكرة (" + actualTicketId + ") ملغاة.");
                    }
                    if (!visitDate.equals(todayLocal)) {
                        throw new InvalidTicketException("التذكرة (" + actualTicketId + ") غير صالحة لليوم؛ تاريخ الزيارة المحدد هو: " + visitDate);
                    }

                    int capacity = rs.getInt("daily_capacity");
                    int todayCount = rs.getInt("today_visitors_count");
                    String siteName = rs.getString("site_name");
                    String siteId = rs.getString("site_id");

                    if (todayCount >= capacity) {
                        throw new CapacityExceededException("تم بلوغ السعة الاستيعابية القصوى لليوم في الموقع: " + siteName);
                    }

                    try (PreparedStatement updateTicketStmt = conn.prepareStatement(updateTicketSql);
                         PreparedStatement updateSiteStmt = conn.prepareStatement(updateSiteSql)) {

                        updateTicketStmt.setString(1, actualTicketId);
                        updateTicketStmt.executeUpdate();

                        updateSiteStmt.setInt(1, todayCount + 1);
                        updateSiteStmt.setString(2, siteId);
                        updateSiteStmt.executeUpdate();
                    }

                    conn.commit();
                    return "تم السماح بالدخول بنجاح!\n"
                         + "رقم التذكرة: " + actualTicketId + "\n"
                         + "الزائر: " + rs.getString("visitor_name") + "\n"
                         + "الفئة: " + rs.getString("visitor_category") + "\n"
                         + "الموقع: " + siteName + "\n"
                         + "زوار اليوم في الموقع: " + (todayCount + 1) + " / " + capacity;
                }
            } catch (InvalidTicketException | CapacityExceededException | SQLException | RuntimeException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    /**
     * Saves a maintenance report into the MaintenanceReports table.
     *
     * @param report MaintenanceReport submitted by an inspector
     * @throws SQLException if insertion fails
     */
    public void saveMaintenanceReport(MaintenanceReport report) throws SQLException {
        String sql = "INSERT INTO MaintenanceReports (report_id, site_id, inspector_name, "
                   + "damage_description, severity, report_timestamp) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, report.getReportId());
            stmt.setString(2, report.getSite().getSiteId());
            stmt.setString(3, report.getInspectorName());
            stmt.setString(4, report.getDamageDescription());
            stmt.setString(5, report.getSeverity().name());
            stmt.setTimestamp(6, Timestamp.valueOf(report.getTimestamp()));
            stmt.executeUpdate();
        }
    }

    /**
     * Retrieves all maintenance reports ordered from newest to oldest for table display.
     *
     * @return list of row arrays representing maintenance reports
     * @throws SQLException if querying fails
     */
    public List<Object[]> getAllReportsTableData() throws SQLException {
        List<Object[]> rows = new ArrayList<>();
        String sql = "SELECT r.report_id, s.site_name, r.inspector_name, r.severity, "
                   + "r.damage_description, r.report_timestamp "
                   + "FROM MaintenanceReports r INNER JOIN HeritageSites s ON r.site_id = s.site_id "
                   + "ORDER BY r.report_timestamp DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("report_id"),
                    rs.getString("site_name"),
                    rs.getString("inspector_name"),
                    rs.getString("severity"),
                    rs.getString("damage_description"),
                    rs.getTimestamp("report_timestamp").toLocalDateTime().toLocalDate().toString()
                });
            }
        }
        return rows;
    }
}
