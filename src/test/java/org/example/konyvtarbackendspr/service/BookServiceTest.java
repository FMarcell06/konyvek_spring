package org.example.konyvtarbackendspr.service;

import org.example.konyvtarbackendspr.dto.BookCreatedDto;
import org.example.konyvtarbackendspr.dto.BookRequest;
import org.example.konyvtarbackendspr.dto.BookUpdateRequest;
import org.example.konyvtarbackendspr.dto.BookUpdatedDto;
import org.example.konyvtarbackendspr.exception.BadRequestException;
import org.example.konyvtarbackendspr.exception.NotFoundException;
import org.example.konyvtarbackendspr.model.Book;
import org.example.konyvtarbackendspr.model.Category;
import org.example.konyvtarbackendspr.repository.BookRepository;
import org.example.konyvtarbackendspr.repository.CategRepo;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CategRepo categRepo;

    @InjectMocks
    private BookService bookService;

    @Test
    void addBook_missingTitle_throwsBadRequest() {
        BookRequest req = new BookRequest(null, "Frank Herbert", "Leírás", 1, "kep.jpg", 4.5);

        assertThatThrownBy(() -> bookService.addBook(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Minden mező kötelező!");

        verify(bookRepository, never()).save(any());
    }

    @Test
    void addBook_unknownCategory_throwsBadRequest() {
        BookRequest req = new BookRequest("Dűne", "Frank Herbert", "Leírás", 1, "kep.jpg", 4.5);
        when(categRepo.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.addBook(req))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("A megadott kategória nem létezik!");

        verify(bookRepository, never()).save(any());
    }

    @Test
    void addBook_valid_savesBookAndReturnsDto() {
        Category category = new Category();
        category.setId(1);
        category.setName("Sci-fi");
        when(categRepo.findById(1)).thenReturn(Optional.of(category));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(10);
            return b;
        });

        BookRequest req = new BookRequest("Dűne", "Frank Herbert", "Leírás", 1, "kep.jpg", 4.5);
        BookCreatedDto result = bookService.addBook(req);

        assertThat(result.id()).isEqualTo(10);
        assertThat(result.categoryId()).isEqualTo(1);
        assertThat(result.title()).isEqualTo("Dűne");

        ArgumentCaptor<Book> captor = ArgumentCaptor.forClass(Book.class);
        verify(bookRepository).save(captor.capture());
        assertThat(captor.getValue().getCategory()).isSameAs(category);
        assertThat(captor.getValue().getAuthor()).isEqualTo("Frank Herbert");
    }

    @Test
    void updateBook_notFound_throwsNotFound() {
        when(bookRepository.findById(99)).thenReturn(Optional.empty());
        BookUpdateRequest req = new BookUpdateRequest("Új cím", "A", "B", "kep.jpg", 3.5);

        assertThatThrownBy(() -> bookService.updateBook(99, req))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("A megadott könyv nem létezik!");
    }

    @Test
    void updateBook_valid_updatesFieldsAndSaves() {
        Book existing = new Book();
        existing.setId(5);
        existing.setTitle("Régi cím");
        when(bookRepository.findById(5)).thenReturn(Optional.of(existing));

        BookUpdateRequest req = new BookUpdateRequest("Új cím", "A", "B", "kep.jpg", 3.5);
        BookUpdatedDto result = bookService.updateBook(5, req);

        assertThat(existing.getTitle()).isEqualTo("Új cím");
        assertThat(result.id()).isEqualTo(5);
        assertThat(result.rating()).isEqualTo(3.5);
        verify(bookRepository).save(existing);
    }

    @Test
    void deleteBook_notFound_throwsNotFound() {
        when(bookRepository.existsById(99)).thenReturn(false);

        assertThatThrownBy(() -> bookService.deleteBook(99))
                .isInstanceOf(NotFoundException.class);

        verify(bookRepository, never()).deleteById(any());
    }

    @Test
    void deleteBook_existing_deletesBook() {
        when(bookRepository.existsById(5)).thenReturn(true);

        bookService.deleteBook(5);

        verify(bookRepository).deleteById(5);
    }
}