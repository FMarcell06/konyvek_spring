package org.example.konyvtarbackendspr.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record BookRequest(
        String title,
        String author,
        String description,
        @JsonProperty("category_id") Integer categoryId,
        String cover,
        Double rating
) {
}
