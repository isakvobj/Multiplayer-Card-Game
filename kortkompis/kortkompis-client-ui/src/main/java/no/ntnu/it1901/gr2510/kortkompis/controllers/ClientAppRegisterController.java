package no.ntnu.it1901.gr2510.kortkompis.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.ClientAppContext;


public class ClientAppRegisterController {
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label errorText;
    @FXML private Button registerUserButton;
    @FXML private Button backButton;

    private void goBack() throws IOException {
        Stage stage = (Stage) backButton.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ClientAppLogin.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    @FXML
    private void handleRegisterUser(ActionEvent event) throws IOException {
        var handler = ClientAppContext.getInstance().getLoginHandler();
        try {
            String username = usernameField.getText();
            String password = passwordField.getText();
            String confirmPassword = confirmPasswordField.getText();
            handler.newUser(username, password, confirmPassword);
            goBack();
        }
        catch (IllegalArgumentException e) {
            errorText.setText(e.getMessage());
        }
    }

    @FXML
    private void handleBack(ActionEvent event) throws IOException {
        goBack();
    }
}
