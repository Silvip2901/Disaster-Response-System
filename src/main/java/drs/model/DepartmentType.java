package drs.model;

/**
 * External departments and organisations that interface 
 * with the DRS. Each constant represents a distinct
 * department that can be assigned to respond to
 * disaster reports.
 */
public enum DepartmentType
{
    FIRE_AND_EMERGENCY("Fire & Emergency Services"),
    HOSPITAL("Hospital / Medical Services"),
    ELECTRICITY("Electricity / Power Grid"),
    TRANSPORTATION("Transportation Department"),
    WASTE_MANAGEMENT("Waste Management"),
    WATER_SUPPLY("Water Supply"),
    SCHOOLS("Schools / Education"),
    LAW_ENFORCEMENT("Law Enforcement"),
    SEARCH_AND_RESCUE("Search & Rescue"),
    PUBLIC_HEALTH("Public Health Services");

    private final String displayName;

    /**
     * Constructs a DepartmentType enum constant.
     *
     * @param displayName human-readable name for the UI
     */
    DepartmentType(String displayName)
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

} // end enum DepartmentType