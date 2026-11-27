# Experiment 7: Struts 2 Web Application with Database Integration

**Course:** IT3508 Programming Lab II  
**Department:** Information Technology, Government College of Engineering, Karad  
**Prepared by:** Prof. Rehan I. Mokashi (Teaching Assistant, Government College of Engineering, Karad)

**Outcome:** Students will be able to develop a web application using the Struts framework with database integration.

---

## What you will build

A small **User Registration + Login** web application:

1. **Register page:** username, email, password and date of birth. The data is checked on the server and saved in a MySQL table.
2. **Login page:** checks the username and password against the same table.

![Finished registration page](images/exp7_02_register_form.png)

## What is in this folder

| File / Folder | What it is for |
|---|---|
| `Experiment_7_Guide.md` / `.pdf` | This guide (same content, two formats) |
| `database.sql` | SQL script that creates the database `strutsdb` and the table `users` |
| `Jar Files/` | All the JAR files you need (Struts 2.5.33 + MySQL Connector/J 8.4.0 + optional jBCrypt) |
| `Experiment_7_Required_JARs.zip` | The same JARs in one zip |
| `StrutsRegistrationDemo.zip` | The complete, tested Eclipse project. Use it **only to compare** if your own project does not work |
| `images/` | Pictures used in this guide |

## What you need

| Tool | Version |
|---|---|
| Eclipse IDE **for Enterprise Java and Web Developers** | any recent version |
| JDK | 8 or later (17 / 21 also work) |
| Apache Tomcat | **9.x** (not 10, see note below) |
| MySQL Server 8 (or XAMPP) | MySQL Workbench / command line / phpMyAdmin |
| Web browser | Chrome, Edge or Firefox |

> **Why Tomcat 9 and not 10?** Struts 2.5 uses the `javax.servlet` package. Tomcat 10 uses `jakarta.servlet`, so the Struts filter cannot start on it.

---

## How the application works

Every request first goes to the **Struts filter** (`web.xml`). The filter looks up the action name in **`struts.xml`**, fills the fields of the **Action class**, runs **`validate()`**, and only if there are no errors calls the action method that talks to **MySQL** through **JDBC**.

![Architecture of the application](images/exp7_architecture.png)

The same flow as a time line (one registration):

![Registration sequence](images/exp7_sequence.png)

---

## Step 1: Create the database

1. Start the MySQL server (in XAMPP click **Start** next to MySQL).
2. Open MySQL Workbench (or phpMyAdmin / the `mysql` command line).
3. Open the file **`database.sql`** from this folder and run it. It contains:

```sql
-- =====================================================================
-- Experiment 7 : Struts 2 Web Application with Database Integration
-- Run this script once in MySQL Workbench / MySQL command line / phpMyAdmin
-- =====================================================================

CREATE DATABASE IF NOT EXISTS strutsdb;
USE strutsdb;

CREATE TABLE IF NOT EXISTS users (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(100) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    dob         DATE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Demo user (plain-text password, for learning only)
INSERT IGNORE INTO users (username, email, password, dob)
VALUES ('admin', 'admin@example.com', 'admin123', '1990-01-01');

-- Check the data
SELECT * FROM users;
```

**Checkpoint:** the last `SELECT` shows one row: `admin | admin@example.com | admin123 | 1990-01-01`.

## Step 2: Add Tomcat 9 to Eclipse (skip if already done)

1. **Window → Preferences → Server → Runtime Environments → Add**.
2. Choose **Apache Tomcat v9.0** → **Next** → **Browse** to your Tomcat folder → **Finish**.

## Step 3: Create the Dynamic Web Project

1. **File → New → Dynamic Web Project**.
2. Project name: `StrutsRegistrationDemo`
3. Target runtime: **Apache Tomcat v9.0**
4. Click **Next → Next**, tick **Generate web.xml deployment descriptor**, click **Finish**.

## Step 4: Add the JAR files

Copy **all** the JARs from the `Jar Files` folder into `src/main/webapp/WEB-INF/lib` (drag and drop in Eclipse, or paste in Windows Explorer and press **F5** in Eclipse).

| JAR | Why it is needed |
|---|---|
| `struts2-core-2.5.33.jar` | Struts 2 framework (XWork is inside it from 2.5 onward) |
| `ognl`, `freemarker`, `javassist`, `commons-lang3`, `commons-io`, `commons-fileupload`, `commons-logging` | Libraries that Struts needs |
| `log4j-api`, `log4j-core` | Logging used by Struts |
| `mysql-connector-j-8.4.0.jar` | **JDBC driver**: lets Java talk to MySQL |
| `jbcrypt-0.4.jar` | *Optional*: only for the password-hashing extension at the end |

