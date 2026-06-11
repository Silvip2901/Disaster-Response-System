package drs.client;

import drs.common.Request;
import drs.common.Response;
import drs.model.Department;
import drs.model.DepartmentType;
import drs.model.DisasterReport;
import drs.model.DisasterType;
import drs.model.ReportStatus;
import drs.model.RequestStatus;
import drs.model.ResourceRequest;
import drs.model.ResponseTeam;
import drs.model.SeverityLevel;
import drs.model.Shelter;
import drs.model.ShelterStatus;
import drs.model.User;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Client side model of the DRS-Enhanced distributed
 * application (Model in the client MVC). Sends Request
 * objects to the multi-threaded server over a socket
 * and returns the data carried by the Response objects.
 * Controllers only ever talk to this class.
 */
public class DRSClient
{
    // Class variables (static)

    /** Default server host name. */
    public static final String DEFAULT_HOST
        = "localhost";

    /** Default server port. */
    public static final int DEFAULT_PORT = 4444;

    // Instance variables

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private User currentUser;

    /**
     * Connects to the DRS-Enhanced server.
     *
     * @param host the server host name
     * @param port the server port
     * @throws IOException if the server is unreachable
     */
    public void connect(String host, int port)
        throws IOException
    {
        this.socket = new Socket(host, port);
        this.out = new ObjectOutputStream(
            this.socket.getOutputStream());
        this.in = new ObjectInputStream(
            this.socket.getInputStream());
    } // end method connect

    /**
     * Sends one request and waits for the response.
     *
     * @param request the request to send
     * @return the server response
     */
    private synchronized Response send(Request request)
    {
        try
        {
            this.out.writeObject(request);
            this.out.flush();
            this.out.reset();
            return (Response) this.in.readObject();
        } // end try
        catch (IOException | ClassNotFoundException e)
        {
            return new Response(false,
                "Connection error: " + e.getMessage(),
                null);
        } // end catch
    } // end method send

    // --- Accessors (getters) ---

    /**
     * Returns the currently logged-in user.
     *
     * @return the current User, or null if none
     */
    public User getCurrentUser()
    {
        return this.currentUser;
    } // end method getCurrentUser

    // --- Other methods ---

    /**
     * Authenticates a user on the server.
     *
     * @param username the username to authenticate
     * @param password the password to verify
     * @return the authenticated User or null if failed
     */
    public User authenticate(String username,
        String password)
    {
        Response response = send(new Request("LOGIN",
            username, password));

        if (response.isSuccess())
        {
            this.currentUser
                = (User) response.getData();
        } // end if

        return this.currentUser;
    } // end method authenticate

    /**
     * Logs out the current user on the server.
     */
    public void logout()
    {
        if (this.currentUser != null)
        {
            send(new Request("LOGOUT"));
            this.currentUser = null;
        } // end if
    } // end method logout

    /**
     * Returns all reports sorted by priority score.
     * Lower score indicates higher priority.
     *
     * @return prioritised list of reports
     */
    @SuppressWarnings("unchecked")
    public List<DisasterReport> getPrioritisedReports()
    {
        Response response
            = send(new Request("GET_REPORTS"));

        return response.isSuccess()
            ? (List<DisasterReport>)
                response.getData()
            : new ArrayList<>();
    } // end method getPrioritisedReports

    /**
     * Submits a new disaster report to the server.
     *
     * @param report the disaster report to add
     * @return the saved report with its database ID,
     *         or null on failure
     */
    public DisasterReport addReport(
        DisasterReport report)
    {
        Response response = send(new Request(
            "ADD_REPORT", report));

        return response.isSuccess()
            ? (DisasterReport) response.getData()
            : null;
    } // end method addReport

    /**
     * Saves an assessment for a report.
     *
     * @param reportId the report to update
     * @param severity the new severity level
     * @param status   the new report status
     * @param notes    the new assessment notes
     * @return the server response
     */
    public Response updateAssessment(int reportId,
        SeverityLevel severity, ReportStatus status,
        String notes)
    {
        return send(new Request("UPDATE_ASSESSMENT",
            reportId, severity, status, notes));
    } // end method updateAssessment

    /**
     * Assigns departments to a report.
     *
     * @param reportId    the report to update
     * @param departments the departments to assign
     * @return the server response
     */
    public Response assignDepartments(int reportId,
        List<DepartmentType> departments)
    {
        return send(new Request("ASSIGN_DEPARTMENTS",
            reportId,
            new ArrayList<>(departments)));
    } // end method assignDepartments

