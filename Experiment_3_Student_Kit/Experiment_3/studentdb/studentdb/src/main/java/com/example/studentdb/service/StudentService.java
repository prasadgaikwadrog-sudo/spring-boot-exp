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
