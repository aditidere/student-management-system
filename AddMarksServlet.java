package com.student.servlet;

import com.student.util.DBConnection;
import java.io.*;
import java.sql.*;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;

@WebServlet("/AddMarksServlet")
public class AddMarksServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String rollNo = request.getParameter("rollNo");
        String semester = request.getParameter("semester");
        String subject = request.getParameter("subject");
        int marksObtained = Integer.parseInt(request.getParameter("marksObtained"));

        try (Connection con = DBConnection.getConnection()) {
            // Get student_id using roll_no
            PreparedStatement ps1 = con.prepareStatement("SELECT student_id FROM students WHERE roll_no=?");
            ps1.setString(1, rollNo);
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                int studentId = rs.getInt("student_id");
                String table = semester.equals("1") ? "sem1_marks" : "sem2_marks";

                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO " + table + " (student_id, subject, marks_obtained) VALUES (?, ?, ?)");
                ps2.setInt(1, studentId);
                ps2.setString(2, subject);
                ps2.setInt(3, marksObtained);
                ps2.executeUpdate();

                response.getWriter().println("✅ Marks Added Successfully for Semester " + semester);
            } else {
                response.getWriter().println("❌ No student found with Roll No: " + rollNo);
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }
}
