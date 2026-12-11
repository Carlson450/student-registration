package com.chuka.registration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Holds the connection details in one place. */
public class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/student_registration";
    private static final String USER = "root";
    // XAMPP's root user has no password. If yours has one, put it here.
    private static final String PASSWORD = "";

    /**
     * Opens a new connection to the student_registration database.
     *
     * @return an open connection (the caller must close it)
     * @throws SQLException if MySQL cannot be reached or the login is refused
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
