package com.adamkaz7.weather.controller;

import com.adamkaz7.weather.dto.DailyWeatherDTO;
import com.adamkaz7.weather.dto.WeatherDTO;
import com.adamkaz7.weather.exception.WeatherClientException;
import com.adamkaz7.weather.service.WeatherService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(WeatherController.class)
public class WeatherControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private WeatherService weatherService;

    @Test
    void getWeather_WeatherExists_ReturnsOk() throws Exception {
        // given
        double lat = 51.7592;
        double lot = 19.4560;
        String units = "metric";
        WeatherDTO weatherDTO = new WeatherDTO(
                5.0, 0, 12.0, units,
                new DailyWeatherDTO(
                        List.of(LocalDate.of(2026, 1, 1)),
                        List.of(8.0),
                        List.of(2.0),
                        List.of(0)
                )
        );
        when(weatherService.getWeather(lat, lot, units)).thenReturn(weatherDTO);
        // when & then
        mockMvc.perform(get("/internal/weather")
                        .param("lat", "51.7592")
                        .param("lon", "19.4560"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.temperature").value(5.0),
                        jsonPath("$.weatherCode").value(0),
                        jsonPath("$.windSpeed").value(12.0),
                        jsonPath("$.units").value("metric"),
                        jsonPath("$.forecast.maxTemperatures[0]").value(8.0)
                );
    }

    @Test
    void getWeather_RateLimitExceeded_ReturnsServiceUnavailable() throws Exception {
        // given
        double lat = 51.7592;
        double lon = 19.4560;
        String units = "metric";
        when(weatherService.getWeather(lat, lon, units))
                .thenThrow(new WeatherClientException(
                        "Weather API rate limit exceeded",
                        HttpStatus.SERVICE_UNAVAILABLE
                ));
        // when & then
        mockMvc.perform(get("/internal/weather")
                        .param("lat", "51.7592")
                        .param("lon", "19.4560"))
                .andExpectAll(
                        status().isServiceUnavailable(),
                        jsonPath("$.detail").value("Weather API rate limit exceeded")
                );
    }

    @Test
    void getWeather_LatitudeIsMissing_ReturnsBadRequest() throws Exception {
        // when & then
        mockMvc.perform(get("/internal/weather")
                        .param("lon", "19.4560"))
                .andExpectAll(
                        status().isBadRequest()
                );
        verifyNoInteractions(weatherService);
    }
}
