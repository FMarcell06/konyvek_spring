package org.example.konyvtarbackendspr.repository;

import org.example.konyvtarbackendspr.dto.BookDto;
import org.example.konyvtarbackendspr.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Integer> {
    @Query("""
SELECT new org.example.konyvtarbackendspr.dto.BookDto(
                b.id, b.title, b.author, b.description, c.name, b.cover, b.rating)
            FROM Book b JOIN b.category c
""")
    List<BookDto> findAllBooks();
}
