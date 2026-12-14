package com.example.studentmanagement;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void addRejectsBlankFieldsInvalidAgeAndDuplicateId() {
        MemoryStudentDAO dao = new MemoryStudentDAO();
        String output = runConsole(
                "1\n10\n\nSynthetic Student\n\nstudent@example.test\nComputer Science\n"
                        + "not-a-number\n0\n20\n"
                        + "1\n10\nDuplicate\nother@example.test\nMath\n21\n6\n",
                dao);

        assertTrue(output.contains("This value cannot be empty."));
        assertTrue(output.contains("Please enter a valid whole number."));
        assertTrue(output.contains("Please enter a number greater than zero."));
        assertTrue(output.contains("Student added successfully."));
        assertTrue(output.contains("Database operation failed: duplicate student ID"));
        assertEquals("Synthetic Student", dao.students.get(10).getName());
    }

    @Test
    void duplicateEmailShowsFriendlyMessage() {
        MemoryStudentDAO dao = new MemoryStudentDAO();
        dao.students.put(12, student(12, "Existing Student"));

        String output = runConsole(
                "1\n13\nAnother Student\nstudent12@example.test\nMath\n21\n6\n",
                dao);

        assertTrue(output.contains(
                "That email address is already assigned to another student. "
                        + "Please use a different email address."));
        assertFalse(output.contains("Database operation failed:"));
        assertEquals(1, dao.students.size());
    }

    @Test
    void displayHandlesEmptyAndPrintsStoredStudentDetails() {
        MemoryStudentDAO emptyDAO = new MemoryStudentDAO();
        String emptyOutput = runConsole("2\n6\n", emptyDAO);
        assertTrue(emptyOutput.contains("No students found."));

        MemoryStudentDAO dao = new MemoryStudentDAO();
        dao.students.put(12, student(12, "Synthetic Record"));
        String output = runConsole("2\n6\n", dao);

        assertTrue(output.contains(
                "ID: 12 | Name: Synthetic Record | Email: student12@example.test"
                        + " | Department: Computing | Age: 20"));
    }

    @Test
    void searchHandlesExistingMissingAndInvalidIds() {
        MemoryStudentDAO dao = new MemoryStudentDAO();
        dao.students.put(12, student(12, "Found Student"));
        String output = runConsole("3\nbad-id\n12\n3\n999\n6\n", dao);

        assertTrue(output.contains("Please enter a valid whole number."));
        assertTrue(output.contains("Name: Found Student"));
        assertTrue(output.contains("No student found with ID 999."));
    }

    @Test
    void updateHandlesExistingMissingAndInvalidFields() {
        MemoryStudentDAO dao = new MemoryStudentDAO();
        dao.students.put(12, student(12, "Before Update"));
        String output = runConsole(
                "4\n999\n4\n12\nUpdated Student\nupdated@example.test\nPhysics\n"
                        + "invalid\n22\n6\n",
                dao);

        assertTrue(output.contains("No student found with ID 999."));
        assertTrue(output.contains("Please enter a valid whole number."));
        assertTrue(output.contains("Student updated successfully."));
        assertEquals("Updated Student", dao.students.get(12).getName());
        assertEquals(22, dao.students.get(12).getAge());
    }

    @Test
    void deleteHandlesExistingMissingAndConfirmsRemovedRecordCannotBeFound() {
        MemoryStudentDAO dao = new MemoryStudentDAO();
        dao.students.put(12, student(12, "To Be Deleted"));
        String output = runConsole("5\n12\n3\n12\n5\n12\n6\n", dao);

        assertTrue(output.contains("Student deleted successfully."));
        assertTrue(output.contains("No student found with ID 12."));
        assertEquals(2, countOccurrences(output, "No student found with ID 12."));
    }

    @Test
    void sqlExceptionsAreReportedAndTheApplicationCanContinue() {
        MemoryStudentDAO dao = new MemoryStudentDAO();
        dao.failOnRead = true;

        String output = runConsole("2\n6\n", dao);

        assertTrue(output.contains("Database operation failed: synthetic database failure"));
        assertTrue(output.contains("Goodbye!"));
    }

    @Test
    void endOfConsoleInputExitsWithoutAnUnhandledException() {
        String output = runConsole("1\n10\n", new MemoryStudentDAO());

        assertTrue(output.contains("Input ended. Exiting."));
    }

    private String runConsole(String input, StudentDAO dao) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream previousOut = System.out;
        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            new Main(new Scanner(input), dao).run();
        } finally {
            System.setOut(previousOut);
        }
        return output.toString(StandardCharsets.UTF_8);
    }

    private Student student(int id, String name) {
        return new Student(id, name, "student" + id + "@example.test", "Computing", 20);
    }

    private int countOccurrences(String text, String value) {
        return text.split(java.util.regex.Pattern.quote(value), -1).length - 1;
    }

    private static class MemoryStudentDAO extends StudentDAO {
        private final Map<Integer, Student> students = new HashMap<>();
        private boolean failOnRead;

        @Override
        public void addStudent(Student student) throws SQLException {
            if (students.containsKey(student.getId())) {
                throw new SQLException("duplicate student ID");
            }
            if (students.values().stream().anyMatch(existing ->
                    existing.getEmail().equals(student.getEmail()))) {
                throw new SQLException(
                        "duplicate key violates unique constraint \"students_email_key\"",
                        "23505");
            }
            students.put(student.getId(), student);
        }

        @Override
        public List<Student> getAllStudents() throws SQLException {
            if (failOnRead) {
                throw new SQLException("synthetic database failure");
            }
            return new ArrayList<>(students.values());
        }

        @Override
        public Optional<Student> getStudentById(int id) {
            return Optional.ofNullable(students.get(id));
        }

        @Override
        public boolean updateStudent(Student student) {
            if (!students.containsKey(student.getId())) {
                return false;
            }
            students.put(student.getId(), student);
            return true;
        }

        @Override
        public boolean deleteStudent(int id) {
            return students.remove(id) != null;
        }
    }
}
