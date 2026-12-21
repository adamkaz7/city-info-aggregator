package com.adamkaz7.weather.client;

import com.adamkaz7.weather.dto.CurrentWeatherResponseDTO;
import com.adamkaz7.weather.dto.DailyWeatherResponseDTO;
import com.adamkaz7.weather.dto.WeatherResponseDTO;
import com.adamkaz7.weather.exception.WeatherClientException;
import com.github.tomakehurst.wiremock.WireMockServer;
import feign.RetryableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import java.time.LocalDate;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("wiremock")
@EnableWireMock(@ConfigureWireMock(
        filesUnderClasspath = "wiremock/weather",
        baseUrlProperties = "weather.api.url"
))
public class WeatherClientTest {
    private static final String FORECAST_PATH = "/v1/forecast";
    private static final double LAT = 51.7592;
    private static final double LON = 19.4560;
    private static final String CURRENT = "temperature_2m,weather_code,wind_speed_10m";
    private static final String DAILY = "temperature_2m_max,temperature_2m_min,weather_code";

    @Autowired
    private WeatherClient weatherClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void getWeather_WeatherExists_ReturnsWeatherResponseDTO() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(FORECAST_PATH))
                .withQueryParam("latitude", equalTo(String.valueOf(LAT)))
                .withQueryParam("longitude", equalTo(String.valueOf(LON)))
                .withQueryParam("current", equalTo(CURRENT))
                .withQueryParam("daily", equalTo(DAILY))
                .withQueryParam("timezone", equalTo("auto"))
                .withQueryParam("forecast_days", equalTo("3"))
                .withQueryParam("temperature_unit", equalTo("celsius"))
                .withQueryParam("wind_speed_unit", equalTo("kmh"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("weather.json")));
        WeatherResponseDTO expected = new WeatherResponseDTO(
                new CurrentWeatherResponseDTO(5.0, 0, 12.0),
                new DailyWeatherResponseDTO(
                        List.of(
                                LocalDate.of(2026, 1, 1),
                                LocalDate.of(2026, 1, 2),
                                LocalDate.of(2026, 1, 3)
                        ),
                        List.of(8.0, 9.0, 10.0),
                        List.of(2.0, 3.0, 4.0),
                        List.of(0, 1, 2)
                )
        );
        // when
        WeatherResponseDTO result = weatherClient.getWeather(
                LAT, LON, CURRENT, DAILY, "auto", 3, "celsius", "kmh"
        );
        // then
        assertEquals(expected, result);
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(FORECAST_PATH)));
    }

    @Test
    void getWeather_RateLimitExceeded_ThrowsRetryableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(FORECAST_PATH)).willReturn(aResponse().withStatus(429)));
        // when & then
        RetryableException exception = assertThrows(
                RetryableException.class,
                () -> weatherClient.getWeather(LAT, LON, CURRENT, DAILY, "auto", 3, "celsius", "kmh")
        );
        assertEquals(429, exception.status());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(FORECAST_PATH)));
    }

    @Test
    void getWeather_FirstAttemptFails_ReturnsWeatherAfterRetry() {
        // given
        String scenario = "Weather temporarily unavailable";
        String firstAttemptFailed = "First attempt failed";
        wireMock.stubFor(get(urlPathEqualTo(FORECAST_PATH))
                .inScenario(scenario)
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo(firstAttemptFailed));
        wireMock.stubFor(get(urlPathEqualTo(FORECAST_PATH))
                .inScenario(scenario)
                .whenScenarioStateIs(firstAttemptFailed)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("weather.json")));
        // when
        WeatherResponseDTO result = weatherClient.getWeather(
                LAT, LON, CURRENT, DAILY, "auto", 3, "celsius", "kmh"
        );
        // then
        assertEquals(5.0, result.current().temperature());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(FORECAST_PATH)));
    }

    @Test
    void getWeather_AllAttemptFail_ThrowsRetryableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(FORECAST_PATH)).willReturn(aResponse().withStatus(503)));
        // when & then
        RetryableException exception = assertThrows(
                RetryableException.class,
                () -> weatherClient.getWeather(
                        LAT, LON, CURRENT, DAILY, "auto", 3, "celsius", "kmh"
                )
        );
        assertEquals(503, exception.status());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(FORECAST_PATH)));
    }
}
