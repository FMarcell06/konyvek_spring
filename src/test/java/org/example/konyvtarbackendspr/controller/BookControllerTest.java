package org.example.konyvtarbackendspr.controller;

import org.example.konyvtarbackendspr.dto.BookDto;
import org.example.konyvtarbackendspr.model.Book;
import org.example.konyvtarbackendspr.model.Category;
import org.example.konyvtarbackendspr.repository.BookRepository;
import org.example.konyvtarbackendspr.repository.CategRepo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookRepository bookRepository;

    @MockitoBean
    private CategRepo categRepo;

    private static final String VALID_JSON = """
            {"title":"Dűne","author":"Frank Herbert","description":"Leírás",
             "category_id":1,"cover":"http://pelda.hu/kep.jpg","rating":4.5}
            """;

    @Test
    void getBooks_returnsList() throws Exception {
        when(bookRepository.findAllBooks()).thenReturn(List.of(
                new BookDto(1, "Dűne", "Frank Herbert", "Leírás", "Sci-fi", "kep.jpg", 4.5)));

        mockMvc.perform(get("/books/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dűne"))
                .andExpect(jsonPath("$[0].category").value("Sci-fi"));
    }

    @Test
    void addBook_missingField_returns400() throws Exception {
        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author":"Frank Herbert","description":"Leírás",
                                 "category_id":1,"cover":"kep.jpg","rating":4.5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Minden mező kötelező!"));

        verify(bookRepository, never()).save(any());
    }

    @Test
    void addBook_unknownCategory_returns400() throws Exception {
        when(categRepo.findById(1)).thenReturn(Optional.empty());

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("A megadott kategória nem létezik!"));
    }

    @Test
    void addBook_valid_returnsSavedBook() throws Exception {
        Category category = new Category();
        category.setId(1);
        category.setName("Sci-fi");
        when(categRepo.findById(1)).thenReturn(Optional.of(category));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(10);
            return b;
        });

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.category_id").value(1))
                .andExpect(jsonPath("$.title").value("Dűne"));
    }

    @Test
    void deleteBook_notFound_returns404() throws Exception {
        when(bookRepository.existsById(99)).thenReturn(false);

        mockMvc.perform(delete("/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("A megadott könyv nem létezik!"));

        verify(bookRepository, never()).deleteById(any());
    }

    @Test
    void deleteBook_existing_returns200() throws Exception {
        when(bookRepository.existsById(5)).thenReturn(true);

        mockMvc.perform(delete("/books/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("Sikeres törlés!"));

        verify(bookRepository).deleteById(5);
    }

    @Test
    void updateBook_notFound_returns404() throws Exception {
        when(bookRepository.findById(99)).thenReturn(Optional.empty());

        mockMvc.perform(put("/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Új cím","author":"A","description":"B",
                                 "cover":"kep.jpg","rating":3.5}
                                """))
                .andExpect(status().isNotFound());
    }
}