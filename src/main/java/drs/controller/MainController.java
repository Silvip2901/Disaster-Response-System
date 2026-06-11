package drs.controller;

import drs.client.DRSClient;
import drs.model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main application controller managing the tabbed
 * navigation and coordinating between sub-controllers
 * for each view.
 */
public class MainController
{
    // Instance variables

    @FXML
    private Label userInfoLabel;

    @FXML
    private TabPane tabPane;

    @FXML
    private Tab dashboardTab;

    @FXML
    private Tab reportTab;

    @FXML
    private Tab manageTab;

    @FXML
    private Tab departmentTab;

    @FXML
    private Tab shelterTab;

    @FXML
    private Tab resourceTab;

    @FXML
    private Tab auditTab;

    private DRSClient model;
    private DashboardController dashboardController;
    private ReportDisasterController reportController;
    private ManageReportsController manageController;
    private DepartmentController departmentController;
    private ShelterController shelterController;
    private ResourceController resourceController;
    private AuditLogController auditLogController;

    // --- Mutators (setters) ---

    /**
     * Sets the shared client model for this controller.
     *
     * @param model the client connection to the server
     */
    public void setModel(DRSClient model)
    {
        this.model = model;
    } // end method setModel

    // --- Other methods ---

    /**
     * Initialises all sub-controllers and loads their
     * FXML views into the corresponding tabs.
     */
    public void initialise()
    {
        User user = this.model.getCurrentUser();
        if (user != null)
        {
            this.userInfoLabel.setText(
                "Logged in: " + user.getFullName()
                    + " ["
                    + user.getRole().getDisplayName()
                    + "]");
        } // end if

        try
        {
            // Dashboard tab
            FXMLLoader dashLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/dashboard.fxml"));
            this.dashboardTab.setContent(
                dashLoader.load());
            this.dashboardController
                = dashLoader.getController();
            this.dashboardController.setModel(
                this.model);
            this.dashboardController.refreshData();

            // Report Disaster tab
            FXMLLoader reportLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/report_disaster.fxml"));
            this.reportTab.setContent(
                reportLoader.load());
            this.reportController
                = reportLoader.getController();
            this.reportController.setModel(this.model);

            // Manage Reports tab
            FXMLLoader manageLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/manage_reports.fxml"));
            this.manageTab.setContent(
                manageLoader.load());
            this.manageController
                = manageLoader.getController();
            this.manageController.setModel(this.model);
            this.manageController.refreshData();

            // Department tab
            FXMLLoader deptLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/department.fxml"));
            this.departmentTab.setContent(
                deptLoader.load());
            this.departmentController
                = deptLoader.getController();
            this.departmentController.setModel(
                this.model);
            this.departmentController.refreshData();

            // Shelter tab (new feature 1)
            FXMLLoader shelterLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/shelter.fxml"));
            this.shelterTab.setContent(
                shelterLoader.load());
            this.shelterController
                = shelterLoader.getController();
            this.shelterController.setModel(
                this.model);
            this.shelterController.refreshData();

            // Resource tab (new feature 2)
            FXMLLoader resourceLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/resource.fxml"));
            this.resourceTab.setContent(
                resourceLoader.load());
            this.resourceController
                = resourceLoader.getController();
            this.resourceController.setModel(
                this.model);
            this.resourceController.refreshData();

            // Audit Log tab
            FXMLLoader auditLoader = new FXMLLoader(
                getClass().getResource(
                    "/drs/audit_log.fxml"));
            this.auditTab.setContent(
                auditLoader.load());
            this.auditLogController
                = auditLoader.getController();
            this.auditLogController.setModel(
                this.model);
            this.auditLogController.refreshData();
        } // end try
        catch (IOException e)
        {
            e.printStackTrace();
        } // end catch

        // Refresh data when switching tabs
        this.tabPane.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, oldTab, newTab) ->
        {
            refreshSelectedTab(newTab);
        });
    } // end method initialise

    /**
     * Refreshes the data for the currently selected
     * tab.
     *
     * @param selectedTab the newly selected tab
     */
    private void refreshSelectedTab(Tab selectedTab)
    {
        if (selectedTab == this.dashboardTab
            && this.dashboardController != null)
        {
            this.dashboardController.refreshData();
        } // end if
        else if (selectedTab == this.manageTab
            && this.manageController != null)
        {
            this.manageController.refreshData();
        } // end else if
        else if (selectedTab == this.departmentTab
            && this.departmentController != null)
        {
            this.departmentController.refreshData();
        } // end else if
        else if (selectedTab == this.shelterTab
            && this.shelterController != null)
        {
            this.shelterController.refreshData();
        } // end else if
        else if (selectedTab == this.resourceTab
            && this.resourceController != null)
        {
            this.resourceController.refreshData();
        } // end else if
        else if (selectedTab == this.auditTab
            && this.auditLogController != null)
        {
            this.auditLogController.refreshData();
        } // end else if
    } // end method refreshSelectedTab

    /**
     * Handles the logout button click. Returns the
     * user to the login screen.
     */
    @FXML
    private void handleLogout()
    {
        this.model.logout();

        try
        {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/drs/login.fxml"));
            Scene scene = new Scene(
                loader.load(), 900, 600);
            scene.getStylesheets().add(
                getClass().getResource(
                    "/drs/styles.css")
                    .toExternalForm());

            LoginController loginController
                = loader.getController();
            loginController.setModel(this.model);

            Stage stage = (Stage)
                this.userInfoLabel.getScene()
                    .getWindow();
            stage.setScene(scene);
            stage.setTitle("DRS - Login");
        } // end try
        catch (IOException e)
        {
            e.printStackTrace();
        } // end catch
    } // end method handleLogout

} // end class MainController
