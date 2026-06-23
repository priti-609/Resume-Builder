package com.example.javaProgram;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import database.DBConnection;

public class ProfessionalResumePDF {

    public void generate(int resumeId) {

        try {
            Connection con = DBConnection.connect();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                    "SELECT * FROM resume WHERE id = " + resumeId
            );

            if (!rs.next()) {
                System.out.println("No Resume Found");
                return;
            }

            Document document = new Document(PageSize.A4);
            PdfWriter.getInstance(document, new FileOutputStream("Resume_" + resumeId + ".pdf"));

            document.open();

            // ===== FONTS =====
            Font nameFont = new Font(Font.FontFamily.HELVETICA, 22, Font.BOLD);
            Font headerFont = new Font(Font.FontFamily.HELVETICA, 14, Font.BOLD, BaseColor.WHITE);
            Font normalFont = new Font(Font.FontFamily.HELVETICA, 12);
            Font sectionFont = new Font(Font.FontFamily.HELVETICA, 12, Font.NORMAL);

            // ===== HEADER BOX =====
            PdfPTable headerTable = new PdfPTable(1);
            headerTable.setWidthPercentage(100);

            PdfPCell headerCell = new PdfPCell(new Phrase(rs.getString("name"), nameFont));
            headerCell.setHorizontalAlignment(Element.ALIGN_CENTER);
            headerCell.setPadding(15);
            headerCell.setBackgroundColor(BaseColor.DARK_GRAY);
            headerCell.setBorder(Rectangle.NO_BORDER);

            headerTable.addCell(headerCell);
            document.add(headerTable);

            document.add(new Paragraph(" "));

            // CONTACT
            Paragraph contact = new Paragraph(
                    "Email: " + rs.getString("email") +
                    " | Phone: " + rs.getString("phone"),
                    normalFont
            );
            contact.setAlignment(Element.ALIGN_CENTER);
            document.add(contact);

            document.add(new Paragraph(" "));

            // ===== SECTION FUNCTION STYLE =====
            document.add(createSection("SKILLS", rs.getString("skills"), headerFont, sectionFont));
            document.add(createSection("EDUCATION", rs.getString("education"), headerFont, sectionFont));

            // CAREER OBJECTIVE
            document.add(new Paragraph("CAREER OBJECTIVE", headerFont));
            document.add(new Paragraph(
                    "To work in a challenging environment and utilize my skills in Java development.",
                    normalFont
            ));

            document.add(new Paragraph(" "));

            // FOOTER
            Paragraph footer = new Paragraph(
                    "Generated using Resume Builder System",
                    normalFont
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            document.add(footer);

            document.close();

            System.out.println("Professional PDF Created Successfully ✔");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== SECTION DESIGN METHOD =====
    private Paragraph createSection(String title, String content, Font headerFont, Font bodyFont) {

        Paragraph p = new Paragraph();

        p.add(new Paragraph(title, headerFont));
        p.add(new Paragraph(content, bodyFont));
        p.add(new Paragraph(" "));

        return p;
    }
}