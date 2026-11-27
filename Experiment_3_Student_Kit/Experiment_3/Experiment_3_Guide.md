# Experiment 3: Spring Boot with Database and Spring Data JPA

**Course:** IT3508 Programming Lab II  
**Department:** Information Technology, Government College of Engineering, Karad  
**Prepared by:** Prof. Rehan I. Mokashi (Teaching Assistant, Government College of Engineering, Karad)

**Outcome:** Students will be able to develop a Spring Boot application with a database using Spring Data JPA.

---

## What you will build

A **Student database API** (`studentdb`). Students (name, department, marks) are stored in an **H2 database** through **Spring Data JPA**, and you check the table yourself in the **H2 Console**.

| Method | URL | What it does |
|---|---|---|
| `POST` | `/students` | Add a student (JSON) |
| `GET` | `/students` | All students |
| `GET` | `/students?department=IT` | Students of one department (query written by Spring from a method name) |
| `GET` | `/students/{id}` | One student (404 if missing) |
| `DELETE` | `/students/{id}` | Delete a student |

![Students table in the H2 console](images/exp3_h2_result.png)

## What is in this folder

| File / Folder | What it is for |
|---|---|
| `Experiment_3_Guide.md` / `.pdf` | This guide |
| `studentdb.zip` | Complete, tested Maven project (Spring Boot 4.1.1) |
| `Experiment_3_Postman_Collection.json` | Ready requests for Postman |
| `images/` | Pictures used in this guide |

## What you need

| Tool | Version |
|---|---|
| Eclipse IDE for Java (or Enterprise Java) Developers **+ Spring Tools 4** plugin, or Spring Tool Suite (STS) | any recent version |
| JDK | **17 or newer** (17 / 21 / 25) |
| Internet | needed the **first time**, so Maven can download the Spring Boot libraries (about 60 MB) |
| Web browser | Chrome, Edge or Firefox |
| Postman (optional) | to send POST / PUT / DELETE requests; `curl.exe` in Command Prompt also works |

> **No separate JAR files are needed.** This is a **Maven** project: the file `pom.xml` lists the libraries, and Eclipse downloads them automatically into `C:\Users\<you>\.m2\repository` the first time. After that it works offline.

> **Install Spring Tools in Eclipse (if not installed):** Help → Eclipse Marketplace → search **"Spring Tools"** → Install **Spring Tools 4** → restart Eclipse.

## Two ways to do this experiment

| Way | When to use |
|---|---|
| **A. Build it yourself** (Steps below) | Recommended: you learn every file |
| **B. Import the ready project** `studentdb.zip` | To check your work or if you are stuck |

**How to import the ready project (Way B):**
1. Extract `studentdb.zip` (for example to `D:\SpringLabs\studentdb`).
2. Eclipse: **File → Import → Maven → Existing Maven Projects → Next**.
3. **Root Directory:** Browse to the extracted `studentdb` folder → make sure `pom.xml` is ticked → **Finish**.
4. Wait until the progress bar at the bottom right finishes (Maven is downloading libraries).
5. Right-click `StudentdbApplication.java` → **Run As → Spring Boot App** (or **Java Application**).

---

## Theory: Spring Data JPA

| Term | Meaning |
|---|---|
| **JPA** (Jakarta Persistence API) | Standard Java API to store objects in relational tables (ORM) |
| **Hibernate** | The JPA implementation Spring Boot uses; it generates the SQL |
| **Spring Data JPA** | Writes the repository code for you: just declare an interface |
| **H2** | Small Java database; `jdbc:h2:mem:...` keeps data in RAM (lost when the app stops) |

**How a POST travels to the database:**

![Spring Data JPA flow](images/exp3_jpa.png)

**What `JpaRepository<Student, Long>` gives you without writing code:**

