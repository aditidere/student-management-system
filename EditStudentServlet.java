package com.student.servlet;

import com.student.util.DBConnection;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/EditStudentServlet")
public class EditStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String rollNo = request.getParameter("rollNo");
        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection()) {

            PreparedStatement ps = con.prepareStatement(
                "SELECT s.student_id, s.first_name, s.last_name, s.email, s.phone, s.class, "
                + "sem1.subject AS sem1_sub, sem1.marks_obtained AS sem1_marks, "
                + "sem2.subject AS sem2_sub, sem2.marks_obtained AS sem2_marks, "
                + "att.status AS attendance_status, att.remarks AS attendance_remarks "
                + "FROM students s "
                + "LEFT JOIN sem1_marks sem1 ON s.student_id = sem1.student_id "
                + "LEFT JOIN sem2_marks sem2 ON s.student_id = sem2.student_id "
                + "LEFT JOIN attendance att ON s.student_id = att.student_id "
                + "WHERE s.roll_no = ?"
            );
            ps.setString(1, rollNo);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Existing form generation code remains the same
                response.getWriter().println("<h2>Update Student Details</h2>");
                response.getWriter().println("<form action='UpdateStudentSaveServlet' method='post'>");
                response.getWriter().println("<input type='hidden' name='student_id' value='" + rs.getInt("student_id") + "'>");
                response.getWriter().println("First Name: <input type='text' name='first_name' value='" + rs.getString("first_name") + "'><br>");
                response.getWriter().println("Last Name: <input type='text' name='last_name' value='" + rs.getString("last_name") + "'><br>");
                response.getWriter().println("Email: <input type='email' name='email' value='" + rs.getString("email") + "'><br>");
                response.getWriter().println("Phone: <input type='text' name='phone' value='" + rs.getString("phone") + "'><br>");
                response.getWriter().println("Class: <input type='text' name='class' value='" + rs.getString("class") + "'><br>");
                response.getWriter().println("<h3>Semester 1</h3>");
                response.getWriter().println("Subject: <input type='text' name='sem1_subject' value='" + rs.getString("sem1_sub") + "'>");
                response.getWriter().println("Marks: <input type='number' name='sem1_marks' value='" + rs.getInt("sem1_marks") + "'><br>");
                response.getWriter().println("<h3>Semester 2</h3>");
                response.getWriter().println("Subject: <input type='text' name='sem2_subject' value='" + rs.getString("sem2_sub") + "'>");
                response.getWriter().println("Marks: <input type='number' name='sem2_marks' value='" + rs.getInt("sem2_marks") + "'><br>");
                response.getWriter().println("<h3>Attendance</h3>");
                response.getWriter().println("Status: <input type='text' name='attendance_status' value='" + rs.getString("attendance_status") + "'>");
                response.getWriter().println("Remarks: <input type='text' name='attendance_remarks' value='" + rs.getString("attendance_remarks") + "'><br><br>");
                response.getWriter().println("<button type='submit'>Update Student</button>");
                response.getWriter().println("</form>");
            } else {
                response.getWriter().println("❌ Student not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }
}
