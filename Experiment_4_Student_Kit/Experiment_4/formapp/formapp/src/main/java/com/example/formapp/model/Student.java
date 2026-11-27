package com.example.formapp.model;

/**
 * MODEL (form-backing object).
 * Spring fills these fields from the form inputs that have the SAME names
 * (name, email, department). This is called "data binding".
 */
public class Student {

    private String name;
    private String email;
    private String department;

    // Getters and setters - Spring uses the setters to put the form values in
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
