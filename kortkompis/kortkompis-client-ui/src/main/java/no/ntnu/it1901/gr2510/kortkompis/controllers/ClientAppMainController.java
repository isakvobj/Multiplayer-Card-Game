package no.ntnu.it1901.gr2510.kortkompis.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.lobby.LobbyViewController;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

public final class ClientAppMainController {

    /**
     * The logged in user.
     */
    private UserData user;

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
     * Updates info about the logged in user.
     * Sets the welcome message and the username shown based on
     * the logged in user.
     * @param user the <code>UserData</code> of the logged in user
     * @see UserData
     */
    public void setUser(final UserData user) {
        this.user = user;
        welcomeMessage.setText("Welcome " + this.user.getUsername() + "!");
        loggedInAs.setText("Logged in as " + this.user.getUsername());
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
            getClass().getResource("../lobby/LobbyView.fxml"));
        Parent root = loader.load();
        LobbyViewController controller = loader.getController();
        controller.initialize(user);
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Active lobbies");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

}
