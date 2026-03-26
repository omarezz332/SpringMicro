package com.example.bookservice.repository;

import com.example.bookservice.model.Book;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class BookRepository {

    private final List<Book> store = new ArrayList<>();
    private final AtomicLong idCounter = new AtomicLong(1);

    public BookRepository() {
        store.add(new Book(idCounter.getAndIncrement(), "Clean Code",               "Robert C. Martin", true));
        store.add(new Book(idCounter.getAndIncrement(), "The Pragmatic Programmer", "Andy Hunt",        true));
        store.add(new Book(idCounter.getAndIncrement(), "Design Patterns",          "Gang of Four",     false));
    }

    public List<Book> findAll() {
        return store;
    }

    public Optional<Book> findById(Long id) {
        return store.stream().filter(b -> b.getId().equals(id)).findFirst();
    }

    public Book save(Book book) {
        book.setId(idCounter.getAndIncrement());
        store.add(book);
        return book;
    }
}