package org.example.konyvtarbackendspr.service;

import org.example.konyvtarbackendspr.dto.*;
import org.example.konyvtarbackendspr.exception.BadRequestException;
import org.example.konyvtarbackendspr.exception.NotFoundException;
import org.example.konyvtarbackendspr.model.Book;
import org.example.konyvtarbackendspr.model.Category;
import org.example.konyvtarbackendspr.repository.BookRepository;
import org.example.konyvtarbackendspr.repository.CategRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final CategRepo categRepo;

    public BookService(BookRepository bookRepository, CategRepo categRepo) {
        this.bookRepository = bookRepository;
        this.categRepo = categRepo;
    }

    public List<BookDto> getAllBooks() {
        return bookRepository.findAllBooks();
    }

    public List<BookDto> getBooksByCategory(Integer categId) {
        return bookRepository.findBooksByCategory(categId);
    }

    public List<BookDto> getBooksByTitle(String searchedText) {
        return bookRepository.findBooksByTitle(searchedText);
    }

    public List<BookDto> getBooksByAuthor(String author) {
        return bookRepository.findBooksByAuthor(author);
    }

    @Transactional
    public BookCreatedDto addBook(BookRequest req) {
        if (isEmpty(req.title()) || isEmpty(req.author()) || isEmpty(req.description())
                || isEmpty(req.cover()) || req.categoryId() == null || req.rating() == null) {
            throw new BadRequestException("Minden mező kötelező!");
        }

        Category category = categRepo.findById(req.categoryId())
                .orElseThrow(() -> new BadRequestException("A megadott kategória nem létezik!"));

        Book book = new Book();
        book.setTitle(req.title());
        book.setAuthor(req.author());
        book.setDescription(req.description());
        book.setCategory(category);
        book.setCover(req.cover());
        book.setRating(req.rating());

        Book saved = bookRepository.save(book);

        return new BookCreatedDto(saved.getId(), saved.getTitle(), saved.getAuthor(),
                saved.getDescription(), saved.getCategory().getId(), saved.getCover(), saved.getRating());
    }

    @Transactional
    public BookUpdatedDto updateBook(Integer id, BookUpdateRequest req) {
        if (isEmpty(req.title()) || isEmpty(req.author()) || isEmpty(req.description())
                || isEmpty(req.cover()) || req.rating() == null) {
            throw new BadRequestException("Minden mező kötelező!");
        }

        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("A megadott könyv nem létezik!"));

        book.setTitle(req.title());
        book.setAuthor(req.author());
        book.setDescription(req.description());
        book.setCover(req.cover());
        book.setRating(req.rating());
        bookRepository.save(book);

        return new BookUpdatedDto(id, req.title(), req.author(), req.description(),
                req.cover(), req.rating());
    }

    @Transactional
    public void deleteBook(Integer id) {
        if (!bookRepository.existsById(id)) {
            throw new NotFoundException("A megadott könyv nem létezik!");
        }
        bookRepository.deleteById(id);
    }

    private boolean isEmpty(String s) {
        return s == null || s.isBlank();
    }
}