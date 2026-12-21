package com.adamkaz7.city.dto;

public record CityDTO(
        String name,
        String country,
        String countryCode,
        double lat,
        double lon
) {
}
