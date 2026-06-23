package com.example.javaProgram;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

import database.DBConnection;

public class ResumeForm {

    private BorderPane createForm(Stage stage, Resume r, boolean isEdit) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f8fafc;"); // Light slate background

        // ================= SIDEBAR =================
        SideBar sidebarObj = new SideBar();
        VBox sidebar = sidebarObj.createSidebar(stage);
        root.setLeft(sidebar);

        // ================= CENTER FORM CONTAINER =================
        VBox mainContent = new VBox(20);
        mainContent.setAlignment(Pos.CENTER);
        mainContent.setPadding(new Insets(40));

        // Form Card (White container)
        VBox formCard = new VBox(25);
        formCard.setMaxWidth(600);
        formCard.setPadding(new Insets(40));
        formCard.setStyle("-fx-background-color: white; -fx-background-radius: 15;");
        
        // Shadow Effect
        DropShadow ds = new DropShadow(20, Color.rgb(0, 0, 0, 0.08));
        formCard.setEffect(ds);

        // Header
        Label headerLabel = new Label(isEdit ? "Edit Your Resume" : "Create New Resume");
        headerLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");
        
        Label subLabel = new Label("Fill in the details below to generate your professional profile.");
        subLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 14px;");

        // Input Fields with Custom Styling
        TextField nameField = createStyledTextField("Full Name (e.g. John Doe)");
        TextField emailField = createStyledTextField("Email Address");
        TextField phoneField = createStyledTextField("Phone Number");
        
        TextArea skillsField = createStyledTextArea("Skills (Comma separated, e.g. Java, Python, UI/UX)");
        TextArea eduField = createStyledTextArea("Education History");

        // Prefill if edit
        if (isEdit && r != null) {
            nameField.setText(r.getName());
            emailField.setText(r.getEmail());
            phoneField.setText(r.getPhone());
            skillsField.setText(r.getSkills());
            eduField.setText(r.getEducation());
        }

        // Layout for Inputs
        VBox inputs = new VBox(15);
        inputs.getChildren().addAll(
            createFieldGroup("NAME", nameField),
            createFieldGroup("EMAIL", emailField),
            createFieldGroup("PHONE", phoneField),
            createFieldGroup("SKILLS", skillsField),
            createFieldGroup("EDUCATION", eduField)
        );

        // Buttons
        Button saveBtn = new Button(isEdit ? "Update Changes" : "Create Resume");
        Button backBtn = new Button("Back to Dashboard");

        stylePrimaryButton(saveBtn);
        styleSecondaryButton(backBtn);
        
        HBox buttonBox = new HBox(15, backBtn, saveBtn);
        buttonBox.setAlignment(Pos.CENTER_RIGHT);
        buttonBox.setPadding(new Insets(10, 0, 0, 0));

        formCard.getChildren().addAll(headerLabel, subLabel, new Separator(), inputs, buttonBox);
        mainContent.getChildren().add(formCard);
        root.setCenter(mainContent);

        // ================= SAVE / UPDATE LOGIC =================
        saveBtn.setOnAction(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String skills = skillsField.getText();
            String education = eduField.getText();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Required Fields", "Please fill name, email, and phone!");
                return;
            }

            try (Connection con = DBConnection.connect()) {
                if (con == null) {
                    showAlert(Alert.AlertType.ERROR, "Connection Error", "Database not connected!");
                    return;
                }

                PreparedStatement pst;
                if (!isEdit) {
                    String query = "INSERT INTO resume (name, email, phone, skills, education) VALUES (?, ?, ?, ?, ?)";
                    pst = con.prepareStatement(query);
                } else {
                    String query = "UPDATE resume SET name=?, email=?, phone=?, skills=?, education=? WHERE id=?";
                    pst = con.prepareStatement(query);
                    pst.setInt(6, r.getId());
                }

                pst.setString(1, name);
                pst.setString(2, email);
                pst.setString(3, phone);
                pst.setString(4, skills);
                pst.setString(5, education);

                if (pst.executeUpdate() > 0) {
                    showAlert(Alert.AlertType.INFORMATION, "Success", isEdit ? "Resume updated successfully!" : "Resume created successfully!");
                    new Dashboard().show(stage);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Database Error", "Could not save resume data.");
            }
        });

        backBtn.setOnAction(e -> new Dashboard().show(stage));

        return root;
    }

    // ================= UI HELPER METHODS =================

    private VBox createFieldGroup(String labelText, Control field) {
        VBox vBox = new VBox(5);
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-font-size: 11px; -fx-text-fill: #475569;");
        vBox.getChildren().addAll(label, field);
        return vBox;
    }

    private TextField createStyledTextField(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.setPrefHeight(40);
        field.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #cbd5e1; -fx-padding: 0 10;");
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) field.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #2563eb; -fx-border-width: 2; -fx-padding: 0 10;");
            else field.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #cbd5e1; -fx-padding: 0 10;");
        });
        return field;
    }

    private TextArea createStyledTextArea(String prompt) {
        TextArea area = new TextArea();
        area.setPromptText(prompt);
        area.setPrefHeight(100);
        area.setWrapText(true);
        area.setStyle("-fx-control-inner-background: white; -fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #cbd5e1;");
        return area;
    }

    private void stylePrimaryButton(Button btn) {
        btn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 8; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 8; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10 25; -fx-background-radius: 8; -fx-cursor: hand;"));
    }

    private void styleSecondaryButton(Button btn) {
        btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-font-weight: bold; -fx-padding: 10 20; -fx-cursor: hand;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #1e293b; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 8; -fx-cursor: hand;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: transparent; -fx-text-fill: #64748b; -fx-font-weight: bold; -fx-padding: 10 20; -fx-cursor: hand;"));
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.show();
    }

    public void show(Stage stage) {
        Scene scene = new Scene(createForm(stage, null, false), 1100, 750);
        stage.setScene(scene);
        stage.setTitle("Create Resume");
        stage.show();
    }

    public void showEdit(Stage stage, Resume r) {
        Scene scene = new Scene(createForm(stage, r, true), 1100, 750);
        stage.setScene(scene);
        stage.setTitle("Edit Resume");
        stage.show();
    }
}