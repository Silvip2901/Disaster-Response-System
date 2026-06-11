package drs.controller;

import drs.client.DRSClient;
import drs.common.Response;
import drs.model.Shelter;
import drs.model.ShelterStatus;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.List;

/**
 * Controller for the Evacuation Shelters panel (new
 * feature 1 of DRS-Enhanced). Handles registering
 * shelters, updating occupancy, and opening or closing
 * shelters. All changes are saved on the server, which
 * enforces coordinator access rights.
 */
public class ShelterController
{
    // Instance variables

    @FXML
    private TableView<Shelter> shelterTable;

    @FXML
    private TableColumn<Shelter, String> colShelterId;

    @FXML
    private TableColumn<Shelter, String> colShelterName;

    @FXML
    private TableColumn<Shelter, String> colShelterCity;

    @FXML
    private TableColumn<Shelter, Integer> colCapacity;

    @FXML
    private TableColumn<Shelter, Integer> colOccupancy;

    @FXML
    private TableColumn<Shelter, Integer>
        colAvailableSpace;

    @FXML
    private TableColumn<Shelter, String>
        colShelterStatus;

    @FXML
    private Label shelterMessageLabel;

    @FXML
    private Spinner<Integer> occupancySpinner;

    @FXML
    private TextField nameField;

    @FXML
    private TextField addressField;

    @FXML
    private TextField cityField;

    @FXML
    private Spinner<Integer> capacitySpinner;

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
     * Initialises table columns and spinners. Called
     * automatically by JavaFX after FXML loading.
     */
    @FXML
    public void initialize()
    {
        this.colShelterId.setCellValueFactory(data ->
            new SimpleStringProperty(
                String.format("SH-%03d",
                    data.getValue().getShelterId())));

        this.colShelterName.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getShelterName()));

        this.colShelterCity.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getCity()));

        this.colCapacity.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue().getCapacity())
                .asObject());

        this.colOccupancy.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue().getCurrentOccupancy())
                .asObject());

        this.colAvailableSpace
            .setCellValueFactory(data ->
                new SimpleIntegerProperty(
                    data.getValue()
                        .getAvailableSpace())
                    .asObject());

        this.colShelterStatus
            .setCellValueFactory(data ->
                new SimpleStringProperty(
                    data.getValue().getStatus()
                        .getDisplayName()));

        this.occupancySpinner.setValueFactory(
            new SpinnerValueFactory
                .IntegerSpinnerValueFactory(
                    0, 100000, 0, 10));
        this.occupancySpinner.setEditable(true);

        this.capacitySpinner.setValueFactory(
            new SpinnerValueFactory
                .IntegerSpinnerValueFactory(
                    1, 100000, 100, 50));
        this.capacitySpinner.setEditable(true);

        // Preload the occupancy spinner from the
        // selected row
        this.shelterTable.getSelectionModel()
            .selectedItemProperty()
            .addListener((obs, oldVal, newVal) ->
        {
            if (newVal != null)
            {
                this.occupancySpinner
                    .getValueFactory()
                    .setValue(newVal
                        .getCurrentOccupancy());
            } // end if
        });
    } // end method initialize

    /**
     * Refreshes the shelter table with current data
     * from the server.
     */
    public void refreshData()
    {
        if (this.model == null)
        {
            return;
        } // end if

        List<Shelter> shelters
            = this.model.getAllShelters();
        this.shelterTable.setItems(
            FXCollections.observableArrayList(
                shelters));
        this.shelterMessageLabel.setText(
            shelters.size()
                + " shelter(s) registered.");
    } // end method refreshData

    /**
     * Handles the add shelter button click. Validates
     * the form and registers the shelter on the
     * server.
     */
    @FXML
    private void handleAddShelter()
    {
        String name
            = this.nameField.getText().trim();
        String city
            = this.cityField.getText().trim();

        if (name.isEmpty() || city.isEmpty())
        {
            this.shelterMessageLabel.setText(
                "Please enter a shelter name and"
                    + " city.");
            return;
        } // end if

        Shelter shelter = new Shelter(name,
            this.addressField.getText().trim(), city,
            this.capacitySpinner.getValue());

        Response response
            = this.model.addShelter(shelter);
        this.shelterMessageLabel.setText(
            response.getMessage());

        if (response.isSuccess())
        {
            this.nameField.clear();
            this.addressField.clear();
            this.cityField.clear();
            refreshData();
        } // end if
    } // end method handleAddShelter

    /**
     * Handles the update occupancy button click for
     * the selected shelter.
     */
    @FXML
    private void handleUpdateOccupancy()
    {
        Shelter selected = getSelectedShelter();
        if (selected == null)
        {
            return;
        } // end if

        int occupancy
            = this.occupancySpinner.getValue();
        ShelterStatus status
            = (selected.getStatus()
                == ShelterStatus.CLOSED)
            ? ShelterStatus.CLOSED
            : (occupancy >= selected.getCapacity())
                ? ShelterStatus.FULL
                : ShelterStatus.OPEN;

        Response response = this.model.updateShelter(
            selected.getShelterId(),
            Math.min(occupancy,
                selected.getCapacity()),
            status);
        this.shelterMessageLabel.setText(
            response.getMessage());
        refreshData();
    } // end method handleUpdateOccupancy

    /**
     * Handles the close shelter button click for the
     * selected shelter.
     */
    @FXML
    private void handleCloseShelter()
    {
        Shelter selected = getSelectedShelter();
        if (selected == null)
        {
            return;
        } // end if

        Response response = this.model.updateShelter(
            selected.getShelterId(),
            selected.getCurrentOccupancy(),
            ShelterStatus.CLOSED);
        this.shelterMessageLabel.setText(
            response.getMessage());
        refreshData();
    } // end method handleCloseShelter

    /**
     * Handles the reopen shelter button click for the
     * selected shelter.
     */
    @FXML
    private void handleReopenShelter()
    {
        Shelter selected = getSelectedShelter();
        if (selected == null)
        {
            return;
        } // end if

        Response response = this.model.updateShelter(
            selected.getShelterId(),
            selected.getCurrentOccupancy(),
            ShelterStatus.OPEN);
        this.shelterMessageLabel.setText(
            response.getMessage());
        refreshData();
    } // end method handleReopenShelter

    /**
     * Returns the selected shelter or shows a hint
     * when nothing is selected.
     *
     * @return the selected Shelter or null
     */
    private Shelter getSelectedShelter()
    {
        Shelter selected
            = this.shelterTable.getSelectionModel()
                .getSelectedItem();

        if (selected == null)
        {
            this.shelterMessageLabel.setText(
                "Please select a shelter first.");
        } // end if

        return selected;
    } // end method getSelectedShelter

} // end class ShelterController
