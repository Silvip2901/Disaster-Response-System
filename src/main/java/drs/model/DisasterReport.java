package drs.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Core domain model representing a disaster report
 * submitted by a user. Contains all information needed
 * for assessment, prioritisation, and response
 * coordination. Each report is assigned a unique ID
 * starting from 1001. When a report is saved to the
 * database, the ID is replaced with the database
 * generated key.
 */
public class DisasterReport implements Serializable
{
    // Class variables (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    /** Date-time format used for display. */
    private static final DateTimeFormatter DISPLAY_FORMAT
        = DateTimeFormatter.ofPattern(
            "yyyy-MM-dd HH:mm:ss");

    /** Auto-incrementing ID counter. */
    private static int nextId = 1001;

    // Instance variables

    private int reportId;
    private String reporterName;
    private String reporterPhone;
    private String reporterEmail;
    private DisasterType disasterType;
    private SeverityLevel severityLevel;
    private ReportStatus status;
    private Location location;
    private String description;
    private int estimatedAffectedPeople;
    private boolean injuriesReported;
    private boolean infrastructureDamage;
    private LocalDateTime reportedDateTime;
    private LocalDateTime lastUpdated;
    private List<DepartmentType> assignedDepartments;
    private String assessmentNotes;

    /**
     * Default constructor that auto-generates a unique
     * report ID and sets the initial status to SUBMITTED.
     */
    public DisasterReport()
    {
        this.reportId = nextId++;
        this.reportedDateTime = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
        this.status = ReportStatus.SUBMITTED;
        this.assignedDepartments = new ArrayList<>();
        this.assessmentNotes = "";
    } // end default constructor

    /**
     * Parameterised constructor for creating a fully
     * specified report.
     *
     * @param reporterName          name of the reporter
     * @param reporterPhone         reporter phone number
     * @param reporterEmail         reporter email address
     * @param disasterType          type of disaster
     * @param severityLevel         assessed severity
     * @param location              disaster location
     * @param description           situation description
     * @param estimatedAffectedPeople estimated affected
     * @param injuriesReported      injuries flag
     * @param infrastructureDamage  damage flag
     */
    public DisasterReport(String reporterName,
        String reporterPhone, String reporterEmail,
        DisasterType disasterType,
        SeverityLevel severityLevel, Location location,
        String description, int estimatedAffectedPeople,
        boolean injuriesReported,
        boolean infrastructureDamage)
    {
        this();
        this.reporterName = reporterName;
        this.reporterPhone = reporterPhone;
        this.reporterEmail = reporterEmail;
        this.disasterType = disasterType;
        this.severityLevel = severityLevel;
        this.location = location;
        this.description = description;
        this.estimatedAffectedPeople
            = estimatedAffectedPeople;
        this.injuriesReported = injuriesReported;
        this.infrastructureDamage = infrastructureDamage;
    } // end parameterised constructor

    // --- Class methods (static) ---

    /**
     * Resets the static ID counter. Used for testing.
     *
     * @param startId the ID value to reset to
     */
    public static void resetIdCounter(int startId)
    {
        nextId = startId;
    } // end method resetIdCounter

    /**
     * Sets the report ID. Used when the report is
     * loaded from, or assigned a key by, the database.
     *
     * @param reportId the database generated ID
     */
    public void setReportId(int reportId)
    {
        this.reportId = reportId;
    } // end method setReportId

    // --- Accessors (getters) ---

    /**
     * Returns the unique report ID.
     *
     * @return the report ID integer
     */
    public int getReportId()
    {
        return this.reportId;
    } // end method getReportId

    /**
     * Returns the reporter's name.
     *
     * @return the reporter name string
     */
    public String getReporterName()
    {
        return this.reporterName;
    } // end method getReporterName

    /**
     * Returns the reporter's phone number.
     *
     * @return the phone number string
     */
    public String getReporterPhone()
    {
        return this.reporterPhone;
    } // end method getReporterPhone

    /**
     * Returns the reporter's email address.
     *
     * @return the email string
     */
    public String getReporterEmail()
    {
        return this.reporterEmail;
    } // end method getReporterEmail

    /**
     * Returns the disaster type.
     *
     * @return the DisasterType enum constant
     */
    public DisasterType getDisasterType()
    {
        return this.disasterType;
    } // end method getDisasterType

    /**
     * Returns the severity level.
     *
     * @return the SeverityLevel enum constant
     */
    public SeverityLevel getSeverityLevel()
    {
        return this.severityLevel;
    } // end method getSeverityLevel

