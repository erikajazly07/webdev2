package com.erika.webdev2;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/books")
public class BookController {

    private final List<Book> bookList = new ArrayList<>();
    private Long currentId = 1L;

    public BookController() {
        Category tech = new Category("Technology");
        bookList.add(new Book(currentId++, "Clean Code", "Robert C. Martin", 45.0, tech));
        bookList.add(new Book(currentId++, "The Pragmatic Programmer", "Andrew Hunt", 50.0, tech));
        bookList.add(new Book(currentId++, "Clean Architecture", "Robert C. Martin", 48.0, tech));
    }

    @GetMapping
    public String getBooks(Model model) {
        model.addAttribute("books", bookList);
        return "books";
    }

    @GetMapping("/{id}")
    public String getBookDetail(@PathVariable Long id, Model model) {
        Optional<Book> foundBook = bookList.stream()
                .filter(b -> b.getId().equals(id))
                .findFirst();

        if (foundBook.isPresent()) {
            model.addAttribute("book", foundBook.get());
            return "book-detail";
        }
        return "redirect:/books";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("book", new Book());
        return "book-form";
    }

    @PostMapping
    public String createBook(@ModelAttribute("book") Book book, BindingResult result) {
        if (result.hasErrors()) {
            return "book-form";
        }
        if (book.getCategory() == null || book.getCategory().getName() == null || book.getCategory().getName().isBlank()) {
            book.setCategory(new Category("General"));
        }
        book.setId(currentId++);
        bookList.add(book);
        return "redirect:/books";
    }
}