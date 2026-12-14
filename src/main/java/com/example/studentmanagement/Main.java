package com.example.studentmanagement;

import java.sql.SQLException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private final Scanner scanner;
    private final StudentDAO studentDAO;

    public Main() {
        this(new Scanner(System.in), new StudentDAO());
    }

    Main(Scanner scanner, StudentDAO studentDAO) {
        this.scanner = scanner;
        this.studentDAO = studentDAO;
    }

    public static void main(String[] args) {
        new Main().run();
    }

    void run() {
        System.out.println("Welcome to the Student Management System");

        try {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInteger("Choose an option: ");

                switch (choice) {
                    case 1 -> runDatabaseAction(this::addStudent);
                    case 2 -> runDatabaseAction(this::displayStudents);
                    case 3 -> runDatabaseAction(this::searchStudent);
                    case 4 -> runDatabaseAction(this::updateStudent);
                    case 5 -> runDatabaseAction(this::deleteStudent);
                    case 6 -> {
                        running = false;
                        System.out.println("Goodbye!");
                    }
                    default -> System.out.println("Please choose an option from 1 to 6.");
                }
            }
        } catch (NoSuchElementException exception) {
            System.out.println("Input ended. Exiting.");
        } finally {
            scanner.close();
        }
    }

    private void printMenu() {
        System.out.println();
        System.out.println("1. Add a student");
        System.out.println("2. Display all students");
        System.out.println("3. Search for a student by ID");
        System.out.println("4. Update a student");
        System.out.println("5. Delete a student");
        System.out.println("6. Exit");
    }

    private void addStudent() throws SQLException {
        Student student = readStudentDetails(readPositiveInteger("Student ID: "));
        studentDAO.addStudent(student);
        System.out.println("Student added successfully.");
    }

    private void displayStudents() throws SQLException {
        List<Student> students = studentDAO.getAllStudents();
        if (students.isEmpty()) {
            System.out.println("No students found.");
            return;
        }
        students.forEach(this::printStudent);
    }

    private void searchStudent() throws SQLException {
        int id = readPositiveInteger("Student ID to search: ");
        Optional<Student> student = studentDAO.getStudentById(id);
        if (student.isPresent()) {
            printStudent(student.get());
        } else {
            System.out.println("No student found with ID " + id + ".");
        }
    }

    private void updateStudent() throws SQLException {
        int id = readPositiveInteger("Student ID to update: ");
        if (studentDAO.getStudentById(id).isEmpty()) {
            System.out.println("No student found with ID " + id + ".");
            return;
        }

        Student updatedStudent = readStudentDetails(id);
        if (studentDAO.updateStudent(updatedStudent)) {
            System.out.println("Student updated successfully.");
        } else {
            System.out.println("The student could not be updated.");
        }
    }

    private void deleteStudent() throws SQLException {
        int id = readPositiveInteger("Student ID to delete: ");
        if (studentDAO.deleteStudent(id)) {
            System.out.println("Student deleted successfully.");
        } else {
            System.out.println("No student found with ID " + id + ".");
        }
    }

    private Student readStudentDetails(int id) {
        String name = readNonBlank("Name: ");
        String email = readNonBlank("Email: ");
        String department = readNonBlank("Department: ");
        int age = readPositiveInteger("Age: ");
        return new Student(id, name, email, department, age);
    }

    private void printStudent(Student student) {
        System.out.printf(
                "ID: %d | Name: %s | Email: %s | Department: %s | Age: %d%n",
                student.getId(),
                student.getName(),
                student.getEmail(),
                student.getDepartment(),
                student.getAge());
    }

    private int readPositiveInteger(String prompt) {
        while (true) {
            int value = readInteger(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Please enter a number greater than zero.");
        }
    }

    private int readInteger(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Please enter a valid whole number.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("This value cannot be empty.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new NoSuchElementException("Console input has ended.");
        }
        return scanner.nextLine().trim();
    }

    private void runDatabaseAction(DatabaseAction action) {
        try {
            action.run();
        } catch (SQLException exception) {
            if (isDuplicateEmail(exception)) {
                System.out.println(
                        "That email address is already assigned to another student. "
                                + "Please use a different email address.");
            } else {
                System.out.println("Database operation failed: " + exception.getMessage());
            }
        }
    }

    private boolean isDuplicateEmail(SQLException exception) {
        for (SQLException current = exception; current != null; current = current.getNextException()) {
            if ("23505".equals(current.getSQLState())
                    && current.getMessage() != null
                    && current.getMessage().contains("students_email_key")) {
                return true;
            }
        }
        return false;
    }

    @FunctionalInterface
    private interface DatabaseAction {
        void run() throws SQLException;
    }
}
