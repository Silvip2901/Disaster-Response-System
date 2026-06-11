package drs.server;

import drs.common.Request;
import drs.common.Response;
import drs.model.DepartmentType;
import drs.model.DisasterReport;
import drs.model.DisasterType;
import drs.model.ReportStatus;
import drs.model.RequestStatus;
import drs.model.ResourceRequest;
import drs.model.SeverityLevel;
import drs.model.Shelter;
import drs.model.ShelterStatus;
import drs.model.User;
import drs.model.UserRole;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Serves a single connected client on its own thread.
 * Reads Request objects from the socket, applies
 * role-based access checks, performs the requested
 * operation through the DatabaseManager, records audit
 * entries for every change (non-repudiation), and
 * writes back Response objects.
 */
public class ClientHandler implements Runnable
{
    // Instance variables

    private Socket socket;
    private DatabaseManager database;
    private User sessionUser;

    /**
     * Parameterised constructor for creating a
     * ClientHandler.
     *
     * @param socket   the connected client socket
     * @param database the shared database manager
     */
    public ClientHandler(Socket socket,
        DatabaseManager database)
    {
        this.socket = socket;
        this.database = database;
        this.sessionUser = null;
    } // end constructor

    // --- Other methods ---

    /**
     * Reads requests from the client until the client
     * disconnects, dispatching each one to the
     * handleRequest method.
     */
    @Override
    public void run()
    {
        try (ObjectOutputStream out
                = new ObjectOutputStream(
                    this.socket.getOutputStream());
            ObjectInputStream in
                = new ObjectInputStream(
                    this.socket.getInputStream()))
        {
            while (true)
            {
                Request request
                    = (Request) in.readObject();
                Response response
                    = handleRequest(request);
                out.writeObject(response);
                out.flush();
                out.reset();
            } // end while
        } // end try
        catch (EOFException e)
        {
            System.out.println("Client disconnected: "
                + this.socket.getInetAddress());
        } // end catch
        catch (IOException | ClassNotFoundException e)
        {
            System.err.println("Client handler error: "
                + e.getMessage());
        } // end catch
        finally
        {
            try
            {
                this.socket.close();
            } // end try
            catch (IOException e)
            {
                // Socket already closed
            } // end catch
        } // end finally
    } // end method run

    /**
     * Dispatches one request to its action handler.
     *
     * @param request the request to handle
     * @return the response for the client
     */
    private Response handleRequest(Request request)
    {
        try
        {
            String action = request.getAction();

            // Only login is allowed without a session
            if (this.sessionUser == null
                && !action.equals("LOGIN"))
            {
                return new Response(false,
                    "Not logged in", null);
            } // end if

            switch (action)
            {
                case "LOGIN":
                    return handleLogin(request);

                case "LOGOUT":
                    return handleLogout();

                case "GET_REPORTS":
                    return handleGetReports();

                case "ADD_REPORT":
                    return handleAddReport(request);

                case "UPDATE_ASSESSMENT":
                    return handleUpdateAssessment(
                        request);

                case "ASSIGN_DEPARTMENTS":
                    return handleAssignDepartments(
                        request);

                case "GET_RECOMMENDED":
                    return new Response(true, "OK",
                        new ArrayList<>(
                            getRecommendedDepartments(
                                (DisasterType) request
                                    .getParam(0))));

                case "GET_DEPARTMENTS":
                    return new Response(true, "OK",
                        this.database
                            .getAllDepartments());

                case "GET_TEAMS":
                    return new Response(true, "OK",
                        new ArrayList<>(this.database
                            .getAllResponseTeams()));

                case "GET_SHELTERS":
                    return new Response(true, "OK",
                        new ArrayList<>(this.database
                            .getAllShelters()));

                case "ADD_SHELTER":
                    return handleAddShelter(request);

                case "UPDATE_SHELTER":
                    return handleUpdateShelter(request);

                case "GET_RESOURCES":
                    return new Response(true, "OK",
                        new ArrayList<>(this.database
                            .getAllResourceRequests()));

                case "ADD_RESOURCE":
                    return handleAddResource(request);

                case "UPDATE_RESOURCE":
                    return handleUpdateResource(
                        request);

                case "GET_AUDIT":
                    return new Response(true, "OK",
                        new ArrayList<>(this.database
                            .getAuditLog((String)
                                request.getParam(0))));

                case "CLEAR_AUDIT":
                    return handleClearAudit();

                default:
                    return new Response(false,
                        "Unknown action: " + action,
                        null);
            } // end switch
        } // end try
        catch (Exception e)
        {
            return new Response(false,
                "Server error: " + e.getMessage(),
                null);
        } // end catch
    } // end method handleRequest

