package drs.controller;

import drs.client.DRSClient;
import drs.common.Response;
import drs.model.DepartmentType;
import drs.model.DisasterReport;
import drs.model.ReportStatus;
import drs.model.SeverityLevel;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Controller for the Manage Reports panel. Handles
 * viewing, filtering, assessing, and coordinating
 * disaster reports.
 */
public class ManageReportsController
{
    // Instance variables

    @FXML
    private TableView<DisasterReport> reportTable;

    @FXML
    private TableColumn<DisasterReport, String> colId;

    @FXML
    private TableColumn<DisasterReport, String> colType;

    @FXML
    private TableColumn<DisasterReport, String>
        colSeverity;

    @FXML
    private TableColumn<DisasterReport, String> colCity;

    @FXML
    private TableColumn<DisasterReport, String>
        colStatus;

    @FXML
    private TableColumn<DisasterReport, String>
        colReporter;

    @FXML
    private TableColumn<DisasterReport, String> colDate;

    @FXML
    private TableColumn<DisasterReport, Integer>
        colPriority;

    @FXML
    private TextArea detailsArea;

    @FXML
    private Label selectedLabel;

    @FXML
    private ComboBox<ReportStatus> statusCombo;

    @FXML
    private ComboBox<SeverityLevel> severityCombo;

    @FXML
    private TextArea assessmentArea;

    private DRSClient model;

    // --- Mutators (setters) ---

    /**
     * Sets the shared client model.
     *
     * @param model the client connection to the server
     */
    public void setModel(DRSClient model)
    {
        this.model = model;
    } // end method setModel

    // --- Other methods ---