## Step 5: Check the folder structure

Create the packages and files so that your project looks like this:

```
StrutsRegistrationDemo
├─ src/main/java
│  ├─ com/example/dao
│  │  └─ DatabaseConnection.java
│  ├─ com/example/action
│  │  ├─ RegistrationAction.java
│  │  └─ LoginAction.java
│  ├─ struts.xml              <-- here, NOT inside WEB-INF
│  └─ log4j2.xml              <-- logging settings (optional)
└─ src/main/webapp
   ├─ css/style.css           <-- optional styling
   ├─ WEB-INF
   │  ├─ lib/                 <-- all JAR files
   │  └─ web.xml
   ├─ index.jsp
   ├─ register.jsp
   ├─ register-success.jsp
   ├─ login.jsp
   └─ login-success.jsp
```

> **Important:** the printed manual puts `struts.xml` inside `WEB-INF`. Struts reads it from the **classpath** (`WEB-INF/classes`), so it must be in `src/main/java`. Eclipse copies it to the right place when it builds the project.
> Older Eclipse versions use `src` instead of `src/main/java` and `WebContent` instead of `src/main/webapp`. Both work the same way.

## Step 6: Database helper class

Right-click `src/main/java` → **New → Class**. Package: `com.example.dao`, Name: `DatabaseConnection`.

```java
package com.example.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Small helper class that opens a JDBC connection to the MySQL database "strutsdb".
 *
 * Every action that needs the database calls DatabaseConnection.getConnection()
 * inside a try-with-resources block, so the connection is closed automatically.
 */
public class DatabaseConnection {

    // JDBC URL: database "strutsdb" on the local MySQL server (default port 3306).
    // useSSL=false                 -> no SSL needed on a lab machine
    // allowPublicKeyRetrieval=true -> needed by MySQL 8 when SSL is off
    // serverTimezone=UTC           -> avoids time-zone errors from the driver
    private static final String URL =
            "jdbc:mysql://localhost:3306/strutsdb"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";
    private static final String PASSWORD = "";       // TODO: put YOUR MySQL root password here (XAMPP default is empty)

    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL Connector/J driver class (from mysql-connector-j-8.x.jar).
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL driver not found. Copy mysql-connector-j-8.4.0.jar into WEB-INF/lib.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
```

> **Change the password!** Put your own MySQL root password in `PASSWORD`. For XAMPP it is usually empty (`""`).

## Step 7: Registration Action (with server-side validation)

Package: `com.example.action`, Name: `RegistrationAction`.

```java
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
```

| Code | Meaning |
|---|---|
| `extends ActionSupport` | Gives us `SUCCESS`, `INPUT`, `ERROR`, `addFieldError()`, `addActionError()` |
| `@SkipValidation` on `execute()` | When the empty form is opened, `validate()` must not run |
| `validate()` | Called by Struts **before** `register()`. Any `addFieldError()` stops the request and shows the form again |
| `addFieldError("email", ...)` | Error shown next to one field |
| `addActionError(...)` | Error for the whole form (e.g. duplicate user) |
| `PreparedStatement` with `?` | Safe SQL: protects against SQL injection |
| `try (Connection con = ...)` | try-with-resources: the connection is closed automatically |

## Step 8: Login Action

Package: `com.example.action`, Name: `LoginAction`.

```java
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
```

`SessionAware` gives the action a `Map` that is really the HTTP session. `session.put("USER", username)` remembers the user; JSP pages can read it as `#session.USER`.

## Step 9: struts.xml

Right-click `src/main/java` → **New → File** → name it `struts.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE struts PUBLIC
    "-//Apache Software Foundation//DTD Struts Configuration 2.5//EN"
    "http://struts.apache.org/dtds/struts-2.5.dtd">

<!--
    struts.xml = the "router" of the application.
    It maps every action name (URL) to a Java class + method, and every result name to a JSP.
    Location: src/main/java  (Eclipse copies it to WEB-INF/classes, where Struts looks for it).
-->
<struts>
    <package name="default" namespace="/" extends="struts-default">

        <!-- Show the empty registration form -->
        <action name="registerForm" class="com.example.action.RegistrationAction" method="execute">
            <result name="input">/register.jsp</result>
        </action>

        <!-- Submit the registration form: validate() runs first, then register() -->
        <action name="register" class="com.example.action.RegistrationAction" method="register">
            <result name="success">/register-success.jsp</result>
            <result name="input">/register.jsp</result>
            <result name="error">/register.jsp</result>
        </action>

        <!-- Show the empty login form -->
        <action name="loginForm" class="com.example.action.LoginAction" method="execute">
            <result name="input">/login.jsp</result>
        </action>

        <!-- Submit the login form: validate() runs first, then doLogin() -->
        <action name="login" class="com.example.action.LoginAction" method="doLogin">
            <result name="success">/login-success.jsp</result>
            <result name="input">/login.jsp</result>
            <result name="error">/login.jsp</result>
        </action>

    </package>
</struts>
```

