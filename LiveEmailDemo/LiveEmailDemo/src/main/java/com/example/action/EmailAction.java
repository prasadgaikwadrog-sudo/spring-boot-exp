package com.example.action;

import com.opensymphony.xwork2.ActionSupport;

public class EmailAction extends ActionSupport {
	// ActionSupport: Extending this built-in Struts class provides us ready-to-use features like validation and error handling.
    
    // Variable name should match the <s:textfield name="email"> in JSP
    private String email;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String execute() {
        return SUCCESS; // Pre-defined constant in ActionSupport
    }

    @Override
    public void validate() {
    	// Validate() Method: This method is automatically called before execute(). 
        // 1. Check if email is empty
        if (email == null || email.trim().isEmpty()) {
            addFieldError("email", "Email field cannot be empty!");
        } 
        // 2. Check if email matches correct format using Regular Expression
        else if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            addFieldError("email", "Invalid email format!");
        }
    }
}