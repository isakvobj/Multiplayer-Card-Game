package no.ntnu.it1901.gr2510.kortkompis.lobby;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isDisabled;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.control.ListViewMatchers.hasItems;


import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.util.WaitForAsyncUtils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class LobbyViewControllerTest extends ApplicationTest {

    /**
     * The controller instance being tested.
     */
    private LobbyViewController controller;
    /**
     * The list view displaying available game lobbies.
     */
    private ListView<String> lobbyList;
    /**
     * The button for joining a selected game lobby.
     */
    private Button joinGameButton;
    /**
     * The button for creating a new game lobby.
     */
    private Button createLobbyButton;
    /**
     * The button for navigating back to the previous screen.
     */
    private Button backButton;

    /**
     * The number representing the number of test games.
     */
    private final int numTestGames = 3;

    static {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
    }

    /**
     * Initializes the JavaFX stage for testing.
     */
    @Override
    public void start(final Stage stage) throws IOException {
        // Create test user
        UserData testUser = new UserData("testuser", "Test User");

        // Load test FXML
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("LobbyViewTest.fxml"));

        // Create and configure controller.
        controller = new LobbyViewController();
        loader.setController(controller);

        Scene scene = new Scene(loader.load());
        stage.setTitle("Lobby Test");
        stage.setScene(scene);
        stage.show();

        // Initialize controller after UI is loaded.
        WaitForAsyncUtils.waitForFxEvents();
        controller.initialize(testUser);

        // Fetch referances for controller.
        lobbyList = (ListView<String>) scene.lookup("#lobbyList");
        joinGameButton = (Button) scene.lookup("#joinGameButton");
        createLobbyButton = (Button) scene.lookup("#createLobbyButton");

    }

    /**
     * Tests that lobbies loads and that join button starts as deactivated.
     */
    @Test
    public void testInitialize_populatesLobbyListAndDisablesJoinButton() {
        verifyThat(lobbyList, hasItems(numTestGames)); // tre fake lobbier
        verifyThat(joinGameButton, isDisabled());
    }

    /**
     * Test that join-button activates when a lobby is chosen.
     */
    @Test
    public void testJoinButtonEnablesOnSelection() {
        interact(() -> lobbyList.getSelectionModel().select(0));
        WaitForAsyncUtils.waitForFxEvents();

        verifyThat(joinGameButton, isEnabled());
    }


    /**
     * Test that createLobbyButton does not throw.
     */
    @Test
    public void testCreateLobbyButtonActionDoesNotThrow() {
        assertDoesNotThrow(() ->
            interact(() -> createLobbyButton.fire())
        );
    }

    /**
     * Tests that joinGameButton does not throw.
     */
    @Test
    public void testJoinGameActionWithSelectionDoesNotThrow() {
        interact(() -> {
            lobbyList.getSelectionModel().select(0);
            joinGameButton.fire();
        });
        assertTrue(true);
    }

    /**
     * Test that backButton does not throw.
     */
    @Test
    public void testBackButtonActionDoesNotThrow() {
        assertDoesNotThrow(() ->
            interact(() -> {
                Button backBtn = lookup("#backButton").query();
                backBtn.fire();
            })
        );
    }
}