| Action name (URL) | Class.method | Results |
|---|---|---|
| `registerForm` | `RegistrationAction.execute()` | `input` → register.jsp |
| `register` | `RegistrationAction.register()` | `success` → register-success.jsp, `input`/`error` → register.jsp |
| `loginForm` | `LoginAction.execute()` | `input` → login.jsp |
| `login` | `LoginAction.doLogin()` | `success` → login-success.jsp, `input`/`error` → login.jsp |

**Optional:** also create `src/main/java/log4j2.xml` (it removes the red *"No Log4j 2 configuration file found"* line from the console):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- Logging settings used by Struts (log4j2).
     Without this file the console shows "No Log4j 2 configuration file found". -->
<Configuration status="WARN">
    <Appenders>
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{HH:mm:ss} %-5level %c{1} - %msg%n"/>
        </Console>
    </Appenders>
    <Loggers>
        <Logger name="org.apache.struts2" level="warn"/>
        <Logger name="com.opensymphony.xwork2" level="warn"/>
        <Root level="warn">
            <AppenderRef ref="Console"/>
        </Root>
    </Loggers>
</Configuration>
```

## Step 10: web.xml

Open `src/main/webapp/WEB-INF/web.xml` and replace everything with:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns="http://xmlns.jcp.org/xml/ns/javaee"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee
                             http://xmlns.jcp.org/xml/ns/javaee/web-app_3_1.xsd"
         version="3.1">

    <display-name>Struts Registration Demo</display-name>

    <!-- The Struts 2 filter receives every request (/*) and hands it to the matching action -->
    <filter>
        <filter-name>struts2</filter-name>
        <filter-class>org.apache.struts2.dispatcher.filter.StrutsPrepareAndExecuteFilter</filter-class>
    </filter>

    <filter-mapping>
        <filter-name>struts2</filter-name>
        <url-pattern>/*</url-pattern>
    </filter-mapping>

    <!-- Page opened when you visit http://localhost:8080/StrutsRegistrationDemo/ -->
    <welcome-file-list>
        <welcome-file>index.jsp</welcome-file>
    </welcome-file-list>
</web-app>
```

## Step 11: JSP pages

Create these files directly in `src/main/webapp` (right-click → **New → JSP File**).

**index.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Home</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2>Welcome</h2>
    <p>Struts 2 + MySQL demo application.</p>
    <!-- These links call the Struts actions "registerForm" and "loginForm" -->
    <p><a href="registerForm">Register</a> | <a href="loginForm">Login</a></p>
</div>
</body>
</html>
```

**register.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2>User Registration</h2>

    <!-- Errors added with addActionError() (e.g. duplicate username) -->
    <s:actionerror cssClass="actionError" />

    <!-- s:form sends the data to the "register" action.
         Field errors (addFieldError) are shown automatically above each field. -->
    <s:form action="register" method="post">
        <s:textfield name="username" label="Username" />
        <s:textfield name="email"    label="Email" />
        <s:password  name="password" label="Password" />
        <s:textfield name="dob"      label="DOB (dd-MM-yyyy)" />
        <s:submit value="Register" />
    </s:form>

    <p><a href="loginForm">Already registered? Login</a> | <a href="index.jsp">Home</a></p>
</div>
</body>
</html>
```

**register-success.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Registered</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2 class="success">Registration Successful</h2>
    <!-- s:property calls getUsername() / getEmail() on the action -->
    <p>User <b><s:property value="username" /></b> (<s:property value="email" />) has been saved in the database.</p>
    <p>You may <a href="loginForm">login</a> now.</p>
</div>
</body>
</html>
```

**login.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2>User Login</h2>

    <s:actionerror cssClass="actionError" />

    <s:form action="login" method="post">
        <s:textfield name="username" label="Username" />
        <s:password  name="password" label="Password" />
        <s:submit value="Login" />
    </s:form>

    <p><a href="registerForm">New user? Register</a> | <a href="index.jsp">Home</a></p>
</div>
</body>
</html>
```

