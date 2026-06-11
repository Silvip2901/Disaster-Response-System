package drs.model;

/**
 * Operational status of an evacuation shelter.
 */
public enum ShelterStatus
{
    OPEN("Open"),
    FULL("Full"),
    CLOSED("Closed");

    // Instance variables

    private final String displayName;

    /**
     * Constructor for ShelterStatus.
     *
     * @param displayName user friendly display name
     */
    ShelterStatus(String displayName)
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

} // end enum ShelterStatus
