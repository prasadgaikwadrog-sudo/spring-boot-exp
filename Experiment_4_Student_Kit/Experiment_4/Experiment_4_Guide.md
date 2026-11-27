# Experiment 4: Handling Form Data in Spring MVC

**Course:** IT3508 Programming Lab II  
**Department:** Information Technology, Government College of Engineering, Karad  
**Prepared by:** Prof. Rehan I. Mokashi (Teaching Assistant, Government College of Engineering, Karad)

**Outcome:** Students will be able to develop an application that handles form data in Spring MVC.

---

## What you will build

A small web application (`formapp`) with two pages:

1. **Form page** (`/form`): enter a student's Name, Email and Department.
2. **Result page** (`/submit`): after **Submit**, the same details are shown.

Spring copies the form values into a Java object (`Student`) automatically. This is called **data binding**.

| Form page | Result page |
|---|---|
| ![Form](images/exp4_form_filled.png) | ![Result](images/exp4_success.png) |

## What is in this folder

| File / Folder | What it is for |
|---|---|
| `Experiment_4_Guide.md` / `.pdf` | This guide |
| `formapp.zip` | Complete, tested Maven project (Spring Boot 4.1.1 + Thymeleaf) |
| `images/` | Pictures used in this guide |

## What you need

| Tool | Version |
|---|---|
| Eclipse IDE for Java (or Enterprise Java) Developers **+ Spring Tools 4** plugin, or Spring Tool Suite (STS) | any recent version |
| JDK | **17 or newer** (17 / 21 / 25) |
| Internet | needed the **first time**, so Maven can download the Spring Boot libraries (about 60 MB) |
| Web browser | Chrome, Edge or Firefox |

> **No separate JAR files are needed.** This is a **Maven** project: the file `pom.xml` lists the libraries, and Eclipse downloads them automatically into `C:\Users\<you>\.m2\repository` the first time. After that it works offline.

> **Install Spring Tools in Eclipse (if not installed):** Help → Eclipse Marketplace → search **"Spring Tools"** → Install **Spring Tools 4** → restart Eclipse.

## Two ways to do this experiment

| Way | When to use |
|---|---|
| **A. Build it yourself** (Steps below) | Recommended: you learn every file |
| **B. Import the ready project** `formapp.zip` | To check your work or if you are stuck |

**How to import the ready project (Way B):**
1. Extract `formapp.zip` (for example to `D:\SpringLabs\formapp`).
2. Eclipse: **File → Import → Maven → Existing Maven Projects → Next**.
3. **Root Directory:** Browse to the extracted `formapp` folder → make sure `pom.xml` is ticked → **Finish**.
4. Wait until the progress bar at the bottom right finishes (Maven is downloading libraries).
5. Right-click `FormAppApplication.java` → **Run As → Spring Boot App** (or **Java Application**).

You do **not** need a database or Postman for this experiment.

---

## Theory: Spring MVC

