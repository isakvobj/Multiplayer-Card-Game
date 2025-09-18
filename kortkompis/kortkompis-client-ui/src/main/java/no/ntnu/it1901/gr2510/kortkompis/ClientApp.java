package no.ntnu.it1901.gr2510.kortkompis;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.controllers.ClientAppLoginController;


public class ClientApp extends Application {

    private Stage primaryStage;

    private void showLoginScreen() throws IOException {
        FXMLLoader loader = new FXMLLoader(ClientAppLoginController.class.getResource("ClientAppLogin.fxml"));
        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void start(Stage stage) throws Exception {
        primaryStage = stage;
        showLoginScreen();
    }

    public static void main(String[] args) {
        launch();
    }

}
