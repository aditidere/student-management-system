package com.student.servlet;

import com.student.util.DBConnection;
import java.io.IOException;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/AddStudentServlet")
public class AddStudentServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        // Get parameters from form
        String rollNo = request.getParameter("rollNo");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String dobStr = request.getParameter("dob");
        String className = request.getParameter("className");

        String sem1Subject = request.getParameter("sem1_subject");
        String sem1MarksStr = request.getParameter("sem1_marks");

        String sem2Subject = request.getParameter("sem2_subject");
        String sem2MarksStr = request.getParameter("sem2_marks");

        String attendanceStatus = request.getParameter("attendance_status");
        String attendanceRemarks = request.getParameter("attendance_remarks");

        // Basic validation
        if (rollNo == null || rollNo.trim().isEmpty()) {
            response.getWriter().println("❌ Roll Number cannot be empty!");
            return;
        }

        if (firstName == null || firstName.trim().isEmpty()) {
            response.getWriter().println("❌ First Name cannot be empty!");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                response.getWriter().println("❌ Database connection failed!");
                return;
            }

            // --- Parse DOB
            Date dob = null;
            if (dobStr != null && !dobStr.isEmpty()) {
                dob = new SimpleDateFormat("yyyy-MM-dd").parse(dobStr);
            }

            // --- Insert into students table
            String sqlStudent = "INSERT INTO students (roll_no, first_name, last_name, email, phone, dob, class) VALUES (?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement psStudent = con.prepareStatement(sqlStudent, Statement.RETURN_GENERATED_KEYS);
            psStudent.setString(1, rollNo);
            psStudent.setString(2, firstName);
            psStudent.setString(3, lastName);
            psStudent.setString(4, email);
            psStudent.setString(5, phone);
            psStudent.setDate(6, dob != null ? new java.sql.Date(dob.getTime()) : null);
            psStudent.setString(7, className);

            int rows = psStudent.executeUpdate();

            if (rows > 0) {
                ResultSet rsKeys = psStudent.getGeneratedKeys();
                if (rsKeys.next()) {
                    int studentId = rsKeys.getInt(1);

                    // --- Insert Semester 1 marks
                    if (sem1Subject != null && !sem1Subject.trim().isEmpty() && sem1MarksStr != null && !sem1MarksStr.isEmpty()) {
                        int sem1Marks = Integer.parseInt(sem1MarksStr);
                        PreparedStatement psSem1 = con.prepareStatement(
                            "INSERT INTO sem1_marks (student_id, subject, marks_obtained) VALUES (?, ?, ?)"
                        );
                        psSem1.setInt(1, studentId);
                        psSem1.setString(2, sem1Subject);
                        psSem1.setInt(3, sem1Marks);
                        psSem1.executeUpdate();
                    }

                    // --- Insert Semester 2 marks
                    if (sem2Subject != null && !sem2Subject.trim().isEmpty() && sem2MarksStr != null && !sem2MarksStr.isEmpty()) {
                        int sem2Marks = Integer.parseInt(sem2MarksStr);
                        PreparedStatement psSem2 = con.prepareStatement(
                            "INSERT INTO sem2_marks (student_id, subject, marks_obtained) VALUES (?, ?, ?)"
                        );
                        psSem2.setInt(1, studentId);
                        psSem2.setString(2, sem2Subject);
                        psSem2.setInt(3, sem2Marks);
                        psSem2.executeUpdate();
                    }

                    // --- Insert Attendance
                    if (attendanceStatus != null && !attendanceStatus.trim().isEmpty()) {
                        PreparedStatement psAtt = con.prepareStatement(
                            "INSERT INTO attendance (student_id, att_date, status, remarks) VALUES (?, CURDATE(), ?, ?)"
                        );
                        psAtt.setInt(1, studentId);
                        psAtt.setString(2, attendanceStatus);
                        psAtt.setString(3, attendanceRemarks);
                        psAtt.executeUpdate();
                    }

                    response.getWriter().println("✅ Student Added Successfully with Marks & Attendance!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("❌ Error: " + e.getMessage());
        }
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.getWriter().println("Servlet is running! Use POST to add student.");
    }
}
