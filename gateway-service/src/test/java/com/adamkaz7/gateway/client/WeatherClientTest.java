package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.dto.WeatherDTO;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;
import org.wiremock.spring.InjectWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.github.tomakehurst.wiremock.client.WireMock.get;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("wiremock")
@EnableWireMock(@ConfigureWireMock(
        filesUnderClasspath = "wiremock/weather",
        baseUrlProperties = "weather.api.url"
))
public class WeatherClientTest {
    private static final String PATH = "/internal/weather";

    @Autowired
    private WeatherClient weatherClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @Test
    void getWeather_WeatherExists_ReturnsWeatherDTO() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("lat", equalTo("48.85"))
                .withQueryParam("lon", equalTo("2.35"))
                .withQueryParam("units", equalTo("metric"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("weather.json")));
        // when
        WeatherDTO result = weatherClient.getWeather(
                48.85, 2.35, "metric");
        // then
        assertAll(
                () -> assertEquals(10.0, result.temperature()),
                () -> assertEquals(15.0, result.windSpeed()),
                () -> assertEquals("metric", result.units())
        );
    }
}
