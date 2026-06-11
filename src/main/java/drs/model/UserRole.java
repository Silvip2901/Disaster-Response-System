package drs.model;

/**
 * Defines the roles available within the DRS.
 * Each role determines the level of access and
 * permissions a user has within the system.
 */
public enum UserRole
{
    PUBLIC_USER("Public User"),
    DISPATCHER("Dispatcher"),
    COORDINATOR("Response Coordinator"),
    ASSESSOR("Damage Assessor"),
    ADMIN("System Administrator");
 
    private final String displayName;

    /**
     * Constructs a UserRole enum constant.
     *
     * @param displayName human-readable role name
     */
    UserRole(String displayName)
    {
        this.displayName = displayName;
    } // end constructor

    /**
     * Returns the human-readable display name.
     *
     * @return the display name string
     */
    public String getDisplayName()
    {
        return this.displayName;
    } // end method getDisplayName

    /**
     * Returns the display name as the string
     * representation of this enum constant.
     *
     * @return the display name string
     */
    @Override
    public String toString()
    {
        return this.displayName;
    } // end method toString

} // end enum UserRole