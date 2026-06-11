package drs.controller;
 
import drs.client.DRSClient;
import drs.model.User;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;

/**
 * Controller for the login screen. Handles user
 * authentication and transitions to the main
 * application view upon successful login.
 */
public class LoginController
{
    // Instance variables

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    private DRSClient model;

    // --- Mutators (setters) ---

    /**
     * Initialises the controller with the shared
     * client model.
     *
     * @param model the client connection to the server
     */
    public void setModel(DRSClient model)
    {
        this.model = model;
    } // end method setModel

    // --- Other methods ---

    /**
     * Handles the login button click event. Validates
     * credentials and transitions to the main view
     * on success.
     */
    @FXML
    private void handleLogin()
    {
        String username
            = this.usernameField.getText().trim();
        String password
            = this.passwordField.getText();

        if (username.isEmpty() || password.isEmpty())
        {
            this.messageLabel.setStyle(
                "-fx-text-fill: #f87171;");
            this.messageLabel.setText(
                "Please enter both username"
                    + " and password.");
            return;
        } // end if

        User user = this.model.authenticate(
            username, password);

        if (user != null)
        {
            this.messageLabel.setStyle(
                "-fx-text-fill: #4ade80;");
            this.messageLabel.setText(
                "Welcome, " + user.getFullName()
                    + "!");

            // Brief pause before transition
            PauseTransition pause
                = new PauseTransition(
                    Duration.millis(500));
            pause.setOnFinished(
                event -> loadMainView());
            pause.play();
        } // end if
        else
        {
            this.messageLabel.setStyle(
                "-fx-text-fill: #f87171;");
            this.messageLabel.setText(
                "Invalid credentials."
                    + " Please try again.");
            this.passwordField.clear();
        } // end else
    } // end method handleLogin

    /**
     * Handles the Enter key press on the username
     * field. Moves focus to the password field.
     */
    @FXML
    private void handleUsernameEnter()
    {
        this.passwordField.requestFocus();
    } // end method handleUsernameEnter

    /**
     * Loads the main application view and replaces
     * the login scene.
     */
    private void loadMainView()
    {
        try
        {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource(
                    "/drs/main.fxml"));
            Scene scene = new Scene(
                loader.load(), 1200, 800);
            scene.getStylesheets().add(
                getClass().getResource(
                    "/drs/styles.css")
                    .toExternalForm());

            MainController mainController
                = loader.getController();
            mainController.setModel(this.model);
            mainController.initialise();

            Stage stage = (Stage)
                this.usernameField.getScene()
                    .getWindow();
            stage.setScene(scene);
            stage.setTitle(
                "DRS - Disaster Response System v2.0");
        } // end try
        catch (IOException e)
        {
            this.messageLabel.setText(
                "Error loading main view: "
                    + e.getMessage());
            e.printStackTrace();
        } // end catch
    } // end method loadMainView

} // end class LoginController