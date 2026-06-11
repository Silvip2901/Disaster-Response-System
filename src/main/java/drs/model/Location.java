package drs.model;

import java.io.Serializable;

/**
 * Represents a geographic location associated with a
 * disaster report. Stores both the postal address
 * components and geographic coordinates.
 */
public class Location implements Serializable
{
    // Class variable (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    // Instance variables
    private String address;
    private String city;
    private String state;
    private String zipCode;
    private double latitude;
    private double longitude;

    /**
     * Default constructor creating an empty Location
     * with blank strings and zero coordinates.
     */
    public Location()
    {
        this.address = "";
        this.city = "";
        this.state = "";
        this.zipCode = "";
        this.latitude = 0.0;
        this.longitude = 0.0;
    } // end default constructor

    /**
     * Parameterised constructor for creating a fully
     * specified Location.
     *
     * @param address   the street address
     * @param city      the city name
     * @param state     the state or province abbreviation
     * @param zipCode   the postal or ZIP code
     * @param latitude  the latitude coordinate
     * @param longitude the longitude coordinate
     */
    public Location(String address, String city,
        String state, String zipCode,
        double latitude, double longitude)
    {
        this.address = address;
        this.city = city;
        this.state = state;
        this.zipCode = zipCode;
        this.latitude = latitude;
        this.longitude = longitude;
    } // end parameterised constructor

    // --- Accessors (getters) ---

    /**
     * Returns the street address.
     *
     * @return the address string
     */
    public String getAddress()
    {
        return this.address;
    } // end method getAddress

    /**
     * Returns the city name.
     *
     * @return the city string
     */
    public String getCity()
    {
        return this.city;
    } // end method getCity

    /**
     * Returns the state or province abbreviation.
     *
     * @return the state string
     */
    public String getState()
    {
        return this.state;
    } // end method getState

    /**
     * Returns the postal or ZIP code.
     *
     * @return the zip code string
     */
    public String getZipCode()
    {
        return this.zipCode;
    } // end method getZipCode

    /**
     * Returns the latitude coordinate.
     *
     * @return the latitude value
     */
    public double getLatitude()
    {
        return this.latitude;
    } // end method getLatitude

    /**
     * Returns the longitude coordinate.
     *
     * @return the longitude value
     */
    public double getLongitude()
    {
        return this.longitude;
    } // end method getLongitude

    // --- Mutators (setters) ---

    /**
     * Sets the street address.
     *
     * @param address the new street address
     */
    public void setAddress(String address)
    {
        this.address = address;
    } // end method setAddress

    /**
     * Sets the city name.
     *
     * @param city the new city name
     */
    public void setCity(String city)
    {
        this.city = city;
    } // end method setCity

    /**
     * Sets the state or province abbreviation.
     *
     * @param state the new state abbreviation
     */
    public void setState(String state)
    {
        this.state = state;
    } // end method setState

    /**
     * Sets the postal or ZIP code.
     *
     * @param zipCode the new zip code
     */
    public void setZipCode(String zipCode)
    {
        this.zipCode = zipCode;
    } // end method setZipCode

    /**
     * Sets the latitude coordinate.
     *
     * @param latitude the new latitude value
     */
    public void setLatitude(double latitude)
    {
        this.latitude = latitude;
    } // end method setLatitude

    /**
     * Sets the longitude coordinate.
     *
     * @param longitude the new longitude value
     */
    public void setLongitude(double longitude)
    {
        this.longitude = longitude;
    } // end method setLongitude

    // --- Other methods ---

    /**
     * Returns a formatted string representation of this
     * location showing address, city, state, and ZIP.
     *
     * @return formatted location string
     */
    @Override
    public String toString()
    {
        StringBuilder result = new StringBuilder();

        if (this.address != null
            && !this.address.isEmpty())
        {
            result.append(this.address).append(", ");
        } // end if

        result.append(
            this.city != null ? this.city : "Unknown");

        if (this.state != null
            && !this.state.isEmpty())
        {
            result.append(", ").append(this.state);
        } // end if

        if (this.zipCode != null
            && !this.zipCode.isEmpty())
        {
            result.append(" ").append(this.zipCode);
        } // end if

        return result.toString();
    } // end method toString

} // end class Location