    /**
     * Checks whether the session user holds one of the
     * given roles.
     *
     * @param roles the roles that grant access
     * @return true if access is granted
     */
    private boolean hasRole(UserRole... roles)
    {
        for (UserRole role : roles)
        {
            if (this.sessionUser.getRole() == role)
            {
                return true;
            } // end if
        } // end for

        return false;
    } // end method hasRole

    /**
     * Handles a login request and starts the session.
     *
     * @param request the login request
     * @return the response with the User on success
     * @throws Exception on a database error
     */
    private Response handleLogin(Request request)
        throws Exception
    {
        String username
            = (String) request.getParam(0);
        String password
            = (String) request.getParam(1);

        User user = this.database.authenticate(
            username, password);

        if (user != null)
        {
            this.sessionUser = user;
            this.database.addAuditEntry("AUTH",
                username, "User logged in as "
                    + user.getRole().getDisplayName());
            return new Response(true,
                "Login successful", user);
        } // end if

        this.database.addAuditEntry("AUTH", username,
            "Failed login attempt");
        return new Response(false,
            "Invalid credentials", null);
    } // end method handleLogin

    /**
     * Handles a logout request and ends the session.
     *
     * @return the response
     * @throws Exception on a database error
     */
    private Response handleLogout() throws Exception
    {
        this.database.addAuditEntry("AUTH",
            this.sessionUser.getUsername(),
            "User logged out");
        this.sessionUser = null;
        return new Response(true, "Logged out", null);
    } // end method handleLogout

    /**
     * Handles a request for all reports sorted by
     * priority score (most urgent first).
     *
     * @return the response with the report list
     * @throws Exception on a database error
     */
    private Response handleGetReports() throws Exception
    {
        List<DisasterReport> reports
            = this.database.getAllReports();
        reports.sort(Comparator.comparingInt(
            DisasterReport::calculatePriorityScore));
        return new Response(true, "OK",
            new ArrayList<>(reports));
    } // end method handleGetReports

    /**
     * Handles submission of a new disaster report.
     * Any logged in user may report a disaster.
     *
     * @param request the request with the report
     * @return the response with the saved report
     * @throws Exception on a database error
     */
    private Response handleAddReport(Request request)
        throws Exception
    {
        DisasterReport report
            = (DisasterReport) request.getParam(0);
        int id = this.database.addReport(report);

        this.database.addAuditEntry("REPORT",
            this.sessionUser.getUsername(),
            "New report DR-"
                + String.format("%04d", id)
                + " submitted: "
                + report.getDisasterType()
                    .getDisplayName()
                + " in "
                + report.getLocation().getCity());

        return new Response(true,
            "Report saved", report);
    } // end method handleAddReport

    /**
     * Handles an assessment update. Public users do
     * not have assessment rights.
     *
     * @param request the request with the assessment
     * @return the response
     * @throws Exception on a database error
     */
    private Response handleUpdateAssessment(
        Request request) throws Exception
    {
        if (!hasRole(UserRole.ADMIN, UserRole.ASSESSOR,
            UserRole.COORDINATOR, UserRole.DISPATCHER))
        {
            return new Response(false,
                "Access denied: assessment requires"
                    + " a staff role", null);
        } // end if

        int reportId = (Integer) request.getParam(0);
        SeverityLevel severity
            = (SeverityLevel) request.getParam(1);
        ReportStatus status
            = (ReportStatus) request.getParam(2);
        String notes = (String) request.getParam(3);

        this.database.updateAssessment(reportId,
            severity, status, notes);
        this.database.addAuditEntry("ASSESS",
            this.sessionUser.getUsername(),
            "Report DR-"
                + String.format("%04d", reportId)
                + " assessed: severity=" + severity
                + ", status=" + status);

        return new Response(true,
            "Assessment saved", null);
    } // end method handleUpdateAssessment

