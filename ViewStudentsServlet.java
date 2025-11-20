package com.student.servlet;

import com.student.util.DBConnection;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/viewStudents")
public class ViewStudentsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement()) {

            String query = "SELECT s.student_id, s.roll_no, s.first_name, s.last_name, s.class, "
                         + "sem1.subject AS sem1_sub, sem1.marks_obtained AS sem1_marks, "
                         + "sem2.subject AS sem2_sub, sem2.marks_obtained AS sem2_marks, "
                         + "att.status AS attendance_status "
                         + "FROM students s "
                         + "LEFT JOIN sem1_marks sem1 ON s.student_id = sem1.student_id "
                         + "LEFT JOIN sem2_marks sem2 ON s.student_id = sem2.student_id "
                         + "LEFT JOIN attendance att ON s.student_id = att.student_id";

            ResultSet rs = stmt.executeQuery(query);

            response.getWriter().println("<h2 style='text-align:center;'>Student Report</h2>");
            response.getWriter().println("<table border='1' style='width:80%; margin:auto; text-align:center;'>");
            response.getWriter().println("<tr>"
                    + "<th>ID</th><th>Roll No</th><th>Name</th><th>Class</th>"
                    + "<th>Sem1 Subject</th><th>Sem1 Marks</th>"
                    + "<th>Sem2 Subject</th><th>Sem2 Marks</th>"
                    + "<th>Attendance</th>"
                    + "</tr>");

            while (rs.next()) {
                response.getWriter().println("<tr>"
                        + "<td>" + rs.getInt("student_id") + "</td>"
                        + "<td>" + rs.getString("roll_no") + "</td>"
                        + "<td>" + rs.getString("first_name") + " " + rs.getString("last_name") + "</td>"
                        + "<td>" + rs.getString("class") + "</td>"
                        + "<td>" + rs.getString("sem1_sub") + "</td>"
                        + "<td>" + rs.getInt("sem1_marks") + "</td>"
                        + "<td>" + rs.getString("sem2_sub") + "</td>"
                        + "<td>" + rs.getInt("sem2_marks") + "</td>"
                        + "<td>" + rs.getString("attendance_status") + "</td>"
                        + "</tr>");
            }

            response.getWriter().println("</table>");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }
}
