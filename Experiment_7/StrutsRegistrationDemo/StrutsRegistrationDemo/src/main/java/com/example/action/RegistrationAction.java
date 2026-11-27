package com.example.action;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.SimpleDateFormat;

import org.apache.struts2.interceptor.validation.SkipValidation;

import com.example.dao.DatabaseConnection;
import com.opensymphony.xwork2.ActionSupport;

/**
 * Handles the user registration form.
 *
 * Two actions in struts.xml use this class:
 *   registerForm -> execute()  : only shows the empty form
 *   register     -> register() : validates the input and saves it in MySQL
 */
public class RegistrationAction extends ActionSupport {

    private static final long serialVersionUID = 1L;

    // Form fields. The names MUST match the "name" attributes in register.jsp.
    private String username;
    private String email;
    private String password;
    private String dob;          // date of birth typed as dd-MM-yyyy

    /**
     * Shows the empty form.
     * @SkipValidation stops validate() from running here,
     * otherwise the user would see "required" errors before typing anything.
     */
    @Override
    @SkipValidation
    public String execute() {
        return INPUT;
    }

    /**
     * Runs automatically BEFORE register() (the validation interceptor calls it).
     * If any field error is added, Struts returns "input" and register() is NOT called.
     */
    @Override
    public void validate() {
        if (username == null || username.trim().isEmpty()) {
            addFieldError("username", "Username is required.");
        }

        if (email == null || email.trim().isEmpty()) {
            addFieldError("email", "Email is required.");
        } else if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            addFieldError("email", "Invalid email format.");
        }

        if (password == null || password.trim().length() < 6) {
            addFieldError("password", "Password must have at least 6 characters.");
        }

        if (dob == null || dob.trim().isEmpty()) {
            addFieldError("dob", "Date of birth is required (dd-MM-yyyy).");
        } else {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                sdf.setLenient(false);            // reject dates like 31-02-2000
                sdf.parse(dob.trim());
            } catch (Exception ex) {
                addFieldError("dob", "Invalid date. Use the format dd-MM-yyyy.");
            }
        }
    }

    /**
     * Saves the new user in the "users" table.
     * Called only when validate() found no errors.
     */
    public String register() {
        // try-with-resources closes the connection automatically
        try (Connection con = DatabaseConnection.getConnection()) {

            // 1. Check that the username and email are not already taken
            try (PreparedStatement check = con.prepareStatement(
                    "SELECT id FROM users WHERE username = ? OR email = ?")) {
                check.setString(1, username.trim());
                check.setString(2, email.trim());
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next()) {
                        addActionError("Username or Email already exists.");
                        return INPUT;
                    }
                }
            }

            // 2. Convert the dob text (dd-MM-yyyy) into java.sql.Date for the DATE column
            SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
            java.util.Date parsed = sdf.parse(dob.trim());
            Date sqlDob = new Date(parsed.getTime());

            // 3. Insert the new row. PreparedStatement protects against SQL injection.
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users (username, email, password, dob) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, username.trim());
                ps.setString(2, email.trim());
                ps.setString(3, password);        // plain text for the demo (see the BCrypt section in the guide)
                ps.setDate(4, sqlDob);

                int inserted = ps.executeUpdate();   // number of rows inserted
                if (inserted > 0) {
                    return SUCCESS;
                }
                addActionError("Registration failed. Please try again.");
                return ERROR;
            }

        } catch (Exception e) {
            e.printStackTrace();                     // full error in the Eclipse console
            addActionError("Database error: " + e.getMessage());
            return ERROR;
        }
    }

    // ----- Getters and setters (Struts uses them to move data between the form and this class) -----
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getDob() { return dob; }
    public void setDob(String dob) { this.dob = dob; }
}
