package drs.model;

/**
 * Workflow status of a resource request.
 */
public enum RequestStatus
{
    REQUESTED("Requested"),
    APPROVED("Approved"),
    DELIVERED("Delivered"),
    REJECTED("Rejected");

    // Instance variables

    private final String displayName;

    /**
     * Constructor for RequestStatus.
     *
     * @param displayName user friendly display name
     */
    RequestStatus(String displayName)
    {
        this.displayName = displayName;
    } // end constructor

    // --- Accessors (getters) ---

    /**
     * Returns the user friendly display name.
     *
     * @return the display name string
     */
    public String getDisplayName()
    {
        return this.displayName;
    } // end method getDisplayName

    // --- Other methods ---

    /**
     * Returns the display name of this status.
     *
     * @return the display name string
     */
    @Override
    public String toString()
    {
        return this.displayName;
    } // end method toString

} // end enum RequestStatus