    /**
     * Returns the current report status.
     *
     * @return the ReportStatus enum constant
     */
    public ReportStatus getStatus()
    {
        return this.status;
    } // end method getStatus

    /**
     * Returns the disaster location.
     *
     * @return the Location object
     */
    public Location getLocation()
    {
        return this.location;
    } // end method getLocation

    /**
     * Returns the disaster description.
     *
     * @return the description string
     */
    public String getDescription()
    {
        return this.description;
    } // end method getDescription

    /**
     * Returns the estimated affected people count.
     *
     * @return the affected people integer
     */
    public int getEstimatedAffectedPeople()
    {
        return this.estimatedAffectedPeople;
    } // end method getEstimatedAffectedPeople

    /**
     * Returns whether injuries have been reported.
     *
     * @return true if injuries reported
     */
    public boolean isInjuriesReported()
    {
        return this.injuriesReported;
    } // end method isInjuriesReported

    /**
     * Returns whether infrastructure damage occurred.
     *
     * @return true if infrastructure damage reported
     */
    public boolean isInfrastructureDamage()
    {
        return this.infrastructureDamage;
    } // end method isInfrastructureDamage

    /**
     * Returns the date-time the report was submitted.
     *
     * @return the reported LocalDateTime
     */
    public LocalDateTime getReportedDateTime()
    {
        return this.reportedDateTime;
    } // end method getReportedDateTime

    /**
     * Returns the date-time the report was last updated.
     *
     * @return the last updated LocalDateTime
     */
    public LocalDateTime getLastUpdated()
    {
        return this.lastUpdated;
    } // end method getLastUpdated

    /**
     * Returns the list of assigned department types.
     *
     * @return list of DepartmentType constants
     */
    public List<DepartmentType> getAssignedDepartments()
    {
        return this.assignedDepartments;
    } // end method getAssignedDepartments

    /**
     * Returns the assessment notes.
     *
     * @return the assessment notes string
     */
    public String getAssessmentNotes()
    {
        return this.assessmentNotes;
    } // end method getAssessmentNotes

    // --- Mutators (setters) ---

    /**
     * Sets the reporter's name.
     *
     * @param reporterName the new reporter name
     */
    public void setReporterName(String reporterName)
    {
        this.reporterName = reporterName;
    } // end method setReporterName

    /**
     * Sets the reporter's phone number.
     *
     * @param reporterPhone the new phone number
     */
    public void setReporterPhone(String reporterPhone)
    {
        this.reporterPhone = reporterPhone;
    } // end method setReporterPhone

    /**
     * Sets the reporter's email address.
     *
     * @param reporterEmail the new email address
     */
    public void setReporterEmail(String reporterEmail)
    {
        this.reporterEmail = reporterEmail;
    } // end method setReporterEmail

    /**
     * Sets the disaster type.
     *
     * @param disasterType the new disaster type
     */
    public void setDisasterType(DisasterType disasterType)
    {
        this.disasterType = disasterType;
    } // end method setDisasterType

    /**
     * Sets the severity level and updates the
     * lastUpdated timestamp.
     *
     * @param severityLevel the new severity level
     */
    public void setSeverityLevel(
        SeverityLevel severityLevel)
    {
        this.severityLevel = severityLevel;
        this.lastUpdated = LocalDateTime.now();
    } // end method setSeverityLevel

    /**
     * Sets the report status and updates the
     * lastUpdated timestamp.
     *
     * @param status the new report status
     */
    public void setStatus(ReportStatus status)
    {
        this.status = status;
        this.lastUpdated = LocalDateTime.now();
    } // end method setStatus

    /**
     * Sets the disaster location.
     *
     * @param location the new Location object
     */
    public void setLocation(Location location)
    {
        this.location = location;
    } // end method setLocation

    /**
     * Sets the disaster description.
     *
     * @param description the new description
     */
    public void setDescription(String description)
    {
        this.description = description;
    } // end method setDescription

    /**
     * Sets the estimated affected people count.
     *
     * @param estimatedAffectedPeople the new count
     */
    public void setEstimatedAffectedPeople(
        int estimatedAffectedPeople)
    {
        this.estimatedAffectedPeople
            = estimatedAffectedPeople;
    } // end method setEstimatedAffectedPeople

    /**
     * Sets the injuries reported flag.
     *
     * @param injuriesReported the new injuries flag
     */
    public void setInjuriesReported(
        boolean injuriesReported)
    {
        this.injuriesReported = injuriesReported;
    } // end method setInjuriesReported

