# Student Management System

## Project overview

A beginner-friendly Java console application for managing student records. It stores records in PostgreSQL and accesses them with JDBC.

## Features

- Add a student with an ID, name, email, department, and age
- Display all students
- Search for a student by ID
- Update a student's name, email, department, and age
- Delete a student
- Exit the application

The application uses `PreparedStatement` for database operations and closes JDBC resources automatically.

## Technology stack

- Java 17
- Maven
- PostgreSQL
- JDBC with the PostgreSQL JDBC driver
- JUnit 5 and Mockito for automated tests

## Project files

- `pom.xml` — Maven project settings, Java 17 compiler configuration, PostgreSQL JDBC driver, and run command configuration.
- `src/main/java/com/example/studentmanagement/Student.java` — student data model.
- `src/main/java/com/example/studentmanagement/StudentDAO.java` — database operations for student records.
- `src/main/java/com/example/studentmanagement/DatabaseConnection.java` — reads database settings from environment variables and opens JDBC connections.
- `src/main/java/com/example/studentmanagement/Main.java` — console menu, input handling, and calls to the DAO.
- `database.sql` — creates the `students` table.
- `src/test/java/com/example/studentmanagement/` — JUnit tests for console workflows, DAO behavior, and connection failures.
- `.gitignore` — excludes build output, credentials files, compiled files, and IDE-local files.

## Prerequisites

- JDK 17
- Maven
- PostgreSQL

Check the installed tools:

```text
java -version
mvn -version
```

## Database setup

1. Create a PostgreSQL database for the application, for example `student_management`.
2. Connect to that database using `psql` or a database client.
3. Run the contents of `database.sql` in that database. For example:

   ```text
   psql -U YOUR_POSTGRES_USER -d student_management -f database.sql
   ```

The SQL file creates the `students` table; it does not create the PostgreSQL database itself. It also adds the unique email constraint to an existing `students` table if needed. If existing rows have duplicate email addresses, resolve those duplicates before running the SQL file.
Student IDs are unique because `id` is the primary key, and email addresses must also be unique.

## Configure database credentials

The application does not assume a username or password. Set these environment variables before running it:

- `STUDENT_DB_URL` — JDBC URL, such as `jdbc:postgresql://localhost:5432/student_management`
- `STUDENT_DB_USERNAME` — your PostgreSQL username
- `STUDENT_DB_PASSWORD` — your PostgreSQL password

For PowerShell, replace the example values with your own:

```powershell
$env:STUDENT_DB_URL = "jdbc:postgresql://localhost:5432/student_management"
$env:STUDENT_DB_USERNAME = "YOUR_POSTGRES_USER"
$env:STUDENT_DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
```

These settings apply to the current PowerShell session. Do not put real passwords in source control.

## Build and run

From the project directory:

```text
mvn clean compile
mvn exec:java
```

The application prints a menu in the terminal. Enter the number for the operation you want to perform. A student ID must be a positive integer; IDs are entered manually and must be unique.

## Automated tests

Run the automated tests with:

```text
mvn test
```

The JUnit tests use synthetic records, an in-memory DAO for console workflows, and mocked JDBC connections for DAO behavior. The connection-failure test only targets a temporary, closed localhost port; no student database is accessed or modified.
