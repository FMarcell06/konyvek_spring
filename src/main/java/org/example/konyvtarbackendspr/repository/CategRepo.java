package org.example.konyvtarbackendspr.repository;

import org.example.konyvtarbackendspr.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategRepo extends JpaRepository<Category, Integer> {
    List<Category> findAllByOrderByNameAsc();
}
