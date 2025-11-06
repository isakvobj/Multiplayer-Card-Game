package no.ntnu.it1901.gr2510.kortkompis.auth;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javafx.application.Platform;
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
import no.ntnu.it1901.gr2510.kortkompis.AppExecutor;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;
import no.ntnu.it1901.gr2510.kortkompis.ClientHandler;
import no.ntnu.it1901.gr2510.kortkompis.ProblemResponseException;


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
     * The client handler the controller uses.
     */
    private final ClientHandler handler;

    /**
     * An empty constructor that initializes the client handler of the
     * controller to the login controller of the current context.
     */
    public ClientAppRegisterController() {
        handler = ClientAppContext.getInstance().getClientHandler();
    }

    /**
     * An constructor that initializes the client handler of the
     * controller to the given client handler.
     * @param clientHandler the <code>ClientHandler</code> the
     * controller should use for its methods
     * @see ClientHandler
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public ClientAppRegisterController(final ClientHandler clientHandler) {
        this.handler = clientHandler;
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
     * occurs when getting user data from the <code>ClientHandler</code>
     * object of the current context
     * @see ClientAppRegisterController#goBack
     * @see ClientHandler
     */
    @FXML
    private void handleRegisterUser(
            final ActionEvent event) throws IOException {
        final String username = usernameField.getText();
        final String password = passwordField.getText();
        final String confirmPassword = confirmPasswordField.getText();

        registerUserButton.setDisable(true);
        errorText.setText("");

        CompletableFuture.supplyAsync(() -> {
            try {
                handler.register(username, password, confirmPassword);
            } catch (IOException | ProblemResponseException ex) {
                Platform.runLater(() -> errorText.setText(ex.getMessage()));
                return false;
            }
            return true;
        }, AppExecutor.IO).thenAccept(success -> {
            if (success) {
                Platform.runLater(() -> {
                    try {
                        goBack();
                    } catch (IOException ex) {
                        Platform.runLater(
                            () -> errorText.setText(ex.getMessage()));
                    }
                });
            }
        }).whenComplete((ok, ex) -> {
            Platform.runLater(() -> registerUserButton.setDisable(false));
        });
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