| Part | In this project | Job |
|---|---|---|
| **Model** | `Student.java` (+ Spring's `Model` object) | Holds the data |
| **View** | `form.html`, `success.html` (Thymeleaf templates) | Shows the page |
| **Controller** | `StudentController.java` | Receives the request, fills the model, chooses the view |
| **DispatcherServlet** | created by Spring Boot | Front controller: sends every request to the right controller method |
| **View resolver** | Thymeleaf auto-configuration | Turns the view name `"form"` into `templates/form.html` |

**What happens when you open the form and submit it:**

![Spring MVC request flow](images/exp4_mvc.png)

**`@ModelAttribute` vs `@RequestParam`:**

| `@ModelAttribute("student") Student student` | `@RequestParam("name") String name` |
|---|---|
| Binds **all** form fields into **one object** using its setters | Reads **one** request parameter into one variable |
| Best for forms with many fields | Best for one or two values, e.g. `/search?q=java` |
| Object is also added to the model automatically (for the view) | Value is only a method parameter |

---

## Step 1: Create the project

1. **File → New → Other... → Spring Boot → Spring Starter Project → Next**.
2. Fill in:

   | Field | Value |
   |---|---|
   | Name | `formapp` |
   | Type | Maven |
   | Java Version | 17 (or 21) |
   | Group | `com.example` |
   | Artifact | `formapp` |
   | Package | `com.example.formapp` |

3. **Next** → Spring Boot **4.1.x** → tick **Web → Spring Web** and **Template Engines → Thymeleaf** → **Finish**.

## Step 2: pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <!-- Spring Boot parent: gives tested versions for all Spring libraries -->
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.1</version>
        <relativePath/>
    </parent>

    <groupId>com.example</groupId>
    <artifactId>formapp</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>formapp</name>
    <description>Experiment 4 - Handling form data in Spring MVC</description>

    <properties>
        <!-- Works with JDK 17 or newer (17, 21, 25) -->
        <java.version>17</java.version>
    </properties>

    <dependencies>
        <!-- Spring Web (Spring MVC + embedded Tomcat + JSON) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <!-- Thymeleaf template engine for the HTML views -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-thymeleaf</artifactId>
        </dependency>
        <!-- Optional: restarts the app automatically when you save a file -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-devtools</artifactId>
            <scope>runtime</scope>
            <optional>true</optional>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <!-- Lets "mvn package" build a runnable jar -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
```

## Step 3: Project structure

```
formapp
└─ src/main
   ├─ java/com/example/formapp
   │  ├─ FormAppApplication.java
   │  ├─ controller/StudentController.java
   │  └─ model/Student.java
   └─ resources
      ├─ templates/            <-- Thymeleaf views (.html)
      │  ├─ form.html
      │  └─ success.html
      ├─ static/css/style.css  <-- optional styling
      └─ application.properties
```

> Views **must** be in `src/main/resources/templates`. Static files (CSS, images) go in `src/main/resources/static`.

## Step 4: Main class

```java
package com.example.formapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Main class: right-click -> Run As -> Spring Boot App, then open http://localhost:8080/form */
@SpringBootApplication
public class FormAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(FormAppApplication.class, args);
    }
}
```

## Step 5: Model class

`model/Student.java`:

```java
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
```

## Step 6: Controller

`controller/StudentController.java`:

```java
package com.example.formapp.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.formapp.model.Student;

/**
 * CONTROLLER.
 * @Controller (not @RestController): methods return the NAME of a view (an HTML template),
 * not JSON data.
 */
@Controller
public class StudentController {

    // Opening http://localhost:8080/ sends the browser to the form
    @GetMapping("/")
    public String home() {
        return "redirect:/form";
    }

    // GET /form : show the empty form
    @GetMapping("/form")
    public String showForm(Model model) {
        // An empty Student object; the form fields are linked to it with th:object / th:field
        model.addAttribute("student", new Student());
        return "form";                    // -> src/main/resources/templates/form.html
    }

    // POST /submit : the form is submitted here
    // @ModelAttribute: Spring creates a Student and fills it from the form fields
    @PostMapping("/submit")
    public String processForm(@ModelAttribute("student") Student student, Model model) {
        model.addAttribute("name", student.getName());
        model.addAttribute("email", student.getEmail());
        model.addAttribute("department", student.getDepartment());
        return "success";                 // -> src/main/resources/templates/success.html
    }
}
```

| Code | Meaning |
|---|---|
| `@Controller` | Methods return a **view name**, not JSON |
| `@GetMapping("/form")` | Runs when the browser opens `/form` |
| `model.addAttribute("student", new Student())` | Gives the empty object to the form (`th:object="${student}"`) |
| `return "form"` | Show `templates/form.html` |
| `@PostMapping("/submit")` | Runs when the form is submitted (method="post") |
| `@ModelAttribute("student") Student student` | Spring creates a `Student` and calls `setName()`, `setEmail()`, `setDepartment()` with the form values |
| `return "redirect:/form"` | Tells the browser to go to `/form` |

## Step 7: View templates

Right-click `src/main/resources/templates` → **New → File** → `form.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Student Form</title>
    <link rel="stylesheet" th:href="@{/css/style.css}">
