package drs.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an external department or organisation
 * that interfaces with the DRS for disaster response
 * coordination. Tracks contact information, availability
 * status, and active report assignments.
 */
public class Department implements Serializable
{
    // Class variable (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    // Instance variables
    private DepartmentType type;
    private String contactPerson;
    private String contactPhone;
    private String contactEmail;
    private boolean available;
    private int activeAssignments;
    private List<Integer> assignedReportIds;

    /**
     * Parameterised constructor for creating a
     * Department.
     *
     * @param type          the department type constant
     * @param contactPerson name of primary contact
     * @param contactPhone  the contact phone number
     * @param contactEmail  the contact email address
     */
    public Department(DepartmentType type,
        String contactPerson, String contactPhone,
        String contactEmail)
    {
        this.type = type;
        this.contactPerson = contactPerson;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.available = true;
        this.activeAssignments = 0;
        this.assignedReportIds = new ArrayList<>();
    } // end constructor

    // --- Accessors (getters) ---

    /**
     * Returns the department type.
     *
     * @return the DepartmentType enum constant
     */
    public DepartmentType getType()
    {
        return this.type;
    } // end method getType

    /**
     * Returns the primary contact person name.
     *
     * @return the contact person string
     */
    public String getContactPerson()
    {
        return this.contactPerson;
    } // end method getContactPerson

    /**
     * Returns the contact phone number.
     *
     * @return the phone number string
     */
    public String getContactPhone()
    {
        return this.contactPhone;
    } // end method getContactPhone

    /**
     * Returns the contact email address.
     *
     * @return the email string
     */
    public String getContactEmail()
    {
        return this.contactEmail;
    } // end method getContactEmail

    /**
     * Returns whether the department is available.
     *
     * @return true if available, false otherwise
     */
    public boolean isAvailable()
    {
        return this.available;
    } // end method isAvailable

    /**
     * Returns the count of active assignments.
     *
     * @return the active assignments count
     */
    public int getActiveAssignments()
    {
        return this.activeAssignments;
    } // end method getActiveAssignments

    /**
     * Returns the list of assigned report IDs.
     *
     * @return list of report ID integers
     */
    public List<Integer> getAssignedReportIds()
    {
        return this.assignedReportIds;
    } // end method getAssignedReportIds

    // --- Mutators (setters) ---

    /**
     * Sets the primary contact person name.
     *
     * @param contactPerson the new contact name
     */
    public void setContactPerson(String contactPerson)
    {
        this.contactPerson = contactPerson;
    } // end method setContactPerson

    /**
     * Sets the contact phone number.
     *
     * @param contactPhone the new phone number
     */
    public void setContactPhone(String contactPhone)
    {
        this.contactPhone = contactPhone;
    } // end method setContactPhone

    /**
     * Sets the contact email address.
     *
     * @param contactEmail the new email address
     */
    public void setContactEmail(String contactEmail)
    {
        this.contactEmail = contactEmail;
    } // end method setContactEmail

    /**
     * Sets the availability status.
     *
     * @param available the new availability flag
     */
    public void setAvailable(boolean available)
    {
        this.available = available;
    } // end method setAvailable

    /**
     * Sets the active assignment count. Used when the
     * department is loaded from the database.
     *
     * @param activeAssignments the assignment count
     */
    public void setActiveAssignments(
        int activeAssignments)
    {
        this.activeAssignments = activeAssignments;
    } // end method setActiveAssignments

    // --- Other methods ---

    /**
     * Assigns this department to respond to a specific
     * report. Prevents duplicate assignments to the
     * same report.
     *
     * @param reportId the ID of the report to assign
     */
    public void assignToReport(int reportId)
    {
        if (!this.assignedReportIds.contains(reportId))
        {
            this.assignedReportIds.add(reportId);
            this.activeAssignments++;
        } // end if
    } // end method assignToReport

    /**
     * Removes this department from a specific report
     * assignment.
     *
     * @param reportId the ID of the report to unassign
     */
    public void removeFromReport(int reportId)
    {
        if (this.assignedReportIds.remove(
            Integer.valueOf(reportId)))
        {
            this.activeAssignments--;
        } // end if
    } // end method removeFromReport

    /**
     * Returns a formatted string showing department
     * name, contact details, and assignment status.
     *
     * @return formatted department string
     */
    @Override
    public String toString()
    {
        return this.type.getDisplayName()
            + " | Contact: " + this.contactPerson
            + " | Phone: " + this.contactPhone
            + " | Email: " + this.contactEmail
            + " | Assignments: " + this.activeAssignments
            + " | Available: "
            + (this.available ? "Yes" : "No");
    } // end method toString

} // end class Department