package no.ntnu.it1901.gr2510.kortkompis;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.testfx.api.FxAssert.verifyThat;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.base.NodeMatchers;
import org.testfx.matcher.control.LabeledMatchers;
import org.testfx.matcher.control.TextInputControlMatchers;
import org.testfx.util.WaitForAsyncUtils;

import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

@ExtendWith(ApplicationExtension.class)
public final class ClientAppTest extends ApplicationTest {

    /**
     * The stage used in this application test.
     */
    private Stage testStage;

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
        testStage = stage;
        new ClientApp().start(stage);
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Tests that the stage is not null after initialization.
     */
    @Test
    void testStage() {
        assertNotNull(testStage);
    }

    /**
     * Tests that the stage has a scene after initialization.
     */
    @Test
    void testScene() {
        assertNotNull(testStage.getScene());
    }

    /**
     * Tests that the root of the scene is not null.
     */
    @Test
    void testSceneRoot() {
        assertNotNull(testStage.getScene().getRoot());
    }

    /**
     * Tests that the stage title is set to "Login".
     */
    @Test
    void testTitle() {
        assertEquals("Login", testStage.getTitle());
    }

    /**
     * Tests that the UI components are correctly initialized, visible,
     * and have the expected default state.
     */
    @Test
    void testUIInitialized() {
        assertTrue(testStage.getScene().getRoot() instanceof VBox);
        assertTrue(((VBox) testStage.getScene().getRoot()).getChildren()
            .stream().anyMatch(n -> n instanceof GridPane));

        verifyThat("Login to KortKompis", NodeMatchers.isVisible());
        verifyThat("Username:", NodeMatchers.isVisible());
        verifyThat("Password:", NodeMatchers.isVisible());

        verifyThat("#usernameField", NodeMatchers.isNotNull());
        verifyThat("#usernameField", NodeMatchers.isVisible());
        verifyThat("#usernameField", TextInputControlMatchers.hasText(""));

        verifyThat("#passwordField", NodeMatchers.isNotNull());
        verifyThat("#passwordField", NodeMatchers.isVisible());
        verifyThat("#passwordField", TextInputControlMatchers.hasText(""));

        verifyThat("#errorText", NodeMatchers.isNotNull());
        verifyThat("#errorText", NodeMatchers.isVisible());
        verifyThat("#errorText", LabeledMatchers.hasText(""));

        verifyThat("#loginButton", NodeMatchers.isNotNull());
        verifyThat("#loginButton", NodeMatchers.isVisible());
        verifyThat("#loginButton", NodeMatchers.isEnabled());

        verifyThat("#registerLink", NodeMatchers.isNotNull());
        verifyThat("#registerLink", NodeMatchers.isVisible());
        verifyThat("#registerLink", NodeMatchers.isEnabled());
    }
}
