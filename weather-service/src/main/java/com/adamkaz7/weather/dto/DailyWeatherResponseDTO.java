package com.adamkaz7.weather.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DailyWeatherResponseDTO(
        List<LocalDate> time,
        @JsonProperty("temperature_2m_max") List<Double> maxTemperatures,
        @JsonProperty("temperature_2m_min") List<Double> minTemperatures,
        @JsonProperty("weather_code") List<Integer> weatherCodes
) {
}
