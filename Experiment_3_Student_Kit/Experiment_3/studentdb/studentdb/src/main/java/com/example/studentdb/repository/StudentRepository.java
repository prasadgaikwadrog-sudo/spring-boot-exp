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
