package no.ntnu.it1901.gr2510.kortkompis.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;
import no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler;


public class ClientAppRegisterController {

    /**
     * <code>FXML</code> field where the user can enter their username.
     */
    @FXML private TextField usernameField;

    /**
     * <code>FXML</code> field where the user can enter their password.
     */
    @FXML private PasswordField passwordField;

    /**
     * <code>FXML</code> field where the user can confirm their password.
     */
    @FXML private PasswordField confirmPasswordField;

    /**
     * <code>FXML</code> label where the error message
     * of failed logins is written.
     */
    @FXML private Label errorText;

    /**
     * <code>FXML</code> button the user can click to register new users.
     */
    @FXML private Button registerUserButton;

    /**
     * <code>FXML</code> button the user can click to go back to login.
     */
    @FXML private Button backButton;

    /**
     * The login handler the controller uses.
     */
    private LoginHandler handler;

    /**
     * An empty constructor that initializes the login handler of the
     * controller to the login controller of the current context.
     */
    public ClientAppRegisterController() {
        handler = ClientAppContext.getInstance().getLoginHandler();
    }

    /**
     * An constructor that initializes the login handler of the
     * controller to the given login handler.
     * @param loginHandler the <code>LoginHandler</code> the
     * controller should use for its methods
     * @see LoginHandler
     */
    public ClientAppRegisterController(final LoginHandler loginHandler) {
        handler = loginHandler;
    }

    /**
     * Switches scene to the login scene.
     * @throws IOException if an error occurs when loading the fxml file
     * of the user login scene
     */
    private void goBack() throws IOException {
        Stage stage = (Stage) backButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppLogin.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Handles when a user activates the button for registering a new user.
     * Switches scene to the login scene if the register is valid.
     * If the register is invalid shows text describing the reason for
     * it being invalid.
     * @param event the <code>ActionEvent</code> relating to the
     * button interaction
     * @throws IOException if the <code>goBack</code> method encounters an
     * error when loading the fxml file of the user login scene or an error
     * occurs when getting user data from the <code>LoginHandler</code>
     * object of the current context
     * @see ClientAppRegisterController#goBack
     * @see LoginHandler
     */
    @FXML
    private void handleRegisterUser(
            final ActionEvent event) throws IOException {
        try {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            handler.newUser(username, password, confirmPassword);
            goBack();
        } catch (IllegalArgumentException e) {
            errorText.setText(e.getMessage());
        }
    }

    /**
     * Handles when a user activates the button for going back.
     * Calls the <code>goBack</code> method to return to the login scene.
     * @param event the <code>ActionEvent</code> relating to the
     * button interaction
     * @throws IOException if the <code>goBack</code> method encounters
     * an error when loading the fxml file of the user login scene
     * @see ClientAppRegisterController#goBack
     */
    @FXML
    private void handleBack(final ActionEvent event) throws IOException {
        goBack();
    }
}
