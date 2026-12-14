package com.example.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.net.ServerSocket;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

class DatabaseConnectionTest {
    @Test
    void reportsFailureWhenPostgresServerIsUnavailable() throws IOException {
        int unusedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            unusedPort = socket.getLocalPort();
        }

        SQLException error = assertThrows(
                SQLException.class,
                () -> DatabaseConnection.openConnection(
                        "jdbc:postgresql://127.0.0.1:" + unusedPort
                                + "/synthetic_test?connectTimeout=1",
                        "synthetic_user",
                        "synthetic_password"));

        assertNotNull(error.getMessage());
    }
}
