package drs.model;

/**
 * Severity levels for disaster reports, used for
 * prioritisation. Each level has a numeric priority
 * value where lower numbers indicate higher urgency.
 */
public enum SeverityLevel
{
    CRITICAL(1, "Critical",
        "Immediate life-threatening situation"),
    HIGH(2, "High",
        "Significant danger, urgent response needed"),
    MEDIUM(3, "Medium",
        "Moderate impact, timely response required"), 
    LOW(4, "Low",
        "Minor impact, scheduled response acceptable");

    private final int priority;
    private final String displayName;
    private final String description;

    /**
     * Constructs a SeverityLevel enum constant.
     *
     * @param priority    numeric priority (1 = most urgent)
     * @param displayName human-readable name for the UI
     * @param description explanation of the severity meaning
     */
    SeverityLevel(int priority, String displayName,
        String description)
    {
        this.priority = priority;
        this.displayName = displayName;
        this.description = description;
    } // end constructor

    /**
     * Returns the numeric priority value.
     *
     * @return the priority integer (lower = more urgent)
     */
    public int getPriority()
    {
        return this.priority;
    } // end method getPriority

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
     * Returns the description of this severity level.
     *
     * @return the description string
     */
    public String getDescription()
    {
        return this.description;
    } // end method getDescription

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

} // end enum SeverityLevel