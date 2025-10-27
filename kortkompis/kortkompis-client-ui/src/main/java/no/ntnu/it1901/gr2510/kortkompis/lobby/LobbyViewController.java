package no.ntnu.it1901.gr2510.kortkompis.lobby;

import java.io.IOException;


import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.controllers.ClientAppMainController;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

/**
 * Controller class for the lobby view.
 */
public class LobbyViewController {
    /**
     * The logged in user.
     */
    private UserData user;

    /**
     * ListView component that displays the available game lobbies.
     */
    @FXML
    private ListView<String> lobbyList;

    /**
     * Button that allows the user to create a new game lobby.
     */
    @FXML
    private Button createLobbyButton;

    /**
     * Button that allows the user to join a game lobby.
     */
    @FXML
    private Button joinGameButton;

    /**
     * <code>FXML</code> button the user can click to go back to main page.
     */
    @FXML private Button backButton;

    /**
     * Initializes the lobby view controller.
     * @param user the <code>UserData</code> of the logged in user
     */
    public void initialize(final UserData user) {
        this.user = user;

        // Fake data intil videre.
        lobbyList.setItems(FXCollections.observableArrayList(
                "Lobby #1 - 2/4 players",
                "Lobby #2 - 1/4 players",
                "Lobby #3 - 3/4 players"
        ));

        lobbyList.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                joinGameButton.setDisable(newValue == null);
            }
        );
    }

    /**
     * Switches scene to the game lobby scene of the lobby.
     * @param user the user that is joining or creating the lobby
     * @param lobbyID the lobby ID of the lobby
     * @throws IOException if an error occurs when loading the fxml file
     * of the game lobby scene
     */
    private void goToGameView(final UserData user,
            final String lobbyID)
    throws IOException {
        Stage stage = (Stage) joinGameButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("GameLobbyView.fxml"));
        Parent root = loader.load();
        GameLobbyViewController controller = loader.getController();
        controller.initialize(user, lobbyID);
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Game " + lobbyID);
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Handles when a user activates the button for creating a new lobby.
     * Switches scene to the game lobby scene of the new lobby.
     * @param e the <code>ActionEvent</code> relating to the button interaction
     * @throws IOException if an error occurs when loading the fxml file
     * of the game lobby scene
     */
    @FXML
    private void createNewLobby(final ActionEvent e) throws IOException {
        goToGameView(user, null);
    }

    /**
     * Handles when a user activates the button for joining a lobby.
     * Switches scene to the game lobby scene of the lobby.
     * @param e the <code>ActionEvent</code> relating to the button interaction
     * @throws IOException if an error occurs when loading the fxml file
     * of the game lobby scene
     */
    @FXML
    private void joinGame(final ActionEvent e) throws IOException {
        String selectedLobby = lobbyList.getSelectionModel().getSelectedItem();

        if (selectedLobby != null) {
            goToGameView(user, selectedLobby);
        } else {
            System.out.println("No lobby selected!");
        }
    }

    /**
     * Switches scene to the kortkompis scene.
     * @throws IOException if an error occurs when loading the fxml file
     * of the kortkompis scene
     */
    private void goBack() throws IOException {
        Stage stage = (Stage) backButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("../controllers/ClientAppMain.fxml"));
        Parent root = loader.load();
        ClientAppMainController controller = loader.getController();
        controller.setUser(user);
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Kortkompis");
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
     * @see LobbyViewControllerController#goBack
     */
    @FXML
    private void handleBack(final ActionEvent event) throws IOException {
        goBack();
    }
}
