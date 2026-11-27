package com.example.bookapi.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.bookapi.model.Book;

/** Spring Data JPA writes all CRUD methods for us: findAll, findById, save, deleteById ... */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {
}
