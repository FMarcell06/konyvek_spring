package org.example.konyvtarbackendspr.dto;

public record BookUpdatedDto(
        Integer id,
        String title,
        String author,
        String description,
        String cover,
        Double rating
) {
}
