package drs.controller;

import drs.client.DRSClient;
import drs.common.Response;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;

import java.util.List;

/**
 * Controller for the Audit Log panel (Creative
 * Feature 2). Displays a timestamped log of all
 * system actions with category-based filtering.
 */
public class AuditLogController
{
    // Instance variables

    @FXML
    private ListView<String> auditListView;

    @FXML
    private ComboBox<String> filterCombo;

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
     * Initialises the filter combo box with category
     * options. Called automatically by JavaFX after
     * FXML loading.
     */
    @FXML
    public void initialize()
    {
        this.filterCombo.getItems().addAll(
            "ALL", "AUTH", "REPORT", "ASSESS",
            "COORD", "SHELTER", "RESOURCE",
            "SYSTEM");
        this.filterCombo.getSelectionModel()
            .selectFirst();
    } // end method initialize

    /**
     * Refreshes the audit log list view with current
     * log entries, applying the selected filter.
     */
    public void refreshData()
    {
        if (this.model == null)
        {
            return;
        } // end if

        String filter
            = this.filterCombo.getValue();
        List<String> entries;

        if (filter == null || filter.equals("ALL"))
        {
            entries = this.model.getAuditLog();
        } // end if
        else
        {
            entries = this.model
                .getAuditLogByCategory(filter);
        } // end else

        this.auditListView.setItems(
            FXCollections.observableArrayList(
                entries));
    } // end method refreshData

    /**
     * Handles the filter button click to apply
     * category filtering.
     */
    @FXML
    private void handleFilter()
    {
        refreshData();
    } // end method handleFilter

    /**
     * Handles the clear log button click. Only an
     * administrator is allowed to clear the log; the
     * server enforces this access right.
     */
    @FXML
    private void handleClearLog()
    {
        if (this.model != null)
        {
            Response response
                = this.model.clearAuditLog();

            if (!response.isSuccess())
            {
                this.auditListView.setItems(
                    FXCollections.observableArrayList(
                        response.getMessage()));
                return;
            } // end if

            refreshData();
        } // end if
    } // end method handleClearLog

} // end class AuditLogController