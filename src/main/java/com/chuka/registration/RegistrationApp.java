package com.chuka.registration;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/** Opens the registration window. */
public class RegistrationApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(RegistrationApp.class.getResource("registration.fxml"));
        Scene scene = new Scene(loader.load(), 1100, 700);
        stage.setTitle("Student Registration");
        stage.setScene(scene);
        stage.show();
    }
}
