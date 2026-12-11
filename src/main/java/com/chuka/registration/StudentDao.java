package com.chuka.registration;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** All SQL for the students table. Every value goes through a ? placeholder. */
public final class StudentDao {

    /** MySQL error code for a duplicate value in a UNIQUE column. */
    public static final int DUPLICATE_KEY = 1062;

    private StudentDao() {
    }

    /**
     * Saves one student.
     *
     * @param s the student to save
     * @throws SQLException if the save fails (error code 1062 means the registration number or email already exists)
     */
    public static void insert(Student s) throws SQLException {
        String sql = "INSERT INTO students (reg_no, full_name, email, phone, date_of_birth, gender, "
                + "programme, year_of_study, residence) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.regNo());
            ps.setString(2, s.fullName());
            ps.setString(3, s.email());
            ps.setString(4, s.phone());
            ps.setDate(5, Date.valueOf(s.dateOfBirth()));
            ps.setString(6, s.gender());
            ps.setString(7, s.programme());
            ps.setInt(8, s.yearOfStudy());
            ps.setString(9, s.residence().isBlank() ? null : s.residence());
            ps.executeUpdate();
        }
    }

    /**
     * Loads all students, newest first.
     *
     * @return the registered students
     * @throws SQLException if the query fails
     */
    public static List<Student> findAll() throws SQLException {
        String sql = "SELECT student_id, reg_no, full_name, email, phone, date_of_birth, gender, "
                + "programme, year_of_study, residence FROM students ORDER BY student_id DESC";
        List<Student> students = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String residence = rs.getString("residence");
                students.add(new Student(rs.getInt("student_id"), rs.getString("reg_no"),
                        rs.getString("full_name"), rs.getString("email"), rs.getString("phone"),
                        rs.getDate("date_of_birth").toLocalDate(), rs.getString("gender"),
                        rs.getString("programme"), rs.getInt("year_of_study"),
                        residence == null ? "" : residence));
            }
        }
        return students;
    }
}
