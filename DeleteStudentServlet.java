package com.student.servlet;

import com.student.util.DBConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/DeleteStudentServlet")
public class DeleteStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Delete by roll number (can also adapt to student_id)
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");
        String rollNo = request.getParameter("rollNo");

        if (rollNo == null || rollNo.isEmpty()) {
            response.getWriter().println("❌ Roll Number is required to delete student!");
            return;
        }

        // Use try-with-resources to safely handle DB connection
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE roll_no=?")) {

            ps.setString(1, rollNo);
            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                response.getWriter().println("✅ Student deleted successfully!");
            } else {
                response.getWriter().println("❌ Student not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }

    // Optional: allow GET request for testing
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.getWriter().println("DeleteStudentServlet is running. Use POST to delete a student.");
    }
}
