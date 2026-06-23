package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection connect() {

        Connection con = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/resume_db",
                    "root",
                    "priti@2004"
            );

            System.out.println("Database Connected Successfully!");

        } catch (ClassNotFoundException e) {
            System.out.println("Driver not found: " + e.getMessage());

        } catch (SQLException e) {
            System.out.println("DB Error: " + e.getMessage());
        }

        return con;
    }
}
