package org.example.konyvtarbackendspr.dto;

public record BookDto(
        Integer id,
        String title,
        String author,
        String description,
        String category,
        String cover,
        Double rating
) {
}
