package com.example.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentDAOTest {
    private Connection connection;
    private PreparedStatement statement;
    private StudentDAO studentDAO;

    @BeforeEach
    void setUp() throws SQLException {
        connection = mock(Connection.class);
        statement = mock(PreparedStatement.class);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        studentDAO = new StudentDAO(() -> connection);
    }

    @Test
    void addStudentBindsAllValuesAndUsesPreparedStatement() throws SQLException {
        Student student = new Student(10, "O'Neil", "qa@example.test", "Computing", 20);

        studentDAO.addStudent(student);

        verify(connection).prepareStatement(
                "INSERT INTO students (id, name, email, department, age) VALUES (?, ?, ?, ?, ?)");
        verify(statement).setInt(1, 10);
        verify(statement).setString(2, "O'Neil");
        verify(statement).setString(3, "qa@example.test");
        verify(statement).setString(4, "Computing");
        verify(statement).setInt(5, 20);
        verify(statement).executeUpdate();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void addStudentPropagatesDuplicateIdConstraintErrors() throws SQLException {
        when(statement.executeUpdate()).thenThrow(new SQLException("duplicate key"));

        SQLException error = assertThrows(
                SQLException.class,
                () -> studentDAO.addStudent(
                        new Student(10, "Synthetic", "synthetic@example.test", "Computing", 20)));

        assertEquals("duplicate key", error.getMessage());
    }

    @Test
    void getAllStudentsReadsEveryRecord() throws SQLException {
        ResultSet results = mock(ResultSet.class);
        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(true, true, false);
        when(results.getInt("id")).thenReturn(10, 11);
        when(results.getString("name")).thenReturn("Synthetic One", "Synthetic Two");
        when(results.getString("email")).thenReturn("one@example.test", "two@example.test");
        when(results.getString("department")).thenReturn("Math", "Science");
        when(results.getInt("age")).thenReturn(19, 20);

        List<Student> students = studentDAO.getAllStudents();

        assertEquals(2, students.size());
        assertEquals("Synthetic One", students.get(0).getName());
        assertEquals(11, students.get(1).getId());
        verify(connection).prepareStatement(
                "SELECT id, name, email, department, age FROM students ORDER BY id");
        verify(results).close();
        verify(statement).close();
        verify(connection).close();
    }

    @Test
    void getAllStudentsReturnsEmptyWhenNoRowsExist() throws SQLException {
        ResultSet results = mock(ResultSet.class);
        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(false);

        assertTrue(studentDAO.getAllStudents().isEmpty());
    }

    @Test
    void getStudentByIdReturnsMatchingStudent() throws SQLException {
        configureStudentResult(10, "Synthetic Student");

        Optional<Student> found = studentDAO.getStudentById(10);

        assertTrue(found.isPresent());
        assertEquals("Synthetic Student", found.orElseThrow().getName());
        verify(connection).prepareStatement(
                "SELECT id, name, email, department, age FROM students WHERE id = ?");
        verify(statement).setInt(1, 10);
    }

    @Test
    void getStudentByIdReturnsEmptyWhenIdDoesNotExist() throws SQLException {
        ResultSet results = mock(ResultSet.class);
        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(false);

        assertTrue(studentDAO.getStudentById(999).isEmpty());
    }

    @Test
    void updateStudentBindsValuesAndReportsWhetherARecordChanged() throws SQLException {
        when(statement.executeUpdate()).thenReturn(1);
        Student updated = new Student(10, "Updated Student", "updated@example.test", "Physics", 21);

        assertTrue(studentDAO.updateStudent(updated));

        verify(connection).prepareStatement(
                "UPDATE students SET name = ?, email = ?, department = ?, age = ? WHERE id = ?");
        verify(statement).setString(1, "Updated Student");
        verify(statement).setString(2, "updated@example.test");
        verify(statement).setString(3, "Physics");
        verify(statement).setInt(4, 21);
        verify(statement).setInt(5, 10);
    }

    @Test
    void updateStudentReturnsFalseWhenIdDoesNotExist() throws SQLException {
        when(statement.executeUpdate()).thenReturn(0);

        assertFalse(studentDAO.updateStudent(
                new Student(999, "Missing", "missing@example.test", "History", 20)));
    }

    @Test
    void deleteStudentReportsWhetherARecordWasRemoved() throws SQLException {
        when(statement.executeUpdate()).thenReturn(1, 0);

        assertTrue(studentDAO.deleteStudent(10));
        assertFalse(studentDAO.deleteStudent(999));
        verify(connection, times(2)).prepareStatement("DELETE FROM students WHERE id = ?");
        verify(statement).setInt(1, 10);
        verify(statement).setInt(1, 999);
    }

    @Test
    void databaseErrorsPropagateToTheConsoleLayer() {
        StudentDAO brokenDAO = new StudentDAO(() -> {
            throw new SQLException("synthetic connection failure");
        });

        SQLException error = assertThrows(SQLException.class, brokenDAO::getAllStudents);

        assertEquals("synthetic connection failure", error.getMessage());
    }

    private void configureStudentResult(int id, String name) throws SQLException {
        ResultSet results = mock(ResultSet.class);
        when(statement.executeQuery()).thenReturn(results);
        when(results.next()).thenReturn(true);
        when(results.getInt("id")).thenReturn(id);
        when(results.getString("name")).thenReturn(name);
        when(results.getString("email")).thenReturn("student@example.test");
        when(results.getString("department")).thenReturn("Computing");
        when(results.getInt("age")).thenReturn(20);
    }
}
