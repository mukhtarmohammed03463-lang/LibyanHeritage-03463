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
        LOW, MEDIUM, CRITICAL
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

    public String getReportId() {
        return reportId;
    }

    public void setReportId(String reportId) {
        this.reportId = reportId;
    }

    public HeritageSite getSite() {
        return site;
    }

    public void setSite(HeritageSite site) {
        this.site = site;
    }

    public String getInspectorName() {
        return inspectorName;
    }

    public void setInspectorName(String inspectorName) {
        this.inspectorName = inspectorName;
    }

    public String getDamageDescription() {
        return damageDescription;
    }

    public void setDamageDescription(String damageDescription) {
        this.damageDescription = damageDescription;
    }

    public SeverityLevel getSeverity() {
        return severity;
    }

    public void setSeverity(SeverityLevel severity) {
        this.severity = severity;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | الموقع: %s | الخطورة: %s | المفتش: %s | %s",
                timestamp.toLocalDate(), reportId, site.getName(), severity, inspectorName, damageDescription);
    }
}
