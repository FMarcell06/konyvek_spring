package org.example.konyvtarbackendspr.repository;

import org.example.konyvtarbackendspr.model.Book;
import org.example.konyvtarbackendspr.model.Category;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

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
