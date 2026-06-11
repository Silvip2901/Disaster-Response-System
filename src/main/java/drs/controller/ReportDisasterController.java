package drs.controller;

import drs.client.DRSClient;
import drs.model.DisasterReport;
import drs.model.DisasterType;
import drs.model.Location;
import drs.model.SeverityLevel;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner; 
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

/**
 * Controller for the Report Disaster panel.
 * Handles the submission of new disaster reports
 * with input validation.
 */
public class ReportDisasterController
{
    // Instance variables

    @FXML
    private TextField nameField;

    @FXML
    private TextField phoneField;

    @FXML
    private TextField emailField;

    @FXML
    private ComboBox<DisasterType> typeCombo;

    @FXML
    private ComboBox<SeverityLevel> severityCombo;

    @FXML
    private TextArea descriptionArea;

    @FXML
    private TextField addressField;

    @FXML
    private TextField cityField;

    @FXML
    private TextField stateField;

    @FXML
    private TextField zipField;

    @FXML
    private Spinner<Integer> affectedSpinner;

    @FXML
    private CheckBox injuriesCheck;

    @FXML
    private CheckBox infraCheck;

    @FXML
    private Label statusLabel;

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
     * Initialises combo boxes and spinner with their
     * default values. Called automatically by JavaFX
     * after FXML loading.
     */
    @FXML
    public void initialize()
    {
        this.typeCombo.getItems().setAll(
            DisasterType.values());
        this.typeCombo.getSelectionModel()
            .selectFirst();

        this.severityCombo.getItems().setAll(
            SeverityLevel.values());
        this.severityCombo.getSelectionModel()
            .selectFirst();

        SpinnerValueFactory<Integer> valueFactory
            = new SpinnerValueFactory
                .IntegerSpinnerValueFactory(
                    0, 1000000, 0, 10);
        this.affectedSpinner.setValueFactory(
            valueFactory);
        this.affectedSpinner.setEditable(true);
    } // end method initialize

    /**
     * Handles the submit button click. Validates
     * required fields and creates a new disaster
     * report.
     */
    @FXML
    private void handleSubmit()
    {
        // Validate required fields
        String name
            = this.nameField.getText().trim();
        String city
            = this.cityField.getText().trim();
        String description
            = this.descriptionArea.getText().trim();
        DisasterType type
            = this.typeCombo.getValue();
        SeverityLevel severity
            = this.severityCombo.getValue();

        if (name.isEmpty() || city.isEmpty()
            || description.isEmpty()
            || type == null || severity == null)
        {
            this.statusLabel.setStyle(
                "-fx-text-fill: #f87171;");
            this.statusLabel.setText(
                "Submission failed."
                    + " Please fill all required"
                    + " fields (*).");
            return;
        } // end if

        // Create location
        Location location = new Location(
            this.addressField.getText().trim(),
            city,
            this.stateField.getText().trim(),
            this.zipField.getText().trim(),
            0.0, 0.0);

        // Create and add report
        DisasterReport report = new DisasterReport(
            name,
            this.phoneField.getText().trim(),
            this.emailField.getText().trim(),
            type, severity, location, description,
            this.affectedSpinner.getValue(),
            this.injuriesCheck.isSelected(),
            this.infraCheck.isSelected());

        // The server saves the report and the database
        // generates its ID
        DisasterReport saved
            = this.model.addReport(report);

        if (saved == null)
        {
            this.statusLabel.setStyle(
                "-fx-text-fill: #f87171;");
            this.statusLabel.setText(
                "Submission failed. Server could not"
                    + " save the report.");
            return;
        } // end if

        this.statusLabel.setStyle(
            "-fx-text-fill: #4ade80;");
        this.statusLabel.setText(
            "Report DR-"
                + String.format("%04d",
                    saved.getReportId())
                + " submitted successfully!");

        handleClear();
    } // end method handleSubmit

    /**
     * Handles the clear button click. Resets all
     * form fields to their default values.
     */
    @FXML
    private void handleClear()
    {
        this.nameField.clear();
        this.phoneField.clear();
        this.emailField.clear();
        this.addressField.clear();
        this.cityField.clear();
        this.stateField.clear();
        this.zipField.clear();
        this.descriptionArea.clear();
        this.affectedSpinner.getValueFactory()
            .setValue(0);
        this.injuriesCheck.setSelected(false);
        this.infraCheck.setSelected(false);
        this.typeCombo.getSelectionModel()
            .selectFirst();
        this.severityCombo.getSelectionModel()
            .selectFirst();
    } // end method handleClear

} // end class ReportDisasterController