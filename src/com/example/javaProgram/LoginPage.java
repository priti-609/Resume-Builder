package com.example.javaProgram;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import database.DBConnection;

public class LoginPage {

    public VBox getLoginPane() {

        Label title = new Label("Resume Builder Login");

        TextField username = new TextField();
        username.setPromptText("Username");

        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        Label message = new Label(); // for error/success messages

        Button loginBtn = new Button("Login");

        // ✅ REAL LOGIN WITH DATABASE
        loginBtn.setOnAction(e -> {

            String userText = username.getText();
            String passText = password.getText();

            try {
                Connection con = DBConnection.connect();

                String query = "SELECT * FROM users WHERE username=? AND password=?";

                PreparedStatement pst = con.prepareStatement(query);
                pst.setString(1, userText);
                pst.setString(2, passText);

                ResultSet rs = pst.executeQuery();

                if (rs.next()) {

                    message.setText("Login Successful ✔");

                    Dashboard dash = new Dashboard();
                    Stage stage = (Stage) loginBtn.getScene().getWindow();
                    dash.show(stage);

                } else {
                    message.setText("Invalid Username or Password ❌");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                message.setText("Database Error ❌");
            }
        });

        VBox box = new VBox(10);
        box.setAlignment(Pos.CENTER);
        box.getChildren().addAll(title, username, password, loginBtn, message);

        return box;
    }
}