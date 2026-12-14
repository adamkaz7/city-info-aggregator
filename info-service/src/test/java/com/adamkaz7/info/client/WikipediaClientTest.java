package com.adamkaz7.info.client;

import com.adamkaz7.info.dto.WikipediaContentUrls;
import com.adamkaz7.info.dto.WikipediaDesktop;
import com.adamkaz7.info.dto.WikipediaResponseDTO;
import com.adamkaz7.info.dto.WikipediaThumbnail;
import com.adamkaz7.info.exception.WikipediaClientException;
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

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("wiremock")
@EnableWireMock(@ConfigureWireMock(
        filesUnderClasspath = "wiremock/wikipedia",
        baseUrlProperties = "wikipedia.api.url"
))
public class WikipediaClientTest {
    private static final String CITY = "Berlin";
    private static final String PATH = "/api/rest_v1/page/summary/" + CITY;

    @Autowired
    private WikipediaClient wikipediaClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void getWikipedia_ArticleExists_ReturnsWikipediaResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("berlin.json")));
        WikipediaResponseDTO expected = new WikipediaResponseDTO(
                CITY,
                "Stolica Niemiec",
                "Berlin jest stolicą Niemiec.",
                new WikipediaThumbnail("https://example.org/berlin.jpg"),
                new WikipediaContentUrls(
                        new WikipediaDesktop("https://pl.wikipedia.org/wiki/Berlin")
                )
        );
        // when
        WikipediaResponseDTO result = wikipediaClient.getWikipedia(CITY);
        // then
        assertEquals(expected, result);
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getWikipedia_ArticleNotFound_ThrowsWikipediaClientException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(404)));
        // when & then
        WikipediaClientException exception = assertThrows(
                WikipediaClientException.class,
                () -> wikipediaClient.getWikipedia("Berlin")
        );
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getWikipedia_FirstAttemptFails_ReturnsArticleAfterRetry() {
        // given
        String scenario = "Wikipedia temporarily unavailable";
        String firstAttemptFailed = "First attempt failed";
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .inScenario(scenario)
                .whenScenarioStateIs(STARTED)
                .willReturn(aResponse().withStatus(503))
                .willSetStateTo(firstAttemptFailed));
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .inScenario(scenario)
                .whenScenarioStateIs(firstAttemptFailed)
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("berlin.json")));
        // when
        WikipediaResponseDTO result = wikipediaClient.getWikipedia(CITY);
        // then
        assertEquals(CITY, result.title());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getWikipedia_AllAttemptsFail_ThrowsRetryableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(503)));
        // when & then
        RetryableException exception = assertThrows(
                RetryableException.class,
                () -> wikipediaClient.getWikipedia("Berlin")
        );
        assertEquals(503, exception.status());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(PATH)));
    }
}
