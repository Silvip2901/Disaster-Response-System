package drs.model;

/**
 * Types of relief resources that can be requested for
 * a disaster report.
 */
public enum ResourceType
{
    FOOD_SUPPLIES("Food Supplies"),
    DRINKING_WATER("Drinking Water"),
    MEDICAL_SUPPLIES("Medical Supplies"),
    RESCUE_EQUIPMENT("Rescue Equipment"),
    POWER_GENERATORS("Power Generators"),
    BLANKETS_AND_BEDDING("Blankets and Bedding");

    // Instance variables

    private final String displayName;

    /**
     * Constructor for ResourceType.
     *
     * @param displayName user friendly display name
     */
    ResourceType(String displayName)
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
     * Returns the display name of this resource type.
     *
     * @return the display name string
     */
    @Override
    public String toString()
    {
        return this.displayName;
    } // end method toString

} // end enum ResourceType
