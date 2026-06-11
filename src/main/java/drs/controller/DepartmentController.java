package drs.controller;

import drs.client.DRSClient;
import drs.model.Department;
import drs.model.DepartmentType;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Controller for the Department Coordination panel.
 * Displays all departments with their contact details
 * and active assignments.
 */
public class DepartmentController
{
    // Instance variables

    @FXML
    private TableView<Department> departmentTable;

    @FXML
    private TableColumn<Department, String> colDeptName;

    @FXML
    private TableColumn<Department, String> colContact;

    @FXML
    private TableColumn<Department, String> colPhone;

    @FXML
    private TableColumn<Department, String> colEmail;

    @FXML
    private TableColumn<Department, Integer>
        colAssignments;

    @FXML
    private TableColumn<Department, String>
        colAvailable;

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
     * Initialises table column bindings. Called
     * automatically by JavaFX after FXML loading.
     */
    @FXML
    public void initialize()
    {
        this.colDeptName.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue().getType()
                    .getDisplayName()));

        this.colContact.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()
                    .getContactPerson()));

        this.colPhone.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()
                    .getContactPhone()));

        this.colEmail.setCellValueFactory(data ->
            new SimpleStringProperty(
                data.getValue()
                    .getContactEmail()));

        this.colAssignments
            .setCellValueFactory(data ->
                new SimpleIntegerProperty(
                    data.getValue()
                        .getActiveAssignments())
                    .asObject());

        this.colAvailable
            .setCellValueFactory(data ->
                new SimpleStringProperty(
                    data.getValue().isAvailable()
                        ? "Yes" : "No"));
    } // end method initialize

    /**
     * Refreshes the department table with current
     * data from the model.
     */
    public void refreshData()
    {
        if (this.model == null)
        {
            return;
        } // end if

        Map<DepartmentType, Department> departments
            = this.model.getAllDepartments();
        List<Department> deptList
            = new ArrayList<>(departments.values());

        this.departmentTable.setItems(
            FXCollections.observableArrayList(
                deptList));
    } // end method refreshData

} // end class DepartmentController