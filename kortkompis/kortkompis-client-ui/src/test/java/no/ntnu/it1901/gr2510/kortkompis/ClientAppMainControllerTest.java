package no.ntnu.it1901.gr2510.kortkompis;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.base.NodeMatchers;
import org.testfx.matcher.base.WindowMatchers;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class ClientAppMainControllerTest extends ApplicationTest {

    static {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
        System.setProperty("monocle.platform", "Headless");
        System.setProperty("glass.platform", "Monocle");
    }

    /**
     * Initializes the JavaFX stage for testing.
     */
    @Override
    public void start(final Stage stage)
        throws IOException, NoSuchFieldException, IllegalAccessException {

        ClientHandler handler = mock(ClientHandler.class);
        when(handler.getUsername()).thenReturn("Isak");

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppMainTest.fxml"));
        loader.setController(new ClientAppMainController(handler));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Kortkompis");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    /**
     * Tests that setting a logged-in user updates the welcome message
     * and the "logged in as" label correctly.
     */
    @Test
    void testSignInMessage() {
        verifyThat("#loggedInAs", hasText("Logged in as Isak"));
        verifyThat("#welcomeMessage", hasText("Welcome Isak!"));
    }

    /**
     * Tests that clicking the logout link switches the scene back to
     * the login window.
     */
    @Test
    void testLogOut() {
        clickOn("#logOut");
        verifyThat(window("Login"), WindowMatchers.isShowing());
    }

    @Test
    void testGoToLobbies() {
        clickOn("#lobbyButton");
        verifyThat(window("Active lobbies"), WindowMatchers.isShowing());
    }

    /**
     * Tests that all UI components are initialized correctly.
     */
    @Test
    void testUIInitialized() {
        verifyThat("#loggedInAs", NodeMatchers.isNotNull());
        verifyThat("#loggedInAs", NodeMatchers.isVisible());

        verifyThat("#welcomeMessage", NodeMatchers.isNotNull());
        verifyThat("#welcomeMessage", NodeMatchers.isVisible());

        verifyThat("#logOut", NodeMatchers.isNotNull());
        verifyThat("#logOut", NodeMatchers.isVisible());
        verifyThat("#logOut", NodeMatchers.isEnabled());

        verifyThat("#lobbyButton", NodeMatchers.isNotNull());
        verifyThat("#lobbyButton", NodeMatchers.isVisible());
        verifyThat("#lobbyButton", NodeMatchers.isEnabled());
    }
}