| Method | SQL that Hibernate runs |
|---|---|
| `save(s)` (new) | `insert into student (...) values (...)` |
| `save(s)` (existing id) | `update student set ... where id=?` |
| `findAll()` | `select ... from student` |
| `findById(id)` | `select ... from student where id=?` |
| `deleteById(id)` | `delete from student where id=?` |
| `count()` | `select count(*) from student` |

**Derived queries:** Spring also understands method **names**. `List<Student> findByDepartment(String department);` becomes `select ... from student where department=?`. Other examples: `findByMarksGreaterThan(double m)`, `findByNameContaining(String s)`, `findByDepartmentOrderByMarksDesc(String d)`.

---

## Step 1: Create the project

1. **File → New → Other... → Spring Boot → Spring Starter Project → Next**.
2. Name `studentdb`, Type **Maven**, Java **17**, Group `com.example`, Artifact `studentdb`, Package `com.example.studentdb` → **Next**.
3. Spring Boot **4.1.x**; dependencies: **Spring Web**, **Spring Data JPA**, **H2 Database** → **Finish**.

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
    <artifactId>studentdb</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>studentdb</name>
    <description>Experiment 3 - Spring Boot with Database and Data JPA</description>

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
        <!-- Spring Data JPA (Hibernate) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <!-- H2 in-memory database -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>runtime</scope>
        </dependency>
        <!-- H2 web console at /h2-console (a separate module since Spring Boot 4) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-h2console</artifactId>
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

> Add the `spring-boot-h2console` dependency if the wizard did not add it; without it `/h2-console` gives 404.

## Step 3: Package structure

```
studentdb
└─ src/main
   ├─ java/com/example/studentdb
   │  ├─ StudentdbApplication.java
   │  ├─ entity/Student.java
   │  ├─ repository/StudentRepository.java
   │  ├─ service/StudentService.java
   │  └─ controller/StudentController.java
   └─ resources/application.properties
```

## Step 4: application.properties

```properties
spring.application.name=studentdb

# ---------- H2 in-memory database ----------
# A FIXED name (testdb), so you can log in to the H2 console with jdbc:h2:mem:testdb
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# ---------- JPA / Hibernate ----------
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# ---------- H2 console: http://localhost:8080/h2-console ----------
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

spring.jackson.serialization.indent-output=true
```

| Property | Meaning |
|---|---|
| `spring.datasource.url` | Which database; the name `testdb` is used again in the H2 console |
| `ddl-auto=update` | Hibernate creates/updates the `STUDENT` table from the `Student` class |
| `show-sql=true` | Prints each SQL statement in the Console |
| `h2.console.enabled` | Turns on the web console at `/h2-console` |

## Step 5: Main class

```java
package com.example.studentdb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Main class: right-click -> Run As -> Spring Boot App. */
@SpringBootApplication
public class StudentdbApplication {

    public static void main(String[] args) {
        SpringApplication.run(StudentdbApplication.class, args);
    }
}
```

## Step 6: Entity

`entity/Student.java`:

```java
package com.example.studentdb.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * @Entity          : maps this class to the database table STUDENT
 * @Id              : primary key column
 * @GeneratedValue  : the database generates the id automatically (IDENTITY = auto-increment)
 */
@Entity
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String department;
    private double marks;

    public Student() {
        // required by JPA
    }

    public Student(String name, String department, double marks) {
        this.name = name;
        this.department = department;
        this.marks = marks;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public double getMarks() { return marks; }
    public void setMarks(double marks) { this.marks = marks; }
}
```

## Step 7: Repository (with a derived query)

`repository/StudentRepository.java`:

```java
package com.example.studentdb.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.studentdb.entity.Student;

/**
 * @Repository : data-access layer.
 * JpaRepository gives CRUD methods for free. Spring Data can also build queries
 * from METHOD NAMES - we only write the method signature:
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    // SELECT * FROM student WHERE department = ?
    List<Student> findByDepartment(String department);
}
```

## Step 8: Service

`service/StudentService.java`:

