package com.mycompany.libyanheritageproject;

import java.time.LocalDateTime;

/**
 * Represents a field damage and maintenance report linked to a heritage site.
 *
 * @author Student 03463
 */
public class MaintenanceReport {

    /**
     * Priority levels for scheduling maintenance work.
     */
    public enum SeverityLevel {
        /** Minor issue that can be handled during routine maintenance. */
        LOW,
        /** Moderate issue requiring scheduled technical attention. */
        MEDIUM,
        /** Urgent structural or preservation hazard requiring immediate action. */
        CRITICAL
    }

    private String reportId;
    private HeritageSite site;
    private String inspectorName;
    private String damageDescription;
    private SeverityLevel severity;
    private LocalDateTime timestamp;

    /**
     * Creates a new maintenance report timestamped at creation time.
     *
     * @param reportId          unique report identifier
     * @param site              affected heritage site
     * @param inspectorName     name of the reporting inspector
     * @param damageDescription technical description of the observed damage
     * @param severity          urgency classification of the issue
     */
    public MaintenanceReport(String reportId, HeritageSite site, String inspectorName,
                             String damageDescription, SeverityLevel severity) {
        this.reportId = reportId;
        this.site = site;
        this.inspectorName = inspectorName;
        this.damageDescription = damageDescription;
        this.severity = severity;
        this.timestamp = LocalDateTime.now();
    }

    /**
     * Returns the unique identifier of this report.
     *
     * @return report ID
     */
    public String getReportId() {
        return reportId;
    }

    /**
     * Updates the unique identifier of this report.
     *
     * @param reportId new report ID
     */
    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    /**
     * Returns the heritage site referenced by this report.
     *
     * @return affected HeritageSite
     */
    public HeritageSite getSite() {
        return site;
    }

    /**
     * Updates the heritage site referenced by this report.
     *
     * @param site affected HeritageSite
     */
    public void setSite(HeritageSite site) {
        this.site = site;
    }

    /**
     * Returns the name of the inspector who submitted the report.
     *
     * @return inspector full name
     */
    public String getInspectorName() {
        return inspectorName;
    }

    /**
     * Updates the name of the reporting inspector.
     *
     * @param inspectorName new inspector name
     */
    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
    }

    /**
     * Returns the technical description of the reported damage.
     *
     * @return damage description
     */
    public String getDamageDescription() {
        return damageDescription;
    }

    /**
     * Updates the technical description of the reported damage.
     *
     * @param damageDescription new damage description
     */
    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }

    /**
     * Returns the severity classification of the maintenance issue.
     *
     * @return SeverityLevel value
     */
    public SeverityLevel getSeverity() {
        return severity;
    }

    /**
     * Updates the severity classification of the maintenance issue.
     *
     * @param severity new SeverityLevel value
     */
    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }

    /**
     * Returns the creation timestamp of the report.
     *
     * @return report creation date and time
     */
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    /**
     * Updates the creation timestamp of the report.
     *
     * @param timestamp new creation date and time
     */
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    /**
     * Returns a formatted summary of the maintenance report.
     *
     * @return formatted report summary string
     */
    @Override
    public String toString() {
        return String.format("[%s] %s | الموقع: %s | الخطورة: %s | المفتش: %s | %s",
                timestamp.toLocalDate(), reportId, site.getName(), severity, inspectorName, damageDescription);
    }
}
