package org.example.konyvtarbackendspr.dto;

public record BookUpdateRequest(
        String title,
        String author,
        String description,
        String cover,
        Double rating
) {
}