```java
package com.example.studentdb.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.studentdb.entity.Student;
import com.example.studentdb.repository.StudentRepository;

/** @Service : business logic. Calls the repository. */
@Service
public class StudentService {

    @Autowired
    private StudentRepository repo;

    public List<Student> getAll() { return repo.findAll(); }

    public Optional<Student> getById(Long id) { return repo.findById(id); }

    public List<Student> getByDepartment(String dept) { return repo.findByDepartment(dept); }

    public Student save(Student s) { return repo.save(s); }

    public void delete(Long id) { repo.deleteById(id); }
}
```

## Step 9: Controller

`controller/StudentController.java`:

```java
package com.example.studentdb.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.studentdb.entity.Student;
import com.example.studentdb.service.StudentService;

/**
 * REST endpoints:
 *   GET    /students                    -> all students
 *   GET    /students?department=IT      -> students of one department (derived query)
 *   GET    /students/{id}               -> one student (404 if not found)
 *   POST   /students                    -> add a student (JSON body)
 *   DELETE /students/{id}               -> delete a student
 */
@RestController
@RequestMapping("/students")
public class StudentController {

    @Autowired
    private StudentService service;

    @GetMapping
    public List<Student> getAll(@RequestParam(required = false) String department) {
        if (department != null) {
            return service.getByDepartment(department);
        }
        return service.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Student> getById(@PathVariable Long id) {
        return service.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Student create(@RequestBody Student student) {
        return service.save(student);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
```

`@RequestParam(required = false) String department` reads the optional `?department=IT` part of the URL.

## Step 10: Run

Right-click `StudentdbApplication.java` → **Run As → Spring Boot App**. In the Console you will see the table being created:

```
Hibernate: create table student (id bigint generated by default as identity, department varchar(255), marks float(53) not null, name varchar(255), primary key (id))
Started StudentdbApplication in 4.9 seconds
```

---

## Step 11: Test (expected output)

### 1. Add students and query them (Command Prompt)

```bat
curl.exe -X POST http://localhost:8080/students -H "Content-Type: application/json" -d "{\"name\":\"Rahul Patil\",\"department\":\"IT\",\"marks\":82.5}"

curl.exe -X POST http://localhost:8080/students -H "Content-Type: application/json" -d "{\"name\":\"Sneha Jadhav\",\"department\":\"CSE\",\"marks\":91}"

curl.exe -X POST http://localhost:8080/students -H "Content-Type: application/json" -d "{\"name\":\"Amit Pawar\",\"department\":\"IT\",\"marks\":76}"

curl.exe "http://localhost:8080/students?department=IT"

curl.exe -i -X DELETE http://localhost:8080/students/3
```

> Put the URL in quotes when it contains `?` or `&`.

![curl output](images/exp3_curl.png)

(Or import `Experiment_3_Postman_Collection.json` into Postman.)

### 2. Browser

`http://localhost:8080/students` (here Amit Pawar was added again after the delete, so he now has id 4):

![All students](images/exp3_browser_all.png)

`http://localhost:8080/students?department=IT`:

![Filtered by department](images/exp3_browser_dept.png)

### 3. H2 Console

1. Open **http://localhost:8080/h2-console**.
2. **JDBC URL:** `jdbc:h2:mem:testdb` · **User Name:** `sa` · **Password:** (empty) → **Connect**.

![H2 login](images/exp3_h2_login.png)

3. Click the **STUDENT** table on the left (it writes the query for you) or type `SELECT * FROM STUDENT;` → **Run**.

![H2 query result](images/exp3_h2_result.png)

Try also: `SELECT DEPARTMENT, AVG(MARKS) FROM STUDENT GROUP BY DEPARTMENT;`

### 4. SQL in the Eclipse Console

```
Hibernate: insert into student (department,marks,name,id) values (?,?,?,default)
Hibernate: select s1_0.id,s1_0.department,s1_0.marks,s1_0.name from student s1_0 where s1_0.department=?
Hibernate: delete from student where id=?
```

