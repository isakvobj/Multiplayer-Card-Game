package no.ntnu.it1901.gr2510.kortkompis.lobby;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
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
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;
import no.ntnu.it1901.gr2510.kortkompis.ClientHandler;

public final class GameLobbyViewController {

    /**
     * The client handler used to do API calls.
     */
    private final ClientHandler clientHandler;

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
     * Construct a ClientAppMainController using the
     * ClientHandler from ClientAppContext.
     */
    public GameLobbyViewController() {
        this(ClientAppContext.getInstance().getClientHandler());
    }

    /**
     * Construct a ClientAppMainController with the given client handler.
     * @param clientHandler the client handler
     */
    @SuppressFBWarnings({"EI_EXPOSE_REP"}) // This is intentional
    public GameLobbyViewController(final ClientHandler clientHandler) {
        this.clientHandler = clientHandler;
    }

    /**
     * Initializes the fields of the game lobby controller.
     */
    public void initialize() {
        String username = clientHandler.getUsername();

        // todo: request from API
        String host = username;
        List<String> members = new ArrayList<>(Arrays.asList(host));

        fillMemberList(host, members);
        // todo: check if username == host
        startGameButton.setDisable(false);
    }

    /**
     * Fills the memberList with the members' usernames.
     * @param host the host of the lobby
     * @param members list of the members of the lobby
     */
    private void fillMemberList(final String host, final List<String> members) {
        memberList.setItems(FXCollections.observableArrayList(members));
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
