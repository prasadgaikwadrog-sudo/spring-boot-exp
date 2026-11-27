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
