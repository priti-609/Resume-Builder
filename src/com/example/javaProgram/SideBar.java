package com.example.javaProgram;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.util.Duration;
import javafx.animation.ScaleTransition;

public class SideBar {

    public VBox createSidebar(Stage stage) {

        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(25));
        sidebar.setPrefWidth(240);
        sidebar.setAlignment(Pos.TOP_CENTER);

        sidebar.setStyle(
                "-fx-background-color: rgba(0,0,0,0.35);" +
                "-fx-background-radius: 18;" +
                "-fx-border-radius: 18;" +
                "-fx-border-color: rgba(255,255,255,0.15);"
        );

        // PROFILE
        Label avatar = new Label("👤");
        avatar.setStyle("-fx-font-size: 34px; -fx-text-fill: white;");

        Label userName = new Label("Welcome User");
        userName.setStyle("-fx-text-fill: white; -fx-font-size: 17px; -fx-font-weight: bold;");

        Label role = new Label("Resume Builder Pro");
        role.setStyle("-fx-text-fill: #e0e0e0; -fx-font-size: 12px;");

        VBox profileBox = new VBox(6, avatar, userName, role);
        profileBox.setAlignment(Pos.CENTER);
        profileBox.setPadding(new Insets(12));
        profileBox.setStyle(
                "-fx-background-color: rgba(255,255,255,0.08);" +
                "-fx-background-radius: 12;"
        );

        // BUTTONS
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

        VBox menu = new VBox(12, createResume, viewResume, reviewResume, downloadPDF, logout);
        menu.setPadding(new Insets(10));

        sidebar.getChildren().addAll(profileBox, menu);

        // ACTIONS
        createResume.setOnAction(e -> new ResumeForm().show(stage));
        viewResume.setOnAction(e -> new ViewResume().show(stage));
        reviewResume.setOnAction(e -> new ReviewResume().show(stage));
        downloadPDF.setOnAction(e -> new ProfessionalResumePDF().generate(1));

        logout.setOnAction(e -> {
            LoginPage login = new LoginPage();
            stage.setScene(new Scene(login.getLoginPane(), 400, 300));
        });

        return sidebar;
    }

    private void styleButton(Button btn) {

        btn.setPrefWidth(190);

        String style =
                "-fx-background-color: rgba(255,255,255,0.10);" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 10;" +
                "-fx-border-radius: 5;" +
                "-fx-border-color: rgba(255,255,255,0.15);";

        btn.setStyle(style);

        btn.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(120), btn);
            st.setToX(1.05);
            st.setToY(1.05);
            st.play();

            btn.setStyle(style.replace("0.10", "0.18"));
        });

        btn.setOnMouseExited(e -> btn.setStyle(style));
    }
}
