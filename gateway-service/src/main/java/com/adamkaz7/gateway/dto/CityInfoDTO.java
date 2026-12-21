package com.adamkaz7.gateway.dto;

public record CityInfoDTO(
        CityDTO city,
        WeatherDTO weather,
        InfoDTO info,
        MetaDTO meta
) {
}
