package no.ntnu.it1901.gr2510.kortkompis;

import java.io.IOException;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import no.ntnu.it1901.gr2510.kortkompis.controllers.ClientAppLoginController;


public final class ClientApp extends Application {

    /**
     * Primary stage of the application.
     */
    private Stage primaryStage;

    /**
     * Sets the scene of the primary stage to the login scene.
     * @throws IOException if an error occurs when loading
     * the fxml file of the user login scene
     */
    private void showLoginScreen() throws IOException {
        FXMLLoader loader = new FXMLLoader(
            ClientAppLoginController.class.getResource("ClientAppLogin.fxml"));
        Scene scene = new Scene(loader.load());
        primaryStage.setTitle("Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Sets the primary stage and calls the <code>showLoginScreen</code> method.
     * @throws IOException if the <code>showLoginScreen</code> method encounters
     * an error when loading the fxml file of the user login scene
     */
    @Override
    public void start(final Stage stage) throws IOException {
        primaryStage = stage;
        showLoginScreen();
    }

    /**
     * Main method for running the application.
     * @param args unused
     */
    public static void main(final String[] args) {
        launch();
    }

}
