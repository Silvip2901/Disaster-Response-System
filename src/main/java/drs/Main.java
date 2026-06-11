package drs;

import drs.client.DRSClient;
import drs.controller.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Main entry point for the DRS-Enhanced client.
 * Connects to the multi-threaded server and displays
 * the login screen. Run drs.server.DRSServer before
 * starting this client.
 */
public class Main extends Application
{
    // Instance variables

    /** The client connection to the server. */
    private DRSClient client;

    // --- Other methods ---

    /**
     * Starts the JavaFX application by connecting to
     * the server and loading the login view.
     *
     * @param primaryStage the primary stage from JavaFX
     * @throws Exception if the FXML file cannot load
     */
    @Override
    public void start(Stage primaryStage)
        throws Exception
    {
        this.client = new DRSClient();

        try
        {
            this.client.connect(DRSClient.DEFAULT_HOST,
                DRSClient.DEFAULT_PORT);
        } // end try
        catch (Exception e)
        {
            Alert alert = new Alert(
                Alert.AlertType.ERROR);
            alert.setTitle("Connection Error");
            alert.setHeaderText(
                "Cannot reach the DRS server");
            alert.setContentText(
                "Start drs.server.DRSServer first,"
                    + " then run this client again.\n\n"
                    + e.getMessage());
            alert.showAndWait();
            return;
        } // end catch

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/drs/login.fxml"));
        Scene scene = new Scene(
            loader.load(), 900, 600);
        scene.getStylesheets().add(
            getClass().getResource("/drs/styles.css")
                .toExternalForm());

        LoginController loginController
            = loader.getController();
        loginController.setModel(this.client);

        primaryStage.setTitle(
            "DRS-Enhanced - Disaster Response System"
                + " Login");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(500);
        primaryStage.show();
    } // end method start

    /**
     * Disconnects from the server when the
     * application closes.
     */
    @Override
    public void stop()
    {
        if (this.client != null)
        {
            this.client.logout();
            this.client.disconnect();
        } // end if
    } // end method stop

    /**
     * Application entry point.
     *
     * @param args command line arguments
     */
    public static void main(String[] args)
    {
        launch(args);
    } // end method main

} // end class Main
