package com.mycompany.libyanheritageproject;

/**
 * Represents an archaeologist or field inspector who documents sites and submits maintenance reports.
 *
 * @author Student 03463
 */
public class SiteInspector extends User {

    private String department;

    /**
     * Creates a site inspector attached to an archaeology department.
     *
     * @param userId     inspector ID
     * @param fullName   inspector full name
     * @param department department or authority name
     */
    public SiteInspector(String userId, String fullName, String department) {
        super(userId, fullName);
        this.department = department;
    }

    /**
     * Creates a maintenance report for damage observed at a heritage site.
     *
     * @param site  affected heritage site
     * @param issue damage description
     * @param level severity level
     * @return generated MaintenanceReport object
     */
    public MaintenanceReport createDamageReport(HeritageSite site, String issue,
                                                MaintenanceReport.SeverityLevel level) {
        String reportId = "REP-" + System.currentTimeMillis();
        return new MaintenanceReport(reportId, site, getFullName(), issue, level);
    }

    /**
     * Returns the department or authority to which the inspector belongs.
     *
     * @return department name
     */
    public String getDepartment() {
        return department;
    }

    /**
     * Updates the inspector's department or authority name.
     *
     * @param department new department name
     */
    public void setDepartment(String department) {
        this.department = department;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRole() {
        return "مفتش آثار (" + department + ")";
    }
}
