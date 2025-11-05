package no.ntnu.it1901.gr2510.kortkompis.auth;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppMainController;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;


public class ClientAppLoginController {

    /**
     * <code>FXML</code> field where the user can enter their username.
     */
    @FXML
    private TextField usernameField;

    /**
     * <code>FXML</code> field where the user can enter their password.
     */
    @FXML
    private PasswordField passwordField;

    /**
     * <code>FXML</code> label where the error message of failed logins
     * is written.
     */
    @FXML
    private Label errorText;

    /**
     * <code>FXML</code> button the user can click to log in.
     */
    @FXML
    private Button loginButton;

    /**
     * <code>FXML</code> link the user can click to register new users.
     */
    @FXML
    private Hyperlink registerLink;

    /**
     * The login handler the controller uses.
     */
    private LoginHandler handler;


    /**
     * An empty constructor that initializes the login handler of the
     * controller to the login controller of the current context.
     */
    public ClientAppLoginController() {
        handler = ClientAppContext.getInstance().getLoginHandler();
    }

    /**
     * An constructor that initializes the login handler of the
     * controller to the given login handler.
     * @param loginHandler the <code>LoginHandler</code> the
     * controller should use for its methods
     * @see LoginHandler
     */
    public ClientAppLoginController(final LoginHandler loginHandler) {
        handler = loginHandler;
    }

    /**
     * Handles when a user activates the button for login.
     * Switches scene to the main scene if the login is valid.
     * If the login is invalid shows text describing the reason for it
     * being invalid.
     * @param event the <code>ActionEvent</code> relating to the
     * button interaction
     * @throws IOException if an error occurs when getting user data
     * from the <code>LoginHandler</code>
     * object of the current context or when loading the fxml file of
     * the main scene
     * @see LoginHandler
     */
    @FXML
    private void handleLogin(final ActionEvent event) throws IOException {
        try {
            UserData user = handler.login(
                usernameField.getText(), passwordField.getText());
            Stage stage = (Stage) loginButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("../ClientAppMain.fxml"));
            Parent root = loader.load();
            ClientAppMainController controller = loader.getController();
            controller.setUser(user);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Kortkompis");
            stage.sizeToScene();
            stage.show();
            stage.centerOnScreen();
        } catch (IllegalArgumentException e) {
            errorText.setText(e.getMessage());
        }
    }

    /**
     * Handles when a user activates the button for registering a new user.
     * Switches scene to the register new user scene.
     * @param event the <code>ActionEvent</code> relating to the
     * button interaction
     * @throws IOException if an error occurs when loading the fxml file
     * of the user registration scene
     */
    @FXML
    private void handleRegister(final ActionEvent event) throws IOException {
        Stage stage = (Stage) registerLink.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppRegister.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Register new user");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }
}