    /**
     * Initialises table columns and combo boxes.
     * Called automatically by JavaFX after FXML
     * loading.
     */
    @FXML
    public void initialize()
    {
        this.colId.setCellValueFactory(data ->
            new SimpleStringProperty(
                String.format("DR-%04d",
                    data.getValue().getReportId())));

        this.colType.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getDisasterType()
                    .getDisplayName()));

        this.colSeverity.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getSeverityLevel()
                    .getDisplayName()));

        this.colCity.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getLocation() != null
                    ? data.getValue().getLocation()
                        .getCity()
                    : "N/A"));

        this.colStatus.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getStatus()
                    .getDisplayName()));

        this.colReporter.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getReporterName()));

        this.colDate.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()
                    .getFormattedDateTime()));

        this.colPriority.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue()
                    .calculatePriorityScore())
                .asObject());

        this.statusCombo.getItems().setAll(
            ReportStatus.values());
        this.severityCombo.getItems().setAll(
            SeverityLevel.values());

        // Show details when a row is selected
        this.reportTable.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, oldVal, newVal) ->
                showReportDetails(newVal));
    } // end method initialize

    /**
     * Refreshes the report table with all prioritised
     * reports from the model.
     */
    public void refreshData()
    {
        if (this.model == null)
        {
            return;
        } // end if

        List<DisasterReport> prioritised
            = this.model.getPrioritisedReports();
        this.reportTable.setItems(
            FXCollections.observableArrayList(
                prioritised));
        this.detailsArea.clear();
        this.selectedLabel.setText(
            "Select a report to view details");
    } // end method refreshData

    /**
     * Displays the full details of the selected
     * report in the details area.
     *
     * @param report the selected disaster report
     */
    private void showReportDetails(
        DisasterReport report)
    {
        if (report == null)
        {
            return;
        } // end if

        this.selectedLabel.setText(
            "Report Details: DR-"
                + String.format("%04d",
                    report.getReportId()));
        this.statusCombo.setValue(
            report.getStatus());
        this.severityCombo.setValue(
            report.getSeverityLevel());

        String notes
            = report.getAssessmentNotes();
        this.assessmentArea.setText(
            notes != null ? notes : "");

        StringBuilder sb = new StringBuilder();
        sb.append("Report ID       : DR-")
            .append(String.format("%04d",
                report.getReportId()))
            .append("\n");
        sb.append("Reporter        : ")
            .append(report.getReporterName())
            .append("\n");
        sb.append("Phone           : ")
            .append(report.getReporterPhone())
            .append("\n");
        sb.append("Email           : ")
            .append(report.getReporterEmail())
            .append("\n");
        sb.append("──────────────────────────")
            .append("──────────────\n");
        sb.append("Disaster Type   : ")
            .append(report.getDisasterType())
            .append("\n");
        sb.append("Severity        : ")
            .append(report.getSeverityLevel())
            .append("\n");
        sb.append("Status          : ")
            .append(report.getStatus())
            .append("\n");
        sb.append("Priority Score  : ")
            .append(report.calculatePriorityScore())
            .append("\n");
        sb.append("──────────────────────────")
            .append("──────────────\n");
        sb.append("Location        : ")
            .append(report.getLocation())
            .append("\n");
        sb.append("Affected People : ")
            .append(report
                .getEstimatedAffectedPeople())
            .append("\n");
        sb.append("Injuries        : ")
            .append(report.isInjuriesReported()
                ? "YES" : "No")
            .append("\n");
        sb.append("Infra Damage    : ")
            .append(report.isInfrastructureDamage()
                ? "YES" : "No")
            .append("\n");
        sb.append("──────────────────────────")
            .append("──────────────\n");
        sb.append("Description     : ")
            .append(report.getDescription())
            .append("\n");
        sb.append("──────────────────────────")
            .append("──────────────\n");
        sb.append("Reported At     : ")
            .append(report.getFormattedDateTime())
            .append("\n");
        sb.append("Last Updated    : ")
            .append(report.getFormattedLastUpdated())
            .append("\n");
        sb.append("──────────────────────────")
            .append("──────────────\n");
        sb.append("Assigned Depts  : ");

        if (report.getAssignedDepartments().isEmpty())
        {
            sb.append("None");
        } // end if
        else
        {
            for (DepartmentType d
                : report.getAssignedDepartments())
            {
                sb.append("\n  - ")
                    .append(d.getDisplayName());
            } // end for
        } // end else

        sb.append("\n──────────────────────────")
            .append("──────────────\n");
        sb.append("Assessment Notes: ");

        String assessNotes
            = report.getAssessmentNotes();
        if (assessNotes != null
            && !assessNotes.isEmpty())
        {
            sb.append(assessNotes);
        } // end if
        else
        {
            sb.append("N/A");
        } // end else

        this.detailsArea.setText(sb.toString());
        this.detailsArea.positionCaret(0);
    } // end method showReportDetails

    /**
     * Filters the table to show all reports.
     */
    @FXML
    private void handleShowAll()
    {
        refreshData();
    } // end method handleShowAll

    /**
     * Filters the table to show only CRITICAL
     * severity reports.
     */
    @FXML
    private void handleShowCritical()
    {
        if (this.model == null)
        {
            return;
        } // end if

        List<DisasterReport> critical
            = this.model.getPrioritisedReports()
                .stream()
                .filter(r -> r.getSeverityLevel()
                    == SeverityLevel.CRITICAL)
                .collect(Collectors.toList());
        this.reportTable.setItems(
            FXCollections.observableArrayList(
                critical));
    } // end method handleShowCritical

    /**
     * Filters the table to show only active
     * (non-resolved, non-closed) reports.
     */
    @FXML
    private void handleShowActive()
    {
        if (this.model == null)
        {
            return;
        } // end if

        List<DisasterReport> active
            = this.model.getPrioritisedReports()
                .stream()
                .filter(r ->
                    r.getStatus()
                        != ReportStatus.RESOLVED
                    && r.getStatus()
                        != ReportStatus.CLOSED)
                .collect(Collectors.toList());

        this.reportTable.setItems(
            FXCollections.observableArrayList(active));
    } // end method handleShowActive

    /**
     * Saves the assessment for the selected report
     * including severity, status, and notes updates.
     */
    @FXML
    private void handleSaveAssessment()
    {
        DisasterReport selected
            = this.reportTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null)
        {
            showAlert("No Selection",
                "Please select a report first.");
            return;
        } // end if

        SeverityLevel newSeverity
            = this.severityCombo.getValue();
        ReportStatus newStatus
            = this.statusCombo.getValue();
        String assessNotes
            = this.assessmentArea.getText().trim();

        if (newSeverity == null || newStatus == null)
        {
            showAlert("Missing Values",
                "Please choose a severity and a"
                    + " status.");
            return;
        } // end if

        // The server saves the assessment and checks
        // the user's access rights
        Response response
            = this.model.updateAssessment(
                selected.getReportId(), newSeverity,
                newStatus, assessNotes);

        if (!response.isSuccess())
        {
            showAlert("Not Saved",
                response.getMessage());
            return;
        } // end if

        showAlert("Success",
            "Assessment saved for DR-"
                + String.format("%04d",
                    selected.getReportId()));

        refreshData();
    } // end method handleSaveAssessment

    /**
     * Opens a dialog for coordinating department
     * assignments for the selected report.
     */
    @FXML
    private void handleCoordinateDepartments()
    {
        DisasterReport selected
            = this.reportTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null)
        {
            showAlert("No Selection",
                "Please select a report first.");
            return;
        } // end if

        List<DepartmentType> recommended
            = this.model.getRecommendedDepartments(
                selected.getDisasterType());

        // Build a dialog with checkboxes
        Dialog<List<DepartmentType>> dialog
            = new Dialog<>();
        dialog.setTitle("Coordinate Departments");
        dialog.setHeaderText(
            "Select departments for DR-"
                + String.format("%04d",
                    selected.getReportId()));

        ButtonType okButton = new ButtonType(
            "Assign", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes()
            .addAll(okButton, ButtonType.CANCEL);

        VBox vbox = new VBox(5);
        vbox.setPadding(new Insets(10));

        int deptCount
            = DepartmentType.values().length;
        CheckBox[] boxes
            = new CheckBox[deptCount];

        for (int i = 0; i < deptCount; i++)
        {
            DepartmentType dept
                = DepartmentType.values()[i];
            boxes[i] = new CheckBox(
                dept.getDisplayName());
            boxes[i].setSelected(
                recommended.contains(dept)
                || selected.getAssignedDepartments()
                    .contains(dept));
            vbox.getChildren().add(boxes[i]);
        } // end for

        ScrollPane scrollPane = new ScrollPane(vbox);
        scrollPane.setPrefSize(350, 280);
        dialog.getDialogPane().setContent(scrollPane);

        dialog.setResultConverter(buttonType ->
        {
            if (buttonType == okButton)
            {
                List<DepartmentType> selectedDepts
                    = new ArrayList<>();

                for (int i = 0;
                    i < boxes.length; i++)
                {
                    if (boxes[i].isSelected())
                    {
                        selectedDepts.add(
                            DepartmentType
                                .values()[i]);
                    } // end if
                } // end for

                return selectedDepts;
            } // end if

            return null;
        });

        Optional<List<DepartmentType>> result
            = dialog.showAndWait();

        result.ifPresent(depts ->
        {
            // The server records the assignments and
            // checks the user's access rights
            Response response
                = this.model.assignDepartments(
                    selected.getReportId(), depts);

            if (!response.isSuccess())
            {
                showAlert("Not Assigned",
                    response.getMessage());
                return;
            } // end if

            showAlert("Success",
                depts.size()
                    + " department(s) assigned"
                    + " to DR-"
                    + String.format("%04d",
                        selected.getReportId()));

            refreshData();
        });
    } // end method handleCoordinateDepartments

    /**
     * Displays an information alert dialog.
     *
     * @param title   the alert dialog title
     * @param message the alert message content
     */
    private void showAlert(String title,
        String message)
    {
        Alert alert = new Alert(
            Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    } // end method showAlert

} // end class ManageReportsController