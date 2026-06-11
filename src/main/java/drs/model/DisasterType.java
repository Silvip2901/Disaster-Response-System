package drs.model;
 
/**
 * Enumeration of supported disaster types in the DRS.
 * Each type includes a display name and a brief description
 * of the typical damage characteristics.
 */
public enum DisasterType
{
    HURRICANE("Hurricane",
        "Wind damage, flooding, debris"),
    FIRE("Fire",
        "Structural fire, wildfire, industrial fire"),
    EARTHQUAKE("Earthquake",
        "Structural collapse, ground rupture"),
    FLOOD("Flood",
        "River flooding, flash flood, coastal surge"),
    TORNADO("Tornado",
        "High winds, structural damage"),
    TSUNAMI("Tsunami",
        "Coastal flooding, wave damage"),
    LANDSLIDE("Landslide",
        "Ground movement, debris flow"),
    VOLCANIC_ERUPTION("Volcanic Eruption",
        "Lava flow, ash fall, pyroclastic flow"),
    OTHER("Other",
        "Unclassified disaster event");

    private final String displayName;
    private final String description;

    /**
     * Constructs a DisasterType enum constant.
     *
     * @param displayName the human-readable name for UI
     * @param description short summary of damage traits
     */
    DisasterType(String displayName, String description)
    {
        this.displayName = displayName;
        this.description = description;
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
     * Returns the damage characteristics description.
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

} // end enum DisasterType