</head>
<body>
<div class="card">
    <h2>Enter Student Details</h2>

    <!-- th:action  = URL the form is sent to (POST /submit)
         th:object  = the model object "student" that the form is linked to
         th:field   = links each input to one field of Student (sets name, id and value) -->
    <form th:action="@{/submit}" th:object="${student}" method="post">
        <p><label>Name:</label>
           <input type="text" th:field="*{name}" required></p>

        <p><label>Email:</label>
           <input type="email" th:field="*{email}" required></p>

        <p><label>Department:</label>
           <input type="text" th:field="*{department}" required></p>

        <button type="submit">Submit</button>
    </form>
</div>
</body>
</html>
```

`success.html`:

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
    <meta charset="UTF-8">
    <title>Submission Successful</title>
    <link rel="stylesheet" th:href="@{/css/style.css}">
</head>
<body>
<div class="card">
    <h2 class="success">Student Information Submitted Successfully!</h2>

    <!-- th:text prints the value that the controller put in the Model -->
    <p><b>Name:</b>       <span th:text="${name}"></span></p>
    <p><b>Email:</b>      <span th:text="${email}"></span></p>
    <p><b>Department:</b> <span th:text="${department}"></span></p>

    <a th:href="@{/form}">Go Back</a>
</div>
</body>
</html>
```

| Thymeleaf attribute | Meaning |
|---|---|
| `xmlns:th="http://www.thymeleaf.org"` | Enables the `th:` attributes |
| `th:action="@{/submit}"` | URL of the form (Thymeleaf adds the context path) |
| `th:object="${student}"` | The model object the form is bound to |
| `th:field="*{name}"` | Binds this input to `student.name` (writes `id`, `name` and `value`) |
| `th:text="${name}"` | Prints the model value `name` (HTML-escaped, so it is safe) |
| `th:href="@{/form}"` | Link URL |

**Optional** `src/main/resources/static/css/style.css`:

```css
/* Optional styling - files in src/main/resources/static are served as they are */
body   { font-family: Arial, sans-serif; background: #f4f6f9; margin: 0; }
.card  { background: #fff; width: 440px; margin: 50px auto; padding: 24px 32px;
         border-radius: 8px; box-shadow: 0 2px 8px rgba(0,0,0,.12); }
h2     { color: #1f3c88; margin-top: 0; }
label  { display: inline-block; width: 100px; }
input  { padding: 6px; width: 230px; }
button { background: #1f3c88; color: #fff; border: 0; padding: 8px 18px; border-radius: 4px; cursor: pointer; }
a      { color: #1f3c88; }
.success { color: #1e8449; }
```

## Step 8: application.properties

```properties
spring.application.name=formapp

# Show changes in the HTML templates without restarting (development only)
spring.thymeleaf.cache=false
```

## Step 9: Run

1. Right-click `FormAppApplication.java` → **Run As → Spring Boot App**.
2. Wait for `Started FormAppApplication` in the Console.
3. Open **http://localhost:8080/form** (or just `http://localhost:8080/`, which redirects there).

---

## Step 10: Test it (expected output)

**1. Empty form:**

![Empty form](images/exp4_form.png)

**2. Fill it in:** `Rahul Patil`, `rahul.patil@example.com`, `Information Technology`:

![Filled form](images/exp4_form_filled.png)

**3. Click Submit:** the result page shows the same data:

![Result page](images/exp4_success.png)

**4.** Click **Go Back** → the empty form opens again.

**5.** Try submitting with an empty field or an email without `@`. The browser stops you (`required` and `type="email"` in the HTML).

| Action | Expected result |
|---|---|
| Open `/form` | Empty form with 3 fields |
| Submit valid data | "Student Information Submitted Successfully!" + the 3 values |
| Go Back | Empty form again |
| Empty field / bad email | Browser shows a message, nothing is sent |

