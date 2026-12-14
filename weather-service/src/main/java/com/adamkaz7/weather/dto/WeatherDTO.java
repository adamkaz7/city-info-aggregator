package com.adamkaz7.weather.dto;

import java.util.List;

public record WeatherDTO(
        Double temperature,
        Integer weatherCode,
        Double windSpeed,
        String units,
        DailyWeatherDTO forecast
) {
}
