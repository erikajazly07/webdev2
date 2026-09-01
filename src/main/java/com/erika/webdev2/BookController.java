package com.erika.webdev2;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/books")
public class BookController {

    private final List<Book> bookList = new ArrayList<>();
    private Long currentId = 1L;

    public BookController() {
        bookList.add(new Book(currentId++, "Clean Code", "Robert C. Martin"));
        bookList.add(new Book(currentId++, "The Pragmatic Programmer", "Andrew Hunt"));
        bookList.add(new Book(currentId++, "Clean Architecture", "Robert C. Martin"));
    }

    // Task 1 & Task 2: GET /books (with optional ?author= query parameter)
    @GetMapping
    @ResponseBody
    public List<Book> getBooks(@RequestParam(required = false) String author) {
        if (author != null && !author.isBlank()) {
            return bookList.stream()
                    .filter(b -> b.getAuthor().equalsIgnoreCase(author))
                    .collect(Collectors.toList());
        }
        return bookList;
    }

    // Task 3: Model-driven detail view endpoint
    @GetMapping("/view/{id}")
    public String getBookDetailView(@PathVariable Long id, Model model) {
        Optional<Book> foundBook = bookList.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst();

        if (foundBook.isPresent()) {
            model.addAttribute("book", foundBook.get());
            return "book-detail";
        }
        return "error";
    }

    // Task 1 & Task 5: GET /books/{id} returning 200 OK or 404 NOT FOUND
    @GetMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Book> getBookById(@PathVariable Long id) {
        Optional<Book> foundBook = bookList.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst();

        return foundBook
                .map(book -> ResponseEntity.ok(book))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).build());
    }

    // Task 4 & Task 5: POST /books (Post/Redirect/Get pattern with HTTP 201 status)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String createBook(@ModelAttribute Book newBook) {
        newBook.setId(currentId++);
        bookList.add(newBook);
        return "redirect:/books";
    }
}