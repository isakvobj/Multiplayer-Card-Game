package no.ntnu.it1901.gr2510.kortkompis.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;
import no.ntnu.it1901.gr2510.kortkompis.auth.LoginHandler;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;


public class ClientAppLoginController {
    @FXML
    private TextField usernameField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorText;
    @FXML
    private Button loginButton;
    @FXML
    private Hyperlink registerLink;

    @FXML
    private void handleLogin(ActionEvent event) throws IOException {
        LoginHandler handler = ClientAppContext.getInstance().getLoginHandler();
        try {
            UserData user = handler.login(usernameField.getText(), passwordField.getText());
            Stage stage = (Stage) loginButton.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ClientAppMain.fxml"));
            Parent root = loader.load();
            ClientAppMainController controller = loader.getController();
            controller.setUser(user);
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Kortkompis");
            stage.sizeToScene();
            stage.show();
            stage.centerOnScreen();
        } catch (IllegalArgumentException e) {
            errorText.setText(e.getMessage());
        }
    }

    @FXML
    private void handleRegister(ActionEvent event) throws IOException {
        Stage stage = (Stage) registerLink.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ClientAppRegister.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Register new user");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }
}
