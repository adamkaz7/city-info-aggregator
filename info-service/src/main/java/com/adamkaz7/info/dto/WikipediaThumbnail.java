package com.adamkaz7.info.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WikipediaThumbnail(
        String source
) {
}
