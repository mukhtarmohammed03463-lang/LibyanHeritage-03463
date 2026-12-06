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

    public String getSiteId() {
        return siteId;
    }

    public void setSiteId(String siteId) {
        this.siteId = siteId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getDailyCapacity() {
        return dailyCapacity;
    }

    public void setDailyCapacity(int dailyCapacity) {
        if (dailyCapacity > 0) {
            this.dailyCapacity = dailyCapacity;
        }
    }

    public int getCurrentVisitorsCount() {
        return currentVisitorsCount;
    }

    public void setCurrentVisitorsCount(int currentVisitorsCount) {
        if (currentVisitorsCount >= 0) {
            this.currentVisitorsCount = currentVisitorsCount;
        }
    }

    @Override
    public String toString() {
        return siteId + " - " + name + " (" + location + ")";
    }
}
