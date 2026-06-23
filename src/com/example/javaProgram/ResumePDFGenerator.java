package com.example.javaProgram;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import database.DBConnection;

public class ResumePDFGenerator {

    public void generatePDF() {

        try {
            Connection con = DBConnection.connect();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery("SELECT * FROM resume");

            // File path
            String filePath = "Resume.pdf";
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(filePath));

            document.open();

            // Title
            Font titleFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph title = new Paragraph("RESUME", titleFont);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);

            document.add(new Paragraph(" "));

            while (rs.next()) {

                Font nameFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD);

                Paragraph name = new Paragraph("Name: " + rs.getString("name"), nameFont);
                document.add(name);

                document.add(new Paragraph("Email: " + rs.getString("email")));
                document.add(new Paragraph("Phone: " + rs.getString("phone")));
                document.add(new Paragraph("Skills: " + rs.getString("skills")));
                document.add(new Paragraph("Education: " + rs.getString("education")));

                document.add(new Paragraph(" "));
                document.add(new Paragraph("----------------------------------------"));
                document.add(new Paragraph(" "));
            }

            document.close();

            System.out.println("PDF Created Successfully ✔");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}