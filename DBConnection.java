package com.student.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // Return a new connection every time
    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        // Load MySQL driver
        Class.forName("com.mysql.cj.jdbc.Driver");

        // Return a fresh connection
        return DriverManager.getConnection(
            "jdbc:mysql://localhost:3306/student_management_system?useSSL=false&serverTimezone=UTC",
            "root",         // <-- your MySQL username
            "WJ28@krhps"    // <-- your MySQL password
        );
    }

    // Test DB connection
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ Connection Successful!");
            }
        } catch (Exception e) {
            System.out.println("❌ Connection Failed!");
            e.printStackTrace();
        }
    }
}
