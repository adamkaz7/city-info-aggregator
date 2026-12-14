package com.adamkaz7.city.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeocodingResponseDTO(
        String name,
        String lat,
        String lon,
        GeocodingAddress address
) {
}