    /**
     * Handles assignment of departments to a report.
     * Restricted to coordination roles.
     *
     * @param request the request with the departments
     * @return the response
     * @throws Exception on a database error
     */
    @SuppressWarnings("unchecked")
    private Response handleAssignDepartments(
        Request request) throws Exception
    {
        if (!hasRole(UserRole.ADMIN,
            UserRole.COORDINATOR, UserRole.DISPATCHER))
        {
            return new Response(false,
                "Access denied: coordination requires"
                    + " a coordinator role", null);
        } // end if

        int reportId = (Integer) request.getParam(0);
        List<DepartmentType> departments
            = (List<DepartmentType>)
                request.getParam(1);

        this.database.assignDepartments(reportId,
            departments);
        this.database.addAuditEntry("COORD",
            this.sessionUser.getUsername(),
            departments.size()
                + " department(s) assigned to DR-"
                + String.format("%04d", reportId));

        return new Response(true,
            "Departments assigned", null);
    } // end method handleAssignDepartments

    /**
     * Handles creation of an evacuation shelter.
     * Restricted to coordination roles.
     *
     * @param request the request with the shelter
     * @return the response with the saved shelter
     * @throws Exception on a database error
     */
    private Response handleAddShelter(Request request)
        throws Exception
    {
        if (!hasRole(UserRole.ADMIN,
            UserRole.COORDINATOR, UserRole.DISPATCHER))
        {
            return new Response(false,
                "Access denied: shelter management"
                    + " requires a coordinator role",
                null);
        } // end if

        Shelter shelter
            = (Shelter) request.getParam(0);
        int id = this.database.addShelter(shelter);

        this.database.addAuditEntry("SHELTER",
            this.sessionUser.getUsername(),
            "Shelter SH-"
                + String.format("%03d", id)
                + " '" + shelter.getShelterName()
                + "' opened in " + shelter.getCity()
                + " (capacity "
                + shelter.getCapacity() + ")");

        return new Response(true,
            "Shelter saved", shelter);
    } // end method handleAddShelter

    /**
     * Handles a shelter occupancy or status update.
     * Restricted to coordination roles.
     *
     * @param request the request with the update
     * @return the response
     * @throws Exception on a database error
     */
    private Response handleUpdateShelter(
        Request request) throws Exception
    {
        if (!hasRole(UserRole.ADMIN,
            UserRole.COORDINATOR, UserRole.DISPATCHER))
        {
            return new Response(false,
                "Access denied: shelter management"
                    + " requires a coordinator role",
                null);
        } // end if

        int shelterId = (Integer) request.getParam(0);
        int occupancy = (Integer) request.getParam(1);
        ShelterStatus status
            = (ShelterStatus) request.getParam(2);

        this.database.updateShelter(shelterId,
            occupancy, status);
        this.database.addAuditEntry("SHELTER",
            this.sessionUser.getUsername(),
            "Shelter SH-"
                + String.format("%03d", shelterId)
                + " updated: occupancy=" + occupancy
                + ", status=" + status);

        return new Response(true,
            "Shelter updated", null);
    } // end method handleUpdateShelter

    /**
     * Handles creation of a resource request. Any
     * logged in user may request resources.
     *
     * @param request the request with the resource
     * @return the response with the saved request
     * @throws Exception on a database error
     */
    private Response handleAddResource(Request request)
        throws Exception
    {
        ResourceRequest resource
            = (ResourceRequest) request.getParam(0);
        resource.setRequestedBy(
            this.sessionUser.getUsername());
        int id = this.database.addResourceRequest(
            resource);

        this.database.addAuditEntry("RESOURCE",
            this.sessionUser.getUsername(),
            "Resource request RQ-"
                + String.format("%03d", id) + ": "
                + resource.getQuantity() + " x "
                + resource.getResourceType()
                    .getDisplayName()
                + " for DR-"
                + String.format("%04d",
                    resource.getReportId()));

        return new Response(true,
            "Resource request saved", resource);
    } // end method handleAddResource

