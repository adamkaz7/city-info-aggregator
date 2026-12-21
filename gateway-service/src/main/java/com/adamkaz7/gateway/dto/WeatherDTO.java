package com.adamkaz7.gateway.dto;

public record WeatherDTO(
        Double temperature,
        Integer weatherCode,
        Double windSpeed,
        String units,
        DailyWeatherDTO forecast
) {
}