Notice the `where s1_0.department=?`: Spring Data built that query only from the method name `findByDepartment`.

---

## Extension (optional): keep the data after a restart

Change one line in `application.properties` to use a **file** database instead of memory:

```properties
spring.datasource.url=jdbc:h2:file:./data/studentdb
```

Restart twice: the students are still there. (In the H2 console use the same URL.)

---

## Differences from the printed manual (and why)

| Printed manual | This guide | Reason |
|---|---|---|
| Steps and code numbered 3–54 as one list | Separate files with full imports and package names | The manual's code cannot be copied as it is (no imports/packages) |
| Getters, setters and constructors "to be written" | Complete `Student` class | Without them JSON conversion and JPA do not work |
| Only GET all / POST / DELETE | + GET by id (404) and a **derived query** `findByDepartment` | Shows the real power of Spring Data JPA |
| `spring.jpa.show-sql` not set | `show-sql=true` | You can see the SQL that JPA generates |
| No H2 console dependency | `spring-boot-h2console` | Needed since Spring Boot 4 |

## Common errors and fixes

| Error | Reason | Fix |
|---|---|---|
| H2 console: **Database "mem:testdb" not found** | JDBC URL in the console differs from `spring.datasource.url` | Type exactly `jdbc:h2:mem:testdb` |
| **Table "STUDENT" not found** in H2 console | Connected to a different (new, empty) database, or app stopped | Same URL as above; the app must be running |
| `/h2-console` → 404 | `spring-boot-h2console` missing or `spring.h2.console.enabled` not set | See Step 2 and Step 4 |
| **No property 'dept' found for type 'Student'** at startup | Derived-query method name does not match a field | Method names must use the field name: `findByDepartment` |
| Data gone after restart | In-memory database | Expected; see the Extension |
| **415 Unsupported Media Type** | JSON header missing | Add `-H "Content-Type: application/json"` |
| **Web server failed to start. Port 8080 was already in use.** | Another app (often the **Tomcat server** from the Struts/Hibernate labs, or an older run of this app) is using port 8080 | Stop it: Servers tab → Stop, and click the red **Terminate** square in the Console. Or add `server.port=8081` to `application.properties` |
| Red errors everywhere, `org.springframework cannot be resolved` | Maven libraries not downloaded yet | Check internet → right-click project → **Maven → Update Project** (tick *Force Update*) |
| **Unsupported class file major version** / `release version 17 not supported` | JDK older than 17 | Install JDK 17+ and select it: Window → Preferences → Java → Installed JREs |
| No **Spring Starter Project** / **Spring Boot App** option | Spring Tools not installed | Help → Eclipse Marketplace → Spring Tools 4 |

---

## Viva questions

**1. What is the role of Spring Data JPA in a Spring Boot application?**
It removes the boilerplate data-access code. You declare an interface that extends `JpaRepository<Entity, IdType>`; Spring creates the implementation at run time with CRUD methods, paging and sorting, and it builds queries from method names (derived queries) or from `@Query`. Underneath, JPA/Hibernate map the entity class to a table and generate the SQL.

**2. Explain `@Entity`, `@Repository` and `@GeneratedValue`.**
`@Entity` marks a class whose objects are stored as rows of a table (table name = class name by default). `@Repository` marks the data-access component; Spring registers it as a bean and translates database exceptions into Spring's `DataAccessException`. `@GeneratedValue(strategy = GenerationType.IDENTITY)` tells JPA that the database generates the primary-key value (auto-increment), so we never set the id ourselves.

## Result

The Spring Boot REST API was successfully integrated with an H2 database using Spring Data JPA, and CRUD operations were verified with curl/Postman and the H2 console.

## Conclusion

Thus, I have implemented Spring Boot with a database and Spring Data JPA.

---
*Prepared by:* **Prof. Rehan I. Mokashi** (Teaching Assistant, Government College of Engineering, Karad)
