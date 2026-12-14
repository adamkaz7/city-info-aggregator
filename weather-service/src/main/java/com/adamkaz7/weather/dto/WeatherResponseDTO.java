package com.adamkaz7.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record WeatherResponseDTO(
        CurrentWeatherResponseDTO current,
        DailyWeatherResponseDTO daily
) {
}
