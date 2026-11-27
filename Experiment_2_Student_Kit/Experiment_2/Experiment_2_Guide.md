# Experiment 2: Spring Boot with REST API

**Course:** IT3508 Programming Lab II  
**Department:** Information Technology, Government College of Engineering, Karad  
**Prepared by:** Prof. Rehan I. Mokashi (Teaching Assistant, Government College of Engineering, Karad)

**Outcome:** Students will be able to develop a REST API with Spring Boot.

---

## What you will build

A **Book REST API** (`bookapi`) with all five CRUD operations, correct HTTP status codes and an H2 database:

| Method | URL | Body | Success status |
|---|---|---|---|
| `GET` | `/api/books` | – | 200 OK |
| `GET` | `/api/books/{id}` | – | 200 OK (404 if missing) |
| `POST` | `/api/books` | Book JSON | **201 Created** + `Location` header |
| `PUT` | `/api/books/{id}` | Book JSON | 200 OK (404 if missing) |
| `DELETE` | `/api/books/{id}` | – | **204 No Content** (404 if missing) |

![CRUD test with curl](images/exp2_curl.png)

## What is in this folder

| File / Folder | What it is for |
|---|---|
| `Experiment_2_Guide.md` / `.pdf` | This guide |
| `bookapi.zip` | Complete, tested Maven project (Spring Boot 4.1.1) |
| `Experiment_2_Postman_Collection.json` | Ready requests for Postman |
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
| **B. Import the ready project** `bookapi.zip` | To check your work or if you are stuck |

**How to import the ready project (Way B):**
1. Extract `bookapi.zip` (for example to `D:\SpringLabs\bookapi`).
2. Eclipse: **File → Import → Maven → Existing Maven Projects → Next**.
3. **Root Directory:** Browse to the extracted `bookapi` folder → make sure `pom.xml` is ticked → **Finish**.
4. Wait until the progress bar at the bottom right finishes (Maven is downloading libraries).
5. Right-click `BookApiApplication.java` → **Run As → Spring Boot App** (or **Java Application**).

---

## Theory: what is a REST API?

**REST** (REpresentational State Transfer) is a style for web services:
- Every thing is a **resource** with a URL: `/api/books`, `/api/books/1`.
- The **HTTP method** says what to do: GET = read, POST = create, PUT = update, DELETE = delete.
- Data travels as **JSON**: `{"title":"Clean Code","author":"Robert C. Martin","price":29.99}`.
- The **status code** tells the result: 200 OK, 201 Created, 204 No Content, 404 Not Found, 400 Bad Request.
- It is **stateless**: each request carries everything the server needs.

**How each request is handled in this project:**

![REST mapping](images/exp2_rest.png)

**Layers:** `BookController` (HTTP) → `BookService` (logic) → `BookRepository` (Spring Data JPA) → H2 database.

| Spring Boot feature | Why it helps compared to classic Spring MVC |
|---|---|
| Starters (`spring-boot-starter-webmvc`) | One dependency brings Spring MVC, Jackson (JSON) and Tomcat with compatible versions |
| Auto-configuration | No `web.xml`, no dispatcher-servlet XML, no view resolver setup |
| Embedded Tomcat | Run with *Run As → Spring Boot App*, or `java -jar`; no separate server installation |
| `application.properties` | All settings in one simple file |

---

## Step 1: Create the project

1. **File → New → Other... → Spring Boot → Spring Starter Project → Next**.
2. Name `bookapi`, Type **Maven**, Packaging **Jar**, Java **17**, Group `com.example`, Artifact `bookapi`, Package `com.example.bookapi` → **Next**.
3. Spring Boot Version **4.1.x**. Dependencies: **Spring Web**, **Spring Data JPA**, **H2 Database**, *(optional)* **Spring Boot DevTools** → **Finish**.

## Step 2: pom.xml

Make sure your `pom.xml` matches (add `spring-boot-h2console` if missing):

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
    <artifactId>bookapi</artifactId>
    <version>0.0.1-SNAPSHOT</version>
    <name>bookapi</name>
    <description>Experiment 2 - Spring Boot with REST API (Book API)</description>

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

## Step 3: Package structure

```
bookapi
├─ pom.xml
└─ src/main
   ├─ java/com/example/bookapi
   │  ├─ BookApiApplication.java      (main class)
   │  ├─ controller/BookController.java
   │  ├─ model/Book.java
   │  ├─ repository/BookRepository.java
   │  └─ service/BookService.java
   └─ resources/application.properties
```

> The wizard names the main class `BookapiApplication`. You can keep that name or rename it to `BookApiApplication` (right-click → Refactor → Rename).

## Step 4: Main class

```java
package com.example.bookapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Main class: right-click -> Run As -> Spring Boot App (or Java Application). */
@SpringBootApplication
public class BookApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookApiApplication.class, args);
    }
}
```

