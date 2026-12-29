package org.example.konyvtarbackendspr.controller;

import org.example.konyvtarbackendspr.dto.BookDto;
import org.example.konyvtarbackendspr.repository.BookRepository;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin

public class BookController {

    private final BookRepository bookRepository;

    public BookController(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @GetMapping("/books/books")
    public List<BookDto> getBooks() {
        return bookRepository.findAllBooks();
    }

    @GetMapping("/books/categ/{categId}")
    public List<BookDto> getBooksByCategory(@PathVariable Integer categId) {
        return bookRepository.findBooksByCategory(categId);
    }

    @GetMapping("/books/title/{searchedText}")
    public List<BookDto> getBooksByTitle(@PathVariable String searchedText) {
        return bookRepository.findBooksByTitle(searchedText);
    }

    @GetMapping("/books/author/{author}")
    public List<BookDto> getBooksByAuthor(@PathVariable String author) {
        return bookRepository.findBooksByAuthor(author);
    }
}
