package org.example.konyvtarbackendspr.controller;

import org.example.konyvtarbackendspr.dto.*;
import org.example.konyvtarbackendspr.exception.BadRequestException;
import org.example.konyvtarbackendspr.exception.NotFoundException;
import org.example.konyvtarbackendspr.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookService bookService;

    private static final String VALID_JSON = """
            {"title":"Dűne","author":"Frank Herbert","description":"Leírás",
             "category_id":1,"cover":"http://pelda.hu/kep.jpg","rating":4.5}
            """;

    @Test
    void getBooks_returnsList() throws Exception {
        when(bookService.getAllBooks()).thenReturn(List.of(
                new BookDto(1, "Dűne", "Frank Herbert", "Leírás", "Sci-fi", "kep.jpg", 4.5)));

        mockMvc.perform(get("/books/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Dűne"))
                .andExpect(jsonPath("$[0].category").value("Sci-fi"));
    }

    @Test
    void addBook_valid_returnsCreatedBook() throws Exception {
        when(bookService.addBook(any(BookRequest.class))).thenReturn(
                new BookCreatedDto(10, "Dűne", "Frank Herbert", "Leírás", 1, "http://pelda.hu/kep.jpg", 4.5));

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.category_id").value(1))
                .andExpect(jsonPath("$.title").value("Dűne"));
    }

    @Test
    void addBook_serviceThrowsBadRequest_returns400() throws Exception {
        when(bookService.addBook(any(BookRequest.class)))
                .thenThrow(new BadRequestException("Minden mező kötelező!"));

        mockMvc.perform(post("/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Minden mező kötelező!"));
    }

    @Test
    void updateBook_valid_returnsUpdatedBook() throws Exception {
        when(bookService.updateBook(any(Integer.class), any(BookUpdateRequest.class))).thenReturn(
                new BookUpdatedDto(5, "Új cím", "A", "B", "kep.jpg", 3.5));

        mockMvc.perform(put("/books/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Új cím","author":"A","description":"B",
                                 "cover":"kep.jpg","rating":3.5}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.title").value("Új cím"));
    }

    @Test
    void updateBook_serviceThrowsNotFound_returns404() throws Exception {
        when(bookService.updateBook(any(Integer.class), any(BookUpdateRequest.class)))
                .thenThrow(new NotFoundException("A megadott könyv nem létezik!"));

        mockMvc.perform(put("/books/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Új cím","author":"A","description":"B",
                                 "cover":"kep.jpg","rating":3.5}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("A megadott könyv nem létezik!"));
    }

    @Test
    void deleteBook_existing_returns200() throws Exception {
        mockMvc.perform(delete("/books/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.msg").value("Sikeres törlés!"));

        verify(bookService).deleteBook(5);
    }

    @Test
    void deleteBook_serviceThrowsNotFound_returns404() throws Exception {
        doThrow(new NotFoundException("A megadott könyv nem létezik!"))
                .when(bookService).deleteBook(99);

        mockMvc.perform(delete("/books/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("A megadott könyv nem létezik!"));
    }

    @Test
    void getBooks_databaseError_returns500() throws Exception {
        when(bookService.getAllBooks()).thenThrow(new DataRetrievalFailureException("kapcsolat megszakadt"));

        mockMvc.perform(get("/books/books"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("Adatbázis hiba!"));
    }
}