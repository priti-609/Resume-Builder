package com.example.javaProgram;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import database.DBConnection;

public class ReviewResume {

    public void show(Stage stage) {
        
        BorderPane root = new BorderPane();

        // ================= SIDEBAR =================
        SideBar sidebarObj = new SideBar();
        VBox sidebar = sidebarObj.createSidebar(stage);
        root.setLeft(sidebar);

        // ================= CENTER CONTENT =================
        VBox mainContent = new VBox(25);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(40, 20, 40, 20));
        mainContent.setStyle("-fx-background-color: #3d3d3d;"); 

        // --- CV PAPER CONTAINER (Outer Wrapper) ---
        HBox cvPaper = new HBox(0);
        cvPaper.setPrefWidth(650);
        cvPaper.setMaxWidth(650);
        cvPaper.setMinHeight(850);
        
        // Overflow hidden zaroori hai taaki andar ka color corners se bahar na nikle
        cvPaper.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 20; " +
            "-fx-border-radius: 20; " +
            "-fx-overflow: hidden;"
        );
        
        DropShadow ds = new DropShadow();
        ds.setRadius(30);
        ds.setOffsetX(5);
        ds.setOffsetY(5);
        ds.setColor(Color.rgb(0, 0, 0, 0.5));
        cvPaper.setEffect(ds);

        // --- LEFT COLUMN (Dark Sidebar - Rounded LEFT corners) ---
        VBox leftCol = new VBox(25);
        leftCol.setPrefWidth(240);
        leftCol.setPadding(new Insets(40, 20, 40, 20));
        // Yahan '20 0 0 20' ka matlab hai: Top-Left=20, Top-Right=0, Bottom-Right=0, Bottom-Left=20
        leftCol.setStyle(
            "-fx-background-color: #2c3e50; " +
            "-fx-background-radius: 20 0 0 20;" +
            "-fx-border-radius: 20; "
        );

        // --- RIGHT COLUMN (Main Content - Rounded RIGHT corners) ---
        VBox rightCol = new VBox(30);
        rightCol.setPrefWidth(410);
        rightCol.setPadding(new Insets(50, 40, 50, 40));
        // Yahan '0 20 20 0' ka matlab hai: Top-Left=0, Top-Right=20, Bottom-Right=20, Bottom-Left=0
        rightCol.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 0 20 20 0;"+
            "-fx-border-radius: 20; "
        );

        // --- Data Population (Same as before) ---
        Label nameLbl = new Label();
        nameLbl.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #2c3e50; -fx-letter-spacing: 2px;");
        Label jobTitle = new Label("PROFESSIONAL CANDIDATE");
        jobTitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d; -fx-font-weight: bold;");

        VBox experienceBox = new VBox(20);
        VBox contactInfo = new VBox(10);
        VBox skillBox = new VBox(8);

        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM resume ORDER BY id DESC LIMIT 1")) {

            if (rs.next()) {
                nameLbl.setText(rs.getString("name").toUpperCase());
                contactInfo.getChildren().addAll(
                    createSidebarDetail("📧", rs.getString("email")),
                    createSidebarDetail("📞", rs.getString("phone"))
                );
                String[] skills = rs.getString("skills").split(",");
                for(String s : skills) {
                    skillBox.getChildren().add(createSidebarDetail("•", s.trim()));
                }
                leftCol.getChildren().addAll(createSectionTitle("CONTACT", "#ecf0f1"), contactInfo, createSectionTitle("SKILLS", "#ecf0f1"), skillBox);
                experienceBox.getChildren().add(createMainSection("SUMMARY", "Dedicated professional focused on delivering high-quality results."));
                experienceBox.getChildren().add(createMainSection("EDUCATION", rs.getString("education")));
                rightCol.getChildren().addAll(nameLbl, jobTitle, new Line(0,0,320,0), experienceBox);
            }
        } catch (Exception e) { e.printStackTrace(); }

        cvPaper.getChildren().addAll(leftCol, rightCol);

        // --- Scroll Pane (With extra bottom padding to show rounded corners) ---
        ScrollPane sp = new ScrollPane(cvPaper);
        sp.setFitToWidth(false); 
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setPadding(new Insets(10, 10, 30, 10)); // Bottom padding badha di hai
        sp.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        sp.setPrefHeight(700);
        
        StackPane centeredPaper = new StackPane(sp);
        centeredPaper.setAlignment(Pos.CENTER);

        // --- Edit Button ---
        Button editBtn = new Button("Edit Resume");
        editBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 30; -fx-background-radius: 5; -fx-cursor: hand;");
        editBtn.setOnAction(e -> new ResumeForm().show(stage));

        mainContent.getChildren().addAll(centeredPaper, editBtn);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1100, 800);
        stage.setScene(scene);
        stage.show();
    }

    // Helper methods (Sidebar Detail, Section Title, etc.) remain the same...
    private Label createSectionTitle(String title, String color) {
        Label lbl = new Label(title);
        lbl.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + color + "; -fx-border-color: transparent transparent white transparent; -fx-border-width: 1;");
        lbl.setMaxWidth(Double.MAX_VALUE);
        lbl.setPadding(new Insets(0,0,5,0));
        return lbl;
    }

    private Label createSidebarDetail(String icon, String text) {
        Label lbl = new Label(icon + "  " + text);
        lbl.setStyle("-fx-text-fill: #bdc3c7; -fx-font-size: 12px;");
        lbl.setWrapText(true);
        return lbl;
    }

    private VBox createMainSection(String title, String content) {
        VBox v = new VBox(8);
        Label h = new Label(title);
        h.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2980b9;");
        Label c = new Label(content);
        c.setWrapText(true);
        c.setStyle("-fx-font-size: 13px; -fx-text-fill: #34495e; -fx-line-spacing: 3;");
        v.getChildren().addAll(h, c);
        return v;
    }
}