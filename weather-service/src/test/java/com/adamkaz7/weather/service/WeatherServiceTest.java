package com.adamkaz7.weather.service;

import com.adamkaz7.weather.client.WeatherClient;
import com.adamkaz7.weather.dto.CurrentWeatherResponseDTO;
import com.adamkaz7.weather.dto.DailyWeatherDTO;
import com.adamkaz7.weather.dto.DailyWeatherResponseDTO;
import com.adamkaz7.weather.dto.WeatherDTO;
import com.adamkaz7.weather.dto.WeatherResponseDTO;
import com.adamkaz7.weather.exception.WeatherClientException;
import com.adamkaz7.weather.mapper.WeatherMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class WeatherServiceTest {
    private WeatherClient weatherClient;
    private WeatherMapper weatherMapper;
    private WeatherService weatherService;

    @BeforeEach
    void setUp() {
        weatherClient = mock(WeatherClient.class);
        weatherMapper = mock(WeatherMapper.class);
        weatherService = new WeatherService(weatherClient, weatherMapper);
    }

    @Test
    void getWeather_WeatherExists_ReturnWeatherDTO() {
        // given
        double lat = 51.7592;
        double lon = 19.4560;
        String units = "metric";
        String current = "temperature_2m,weather_code,wind_speed_10m";
        String daily = "temperature_2m_max,temperature_2m_min,weather_code";
        DailyWeatherResponseDTO dailyResponse = new DailyWeatherResponseDTO(
                List.of(LocalDate.of(2026, 1, 1)),
                List.of(8.0),
                List.of(2.0),
                List.of(0)
        );
        WeatherResponseDTO response = new WeatherResponseDTO(
                new CurrentWeatherResponseDTO(5.0, 0, 12.0),
                dailyResponse
        );
        WeatherDTO expected = new WeatherDTO(
                5.0, 0, 12.0, units,
                new DailyWeatherDTO(
                        List.of(LocalDate.of(2026, 1, 1)),
                        List.of(8.0),
                        List.of(2.0),
                        List.of(0)
                )
        );
        when(weatherClient.getWeather(lat, lon, current, daily, "auto", 3, "celsius", "kmh")).thenReturn(response);
        when(weatherMapper.toDto(response, units)).thenReturn(expected);
        // when
        WeatherDTO result = weatherService.getWeather(lat, lon, units);
        // then
        assertAll(
                () -> assertEquals(expected, result),
                () -> verify(weatherClient).getWeather(lat, lon, current, daily, "auto", 3, "celsius", "kmh"),
                () -> verify(weatherMapper).toDto(response, units)
        );
    }

    @Test
    void getWeather_RateLimitExceeded_ThrowsWeatherClientException() {
        // given
        double lat = 51.7592;
        double lon = 19.4560;
        String unit = "metric";
        String current = "temperature_2m,weather_code,wind_speed_10m";
        String daily = "temperature_2m_max,temperature_2m_min,weather_code";
        when(weatherClient.getWeather(lat, lon, current, daily, "auto", 3, "celsius", "kmh"))
                .thenThrow(new WeatherClientException(
                        "Weather API rate limit exceeded",
                        HttpStatus.SERVICE_UNAVAILABLE
                ));
        // when & then
        WeatherClientException exception = assertThrows(
                WeatherClientException.class,
                () -> weatherService.getWeather(lat, lon, unit)
        );
        assertAll(
                () -> assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus()),
                () -> verify(weatherClient).getWeather(lat, lon, current, daily, "auto", 3,  "celsius", "kmh"),
                () -> verifyNoInteractions(weatherMapper)
        );
    }
}
