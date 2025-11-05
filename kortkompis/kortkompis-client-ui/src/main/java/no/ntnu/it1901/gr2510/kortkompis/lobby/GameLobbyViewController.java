package no.ntnu.it1901.gr2510.kortkompis.lobby;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.game.ClientGameController;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

public final class GameLobbyViewController {
    /**
     * The logged in user.
     */
    private UserData user;

    /**
     * The ID of the game.
     */
    private String gameID;

    /**
     * The host of the game.
     */
    private UserData host;

    /**
     * The users participating in the current game.
     */
    private ArrayList<UserData> members;

    /**
     * A ListView of the members of the game.
     */
    @FXML
    private ListView<String> memberList;

    /**
     * The button for starting the game.
     */
    @FXML
    private Button startGameButton;

    /**
     * The link for leaving game.
     */
    @FXML
    private Hyperlink leaveLink;

    /**
     * Initializes the fields of the game lobby controller.
     * @param user the <code>UserData</code> of the logged in user
     * @param gameID the <code>String</code> containing the gameID of the game
     */
    public void setFields(final UserData user, final String gameID) {
        this.user = user;
        if (gameID == null) {
            //  Create new game/Generate new ID
            //  Temporary:
            this.gameID = "123";
        } else {
            this.gameID = gameID;
        }
        host = user;  //Request from the Rest API.
            //Temporarily set to user.
        members = new ArrayList<>(Arrays.asList(user));
            //Request from the Rest API

        fillMemberList();
        if (user.equals(host)) {
            startGameButton.setDisable(false);
        }
    }

    /**
     * Fills the memberList with the members' usernames.
     */
    private void fillMemberList() {
        memberList.setItems(FXCollections.observableArrayList(
            members.stream().map(m -> m.getUsername()).toList()
        ));
    }

    /**
     * Handles when a user activates the button for starting the game.
     * Switches scene to the game scene.
     * @param e the <code>ActionEvent</code> relating to the button interaction
     * @throws IOException if an error occurs when loading the fxml file
     * of the game scene
     */
    @FXML
    public void startGame(final ActionEvent e) throws IOException {
        Stage stage = (Stage) leaveLink.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("../game/ClientGame.fxml"));
        Parent root = loader.load();
        ClientGameController controller = loader.getController();
        controller.setFields(user, gameID);
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Shithead");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Switches scene to the game lobbies scene.
     * @throws IOException if an error occurs when loading the fxml file
     * of the game lobbies scene
     */
    private void goBack() throws IOException {
        Stage stage = (Stage) leaveLink.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("LobbyView.fxml"));
        Parent root = loader.load();
        LobbyViewController controller = loader.getController();
        controller.setUser(user);
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Active lobbies");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Handles when a user activates the button for going back.
     * Calls the <code>goBack</code> method to return to the login scene.
     * @param event the <code>ActionEvent</code> relating to the
     * button interaction
     * @throws IOException if the <code>goBack</code> method encounters
     * an error when loading the fxml file of the main app scene
     * @see GameLobbyViewController#goBack
     */
    @FXML
    private void handleLeave(final ActionEvent event) throws IOException {
        // Send request to server removing user from game
        goBack();
    }
}
