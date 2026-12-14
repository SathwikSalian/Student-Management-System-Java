package com.example.studentmanagement;

public class Student {
    private final int id;
    private final String name;
    private final String email;
    private final String department;
    private final int age;

    public Student(int id, String name, String email, String department, int age) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.department = department;
        this.age = age;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getDepartment() {
        return department;
    }

    public int getAge() {
        return age;
    }
}
