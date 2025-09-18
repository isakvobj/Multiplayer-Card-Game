package no.ntnu.it1901.gr2510.kortkompis.controllers;

import java.io.IOException;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.models.UserData;

public class ClientAppMainController {
    private UserData user;
    
    @FXML private Label welcomeMessage;
    @FXML private Label loggedInAs;
    @FXML private Hyperlink logOut;

    public void setUser(UserData user) {
        this.user = user;
        welcomeMessage.setText("Welcome " + this.user.getUsername() + "!");
        loggedInAs.setText("Logged in as " + this.user.getUsername());
    }

    @FXML
    private void handleLogOut(ActionEvent e) throws IOException {
        Stage stage = (Stage) logOut.getScene().getWindow();
        FXMLLoader loader = new FXMLLoader(getClass().getResource("ClientAppLogin.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Login");
        stage.sizeToScene();
        stage.show();
        stage.centerOnScreen();
    }

    
}
