package com.chuka.registration;

import javafx.application.Application;

/**
 * Start the program from THIS class. A main class that extends Application
 * fails on the classpath with "JavaFX runtime components are missing".
 */
public class Launcher {

    /**
     * @param args not used
     */
    public static void main(String[] args) {
        Application.launch(RegistrationApp.class, args);
    }
}
