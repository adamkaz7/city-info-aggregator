package com.adamkaz7.weather.service;

import com.adamkaz7.weather.client.WeatherClient;
import com.adamkaz7.weather.dto.WeatherDTO;
import com.adamkaz7.weather.dto.WeatherResponseDTO;
import com.adamkaz7.weather.mapper.WeatherMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherService {
    private final WeatherClient weatherClient;
    private final WeatherMapper weatherMapper;

    public WeatherDTO getWeather(double lat, double lon, String units) {
        log.info("Fetching weather information for lat: {}, lon: {}, units: {}", lat, lon, units);
        if (!"metric".equals(units) && !"imperial".equals(units)) {
            throw new IllegalArgumentException("Units must be metric or imperial");
        }
        boolean imperial = "imperial".equals(units);
        WeatherResponseDTO response = weatherClient.getWeather(
                lat,
                lon,
                "temperature_2m,weather_code,wind_speed_10m",
                "temperature_2m_max,temperature_2m_min,weather_code",
                "auto",
                3,
                imperial ? "fahrenheit" : "celsius",
                imperial ? "mph" : "kmh"
        );
        return weatherMapper.toDto(response, units);
    }
}
