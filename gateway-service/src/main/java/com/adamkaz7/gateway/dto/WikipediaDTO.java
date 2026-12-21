package com.adamkaz7.gateway.dto;

public record WikipediaDTO(
        String title,
        String description,
        String extract,
        String imageUrl,
        String pageUrl
) {
}
