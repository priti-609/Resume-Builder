package com.example.javaProgram;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class main extends Application{

    @Override
    public void start(Stage primaryStage) {
        LoginPage login = new LoginPage();

        Scene scene = new Scene(login.getLoginPane(), 400, 300);
        scene.getStylesheets().add(
        	    getClass().getResource("style.css").toExternalForm()
        	);

        primaryStage.setTitle("Resume Builder - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
