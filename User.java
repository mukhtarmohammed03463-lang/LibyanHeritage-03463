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

    /**
     * Returns the unique identifier of the user.
     *
     * @return user ID
     */
    public String getUserId() {
        return userId;
    }

    /**
     * Updates the unique identifier of the user.
     *
     * @param userId new user ID
     */
    public void setUserId(String userId) {
        this.userId = userId;
    }

    /**
     * Returns the full name of the user.
     *
     * @return user full name
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * Updates the full name of the user.
     *
     * @param fullName new full name
     */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
