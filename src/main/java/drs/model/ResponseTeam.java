package drs.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a coordinated response team assembled
 * from multiple departments to handle a specific
 * disaster report. Each team is assigned a unique
 * auto-incrementing ID.
 */
public class ResponseTeam implements Serializable
{
    // Class variables (static)

    /** Serial version for object stream compatibility. */
    private static final long serialVersionUID = 1L;

    /** Auto-incrementing ID counter for team IDs. */
    private static int nextTeamId = 1;

    // Instance variables

    private int teamId;
    private String teamName;
    private int assignedReportId;
    private List<DepartmentType> departments;
    private String teamLeader;
    private String status;

    /**
     * Parameterised constructor for creating a
     * ResponseTeam.
     *
     * @param teamName         name for this team
     * @param assignedReportId report ID to respond to
     * @param teamLeader       name of the team leader
     */
    public ResponseTeam(String teamName,
        int assignedReportId, String teamLeader)
    {
        this.teamId = nextTeamId++;
        this.teamName = teamName;
        this.assignedReportId = assignedReportId;
        this.teamLeader = teamLeader;
        this.departments = new ArrayList<>();
        this.status = "Assembled";
    } // end constructor

    // --- Accessors (getters) ---

    /**
     * Returns the unique team ID.
     *
     * @return the team ID integer
     */
    public int getTeamId()
    {
        return this.teamId;
    } // end method getTeamId

    /**
     * Sets the team ID. Used when the team is loaded
     * from, or assigned a key by, the database.
     *
     * @param teamId the database generated ID
     */
    public void setTeamId(int teamId)
    {
        this.teamId = teamId;
    } // end method setTeamId

    /**
     * Returns the team name.
     *
     * @return the team name string
     */
    public String getTeamName()
    {
        return this.teamName;
    } // end method getTeamName

    /**
     * Returns the assigned report ID.
     *
     * @return the report ID integer
     */
    public int getAssignedReportId()
    {
        return this.assignedReportId;
    } // end method getAssignedReportId

    /**
     * Returns the list of assigned departments.
     *
     * @return list of DepartmentType constants
     */
    public List<DepartmentType> getDepartments()
    {
        return this.departments;
    } // end method getDepartments

    /**
     * Returns the team leader name.
     *
     * @return the team leader string
     */
    public String getTeamLeader()
    {
        return this.teamLeader;
    } // end method getTeamLeader

    /**
     * Returns the current team status.
     *
     * @return the status string
     */
    public String getStatus()
    {
        return this.status;
    } // end method getStatus

    // --- Mutators (setters) ---

    /**
     * Sets the team name.
     *
     * @param teamName the new team name
     */
    public void setTeamName(String teamName)
    {
        this.teamName = teamName;
    } // end method setTeamName

    /**
     * Sets the team status.
     *
     * @param status the new status string
     */
    public void setStatus(String status)
    {
        this.status = status;
    } // end method setStatus

    /**
     * Sets the team leader name.
     *
     * @param teamLeader the new team leader name
     */
    public void setTeamLeader(String teamLeader)
    {
        this.teamLeader = teamLeader;
    } // end method setTeamLeader

    // --- Other methods ---

    /**
     * Adds a department to this response team.
     * Prevents duplicate department assignments.
     *
     * @param dept the department type to add
     */
    public void addDepartment(DepartmentType dept)
    {
        if (!this.departments.contains(dept))
        {
            this.departments.add(dept);
        } // end if
    } // end method addDepartment

    /**
     * Returns a formatted string summary of this
     * response team including ID, name, leader,
     * report assignment, status, and department count.
     *
     * @return formatted team summary string
     */
    @Override
    public String toString()
    {
        return String.format(
            "Team-%d: %s | Leader: %s"
                + " | Report: DR-%04d"
                + " | Status: %s"
                + " | Departments: %d",
            this.teamId, this.teamName,
            this.teamLeader, this.assignedReportId,
            this.status, this.departments.size());
    } // end method toString

} // end class ResponseTeam