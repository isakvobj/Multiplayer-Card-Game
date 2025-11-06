package no.ntnu.it1901.gr2510.kortkompis.auth;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.testfx.api.FxAssert.verifyThat;
import org.testfx.framework.junit5.ApplicationExtension;
import org.testfx.framework.junit5.ApplicationTest;
import org.testfx.matcher.base.WindowMatchers;
import static org.testfx.matcher.control.LabeledMatchers.hasText;
import org.testfx.util.WaitForAsyncUtils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.ClientHandler;
import no.ntnu.it1901.gr2510.kortkompis.ProblemResponseException;
import no.ntnu.it1901.gr2510.kortkompis.models.ProblemResponse;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class ClientAppLoginControllerTest extends ApplicationTest {

    static {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
    }

    /**
     * Object behaving like ClientHandler but not connected to server.
     */
    private ClientHandler mockNewHandler;

    /**
     * Initializes the JavaFX stage for testing.
     */

    @Override
    public void start(final Stage stage)
        throws IOException, ProblemResponseException {

        mockNewHandler = mock(ClientHandler.class);

        ProblemResponse response = new ProblemResponse(
            "about:blank",
            400,
            "Bad request",
            "Invalid username or password"
        );
        doThrow(new ProblemResponseException(response))
            .when(mockNewHandler).login("per", "whatever");

        doNothing().when(mockNewHandler).login("Isak", "1111");

        ClientAppLoginController controller
            = new ClientAppLoginController(mockNewHandler);

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppLoginTest.fxml"));
        loader.setController(controller);
        Scene scene = new Scene(loader.load());
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Tests that attempting to login with an error
     * shows the correct error message.
     */
    @Test
    void testLoginButtonOnError() {
        clickOn("#usernameField").write("per");
        clickOn("#passwordField").write("whatever");
        clickOn("#loginButton");
        verifyThat("#errorText", hasText("Invalid username or password"));
    }

    /**
     * Tests that a valid login switches to the main application window.
     */
    @Test
    void testLoginButtonOnValidLogin() {
        clickOn("#usernameField").write("Isak");
        clickOn("#passwordField").write("1111");
        clickOn("#loginButton");
        verifyThat(window("Kortkompis"), WindowMatchers.isShowing());
    }

    /**
     * Tests that clicking the register link opens the user registration window.
     */
    @Test
    void testRegisterLink() {
        clickOn("#registerLink");
        verifyThat(window("Register new user"), WindowMatchers.isShowing());
    }
}
