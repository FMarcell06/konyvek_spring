package org.example.konyvtarbackendspr.repository;

import org.example.konyvtarbackendspr.dto.BookDto;
import org.example.konyvtarbackendspr.model.Book;
import org.example.konyvtarbackendspr.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

@DataJpaTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
public class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CategRepo categRepo;

    private Category scifi;
    private Category krimi;

    @BeforeEach
    void setUp() {
        scifi = saveCategory("Sci-fi");
        krimi = saveCategory("Krimi");

        saveBook("Dűne", "Frank Herbert", scifi);
        saveBook("Alapítvány", "Isaac Asimov", scifi);
        saveBook("Gyilkosság az Orient expresszen", "Agatha Christie", krimi);
    }

    @Test
    void findAllBooks_returnsAllWithCategoryName() {
        List<BookDto> books = bookRepository.findAllBooks();

        assertThat(books).hasSize(3);
        assertThat(books).extracting(BookDto::category)
                .containsExactlyInAnyOrder("Sci-fi", "Sci-fi", "Krimi");
    }

    @Test
    void findBooksByCategory_returnsOnlyThatCategory_sortedByTitle() {
        List<BookDto> books = bookRepository.findBooksByCategory(scifi.getId());

        assertThat(books).extracting(BookDto::title)
                .containsExactly("Alapítvány", "Dűne");
    }

    @Test
    void findBooksByTitle_matchesSubstring_sortedByTitle() {
        List<BookDto> books = bookRepository.findBooksByTitle("a");

        assertThat(books).extracting(BookDto::title)
                .containsExactly("Alapítvány", "Gyilkosság az Orient expresszen");
    }

    @Test
    void findBooksByAuthor_matchesSubstring() {
        List<BookDto> books = bookRepository.findBooksByAuthor("Asimov");

        assertThat(books).extracting(BookDto::title).containsExactly("Alapítvány");
    }

    @Test
    void findBooksByAuthor_noMatch_returnsEmptyList() {
        assertThat(bookRepository.findBooksByAuthor("Nincs ilyen szerző")).isEmpty();
    }


    private Category saveCategory(String name) {
        Category c = new Category();
        c.setName(name);
        return categRepo.save(c);
    }

    private void saveBook(String title, String author, Category category) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setDescription("Leírás");
        b.setCover("kep.jpg");
        b.setRating(4.0);
        b.setCategory(category);
        bookRepository.save(b);
    }

}
