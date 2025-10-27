package no.ntnu.it1901.gr2510.kortkompis.lobby;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.base.NodeMatchers.isEnabled;
import static org.testfx.matcher.control.ListViewMatchers.hasItems;


import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.base.WindowMatchers;
import org.testfx.util.WaitForAsyncUtils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class GameLobbyViewControllerTest extends ApplicationTest {

    /**
     * The game lobby view controller for the test.
     */
    private GameLobbyViewController controller;
    /**
     * The ListView of the members of the test game.
     */
    private ListView<String> memberList;
    /**
     * The start game button of the test app.
     */
    private Button startGameButton;
    /**
     * The leave link of the test app.
     */
    private Hyperlink leaveLink;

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
        // Create test gameID
        String testGameID = "123";

        // Load test FXML
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("GameLobbyViewTest.fxml"));

        // Create and configure controller.
        controller = new GameLobbyViewController();
        loader.setController(controller);

        Scene scene = new Scene(loader.load());
        stage.setTitle("Lobby Test");
        stage.setScene(scene);
        stage.show();

        // Initialize controller after UI is loaded.
        WaitForAsyncUtils.waitForFxEvents();
        controller.initialize(testUser, testGameID);

        // Fetch referances for controller.
        memberList = (ListView<String>) scene.lookup("#memberList");
        startGameButton = (Button) scene.lookup("#startGameButton");
        leaveLink = (Hyperlink) scene.lookup("#leaveLink");

    }

    /**
     * Tests that members loads and that join button starts as
     * activated (If the user is the host).
     */
    @Test
    public void testInitialize_populatesMemberListAndEnablesJoinButton() {
        verifyThat(memberList, hasItems(1)); // 1 test member
        verifyThat(startGameButton, isEnabled());
    }

    /**
     * Test that startGameButton does not throw.
     */
    @Test
    public void testStartGameButtonActionDoesNotThrow() {
        assertDoesNotThrow(() ->
            interact(() -> startGameButton.fire())
        );
    }

    /**
     * Tests that leaveLink does not throw.
     */
    @Test
    public void testLeaveGameDoesNotThrow() {
        interact(() -> {
            leaveLink.fire();
            verifyThat(window("Active lobbies"), WindowMatchers.isShowing());
        });
        assertTrue(true);
    }
}