## Step 5: Entity

`model/Book.java`:

```java
package com.example.bookapi.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Book entity -> table "book".
 * The same class is also the JSON format of the REST API:
 *   {"id":1, "title":"Clean Code", "author":"Robert C. Martin", "price":29.99}
 */
@Entity
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // id is generated by the database (1, 2, 3 ...)
    private Long id;

    private String title;
    private String author;
    private Double price;

    // Constructors
    public Book() {
    }

    public Book(String title, String author, Double price) {
        this.title = title;
        this.author = author;
        this.price = price;
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Double getPrice() { return price; }
    public void setPrice(Double price) { this.price = price; }
}
```

## Step 6: Repository

`repository/BookRepository.java`:

```java
package com.example.bookapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bookapi.model.Book;

/** Spring Data JPA writes all CRUD methods for us: findAll, findById, save, deleteById ... */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
}
```

## Step 7: Service

`service/BookService.java`:

```java
package com.example.bookapi.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.example.bookapi.model.Book;
import com.example.bookapi.repository.BookRepository;

/**
 * Service layer between the controller and the repository.
 * Here we use CONSTRUCTOR INJECTION (recommended): Spring passes the repository to the constructor,
 * so no @Autowired is needed when a class has only one constructor.
 */
@Service
public class BookService {

    private final BookRepository repo;

    public BookService(BookRepository repo) {
        this.repo = repo;
    }

    public List<Book> findAll() { return repo.findAll(); }

    public Optional<Book> findById(Long id) { return repo.findById(id); }

    public Book save(Book b) { return repo.save(b); }

    public void deleteById(Long id) { repo.deleteById(id); }
}
```

## Step 8: Controller

`controller/BookController.java`:

```java
package com.example.bookapi.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bookapi.model.Book;
import com.example.bookapi.service.BookService;

/**
 * REST controller for books. Base URL: /api/books
 *
 *   GET    /api/books       -> all books                     200 OK
 *   GET    /api/books/{id}  -> one book                      200 OK  or 404 Not Found
 *   POST   /api/books       -> create a book (JSON body)     201 Created
 *   PUT    /api/books/{id}  -> update a book (JSON body)     200 OK  or 404 Not Found
 *   DELETE /api/books/{id}  -> delete a book                 204 No Content or 404 Not Found
 */
@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService service;

    public BookController(BookService service) {
        this.service = service;
    }

    @GetMapping
    public List<Book> getAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Book> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Book> create(@RequestBody Book book) {
        Book saved = service.save(book);
        // 201 Created + "Location: /api/books/{new id}" header + the saved book
        return ResponseEntity.created(URI.create("/api/books/" + saved.getId())).body(saved);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Book> update(@PathVariable Long id, @RequestBody Book book) {
        return service.findById(id).map(existing -> {
            existing.setTitle(book.getTitle());
            existing.setAuthor(book.getAuthor());
            existing.setPrice(book.getPrice());
            return ResponseEntity.ok(service.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        return service.findById(id).map(b -> {
            service.deleteById(id);
            return ResponseEntity.noContent().<Void>build();
        }).orElse(ResponseEntity.notFound().build());
    }
}
```

| Code | Meaning |
|---|---|
| `ResponseEntity<Book>` | Lets us choose the HTTP status code and headers, not only the body |
| `ResponseEntity.ok(book)` | 200 OK + book |
| `ResponseEntity.created(uri).body(saved)` | 201 Created + `Location: /api/books/1` |
| `ResponseEntity.notFound().build()` | 404 Not Found, empty body |
| `ResponseEntity.noContent().build()` | 204 No Content (successful delete) |
| `service.findById(id).map(...).orElse(...)` | "If the book exists do this, otherwise return 404" |

## Step 9: application.properties

```properties
spring.application.name=bookapi

# ---------- H2 in-memory database "bookdb" ----------
spring.datasource.url=jdbc:h2:mem:bookdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=

# ---------- JPA ----------
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# ---------- H2 console: http://localhost:8080/h2-console ----------
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# Pretty-print JSON in the browser (optional)
spring.jackson.serialization.indent-output=true
```

## Step 10: Run

Right-click `BookApiApplication.java` → **Run As → Spring Boot App**. The Console shows `Tomcat started on port 8080` and `Started BookApiApplication`.

---

## Step 11: Test all CRUD operations (expected output)

### With curl (Windows Command Prompt)

```bat
curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"Clean Code\",\"author\":\"Robert C. Martin\",\"price\":29.99}"

curl.exe -i -X POST http://localhost:8080/api/books -H "Content-Type: application/json" -d "{\"title\":\"Effective Java\",\"author\":\"Joshua Bloch\",\"price\":45.5}"

curl.exe http://localhost:8080/api/books/1

curl.exe -i -X PUT http://localhost:8080/api/books/1 -H "Content-Type: application/json" -d "{\"title\":\"Clean Code (Updated)\",\"author\":\"Robert C. Martin\",\"price\":34.99}"

curl.exe -i -X DELETE http://localhost:8080/api/books/1

curl.exe -i http://localhost:8080/api/books/1
```

