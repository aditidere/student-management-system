package com.student.servlet;

import com.student.util.DBConnection;
import java.io.*;
import java.sql.*;
import java.text.*;
import javax.servlet.*;
import javax.servlet.annotation.*;
import javax.servlet.http.*;

@WebServlet("/AddAttendanceServlet")
public class AddAttendanceServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String rollNo = request.getParameter("rollNo");
        String attDateStr = request.getParameter("attDate");
        String status = request.getParameter("status");
        String remarks = request.getParameter("remarks");

        try (Connection con = DBConnection.getConnection()) {
            // Find student_id from roll_no
            PreparedStatement ps1 = con.prepareStatement("SELECT student_id FROM students WHERE roll_no=?");
            ps1.setString(1, rollNo);
            ResultSet rs = ps1.executeQuery();

            if (rs.next()) {
                int studentId = rs.getInt("student_id");

                DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
                java.util.Date date = df.parse(attDateStr);
                java.sql.Date sqlDate = new java.sql.Date(date.getTime());

                PreparedStatement ps2 = con.prepareStatement(
                        "INSERT INTO attendance (student_id, att_date, status, remarks) VALUES (?, ?, ?, ?)");
                ps2.setInt(1, studentId);
                ps2.setDate(2, sqlDate);
                ps2.setString(3, status);
                ps2.setString(4, remarks);
                ps2.executeUpdate();

                response.getWriter().println("✅ Attendance Recorded Successfully!");
            } else {
                response.getWriter().println("❌ No student found with Roll No: " + rollNo);
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            response.getWriter().println("⚠️ Attendance already recorded for this date!");
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }
}
