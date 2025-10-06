package no.ntnu.it1901.gr2510.kortkompis.controllers;

import static org.mockito.Mockito.mock;
import static org.testfx.api.FxAssert.verifyThat;
import static org.testfx.matcher.control.LabeledMatchers.hasText;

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
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler;
import no.ntnu.it1901.gr2510.kortkompis.repository.UserRepository;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class ClientAppRegisterControllerTest extends ApplicationTest {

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
        LoginHandler handler = new LoginHandler(mock(UserRepository.class));

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppRegisterTest.fxml"));
        loader.setController(new ClientAppRegisterController(handler));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
        WaitForAsyncUtils.waitForFxEvents();
    }

    /**
     * Tests that entering an invalid username shows the correct error message.
     */
    @Test
    void testRegisterButtonOnInvalidUsername() {
        clickOn("#usernameField").write("_!");
        clickOn("#passwordField").write("whatever");
        clickOn("#confirmPasswordField").write("whatever");
        clickOn("#registerUserButton");
        verifyThat("#errorText", hasText("Invalid username. Valid "
                + "symbols in username: [0-9, a-z, A-Z, _]"));
    }

    /**
     * Tests that entering an invalid password shows the correct error message.
     */
    @Test
    void testRegisterButtonOnInvalidPassword() {
        clickOn("#usernameField").write("Isak");
        clickOn("#passwordField").write("");
        clickOn("#confirmPasswordField").write("");
        clickOn("#registerUserButton");
        verifyThat("#errorText", hasText("Invalid password"));
    }

    /**
     * Tests that entering unequal passwords shows the correct error message.
     */
    @Test
    void testRegisterButtonOnUnequalPasswords() {
        clickOn("#usernameField").write("Isak");
        clickOn("#passwordField").write("1234");
        clickOn("#confirmPasswordField").write("123");
        clickOn("#registerUserButton");
        verifyThat("#errorText", hasText("Passwords are not equal"));
    }

    /**
     * Tests that entering valid login data successfully redirects
     * the user to the login scene.
     */
    @Test
    void testRegisterButtonOnValidLogin() {
        clickOn("#usernameField").write("Isak");
        clickOn("#passwordField").write("1234");
        clickOn("#confirmPasswordField").write("1234");
        clickOn("#registerUserButton");
        verifyThat(window("Login"), WindowMatchers.isShowing());
    }
}
