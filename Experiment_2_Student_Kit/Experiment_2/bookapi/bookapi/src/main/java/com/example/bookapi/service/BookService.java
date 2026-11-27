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
