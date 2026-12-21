package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.dto.CityDTO;
import com.adamkaz7.gateway.exception.GatewayClientException;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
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
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("wiremock")
@EnableWireMock(@ConfigureWireMock(
        filesUnderClasspath = "wiremock/city",
        baseUrlProperties = "city.api.url"
))
public class CityClientTest {
    private static final String PATH = "/internal/city";

    @Autowired
    private CityClient cityClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @Test
    void getCity_CityExists_ReturnsCityDTO() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("query", equalTo("Paris"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("paris.json")));
        // when
        CityDTO result = cityClient.getCity("Paris");
        // then
        assertAll(
                () -> assertEquals("Paryż", result.name()),
                () -> assertEquals("fr", result.countryCode()),
                () -> assertEquals(48.85, result.lat()),
                () -> assertEquals(2.35, result.lon())
        );
    }

    @Test
    void getCity_CityNotFound_ThrowsGatewayClientException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("query", equalTo("Unknown"))
                .willReturn(aResponse().withStatus(404)));
        // when
        GatewayClientException exception = assertThrows(
                GatewayClientException.class,
                () -> cityClient.getCity("Unknown")
        );
        // then
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
    }
}
