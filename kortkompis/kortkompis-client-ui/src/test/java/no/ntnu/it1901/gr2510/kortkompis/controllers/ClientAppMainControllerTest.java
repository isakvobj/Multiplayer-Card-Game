package no.ntnu.it1901.gr2510.kortkompis.controllers;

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
import org.testfx.matcher.control.LabeledMatchers;
import org.testfx.util.WaitForAsyncUtils;

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class ClientAppMainControllerTest extends ApplicationTest {

    /**
     * The controller used by and tested by
     * this application test.
     */
    private ClientAppMainController controller;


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
    public void start(final Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppMain.fxml"));
        Parent root = loader.load();
        controller = loader.getController();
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
        Platform.runLater(
            () -> controller.setUser(new UserData("Isak", "1234")));
        WaitForAsyncUtils.waitForFxEvents();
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

    /**
     * Tests that all UI components are initialized correctly.
     */
    @Test
    void testUIInitialized() {
        verifyThat("#loggedInAs", NodeMatchers.isNotNull());
        verifyThat("#loggedInAs", NodeMatchers.isVisible());
        verifyThat("#loggedInAs", LabeledMatchers.hasText(""));

        verifyThat("#welcomeMessage", NodeMatchers.isNotNull());
        verifyThat("#welcomeMessage", NodeMatchers.isVisible());
        verifyThat("#welcomeMessage", LabeledMatchers.hasText(""));

        verifyThat("#logOut", NodeMatchers.isNotNull());
        verifyThat("#logOut", NodeMatchers.isVisible());
        verifyThat("#logOut", NodeMatchers.isEnabled());
    }
}
