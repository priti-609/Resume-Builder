package com.example.javaProgram;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Optional;

import database.DBConnection;

public class ViewResume {

    public void show(Stage stage) {
        BorderPane root = new BorderPane();

        // --- SIDEBAR ---
        SideBar sidebarObj = new SideBar();
        VBox sidebar = sidebarObj.createSidebar(stage);
        root.setLeft(sidebar);

        // --- MAIN CONTENT AREA ---
        VBox mainContent = new VBox(30);
        mainContent.setAlignment(Pos.TOP_CENTER);
        mainContent.setPadding(new Insets(40));
        mainContent.setStyle("-fx-background-color: #f1f5f9;");

        // --- CV PAPER DESIGN (Fully Rounded Container) ---
        HBox cvPaper = new HBox(0);
        cvPaper.setMaxWidth(850); 
        cvPaper.setMinHeight(900);
        
        // Background radius 20px for all corners
        cvPaper.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 20; " + 
            "-fx-border-radius: 20; " +
            "-fx-overflow: hidden;" 
        );
        
        cvPaper.setEffect(new DropShadow(20, 0, 10, Color.rgb(0, 0, 0, 0.12)));

        // --- LEFT COLUMN (Rounded Top-Left & Bottom-Left) ---
        VBox leftCol = new VBox(30);
        leftCol.setPrefWidth(280);
        leftCol.setPadding(new Insets(50, 30, 50, 30));
        leftCol.setStyle(
            "-fx-background-color: #0f172a; " +
            "-fx-background-radius: 20 0 0 20;" // Niche aur upar dono left corners rounded
        );

        // --- RIGHT COLUMN (Rounded Top-Right & Bottom-Right) ---
        VBox rightCol = new VBox(25);
        rightCol.setPrefWidth(570);
        rightCol.setPadding(new Insets(60, 50, 60, 50));
        rightCol.setStyle(
            "-fx-background-color: white; " +
            "-fx-background-radius: 0 20 20 0;" // Niche aur upar dono right corners rounded
        );

        // State variables
        final int[] currentId = {0};
        final Resume[] currentResume = {null};

        // --- FETCH DATA ---
        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM resume ORDER BY id DESC LIMIT 1")) {

            if (rs.next()) {
                currentId[0] = rs.getInt("id");
                currentResume[0] = new Resume(
                        rs.getInt("id"), rs.getString("name"),
                        rs.getString("email"), rs.getString("phone"),
                        rs.getString("skills"), rs.getString("education")
                );

                // Populate Left Column
                Label contactHead = createSidebarHeader("CONTACT");
                VBox contactInfo = new VBox(10, 
                    createContactLabel("✉", rs.getString("email")),
                    createContactLabel("✆", rs.getString("phone"))
                );

                Label skillsHead = createSidebarHeader("SKILLS");
                FlowPane skillBox = new FlowPane(8, 8);
                String[] skills = rs.getString("skills").split(",");
                for (String s : skills) {
                    Label tag = new Label(s.trim());
                    tag.setStyle("-fx-background-color: #334155; -fx-text-fill: #f8fafc; -fx-padding: 4 10; -fx-background-radius: 12; -fx-font-size: 11;");
                    skillBox.getChildren().add(tag);
                }

                leftCol.getChildren().addAll(contactHead, contactInfo, new Separator(), skillsHead, skillBox);

                // Populate Right Column
                Label nameLbl = new Label(rs.getString("name").toUpperCase());
                nameLbl.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

                Label jobTitle = new Label("Candidate Profile");
                jobTitle.setStyle("-fx-font-size: 15px; -fx-text-fill: #94a3b8; -fx-letter-spacing: 1px;");

                VBox eduSection = createSection("EDUCATION HISTORY", rs.getString("education"));
                
                rightCol.getChildren().addAll(nameLbl, jobTitle, new Line(0, 0, 450, 0), eduSection);
            } else {
                rightCol.getChildren().add(new Label("No resume found. Please create one."));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        cvPaper.getChildren().addAll(leftCol, rightCol);

        // --- ACTION BUTTONS ---
        HBox buttons = new HBox(20);
        buttons.setAlignment(Pos.CENTER);
        buttons.setPadding(new Insets(20));

        Button editBtn = createStyledButton("Edit Resume", "#2563eb");
        Button deleteBtn = createStyledButton("Delete Permanent", "#dc2626");
        Button backBtn = createStyledButton("Cancel", "#64748b");

        // Action Logic
        editBtn.setOnAction(e -> {
            if (currentResume[0] != null) new ResumeForm().showEdit(stage, currentResume[0]);
        });

        deleteBtn.setOnAction(e -> {
            if (currentId[0] == 0) return;
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
            confirm.setTitle("Delete Resume");
            confirm.setHeaderText("Are you sure you want to delete this resume?");
            Optional<ButtonType> result = confirm.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                try (Connection con = DBConnection.connect();
                     PreparedStatement pst = con.prepareStatement("DELETE FROM resume WHERE id = ?")) {
                    pst.setInt(1, currentId[0]);
                    pst.executeUpdate();
                    new Dashboard().show(stage);
                } catch (Exception ex) { ex.printStackTrace(); }
            }
        });

        backBtn.setOnAction(e -> new Dashboard().show(stage));
        buttons.getChildren().addAll(backBtn, editBtn, deleteBtn);

        // --- SCROLLPANE (Centered with Padding) ---
        ScrollPane sp = new ScrollPane(cvPaper);
        sp.setFitToWidth(true);
        // Padding is important so the bottom rounded corner shadow isn't clipped
        sp.setPadding(new Insets(10, 0, 20, 0)); 
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        mainContent.getChildren().addAll(sp, buttons);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1100, 850);
        stage.setScene(scene);
        stage.show();
    }

    // --- UI HELPERS ---
    private Label createSidebarHeader(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-text-fill: #38bdf8; -fx-font-weight: bold; -fx-font-size: 13; -fx-letter-spacing: 2px;");
        return lbl;
    }

    private Label createContactLabel(String icon, String text) {
        Label lbl = new Label(icon + "  " + text);
        lbl.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 13px;");
        return lbl;
    }

    private VBox createSection(String title, String content) {
        VBox box = new VBox(12);
        Label head = new Label(title);
        head.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #334155;");
        Text body = new Text(content);
        body.setWrappingWidth(470);
        body.setStyle("-fx-fill: #475569; -fx-font-size: 14; -fx-line-spacing: 5;");
        box.getChildren().addAll(head, body);
        return box;
    }

    private Button createStyledButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-weight: bold; " +
                     "-fx-padding: 10 25; -fx-background-radius: 6; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setOpacity(0.85));
        btn.setOnMouseExited(e -> btn.setOpacity(1.0));
        return btn;
    }
}