---

## Extension (optional): the same with @RequestParam

Add this method to `StudentController` and open `http://localhost:8080/hello?name=Rahul&department=IT`:

```java
@GetMapping("/hello")
@ResponseBody   // return plain text instead of a view
public String hello(@RequestParam String name,
                    @RequestParam(defaultValue = "IT") String department) {
    return "Hello " + name + " from " + department;
}
```

(Add the imports `org.springframework.web.bind.annotation.RequestParam` and `org.springframework.web.bind.annotation.ResponseBody`.)

---

## Differences from the printed manual (and why)

| Printed manual | This guide | Reason |
|---|---|---|
| `<a href="/form">Go Back</a>` | `th:href="@{/form}"` | Works even if the app runs under a context path |
| No page at `/` (Whitelabel 404) | `/` redirects to `/form` | Friendlier start |
| No input checks | `required` + `type="email"` | Simple browser-side validation |
| No styling | Optional `static/css/style.css` | Shows where static files go |
| JDK 17, Spring Boot not specified | Spring Boot 4.1.1, JDK 17+ | Fixed, tested version |

## Common errors and fixes

| Error | Reason | Fix |
|---|---|---|
| **Whitelabel Error Page 404** on `/form` | Controller not found (wrong package) or app not restarted | Controller must be under `com.example.formapp`; restart |
| **Error resolving template [form]** | `form.html` not in `src/main/resources/templates` or wrong name | Check folder and spelling (case-sensitive) |
| **Neither BindingResult nor plain target object for bean name 'student'** | `model.addAttribute("student", ...)` missing in `showForm()`, or name differs from `th:object` | Names must match: `"student"` ↔ `${student}` |
| Values on the result page are empty | Getter/setter missing or field names differ from `th:field` | `th:field="*{name}"` needs `getName()`/`setName()` |
| Page shows `${name}` literally | Thymeleaf dependency missing or `xmlns:th` missing | Add `spring-boot-starter-thymeleaf`; keep the `xmlns:th` line |
| **405 Method Not Allowed** on `/submit` | Opened `/submit` directly in the browser (GET) | Submit the form instead (POST) |
| **Web server failed to start. Port 8080 was already in use.** | Another app (often the **Tomcat server** from the Struts/Hibernate labs, or an older run of this app) is using port 8080 | Stop it: Servers tab → Stop, and click the red **Terminate** square in the Console. Or add `server.port=8081` to `application.properties` |
| Red errors everywhere, `org.springframework cannot be resolved` | Maven libraries not downloaded yet | Check internet → right-click project → **Maven → Update Project** (tick *Force Update*) |
| **Unsupported class file major version** / `release version 17 not supported` | JDK older than 17 | Install JDK 17+ and select it: Window → Preferences → Java → Installed JREs |
| No **Spring Starter Project** / **Spring Boot App** option | Spring Tools not installed | Help → Eclipse Marketplace → Spring Tools 4 |

---

## Viva questions

**1. What is the role of `@ModelAttribute` in Spring MVC?**
On a method parameter it tells Spring to create an object (here `Student`), fill its fields from the request parameters with the same names using the setters (data binding, with type conversion) and add it to the model under the given name so the view can use it. On a method it adds an attribute to the model before every handler method of that controller.

**2. Differentiate between `@RequestParam` and `@ModelAttribute`.**
`@RequestParam` binds a single query/form parameter to a single method argument (`@RequestParam String name`), can be required or have a default value, and is good for a few simple values. `@ModelAttribute` binds many parameters at once into a whole object and also puts that object in the model; it is the natural choice for HTML forms with many fields.

## Result

A Spring MVC application was successfully developed to handle user form data using `@ModelAttribute` in a controller and to display the response using Thymeleaf views.

## Conclusion

Thus, I have developed an application to handle form data in Spring MVC.

---
*Prepared by:* **Prof. Rehan I. Mokashi** (Teaching Assistant, Government College of Engineering, Karad)
