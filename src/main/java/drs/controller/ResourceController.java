package drs.controller;

import drs.client.DRSClient;
import drs.common.Response;
import drs.model.DisasterReport;
import drs.model.RequestStatus;
import drs.model.ResourceRequest;
import drs.model.ResourceType;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

/**
 * Controller for the Resource Requests panel (new
 * feature 2 of DRS-Enhanced). Staff request relief
 * resources against a disaster report, and coordinators
 * approve, deliver, or reject them. The server enforces
 * the approval access rights.
 */
public class ResourceController
{
    // Instance variables

    @FXML
    private TableView<ResourceRequest> resourceTable;

    @FXML
    private TableColumn<ResourceRequest, String>
        colRequestId;

    @FXML
    private TableColumn<ResourceRequest, String>
        colReportId;

    @FXML
    private TableColumn<ResourceRequest, String>
        colResourceType;

    @FXML
    private TableColumn<ResourceRequest, Integer>
        colQuantity;

    @FXML
    private TableColumn<ResourceRequest, String>
        colRequestStatus;

    @FXML
    private TableColumn<ResourceRequest, String>
        colRequestedBy;

    @FXML
    private TableColumn<ResourceRequest, String>
        colRequestedAt;

    @FXML
    private Label resourceMessageLabel;

    @FXML
    private ComboBox<DisasterReport> reportCombo;

    @FXML
    private ComboBox<ResourceType> resourceTypeCombo;

    @FXML
    private Spinner<Integer> quantitySpinner;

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
     * Initialises table columns and form controls.
     * Called automatically by JavaFX after FXML
     * loading.
     */
    @FXML
    public void initialize()
    {
        this.colRequestId.setCellValueFactory(data ->
            new SimpleStringProperty(
                String.format("RQ-%03d",
                    data.getValue().getRequestId())));

        this.colReportId.setCellValueFactory(data ->
            new SimpleStringProperty(
                String.format("DR-%04d",
                    data.getValue().getReportId())));

        this.colResourceType
            .setCellValueFactory(data ->
                new SimpleStringProperty(
                    data.getValue().getResourceType()
                        .getDisplayName()));

        this.colQuantity.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue().getQuantity())
                .asObject());

        this.colRequestStatus
            .setCellValueFactory(data ->
                new SimpleStringProperty(
                    data.getValue().getStatus()
                        .getDisplayName()));

        this.colRequestedBy
            .setCellValueFactory(data ->
                new SimpleStringProperty(
                    data.getValue()
                        .getRequestedBy()));

        this.colRequestedAt
            .setCellValueFactory(data ->
                new SimpleStringProperty(
                    data.getValue()
                        .getFormattedRequestedAt()));

        this.resourceTypeCombo.getItems().setAll(
            ResourceType.values());
        this.resourceTypeCombo.getSelectionModel()
            .selectFirst();

        this.quantitySpinner.setValueFactory(
            new SpinnerValueFactory
                .IntegerSpinnerValueFactory(
                    1, 100000, 10, 10));
        this.quantitySpinner.setEditable(true);

        // Show a short report summary in the combo
        this.reportCombo.setConverter(
            new javafx.util.StringConverter<>()
        {
            @Override
            public String toString(
                DisasterReport report)
            {
                if (report == null)
                {
                    return "";
                } // end if

                return String.format("DR-%04d - %s",
                    report.getReportId(),
                    report.getDisasterType()
                        .getDisplayName());
            } // end method toString

            @Override
            public DisasterReport fromString(
                String text)
            {
                return null;
            } // end method fromString
        });
    } // end method initialize

    /**
     * Refreshes the request table and the report
     * combo box with current data from the server.
     */
    public void refreshData()
    {
        if (this.model == null)
        {
            return;
        } // end if

        List<ResourceRequest> requests
            = this.model.getAllResourceRequests();
        this.resourceTable.setItems(
            FXCollections.observableArrayList(
                requests));
        this.resourceMessageLabel.setText(
            requests.size()
                + " resource request(s).");

        this.reportCombo.getItems().setAll(
            this.model.getPrioritisedReports());
        if (!this.reportCombo.getItems().isEmpty())
        {
            this.reportCombo.getSelectionModel()
                .selectFirst();
        } // end if
    } // end method refreshData

    /**
     * Handles the request button click. Creates a
     * new resource request on the server.
     */
    @FXML
    private void handleRequest()
    {
        DisasterReport report
            = this.reportCombo.getValue();
        ResourceType type
            = this.resourceTypeCombo.getValue();

        if (report == null || type == null)
        {
            this.resourceMessageLabel.setText(
                "Please choose a report and a"
                    + " resource type.");
            return;
        } // end if

        ResourceRequest request
            = new ResourceRequest(
                report.getReportId(), type,
                this.quantitySpinner.getValue(), "");

        Response response
            = this.model.addResourceRequest(request);
        this.resourceMessageLabel.setText(
            response.getMessage());

        if (response.isSuccess())
        {
            refreshData();
        } // end if
    } // end method handleRequest

    /**
     * Handles the approve button click for the
     * selected request.
     */
    @FXML
    private void handleApprove()
    {
        updateSelected(RequestStatus.APPROVED);
    } // end method handleApprove

    /**
     * Handles the mark delivered button click for the
     * selected request.
     */
    @FXML
    private void handleDeliver()
    {
        updateSelected(RequestStatus.DELIVERED);
    } // end method handleDeliver

    /**
     * Handles the reject button click for the
     * selected request.
     */
    @FXML
    private void handleReject()
    {
        updateSelected(RequestStatus.REJECTED);
    } // end method handleReject

    /**
     * Moves the selected request to the given status
     * on the server.
     *
     * @param status the new request status
     */
    private void updateSelected(RequestStatus status)
    {
        ResourceRequest selected
            = this.resourceTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null)
        {
            this.resourceMessageLabel.setText(
                "Please select a request first.");
            return;
        } // end if

        Response response
            = this.model.updateResourceStatus(
                selected.getRequestId(), status);
        this.resourceMessageLabel.setText(
            response.getMessage());
        refreshData();
    } // end method updateSelected

} // end class ResourceController