**login-success.jsp**

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login Successful</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>
<div class="card">
    <h2 class="success">Login Successful</h2>
    <!-- #session.USER reads the value stored by LoginAction: session.put("USER", username) -->
    <p>Welcome, <b><s:property value="#session.USER" /></b>!</p>
    <p><a href="index.jsp">Home</a></p>
</div>
</body>
</html>
```

**css/style.css** (optional, only for a nicer look: right-click `webapp` → New → Folder `css`, then New → File `style.css`)

```css
/* Simple shared style for all pages (optional - the app works without it) */
body      { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; }
.card     { background: #fff; width: 460px; margin: 50px auto; padding: 24px 32px;
            border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,.12); }
h2        { color: #1f3c88; margin-top: 0; }
a         { color: #1f3c88; }
input[type=text], input[type=password] { padding: 6px; width: 220px; }
input[type=submit] { background: #1f3c88; color: #fff; border: 0; padding: 8px 18px;
                     border-radius: 4px; cursor: pointer; }
.errorMessage, .errorMessage li { color: #c0392b; }
.actionError  { color: #c0392b; background: #fdecea; padding: 8px 8px 8px 28px; border-radius: 4px; }
.success  { color: #1e8449; }
```

| Struts tag | Meaning |
|---|---|
| `<%@ taglib prefix="s" uri="/struts-tags" %>` | Enables the `s:` tags |
| `<s:form action="register">` | Sends the form to the `register` action |
| `<s:textfield name="username">` | Input linked to `setUsername()` / `getUsername()` |
| `<s:password>` | Password box (text is hidden) |
| `<s:actionerror>` | Shows messages added with `addActionError()` |
| `<s:property value="username">` | Prints a value from the action |

## Step 12: Run the project

1. **Project → Clean** (select the project) → **Clean**.
2. Right-click the project → **Run As → Run on Server** → **Tomcat v9.0** → **Finish**.
3. Wait for `Server startup in [...] milliseconds` in the Console.
4. Open **http://localhost:8080/StrutsRegistrationDemo/**

![Home page](images/exp7_01_home.png)

---

## Step 13: Test it (expected output)

**Test 1: Submit the empty form.** Every field shows its own error and nothing is saved.

![Empty submit](images/exp7_03_empty_submit.png)

**Test 2: Wrong values:** email `rahul.patil`, password `123`, DOB `31-02-2004` (there is no 31st February).

![Invalid input](images/exp7_04_invalid_input.png)

**Test 3: Correct values:** `rahul` / `rahul.patil@example.com` / `rahul123` / `15-08-2004`

![Registration successful](images/exp7_05_register_success.png)

Check the table in MySQL:

```sql
SELECT id, username, email, password, dob FROM strutsdb.users;
```

```
+----+----------+-------------------------+----------+------------+
| id | username | email                   | password | dob        |
+----+----------+-------------------------+----------+------------+
|  1 | admin    | admin@example.com       | admin123 | 1990-01-01 |
|  2 | rahul    | rahul.patil@example.com | rahul123 | 2004-08-15 |
+----+----------+-------------------------+----------+------------+
```

**Test 4: Register `rahul` again** (even with another email). The duplicate check stops it:

![Duplicate user](images/exp7_06_duplicate.png)

**Test 5: Login** with `rahul` / `rahul123`. A wrong password shows *"Invalid username or password."*

![Login successful](images/exp7_08_login_success.png)

| Input | Expected result |
|---|---|
| Empty form | 4 field errors |
| Invalid email / short password / impossible date | Matching field errors |
| Valid new user | Success page + new row in `users` |
| Same username or email again | "Username or Email already exists." |
| Login with correct password | "Login Successful, Welcome rahul!" |
| Login with wrong password | "Invalid username or password." |

---

## Extension 1 (optional): XML-based validation instead of validate()

Struts can also read validation rules from an XML file. Create **`RegistrationAction-register-validation.xml`** in the **same package** as the action (`com/example/action`):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE validators PUBLIC
    "-//Apache Struts//XWork Validator 1.0.3//EN"
    "http://struts.apache.org/dtds/xwork-validator-1.0.3.dtd">
<validators>
    <field name="username">
        <field-validator type="requiredstring">
            <message>Username is required</message>
        </field-validator>
    </field>
    <field name="email">
        <field-validator type="requiredstring">
            <message>Email is required</message>
        </field-validator>
        <field-validator type="email">
            <message>Invalid email</message>
        </field-validator>
    </field>
    <field name="password">
        <field-validator type="stringlength">
            <param name="minLength">6</param>
            <message>Password must be at least 6 characters</message>
        </field-validator>
    </field>
</validators>
```

The file name means: class `RegistrationAction`, action name `register`. Experiment 8 uses this technique in full.

## Extension 2 (optional): store hashed passwords with BCrypt

Plain-text passwords are fine for learning, but real applications store a **hash**. `jbcrypt-0.4.jar` is already in `Jar Files`.

In `RegistrationAction.register()`:

```java
import org.mindrot.jbcrypt.BCrypt;
// ...
String hashed = BCrypt.hashpw(password, BCrypt.gensalt());   // e.g. $2a$10$Xk3...
ps.setString(3, hashed);
```

In `LoginAction.doLogin()` read the hash and compare:

```java
PreparedStatement ps = con.prepareStatement("SELECT password FROM users WHERE username = ?");
ps.setString(1, username.trim());
ResultSet rs = ps.executeQuery();
if (rs.next() && BCrypt.checkpw(password, rs.getString("password"))) {
    session.put("USER", username.trim());
    return SUCCESS;
}
```

> If you do this, old plain-text rows (like `admin`) will no longer log in. Register new users after the change.

---

## Differences from the printed manual (and why)

| Printed manual | This guide | Reason |
|---|---|---|
| `struts.xml` in `WEB-INF` | `src/main/java` | Struts reads it from the classpath, otherwise you get *"There is no Action mapped..."* |
| `xwork-core` jar listed | not needed | XWork is inside `struts2-core` since Struts 2.5 |
| `execute()` without `@SkipValidation` | `@SkipValidation` added | Otherwise the empty form opens with "required" errors already shown |
| JDBC URL without `allowPublicKeyRetrieval` | added | MySQL 8 refuses the login when SSL is off without it |
| `getConnection()` returned `null` on error | throws `SQLException` | You see the real reason (wrong password, MySQL stopped...) instead of a NullPointerException |
| `login.jsp`, `login-success.jsp` "similar to register" | full code given | So the login flow can be tested |

## Common errors and fixes

| Error you see | Reason | Fix |
|---|---|---|
| **There is no Action mapped for namespace [/] and action name [register]** | `struts.xml` in wrong folder or spelling mistake | Put it in `src/main/java`, check `name="register"`, restart Tomcat |
| **ClassNotFoundException: StrutsPrepareAndExecuteFilter** | JARs not in `WEB-INF/lib` | Copy all JARs from `Jar Files` |
| **Database error: Access denied for user 'root'@'localhost'** | Wrong MySQL password | Fix `PASSWORD` in `DatabaseConnection.java` |
| **Communications link failure** | MySQL server is not running | Start MySQL (XAMPP / Services) |
| **Unknown database 'strutsdb'** | SQL script not run | Run `database.sql` |
| **Public Key Retrieval is not allowed** | MySQL 8 + `useSSL=false` | Keep `allowPublicKeyRetrieval=true` in the URL |
| **The absolute uri: /struts-tags cannot be resolved** | `struts2-core` JAR missing | Add `struts2-core-2.5.33.jar` |
| Errors shown as soon as the form opens | `@SkipValidation` missing | Add it on `execute()` |
| Filter error on startup | Using Tomcat 10 | Use Tomcat 9 |
| **Port 8080 already in use** | Another server is running | Stop it, or change the port in the Servers tab |

### Want to compare with a working project?

`File → Import → General → Existing Projects into Workspace → Select archive file → StrutsRegistrationDemo.zip → Finish`. Change the MySQL password in `DatabaseConnection.java`, then **Run on Server**.

---

## Viva questions

**1. Explain how Struts 2 integrates with a MySQL database in the registration application.**
Struts 2 itself has no database layer. The Action class (`RegistrationAction`) uses plain **JDBC**: `DatabaseConnection` loads the MySQL driver (`com.mysql.cj.jdbc.Driver`) and opens a `Connection` with `DriverManager.getConnection(url, user, password)`. The action then runs a `PreparedStatement` (`SELECT` for the duplicate check, `INSERT` to save) and returns a result name (`success`, `input`, `error`). `struts.xml` maps that result to a JSP page.

**2. How does Struts 2 perform form validation during user registration?**
The `params` interceptor first copies the form values into the action through the setters. Then the `validation` interceptor runs the XML rules (if an `-validation.xml` file exists) and calls the `validate()` method. Errors are added with `addFieldError()`. The `workflow` interceptor checks for errors: if there are any, it returns the `input` result (the form is shown again with messages) and the action method `register()` is **not** called. `@SkipValidation` turns this off for a method.

## Conclusion

Thus, I have developed a web application using the Struts framework with database integration.

---
*Prepared by:* **Prof. Rehan I. Mokashi** (Teaching Assistant, Government College of Engineering, Karad)
