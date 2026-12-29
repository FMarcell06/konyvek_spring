package org.example.konyvtarbackendspr.controller;

import org.example.konyvtarbackendspr.dto.*;
import org.example.konyvtarbackendspr.model.Book;
import org.example.konyvtarbackendspr.model.Category;
import org.example.konyvtarbackendspr.repository.BookRepository;
import org.example.konyvtarbackendspr.repository.CategRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin

public class BookController {

    private final BookRepository bookRepository;
    private final CategRepo categRepo;

    public BookController(BookRepository bookRepository, CategRepo categRepo) {
        this.bookRepository = bookRepository;
        this.categRepo = categRepo;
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

    @PostMapping("/books")
    public ResponseEntity<?> addBook(@RequestBody BookRequest req) {
        if (isEmpty(req.title()) || isEmpty(req.author()) || isEmpty(req.description())
                || isEmpty(req.cover()) || req.categoryId() == null || req.rating() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Minden mező kötelező!"));
        }

        Category category = categRepo.findById(req.categoryId()).orElse(null);
        if (category == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "A megadott kategória nem létezik!"));
        }
        Book book = new Book();
        book.setTitle(req.title());
        book.setAuthor(req.author());
        book.setDescription(req.description());
        book.setCategory(category);
        book.setCover(req.cover());
        book.setRating(req.rating());

        Book saved = bookRepository.save(book);

        return ResponseEntity.ok(new BookCreatedDto(
                saved.getId(), saved.getTitle(), saved.getAuthor(), saved.getDescription(),
                saved.getCategory().getId(), saved.getCover(), saved.getRating()));
    }

    private boolean isEmpty(String s) {
        return s == null || s.isBlank();
    }

    @DeleteMapping("/books/{id}")
    public ResponseEntity<?> deleteBooks(@PathVariable Integer id) {
        if (!bookRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "A megadott könyv nem létezik!"));
        }
        bookRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("msg", "Sikeres törlés!"));
    }

    @PutMapping("/books/{id}")
    public ResponseEntity<?> updateBook(@PathVariable Integer id, @RequestBody BookUpdateRequest req) {
        if (isEmpty(req.title()) || isEmpty(req.author()) || isEmpty(req.description())
                || isEmpty(req.cover()) || req.rating() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Minden mező kötelező!"));
        }
        Book book = bookRepository.findById(id).orElse(null);
        if (book == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "A megadott könyv nem létezik!"));
        }

        book.setTitle(req.title());
        book.setAuthor(req.author());
        book.setDescription(req.description());
        book.setCover(req.cover());
        book.setRating(req.rating());
        bookRepository.save(book);

        return ResponseEntity.ok(new BookUpdatedDto(
                id, req.title(), req.author(), req.description(), req.cover(), req.rating()));
    }
}