    /**
     * Handles a resource request status change.
     * Restricted to approval roles.
     *
     * @param request the request with the update
     * @return the response
     * @throws Exception on a database error
     */
    private Response handleUpdateResource(
        Request request) throws Exception
    {
        if (!hasRole(UserRole.ADMIN,
            UserRole.COORDINATOR))
        {
            return new Response(false,
                "Access denied: approval requires an"
                    + " admin or coordinator role",
                null);
        } // end if

        int requestId = (Integer) request.getParam(0);
        RequestStatus status
            = (RequestStatus) request.getParam(1);

        this.database.updateResourceStatus(requestId,
            status);
        this.database.addAuditEntry("RESOURCE",
            this.sessionUser.getUsername(),
            "Resource request RQ-"
                + String.format("%03d", requestId)
                + " marked " + status);

        return new Response(true,
            "Resource request updated", null);
    } // end method handleUpdateResource

    /**
     * Handles clearing of the audit log. Restricted
     * to administrators.
     *
     * @return the response
     * @throws Exception on a database error
     */
    private Response handleClearAudit() throws Exception
    {
        if (!hasRole(UserRole.ADMIN))
        {
            return new Response(false,
                "Access denied: only an administrator"
                    + " can clear the audit log", null);
        } // end if

        this.database.clearAuditLog();
        this.database.addAuditEntry("SYSTEM",
            this.sessionUser.getUsername(),
            "Audit log cleared");

        return new Response(true,
            "Audit log cleared", null);
    } // end method handleClearAudit

    /**
     * Determines which departments should respond
     * based on the type of disaster reported.
     *
     * @param type the disaster type
     * @return list of recommended department types
     */
    private List<DepartmentType>
        getRecommendedDepartments(DisasterType type)
    {
        List<DepartmentType> recommended
            = new ArrayList<>();

        switch (type)
        {
            case HURRICANE:
                recommended.add(
                    DepartmentType.FIRE_AND_EMERGENCY);
                recommended.add(
                    DepartmentType.SEARCH_AND_RESCUE);
                recommended.add(DepartmentType.HOSPITAL);
                recommended.add(
                    DepartmentType.LAW_ENFORCEMENT);
                recommended.add(
                    DepartmentType.ELECTRICITY);
                recommended.add(
                    DepartmentType.WATER_SUPPLY);
                recommended.add(
                    DepartmentType.TRANSPORTATION);
                break;

            case FIRE:
                recommended.add(
                    DepartmentType.FIRE_AND_EMERGENCY);
                recommended.add(DepartmentType.HOSPITAL);
                recommended.add(
                    DepartmentType.LAW_ENFORCEMENT);
                break;

            case EARTHQUAKE:
                recommended.add(
                    DepartmentType.SEARCH_AND_RESCUE);
                recommended.add(
                    DepartmentType.FIRE_AND_EMERGENCY);
                recommended.add(DepartmentType.HOSPITAL);
                recommended.add(
                    DepartmentType.ELECTRICITY);
                recommended.add(
                    DepartmentType.TRANSPORTATION);
                break;

            case FLOOD:
                recommended.add(
                    DepartmentType.SEARCH_AND_RESCUE);
                recommended.add(
                    DepartmentType.FIRE_AND_EMERGENCY);
                recommended.add(
                    DepartmentType.WATER_SUPPLY);
                recommended.add(
                    DepartmentType.TRANSPORTATION);
                break;

            case TORNADO:
                recommended.add(
                    DepartmentType.SEARCH_AND_RESCUE);
                recommended.add(
                    DepartmentType.FIRE_AND_EMERGENCY);
                recommended.add(DepartmentType.HOSPITAL);
                recommended.add(
                    DepartmentType.ELECTRICITY);
                break;

            case TSUNAMI:
                recommended.add(
                    DepartmentType.SEARCH_AND_RESCUE);
                recommended.add(DepartmentType.HOSPITAL);
                recommended.add(
                    DepartmentType.LAW_ENFORCEMENT);
                recommended.add(
                    DepartmentType.WATER_SUPPLY);
                break;

            default:
                recommended.add(
                    DepartmentType.FIRE_AND_EMERGENCY);
                recommended.add(
                    DepartmentType.LAW_ENFORCEMENT);
                break;
        } // end switch

        return recommended;
    } // end method getRecommendedDepartments

} // end class ClientHandler
