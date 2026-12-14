package com.adamkaz7.info.client;

import com.adamkaz7.info.dto.ExchangeRateResponseDTO;
import com.adamkaz7.info.exception.ExchangeRateClientException;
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

import java.math.BigDecimal;
import java.time.LocalDate;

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
        filesUnderClasspath = "wiremock/exchange-rate",
        baseUrlProperties = "exchange-rate.api.url"
))
public class ExchangeRateClientTest {
    private static final String BASE = "EUR";
    private static final String QUOTE = "PLN";
    private static final String PATH = "/v2/rate/" + BASE + "/" + QUOTE;

    @Autowired
    private ExchangeRateClient exchangeRateClient;

    @InjectWireMock
    private WireMockServer wireMock;

    @BeforeEach
    void reset() {
        wireMock.resetAll();
    }

    @Test
    void getExchangeRate_RateExists_ReturnsExchangeRateResponse() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBodyFile("exchange-rate.json")));
        ExchangeRateResponseDTO expected = new ExchangeRateResponseDTO(
                LocalDate.of(2026, 12, 14),
                BASE, QUOTE, new BigDecimal("4.25")
        );
        // when
        ExchangeRateResponseDTO result = exchangeRateClient.getExchangeRate(BASE, QUOTE);
        // then
        assertEquals(expected, result);
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getExchangeRate_RateLimitExceeded_ThrowsExchangeRateClientException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(429)));
        // when & then
        ExchangeRateClientException exception = assertThrows(
                ExchangeRateClientException.class,
                () -> exchangeRateClient.getExchangeRate(BASE, QUOTE)
        );
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
        wireMock.verify(1, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getExchangeRate_FirstAttemptFails_ReturnsRateAfterRetry() {
        // given
        String scenario = "Exchange rate API temporarily unavailable";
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
                        .withBodyFile("exchange-rate.json")));
        // when
        ExchangeRateResponseDTO result = exchangeRateClient.getExchangeRate(BASE, QUOTE);
        // then
        assertEquals(new BigDecimal("4.25"), result.rate());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(PATH)));
    }

    @Test
    void getExchangeRate_AllAttemptsFail_ThrowsRetryableException() {
        // given
        wireMock.stubFor(get(urlPathEqualTo(PATH))
                .willReturn(aResponse().withStatus(503)));
        // when & then
        RetryableException exception = assertThrows(
                RetryableException.class,
                () -> exchangeRateClient.getExchangeRate(BASE, QUOTE)
        );
        assertEquals(503, exception.status());
        wireMock.verify(2, getRequestedFor(urlPathEqualTo(PATH)));
    }
}
