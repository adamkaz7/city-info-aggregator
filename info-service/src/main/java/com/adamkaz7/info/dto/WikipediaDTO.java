package com.adamkaz7.info.dto;

public record WikipediaDTO(
        String title,
        String description,
        String extract,
        String imageUrl,
        String pageUrl
) {
}
