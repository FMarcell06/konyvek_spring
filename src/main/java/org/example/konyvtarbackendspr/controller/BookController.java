package org.example.konyvtarbackendspr.controller;

import org.example.konyvtarbackendspr.dto.*;
import org.example.konyvtarbackendspr.service.BookService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books/books")
    public List<BookDto> getBooks() {
        return bookService.getAllBooks();
    }

    @GetMapping("/books/categ/{categId}")
    public List<BookDto> getBooksByCategory(@PathVariable Integer categId) {
        return bookService.getBooksByCategory(categId);
    }

    @GetMapping("/books/title/{searchedText}")
    public List<BookDto> getBooksByTitle(@PathVariable String searchedText) {
        return bookService.getBooksByTitle(searchedText);
    }

    @GetMapping("/books/author/{author}")
    public List<BookDto> getBooksByAuthor(@PathVariable String author) {
        return bookService.getBooksByAuthor(author);
    }

    @PostMapping("/books")
    public BookCreatedDto addBook(@RequestBody BookRequest req) {
        return bookService.addBook(req);
    }

    @PutMapping("/books/{id}")
    public BookUpdatedDto updateBook(@PathVariable Integer id, @RequestBody BookUpdateRequest req) {
        return bookService.updateBook(id, req);
    }

    @DeleteMapping("/books/{id}")
    public Map<String, String> deleteBook(@PathVariable Integer id) {
        bookService.deleteBook(id);
        return Map.of("msg", "Sikeres törlés!");
    }
}