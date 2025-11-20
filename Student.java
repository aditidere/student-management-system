package com.student.model;

import java.util.Date;

public class Student {
    private int studentId;
    private String rollNo;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private Date dob;
    private String className;

    // Constructors
    public Student() {}

    public Student(int studentId, String rollNo, String firstName, String lastName, String email, String phone, Date dob, String className) {
        this.studentId = studentId;
        this.rollNo = rollNo;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phone = phone;
        this.dob = dob;
        this.className = className;
    }

    // Getters & Setters
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Date getDob() { return dob; }
    public void setDob(Date dob) { this.dob = dob; }
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
