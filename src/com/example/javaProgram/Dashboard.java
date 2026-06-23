package com.example.javaProgram;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.Objects;
import java.util.Optional;

public class Dashboard {

    public void show(Stage stage) {

        // ================= ROOT =================
        BorderPane root = new BorderPane();

        // ================= FULL BACKGROUND IMAGE =================
        try {
            BackgroundImage bg = new BackgroundImage(
                    new Image(Objects.requireNonNull(getClass().getResource("/images/Dashboard.jpg")).toExternalForm()),
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundRepeat.NO_REPEAT,
                    BackgroundPosition.CENTER,
                    new BackgroundSize(100, 100, true, true, true, true)
            );
            root.setBackground(new Background(bg));
        } catch (Exception e) {
            root.setStyle("-fx-background-color: #2c3e50;");
        }

        // ================= SIDEBAR =================
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(25));
        sidebar.setPrefWidth(240);
        sidebar.setAlignment(Pos.TOP_CENTER);
        sidebar.setStyle(
                "-fx-background-color: rgba(0,0,0,0.4);" + 
                "-fx-background-radius: 0 20 20 0;" +      
                "-fx-border-color: rgba(255,255,255,0.1);" +
                "-fx-border-width: 0 1 0 0;"
        );

        // Profile Section
        Label avatar = new Label("👤");
        avatar.setStyle("-fx-font-size: 38px; -fx-text-fill: white;");
        Label userName = new Label("Welcome User");
        userName.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");
        
        VBox profileBox = new VBox(8, avatar, userName);
        profileBox.setAlignment(Pos.CENTER);
        profileBox.setPadding(new Insets(15));
        profileBox.setStyle("-fx-background-color: rgba(255,255,255,0.1); -fx-background-radius: 15;");

        // Navigation Buttons
        Button createResume = new Button("Create Resume");
        Button viewResume = new Button("View Resume");
        Button reviewResume = new Button("Review Resume");
        Button downloadPDF = new Button("Download PDF");
        Button logout = new Button("Logout");

        styleButton(createResume);
        styleButton(viewResume);
        styleButton(reviewResume);
        styleButton(downloadPDF);
        styleButton(logout); 

        VBox menu = new VBox(15, createResume, viewResume, reviewResume, downloadPDF, logout);
        menu.setPadding(new Insets(20, 0, 0, 0));
        menu.setAlignment(Pos.CENTER);

        sidebar.getChildren().addAll(profileBox, menu);
        root.setLeft(sidebar);

        // ================= CENTER CONTENT (YOUR NEW DESIGN) =================
        VBox centerContent = new VBox(15);
        centerContent.setAlignment(Pos.CENTER);

        // --- NEW WELCOME LABEL ---
        Label welcome = new Label("Welcome to Resume Builder System");
        welcome.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: white;");

        DropShadow mainGlow = new DropShadow();
        mainGlow.setColor(Color.web("#00E5FF"));
        mainGlow.setRadius(20);
        mainGlow.setSpread(0.2);
        welcome.setEffect(mainGlow);

        // --- NEW SUB LABEL ---
        Label sub = new Label("Create • Review • Download Professional CVs");
        sub.setStyle("-fx-text-fill: white; -fx-font-size: 16px; -fx-font-weight: bold;");

        DropShadow sharpShadow = new DropShadow();
        sharpShadow.setRadius(8.0);
        sharpShadow.setOffsetX(2.0);
        sharpShadow.setOffsetY(2.0);
        sharpShadow.setColor(Color.BLACK);
        sub.setEffect(sharpShadow);

        centerContent.getChildren().addAll(welcome, sub);
        root.setCenter(centerContent);

        // ================= ANIMATION & SCENE =================
        root.setOpacity(0);
        FadeTransition fadeIn = new FadeTransition(Duration.millis(800), root);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();

        Scene scene = new Scene(root, 1100, 700);
        stage.setScene(scene);
        stage.setTitle("Dashboard - Resume Builder");
        stage.show();

        // Actions
        createResume.setOnAction(e -> new ResumeForm().show(stage));
        viewResume.setOnAction(e -> new ViewResume().show(stage));
        reviewResume.setOnAction(e -> new ReviewResume().show(stage));
        downloadPDF.setOnAction(e -> new ProfessionalResumePDF().generate(1));
        logout.setOnAction(e -> handleLogout(stage, root));
    }

    private void handleLogout(Stage stage, BorderPane root) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout Confirmation");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to log out?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            FadeTransition ft = new FadeTransition(Duration.millis(400), root);
            ft.setFromValue(1.0);
            ft.setToValue(0.0);
            ft.setOnFinished(event -> {
                LoginPage login = new LoginPage();
                Scene loginScene = new Scene(login.getLoginPane(), 450, 350);
                stage.setScene(loginScene);
                stage.centerOnScreen();
            });
            ft.play();
        }
    }

    private void styleButton(Button btn) {
        String idleBg = "rgba(255, 255, 255, 0.10)";
        String hoverBg = "rgba(255, 255, 255, 0.25)";
        
        btn.setPrefWidth(200);
        btn.setStyle(getButtonStyle(idleBg, "white"));

        btn.setOnMouseEntered(e -> {
            btn.setStyle(getButtonStyle(hoverBg, "white")); 
            playScale(btn, 1.05);
        });

        btn.setOnMouseExited(e -> {
            btn.setStyle(getButtonStyle(idleBg, "white"));
            playScale(btn, 1.0);
        });
    }

    private String getButtonStyle(String bgColor, String textColor) {
        return "-fx-background-color: " + bgColor + ";" +
               "-fx-text-fill: " + textColor + ";" +
               "-fx-font-size: 14px;" +
               "-fx-font-weight: bold;" +
               "-fx-background-radius: 10;" +
               "-fx-border-color: rgba(255,255,255,0.2);" +
               "-fx-border-radius: 10;" +
               "-fx-cursor: hand;";
    }

    private void playScale(Button btn, double scale) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), btn);
        st.setToX(scale);
        st.setToY(scale);
        st.play();
    }
}