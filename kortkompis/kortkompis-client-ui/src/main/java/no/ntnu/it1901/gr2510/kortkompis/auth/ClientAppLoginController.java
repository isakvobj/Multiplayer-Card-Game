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
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.AppExecutor;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;
import no.ntnu.it1901.gr2510.kortkompis.ClientHandler;
import no.ntnu.it1901.gr2510.kortkompis.ProblemResponseException;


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
     * The client handler the controller uses.
     */
    private ClientHandler handler;


    /**
     * An empty constructor that initializes the client handler of the
     * controller to the login controller of the current context.
     */
    public ClientAppLoginController() {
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
    public ClientAppLoginController(final ClientHandler clientHandler) {
        this.handler = clientHandler;
    }

    /**
     * Handles when a user activates the button for login.
     * Switches scene to the main scene if the login is valid.
     * If the login is invalid shows text describing the reason for it
     * being invalid.
     * @param event the <code>ActionEvent</code> relating to the
     * button interaction
     * @throws IOException if an error occurs when getting user data
     * from the <code>ClientHandler</code>
     * object of the current context or when loading the fxml file of
     * the main scene
     * @see ClientHandler
     */
    @FXML
    private void handleLogin(final ActionEvent event) {
        final String username = usernameField.getText();
        final String password = passwordField.getText();

        loginButton.setDisable(true);
        errorText.setText("");

        CompletableFuture.supplyAsync(() -> {
            try {
                handler.login(username, password);
            } catch (IOException | ProblemResponseException ex) {
                Platform.runLater(() -> errorText.setText(ex.getMessage()));
                return false;
            }
            return true;
        }, AppExecutor.IO).thenAccept(success -> {
            if (success) {
                Platform.runLater(() -> {
                    try {
                        switchToMainPage();
                    } catch (IOException ex) {
                        Platform.runLater(
                            () -> errorText.setText(ex.getMessage()));
                    }
                });
            }
        }).whenComplete((ok, ex) -> {
            Platform.runLater(() -> loginButton.setDisable(false));
        });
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

    private void switchToMainPage() throws IOException {
        Stage stage = (Stage) loginButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("../ClientAppMain.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Kortkompis");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }
}