    /**
     * Sets the infrastructure damage flag.
     *
     * @param infrastructureDamage the new damage flag
     */
    public void setInfrastructureDamage(
        boolean infrastructureDamage)
    {
        this.infrastructureDamage = infrastructureDamage;
    } // end method setInfrastructureDamage

    /**
     * Sets the assessment notes and updates the
     * lastUpdated timestamp.
     *
     * @param assessmentNotes the notes from assessor
     */
    public void setAssessmentNotes(
        String assessmentNotes)
    {
        this.assessmentNotes = assessmentNotes;
        this.lastUpdated = LocalDateTime.now();
    } // end method setAssessmentNotes

    /**
     * Sets the reported date and time. Used when the
     * report is loaded from the database.
     *
     * @param reportedDateTime the reported timestamp
     */
    public void setReportedDateTime(
        LocalDateTime reportedDateTime)
    {
        this.reportedDateTime = reportedDateTime;
    } // end method setReportedDateTime

    /**
     * Sets the last updated date and time. Used when
     * the report is loaded from the database.
     *
     * @param lastUpdated the last updated timestamp
     */
    public void setLastUpdated(
        LocalDateTime lastUpdated)
    {
        this.lastUpdated = lastUpdated;
    } // end method setLastUpdated

    // --- Other methods ---

    /**
     * Adds a department to the assigned departments
     * list. Prevents duplicate assignments.
     *
     * @param dept the department type to assign
     */
    public void addDepartment(DepartmentType dept)
    {
        if (!this.assignedDepartments.contains(dept))
        {
            this.assignedDepartments.add(dept);
            this.lastUpdated = LocalDateTime.now();
        } // end if
    } // end method addDepartment

    /**
     * Removes a department from the assigned
     * departments list.
     *
     * @param dept the department type to remove
     */
    public void removeDepartment(DepartmentType dept)
    {
        this.assignedDepartments.remove(dept);
        this.lastUpdated = LocalDateTime.now();
    } // end method removeDepartment

    /**
     * Returns the reported date-time formatted for
     * display using the pattern yyyy-MM-dd HH:mm:ss.
     *
     * @return formatted date-time string
     */
    public String getFormattedDateTime()
    {
        return this.reportedDateTime.format(
            DISPLAY_FORMAT);
    } // end method getFormattedDateTime

    /**
     * Returns the last updated date-time formatted
     * for display using the pattern
     * yyyy-MM-dd HH:mm:ss.
     *
     * @return formatted date-time string
     */
    public String getFormattedLastUpdated()
    {
        return this.lastUpdated.format(DISPLAY_FORMAT);
    } // end method getFormattedLastUpdated

    /**
     * Calculates a priority score based on severity,
     * injuries, affected population count, and
     * infrastructure damage. A lower score indicates
     * higher priority (more urgent).
     *
     * @return the calculated priority score (min 1)
     */
    public int calculatePriorityScore()
    {
        int score
            = this.severityLevel.getPriority() * 10;

        if (this.injuriesReported)
        {
            score -= 5;
        } // end if

        if (this.infrastructureDamage)
        {
            score -= 3;
        } // end if

        if (this.estimatedAffectedPeople > 1000)
        {
            score -= 5;
        } // end if
        else if (this.estimatedAffectedPeople > 100)
        {
            score -= 3;
        } // end else if
        else if (this.estimatedAffectedPeople > 10)
        {
            score -= 1;
        } // end else if

        return Math.max(1, score);
    } // end method calculatePriorityScore

    /**
     * Returns a formatted string summary of this
     * disaster report including ID, type, severity,
     * status, location, affected count, and priority.
     *
     * @return formatted report summary string
     */
    @Override
    public String toString()
    {
        String typeStr = (this.disasterType != null)
            ? this.disasterType.getDisplayName()
            : "N/A";
        String sevStr = (this.severityLevel != null)
            ? this.severityLevel.getDisplayName()
            : "N/A";
        String statStr = (this.status != null)
            ? this.status.getDisplayName()
            : "N/A";
        String cityStr = (this.location != null)
            ? this.location.getCity()
            : "N/A";

        return String.format(
            "DR-%04d | %-18s | %-8s | %-19s"
                + " | %s | Affected: %d"
                + " | Priority: %d",
            this.reportId, typeStr, sevStr,
            statStr, cityStr,
            this.estimatedAffectedPeople,
            calculatePriorityScore());
    } // end method toString

} // end class DisasterReport