![curl CRUD output](images/exp2_curl.png)

Look at the status lines: **201** for create, **200** for update, **204** for delete and **404** for the deleted book.

### With Postman

Import `Experiment_2_Postman_Collection.json` and click **Send** on the requests in order. The status code appears at the top right of the response.

### In the browser

`http://localhost:8080/api/books` (after the commands above, only *Effective Java* is left):

![Books in browser](images/exp2_browser_all.png)

### H2 Console

Open `http://localhost:8080/h2-console`, JDBC URL **`jdbc:h2:mem:bookdb`**, user `sa`, empty password → Connect → `SELECT * FROM BOOK;` → Run.

![H2 BOOK table](images/exp2_h2_result.png)

## Step 12: Build a runnable JAR (optional)

Right-click project → **Run As → Maven build...** → Goals: `clean package` → **Run**. Then in Command Prompt, inside the project folder:

```bat
java -jar target\bookapi-0.0.1-SNAPSHOT.jar
```

The API starts without Eclipse.

---

## Differences from the printed manual (and why)

| Printed manual | This guide | Reason |
|---|---|---|
| "Maven Project → Archetype `spring-boot-starter-parent`" | Spring Starter Project wizard | `spring-boot-starter-parent` is a parent POM, not an archetype; the wizard is the reliable way |
| Spring Boot 3.2.0 | **4.1.1** | Current version offered by the wizard |
| `spring-boot-starter-web` | `spring-boot-starter-webmvc` | New starter name in Spring Boot 4 (old one still works) |
| No H2 console dependency | `spring-boot-h2console` | Needed for `/h2-console` since Spring Boot 4 |
| Linux curl syntax (`\` and `'...'`) | Windows `curl.exe` commands + Postman collection | Works in the college lab |
| `java -jar target/...` | `target\...` | Windows path separator |

## Common errors and fixes

| Error | Reason | Fix |
|---|---|---|
| **415 Unsupported Media Type** | JSON header missing | `-H "Content-Type: application/json"`; in Postman Body → raw → **JSON** |
| **405 Method Not Allowed** | Wrong method for the URL (e.g. PUT on `/api/books`) | PUT and DELETE need the id: `/api/books/1` |
| **404** after PUT/DELETE | That id does not exist (H2 restarts empty every run) | First POST a book, then use the id returned |
| **400 Bad Request** | Broken JSON quotes in cmd | Use `\"` inside the JSON, or Postman |
| `"price"` ignored / null | Field name typo in JSON | Names must match the Java fields exactly (case-sensitive) |
| **Web server failed to start. Port 8080 was already in use.** | Another app (often the **Tomcat server** from the Struts/Hibernate labs, or an older run of this app) is using port 8080 | Stop it: Servers tab → Stop, and click the red **Terminate** square in the Console. Or add `server.port=8081` to `application.properties` |
| Red errors everywhere, `org.springframework cannot be resolved` | Maven libraries not downloaded yet | Check internet → right-click project → **Maven → Update Project** (tick *Force Update*) |
| **Unsupported class file major version** / `release version 17 not supported` | JDK older than 17 | Install JDK 17+ and select it: Window → Preferences → Java → Installed JREs |
| No **Spring Starter Project** / **Spring Boot App** option | Spring Tools not installed | Help → Eclipse Marketplace → Spring Tools 4 |

---

## Viva questions

**1. What are the key advantages of Spring Boot for REST services compared to traditional Spring MVC configuration?**
Spring Boot removes most configuration: starters bring compatible libraries with one dependency; auto-configuration sets up the `DispatcherServlet`, JSON conversion (Jackson), data source and JPA; an embedded Tomcat lets the app run as a plain Java program or a single JAR; settings live in `application.properties`. Classic Spring MVC needs `web.xml` / Java config, a manually installed server and a WAR file.

**2. Explain `@RestController`, `@RequestMapping`, `@GetMapping` and `@Autowired`.**
`@RestController` = `@Controller` + `@ResponseBody`: return values are written to the response as JSON. `@RequestMapping("/api/books")` sets the base URL of the controller. `@GetMapping("/{id}")` maps HTTP GET on that path to the method (likewise `@PostMapping`, `@PutMapping`, `@DeleteMapping`). `@Autowired` asks Spring to inject a bean; with constructor injection (used in this project) the annotation is optional when the class has only one constructor.

## Conclusion

Thus, I have implemented a REST API with Spring Boot.

---
*Prepared by:* **Prof. Rehan I. Mokashi** (Teaching Assistant, Government College of Engineering, Karad)
