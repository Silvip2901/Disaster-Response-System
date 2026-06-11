package drs.model; 

/**
 * Status tracking for disaster reports through their
 * lifecycle. Reports progress from SUBMITTED through
 * to CLOSED as they are reviewed, assessed, and
 * responded to.
 */
public enum ReportStatus
{
    SUBMITTED("Submitted"),
    UNDER_REVIEW("Under Review"),
    ASSESSED("Assessed"),
    RESPONSE_DISPATCHED("Response Dispatched"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    private final String displayName;

    /**
     * Constructs a ReportStatus enum constant.
     *
     * @param displayName human-readable name for the UI
     */
    ReportStatus(String displayName)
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

} // end enum ReportStatus