package com.adamkaz7.city.dto;

public record CityDTO(
        String name,
        String country,
        double lat,
        double lon
) {
}
