package com.example.javaProgram;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class connection {
    public static void main(String[] args) {

        try {
            // Load driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Create connection
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/myproject",
                "root",
                "priti@2004"
            );

            System.out.println("Connection Successful ✔");

            // Create statement (optional test)
            Statement stmt = con.createStatement();

            // Insert sample data
            String query = "INSERT INTO student VALUES (1, 'Priti', 22)";
            stmt.executeUpdate(query);

            System.out.println("Data inserted ✔");

            con.close();

        } catch (Exception e) {
            System.out.println("Error: " + e);
        }
    }
}
