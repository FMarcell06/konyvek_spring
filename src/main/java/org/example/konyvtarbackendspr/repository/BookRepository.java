package org.example.konyvtarbackendspr.repository;

import org.example.konyvtarbackendspr.dto.BookDto;
import org.example.konyvtarbackendspr.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Integer> {
    @Query("""
SELECT new org.example.konyvtarbackendspr.dto.BookDto(
                b.id, b.title, b.author, b.description, c.name, b.cover, b.rating)
            FROM Book b JOIN b.category c
""")
    List<BookDto> findAllBooks();

    @Query("""
        SELECT new org.example.konyvtarbackendspr.dto.BookDto(
            b.id, b.title, b.author, b.description, c.name, b.cover, b.rating)
        FROM Book b JOIN b.category c
        WHERE c.id = :categId
        ORDER BY b.title
        """)
    List<BookDto> findBooksByCategory(@Param("categId") Integer categId);

    @Query("""
        SELECT new org.example.konyvtarbackendspr.dto.BookDto(
            b.id, b.title, b.author, b.description, c.name, b.cover, b.rating)
        FROM Book b JOIN b.category c
        WHERE LOCATE(:searchedText, b.title) > 0
        ORDER BY b.title
        """)
    List<BookDto> findBooksByTitle(@Param("searchedText") String searchedText);

    @Query("""
        SELECT new org.example.konyvtarbackendspr.dto.BookDto(
            b.id, b.title, b.author, b.description, c.name, b.cover, b.rating)
        FROM Book b JOIN b.category c
        WHERE LOCATE(:author, b.author) > 0
        ORDER BY b.title
        """)
    List<BookDto> findBooksByAuthor(@Param("author") String author);
}
