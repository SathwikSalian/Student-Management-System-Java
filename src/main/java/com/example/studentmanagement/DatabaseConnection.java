package com.example.studentmanagement;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConnection {
    private static final String URL_VARIABLE = "STUDENT_DB_URL";
    private static final String USER_VARIABLE = "STUDENT_DB_USERNAME";
    private static final String PASSWORD_VARIABLE = "STUDENT_DB_PASSWORD";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = requiredEnvironmentVariable(URL_VARIABLE);
        String username = requiredEnvironmentVariable(USER_VARIABLE);
        String password = requiredEnvironmentVariable(PASSWORD_VARIABLE);
        return openConnection(url, username, password);
    }

    static Connection openConnection(String url, String username, String password) throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private static String requiredEnvironmentVariable(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new SQLException(
                    "Missing environment variable " + name
                            + ". Configure the database settings as described in README.md.");
        }
        return value;
    }
}
