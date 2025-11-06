package no.ntnu.it1901.gr2510.kortkompis;

import java.io.IOException;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public final class ClientAppMainController {

    /**
     * The client handler used to do API calls.
     */
    private final ClientHandler clientHandler;

    /**
     * <code>FXML</code> label where the welcome message to the user is written.
     */
    @FXML private Label welcomeMessage;

    /**
     * <code>FXML</code> label where the username of the logged in
     * user is written.
     */
    @FXML private Label loggedInAs;

    /**
     * <code>FXML</code> link the user can click to log out.
     */
    @FXML private Hyperlink logOut;

    /**
     * <code>FXML</code> button that navigates to the lobby list view
     * when clicked.
     */
    @FXML private Button lobbyButton;

    /**
     * Construct a ClientAppMainController using the
     * ClientHandler from ClientAppContext.
     */
    public ClientAppMainController() {
        this(ClientAppContext.getInstance().getClientHandler());
    }

    /**
     * Construct a ClientAppMainController with the given client handler.
     * @param clientHandler the client handler
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public ClientAppMainController(final ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }

    /**
     * Sets the welcome message and the username shown based on
     * the username.
     */
    @FXML
    private void initialize() {
        String username = clientHandler.getUsername();
        welcomeMessage.setText("Welcome " + username + "!");
        loggedInAs.setText("Logged in as " + username);
    }

    /**
     * Handles when a user activates the button for logout.
     * Switches scene to the login scene.
     * @param e the <code>ActionEvent</code> relating to the button interaction
     * @throws IOException if an error occurs when loading the fxml file
     * of the user login scene
     */
    @FXML
    private void handleLogOut(final ActionEvent e) throws IOException {
        Stage stage = (Stage) logOut.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("auth/ClientAppLogin.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Handles navigation to the lobby list view.
     * Loads the lobby view FXML file and switches the current scene
     * to display available game lobbies.
     * @param e the <code>ActionEvent</code> relating to the button interaction
     * @throws IOException if an error occurs when loading the lobby
     * view FXML file
     */
    @FXML
    private void goToLobbies(final ActionEvent e) throws IOException {
        Stage stage = (Stage) logOut.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("lobby/LobbyView.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Active lobbies");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

}
