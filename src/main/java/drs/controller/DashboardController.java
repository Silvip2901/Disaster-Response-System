package drs.controller;

import drs.client.DRSClient;
import drs.model.DisasterReport;
import drs.model.DisasterType;
import drs.model.ReportStatus;
import drs.model.SeverityLevel;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for the Dashboard panel. Displays system
 * overview statistics, recent prioritised reports, and
 * interactive charts (Creative Feature 1).
 */
public class DashboardController
{
    // Instance variables

    @FXML
    private Label totalLabel;

    @FXML
    private Label activeLabel;

    @FXML
    private Label criticalLabel;

    @FXML
    private Label teamsLabel;

    @FXML
    private TableView<DisasterReport> recentTable;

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
    private TableColumn<DisasterReport, Integer>
        colPriority;

    @FXML
    private PieChart disasterPieChart;

    @FXML
    private BarChart<String, Number> severityBarChart;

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

        this.colPriority.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                data.getValue()
                    .calculatePriorityScore())
                .asObject());
    } // end method initialize

    /**
     * Refreshes all dashboard data including
     * statistics, table, and charts. The report list
     * is fetched from the server once and reused for
     * the statistics and charts.
     */
    public void refreshData()
    {
        if (this.model == null)
        {
            return;
        } // end if

        List<DisasterReport> prioritised
            = this.model.getPrioritisedReports();

        // Update stat cards
        this.totalLabel.setText(
            String.valueOf(prioritised.size()));
        this.activeLabel.setText(String.valueOf(
            prioritised.stream()
                .filter(r -> r.getStatus()
                    != ReportStatus.RESOLVED
                    && r.getStatus()
                        != ReportStatus.CLOSED)
                .count()));
        this.criticalLabel.setText(String.valueOf(
            prioritised.stream()
                .filter(r -> r.getSeverityLevel()
                    == SeverityLevel.CRITICAL)
                .count()));
        this.teamsLabel.setText(
            String.valueOf(
                this.model.getAllResponseTeams()
                    .size()));

        // Update table
        this.recentTable.setItems(
            FXCollections.observableArrayList(
                prioritised));

        // Update charts
        updatePieChart(prioritised);
        updateBarChart(prioritised);
    } // end method refreshData

    /**
     * Updates the disaster type distribution pie
     * chart from the given report list.
     *
     * @param reports the reports to chart
     */
    private void updatePieChart(
        List<DisasterReport> reports)
    {
        ObservableList<PieChart.Data> pieData
            = FXCollections.observableArrayList();

        Map<DisasterType, Long> countByType
            = reports.stream().collect(
                Collectors.groupingBy(
                    DisasterReport::getDisasterType,
                    Collectors.counting()));

        for (Map.Entry<DisasterType, Long> entry
            : countByType.entrySet())
        {
            pieData.add(new PieChart.Data(
                entry.getKey().getDisplayName(),
                entry.getValue()));
        } // end for

        this.disasterPieChart.setData(pieData);
        this.disasterPieChart.setTitle(
            "Reports by Disaster Type");
    } // end method updatePieChart

    /**
     * Updates the severity distribution bar chart
     * from the given report list.
     *
     * @param reports the reports to chart
     */
    private void updateBarChart(
        List<DisasterReport> reports)
    {
        this.severityBarChart.getData().clear();

        XYChart.Series<String, Number> series
            = new XYChart.Series<>();
        series.setName("Report Count");

        Map<SeverityLevel, Long> countBySeverity
            = reports.stream().collect(
                Collectors.groupingBy(
                    DisasterReport::getSeverityLevel,
                    Collectors.counting()));

        for (SeverityLevel level
            : SeverityLevel.values())
        {
            long count = countBySeverity
                .getOrDefault(level, 0L);
            series.getData().add(
                new XYChart.Data<>(
                    level.getDisplayName(), count));
        } // end for

        this.severityBarChart.getData().add(series);
        this.severityBarChart.setTitle(
            "Reports by Severity Level");
    } // end method updateBarChart

} // end class DashboardController