    /**
     * Returns the recommended departments for a
     * disaster type.
     *
     * @param type the disaster type
     * @return list of recommended department types
     */
    @SuppressWarnings("unchecked")
    public List<DepartmentType>
        getRecommendedDepartments(DisasterType type)
    {
        Response response = send(new Request(
            "GET_RECOMMENDED", type));

        return response.isSuccess()
            ? (List<DepartmentType>)
                response.getData()
            : new ArrayList<>();
    } // end method getRecommendedDepartments

    /**
     * Returns all departments in the system.
     *
     * @return map of department types to objects
     */
    @SuppressWarnings("unchecked")
    public Map<DepartmentType, Department>
        getAllDepartments()
    {
        Response response
            = send(new Request("GET_DEPARTMENTS"));

        return response.isSuccess()
            ? (Map<DepartmentType, Department>)
                response.getData()
            : new LinkedHashMap<>();
    } // end method getAllDepartments

    /**
     * Returns all response teams.
     *
     * @return list of all response teams
     */
    @SuppressWarnings("unchecked")
    public List<ResponseTeam> getAllResponseTeams()
    {
        Response response
            = send(new Request("GET_TEAMS"));

        return response.isSuccess()
            ? (List<ResponseTeam>) response.getData()
            : new ArrayList<>();
    } // end method getAllResponseTeams

    /**
     * Returns all evacuation shelters (new feature 1).
     *
     * @return list of all shelters
     */
    @SuppressWarnings("unchecked")
    public List<Shelter> getAllShelters()
    {
        Response response
            = send(new Request("GET_SHELTERS"));

        return response.isSuccess()
            ? (List<Shelter>) response.getData()
            : new ArrayList<>();
    } // end method getAllShelters

    /**
     * Creates a new evacuation shelter.
     *
     * @param shelter the shelter to add
     * @return the server response
     */
    public Response addShelter(Shelter shelter)
    {
        return send(new Request("ADD_SHELTER",
            shelter));
    } // end method addShelter

    /**
     * Updates the occupancy and status of a shelter.
     *
     * @param shelterId the shelter to update
     * @param occupancy the new occupancy value
     * @param status    the new shelter status
     * @return the server response
     */
    public Response updateShelter(int shelterId,
        int occupancy, ShelterStatus status)
    {
        return send(new Request("UPDATE_SHELTER",
            shelterId, occupancy, status));
    } // end method updateShelter

    /**
     * Returns all resource requests (new feature 2).
     *
     * @return list of all resource requests
     */
    @SuppressWarnings("unchecked")
    public List<ResourceRequest>
        getAllResourceRequests()
    {
        Response response
            = send(new Request("GET_RESOURCES"));

        return response.isSuccess()
            ? (List<ResourceRequest>)
                response.getData()
            : new ArrayList<>();
    } // end method getAllResourceRequests

    /**
     * Creates a new resource request.
     *
     * @param request the resource request to add
     * @return the server response
     */
    public Response addResourceRequest(
        ResourceRequest request)
    {
        return send(new Request("ADD_RESOURCE",
            request));
    } // end method addResourceRequest

    /**
     * Updates the workflow status of a resource
     * request.
     *
     * @param requestId the request to update
     * @param status    the new request status
     * @return the server response
     */
    public Response updateResourceStatus(int requestId,
        RequestStatus status)
    {
        return send(new Request("UPDATE_RESOURCE",
            requestId, status));
    } // end method updateResourceStatus

    /**
     * Returns all audit log entries.
     *
     * @return list of all audit log strings
     */
    @SuppressWarnings("unchecked")
    public List<String> getAuditLog()
    {
        Response response = send(new Request(
            "GET_AUDIT", (Object) null));

        return response.isSuccess()
            ? (List<String>) response.getData()
            : new ArrayList<>();
    } // end method getAuditLog

    /**
     * Returns audit log entries filtered by category.
     *
     * @param category the category to filter by
     * @return filtered list of audit log strings
     */
    @SuppressWarnings("unchecked")
    public List<String> getAuditLogByCategory(
        String category)
    {
        Response response = send(new Request(
            "GET_AUDIT", category));

        return response.isSuccess()
            ? (List<String>) response.getData()
            : new ArrayList<>();
    } // end method getAuditLogByCategory

    /**
     * Clears all audit log entries.
     *
     * @return the server response
     */
    public Response clearAuditLog()
    {
        return send(new Request("CLEAR_AUDIT"));
    } // end method clearAuditLog

    /**
     * Disconnects from the server.
     */
    public void disconnect()
    {
        try
        {
            if (this.socket != null
                && !this.socket.isClosed())
            {
                this.socket.close();
            } // end if
        } // end try
        catch (IOException e)
        {
            // Connection already closed
        } // end catch
    } // end method disconnect

} // end class DRSClient
