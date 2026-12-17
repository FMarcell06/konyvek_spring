package org.example.konyvtarbackendspr.controller;

import org.example.konyvtarbackendspr.model.Category;
import org.example.konyvtarbackendspr.repository.CategRepo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@CrossOrigin
public class CategController {
    private final CategRepo categoryRepository;

    public CategController(CategRepo categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/books/categories")
    public List<Category> getCategories() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

}
