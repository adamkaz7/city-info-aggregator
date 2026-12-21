package com.adamkaz7.gateway.dto;

public record CityDTO(
        String name,
        String country,
        String countryCode,
        double lat,
        double lon
) {
}
