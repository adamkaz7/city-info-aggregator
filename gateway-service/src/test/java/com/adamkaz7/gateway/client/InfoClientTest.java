package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.dto.InfoDTO;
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
import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.github.tomakehurst.wiremock.client.WireMock.get;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("wiremock")
@EnableWireMock(@ConfigureWireMock(
        filesUnderClasspath = "wiremock/info",
        baseUrlProperties = "info.api.url"))
class InfoClientTest {
    private static final String PATH = "/internal/info";

    @Autowired
    private InfoClient infoClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @Test
    void getInfo_InfoExists_ReturnsInfoDTO() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .withQueryParam("city", equalTo("Paryż"))
                .withQueryParam("countryCode", equalTo("fr"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("info.json")));
        // when
        InfoDTO result = infoClient.getInfo("Paryż", "fr");
        // then
        assertEquals("Paryż", result.wikipedia().title());
        assertEquals("EUR", result.exchangeRate().base());
        assertEquals("PLN", result.exchangeRate().quote());
    }
}
