package no.ntnu.it1901.gr2510.kortkompis.controllers;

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
import org.testfx.matcher.base.WindowMatchers;
import org.testfx.util.WaitForAsyncUtils;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

@ExtendWith({MockitoExtension.class, ApplicationExtension.class})
public final class ClientAppLoginControllerTest extends ApplicationTest {

    static {
        System.setProperty("testfx.robot", "glass");
        System.setProperty("testfx.headless", "true");
        System.setProperty("prism.order", "sw");
        System.setProperty("prism.text", "t2k");
        System.setProperty("java.awt.headless", "true");
    }

    @Override
    public void start(final Stage stage) throws IOException {
        LoginHandler mockHandler = mock(LoginHandler.class);

        when(mockHandler.login("per", "whatever"))
            .thenThrow(new IllegalArgumentException("Invalid username"));

        when(mockHandler.login("Isak", "1234"))
            .thenThrow(new IllegalArgumentException("Invalid username"
                + " or password"));
        when(mockHandler.login("Isak", "1111"))
            .thenReturn(new UserData("Isak", "1111"));

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("ClientAppLoginTest.fxml"));
        loader.setController(new ClientAppLoginController(mockHandler));
        Scene scene = new Scene(loader.load());
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
        WaitForAsyncUtils.waitForFxEvents();
    }


    @Test
    void testLoginButtonOnNonExistantUser() {
        clickOn("#usernameField").write("per");
        clickOn("#passwordField").write("whatever");
        clickOn("#loginButton");
        verifyThat("#errorText", hasText("Invalid username"));
    }

    @Test
    void testLoginButtonOnIncorrectPassword() {
        clickOn("#usernameField").write("Isak");
        clickOn("#passwordField").write("1234");
        clickOn("#loginButton");
        verifyThat("#errorText", hasText("Invalid username or password"));
    }

    @Test
    void testLoginButtonOnValidLogin() {
        clickOn("#usernameField").write("Isak");
        clickOn("#passwordField").write("1111");
        clickOn("#loginButton");
        verifyThat(window("Kortkompis"), WindowMatchers.isShowing());
    }

    @Test
    void testRegisterLink() {
        clickOn("#registerLink");
        verifyThat(window("Register new user"), WindowMatchers.isShowing());
    }
}
