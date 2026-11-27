package com.example.action;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Map;

import org.apache.struts2.interceptor.SessionAware;
import org.apache.struts2.interceptor.validation.SkipValidation;

import com.example.dao.DatabaseConnection;
import com.opensymphony.xwork2.ActionSupport;

/**
 * Simple login that checks the username and password against the "users" table.
 *
 *   loginForm -> execute() : shows the empty login form
 *   login     -> doLogin() : checks the credentials
 *
 * SessionAware: Struts gives us the HTTP session as a Map, so we can store the logged-in user.
 */
public class LoginAction extends ActionSupport implements SessionAware {

    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private Map<String, Object> session;

    /** Shows the empty login form (no validation). */
    @Override
    @SkipValidation
    public String execute() {
        return INPUT;
    }

    /** Runs before doLogin(): both fields must be filled. */
    @Override
    public void validate() {
        if (username == null || username.trim().isEmpty()) {
            addFieldError("username", "Username is required.");
        }
        if (password == null || password.isEmpty()) {
            addFieldError("password", "Password is required.");
        }
    }

    /** Checks the credentials in MySQL. */
    public String doLogin() {
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT id FROM users WHERE username = ? AND password = ?")) {

            ps.setString(1, username.trim());
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    session.put("USER", username.trim());   // remember the user in the session
                    return SUCCESS;
                }
            }
            addActionError("Invalid username or password.");
            return INPUT;

        } catch (Exception e) {
            e.printStackTrace();
            addActionError("Database error: " + e.getMessage());
            return ERROR;
        }
    }

    /** Called by Struts (servletConfig interceptor) before the action method runs. */
    @Override
    public void setSession(Map<String, Object> session) {
        this.session = session;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
