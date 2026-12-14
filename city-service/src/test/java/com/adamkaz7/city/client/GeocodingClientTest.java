package com.adamkaz7.city.client;

import com.adamkaz7.city.dto.GeocodingAddress;
import com.adamkaz7.city.dto.GeocodingResponseDTO;
import com.adamkaz7.city.exception.GeocodingClientException;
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
        filesUnderClasspath = "wiremock/geocoding",
        baseUrlProperties = "geocoding.api.url"
))
public class GeocodingClientTest {
    private static final String SEARCH_PATH = "/search";
    private static final String CITY = "Lodz";

    @Autowired
    private GeocodingClient geocodingClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void searchCity_CityExists_ReturnsGeocodingResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(SEARCH_PATH))
                .withQueryParam("city", equalTo(CITY))
                .withQueryParam("format", equalTo("jsonv2"))
                .withQueryParam("addressdetails", equalTo("1"))
                .withQueryParam("limit", equalTo("5"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("lodz.json")));
        GeocodingResponseDTO expected = new GeocodingResponseDTO(
                "Łódź", "51.7592", "19.4560",
                new GeocodingAddress("Polska", "pl")
        );
        // when
        List<GeocodingResponseDTO> result = geocodingClient.searchCity(CITY, "jsonv2", "1", 5);
        // then
        assertEquals(List.of(expected), result);
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(SEARCH_PATH)));
    }

    @Test
    void searchCity_RateLimitExceeded_ThrowsGeocodingClientException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(SEARCH_PATH))
                .willReturn(aResponse().withStatus(429)));
        // when & then
        GeocodingClientException exception = assertThrows(
                GeocodingClientException.class,
                () -> geocodingClient.searchCity(CITY, "jsonv2", "1", 5)
        );
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(SEARCH_PATH)));
    }

    @Test
    void searchCity_FirstAttemptFails_ReturnsCityAfterRetry() {
        // given
        String scenario = "Geocoding temporarily unavailable";
        String firstAttemptFailed = "First attempt failed";
        wireMock.stubFor(get(urlPathEqualTo(SEARCH_PATH))
                .inScenario(scenario)
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo(firstAttemptFailed));
        wireMock.stubFor(get(urlPathEqualTo(SEARCH_PATH))
                .inScenario(scenario)
                .whenScenarioStateIs(firstAttemptFailed)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("lodz.json")));
        // when
        List<GeocodingResponseDTO> result = geocodingClient.searchCity(CITY, "jsonv2", "1", 5);
        // then
        assertEquals("Łódź", result.getFirst().name());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(SEARCH_PATH)));
    }

    @Test
    void searchCity_AllAttemptsFail_ThrowsRetryableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(SEARCH_PATH))
                .willReturn(aResponse().withStatus(503)));
        // when & then
        RetryableException exception = assertThrows(
                RetryableException.class,
                () -> geocodingClient.searchCity(CITY, "jsonv2", "1", 5)
        );
        assertEquals(503, exception.status());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(SEARCH_PATH)));
    }
}
