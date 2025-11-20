package com.student.servlet;

import com.student.util.DBConnection;
import java.io.IOException;
import java.sql.*;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/UpdateStudentSaveServlet")
public class UpdateStudentSaveServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        int studentId = Integer.parseInt(request.getParameter("student_id"));
        String firstName = request.getParameter("first_name");
        String lastName = request.getParameter("last_name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String className = request.getParameter("class");

        String sem1Subject = request.getParameter("sem1_subject");
        int sem1Marks = Integer.parseInt(request.getParameter("sem1_marks"));

        String sem2Subject = request.getParameter("sem2_subject");
        int sem2Marks = Integer.parseInt(request.getParameter("sem2_marks"));

        String attendanceStatus = request.getParameter("attendance_status");
        String attendanceRemarks = request.getParameter("attendance_remarks");

        // Use try-with-resources so connection auto closes safely
        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.getWriter().println("❌ Database connection failed!");
                return;
            }

            // --- Update student basic info
            try (PreparedStatement psStudent = con.prepareStatement(
                    "UPDATE students SET first_name=?, last_name=?, email=?, phone=?, class=? WHERE student_id=?")) {
                psStudent.setString(1, firstName);
                psStudent.setString(2, lastName);
                psStudent.setString(3, email);
                psStudent.setString(4, phone);
                psStudent.setString(5, className);
                psStudent.setInt(6, studentId);
                psStudent.executeUpdate();
            }

            // --- Update sem1_marks
            try (PreparedStatement psSem1 = con.prepareStatement(
                    "UPDATE sem1_marks SET subject=?, marks_obtained=? WHERE student_id=?")) {
                psSem1.setString(1, sem1Subject);
                psSem1.setInt(2, sem1Marks);
                psSem1.setInt(3, studentId);
                psSem1.executeUpdate();
            }

            // --- Update sem2_marks
            try (PreparedStatement psSem2 = con.prepareStatement(
                    "UPDATE sem2_marks SET subject=?, marks_obtained=? WHERE student_id=?")) {
                psSem2.setString(1, sem2Subject);
                psSem2.setInt(2, sem2Marks);
                psSem2.setInt(3, studentId);
                psSem2.executeUpdate();
            }

            // --- Update attendance (latest entry for today)
            int rowsUpdated = 0;
            try (PreparedStatement psAttendance = con.prepareStatement(
                    "UPDATE attendance SET status=?, remarks=? WHERE student_id=? AND att_date=CURDATE()")) {
                psAttendance.setString(1, attendanceStatus);
                psAttendance.setString(2, attendanceRemarks);
                psAttendance.setInt(3, studentId);
                rowsUpdated = psAttendance.executeUpdate();
            }

            // Insert new attendance if today's entry doesn't exist
            if (rowsUpdated == 0) {
                try (PreparedStatement psInsertAtt = con.prepareStatement(
                        "INSERT INTO attendance (student_id, att_date, status, remarks) VALUES (?, CURDATE(), ?, ?)")) {
                    psInsertAtt.setInt(1, studentId);
                    psInsertAtt.setString(2, attendanceStatus);
                    psInsertAtt.setString(3, attendanceRemarks);
                    psInsertAtt.executeUpdate();
                }
            }

            response.getWriter().println("✅ Student, Marks, and Attendance Updated Successfully!");

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }
}
