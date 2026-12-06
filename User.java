package com.mycompany.libyanheritageproject;

/**
 * Abstract base class for all system actors.
 *
 * @author Student 03463
 */
public abstract class User {

    private String userId;
    private String fullName;

    /**
     * Initializes the shared identification fields for a system user.
     *
     * @param userId   unique user identifier
     * @param fullName full name of the user
     */
    public User(String userId, String fullName) {
        this.userId = userId;
        this.fullName = fullName;
    }

    /**
     * Returns the operational role of this user in the heritage management system.
     *
     * @return descriptive role title
     */
    public abstract String getRole();

    /**
     * Returns a formatted summary combining the user's name and role.
     *
     * @return user summary string
     */
    public String getProfileSummary() {
        return fullName + " - " + getRole();
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
