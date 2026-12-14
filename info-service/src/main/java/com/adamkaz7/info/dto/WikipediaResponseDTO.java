package com.adamkaz7.info.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WikipediaResponseDTO(
        String title,
        String description,
        String extract,
        WikipediaThumbnail thumbnail,
        @JsonProperty("content_urls") WikipediaContentUrls contentUrls
) {
}
