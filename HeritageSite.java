package com.mycompany.libyanheritageproject;

/**
 * Represents a Libyan archaeological or heritage site tracked by the system.
 *
 * @author Student 03463
 */
public class HeritageSite {

    private String siteId;
    private String name;
    private String location;
    private int dailyCapacity;
    private int currentVisitorsCount;

    /**
     * Constructs a heritage site with an initial visitor count of zero.
     *
     * @param siteId        unique site code
     * @param name          official name of the site
     * @param location      city or geographic region
     * @param dailyCapacity maximum allowed daily visitors
     */
    public HeritageSite(String siteId, String name, String location, int dailyCapacity) {
        this.siteId = siteId;
        this.name = name;
        this.location = location;
        this.dailyCapacity = Math.max(dailyCapacity, 1);
        this.currentVisitorsCount = 0;
    }

    /**
     * Records a visitor entry after verifying that daily capacity has not been reached.
     *
     * @throws CapacityExceededException if the site is already at maximum daily capacity
     */
    public synchronized void recordEntry() throws CapacityExceededException {
        if (currentVisitorsCount >= dailyCapacity) {
            throw new CapacityExceededException("تم بلوغ السعة الاستيعابية القصوى للموقع: " + name);
        }
        currentVisitorsCount++;
    }

    /**
     * Returns the unique site code.
     *
     * @return site identifier
     */
    public String getSiteId() {
        return siteId;
    }

    /**
     * Updates the unique site code.
     *
     * @param siteId new site identifier
     */
    public void setSiteId(String siteId) {
        this.siteId = siteId;
    }

    /**
     * Returns the official name of the heritage site.
     *
     * @return site name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the official name of the heritage site.
     *
     * @param name new site name
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Returns the geographic location or city of the site.
     *
     * @return site location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Updates the geographic location or city of the site.
     *
     * @param location new site location
     */
    public void setLocation(String location) {
        this.location = location;
    }

    /**
     * Returns the maximum daily visitor capacity of the site.
     *
     * @return daily capacity limit
     */
    public int getDailyCapacity() {
        return dailyCapacity;
    }

    /**
     * Updates the maximum daily visitor capacity if the provided value is positive.
     *
     * @param dailyCapacity new positive daily capacity limit
     */
    public void setDailyCapacity(int dailyCapacity) {
        if (dailyCapacity > 0) {
            this.dailyCapacity = dailyCapacity;
        }
    }

    /**
     * Returns today's recorded visitor count for this site.
     *
     * @return today's visitor count
     */
    public int getCurrentVisitorsCount() {
        return currentVisitorsCount;
    }

    /**
     * Updates today's recorded visitor count if the provided value is non-negative.
     *
     * @param currentVisitorsCount non-negative visitor count
     */
    public void setCurrentVisitorsCount(int currentVisitorsCount) {
        if (currentVisitorsCount >= 0) {
            this.currentVisitorsCount = currentVisitorsCount;
        }
    }

    /**
     * Returns a display-friendly representation of the heritage site.
     *
     * @return formatted string containing site code, name, and location
     */
    @Override
    public String toString() {
        return siteId + " - " + name + " (" + location + ")";
    }
}
