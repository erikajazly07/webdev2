package com.erika.webdev2;

import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class BookRepository {
    private final Map<Long, Book> bookStorage = new HashMap<>();
    private Long idCounter = 1L;

    public BookRepository() {
        save(new Book(null, "Clean Code", "Robert C. Martin", 45.0, "Technology"));
        save(new Book(null, "The Pragmatic Programmer", "Andrew Hunt", 50.0, "Technology"));
    }

    public List<Book> findAll() {
        return new ArrayList<>(bookStorage.values());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(bookStorage.get(id));
    }

    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idCounter++);
        }
        bookStorage.put(book.getId(), book);
        return book;
    }

    public void deleteById(Long id) {
        bookStorage.remove(id);
    }
}