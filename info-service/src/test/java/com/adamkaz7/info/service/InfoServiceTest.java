package com.adamkaz7.info.service;

import com.adamkaz7.info.client.ExchangeRateClient;
import com.adamkaz7.info.client.WikipediaClient;
import com.adamkaz7.info.dto.ExchangeRateDTO;
import com.adamkaz7.info.dto.ExchangeRateResponseDTO;
import com.adamkaz7.info.dto.InfoDTO;
import com.adamkaz7.info.dto.WikipediaDTO;
import com.adamkaz7.info.dto.WikipediaResponseDTO;
import com.adamkaz7.info.exception.WikipediaClientException;
import com.adamkaz7.info.mapper.ExchangeRateMapper;
import com.adamkaz7.info.mapper.WikipediaMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class InfoServiceTest {
    private WikipediaClient wikipediaClient;
    private ExchangeRateClient exchangeRateClient;
    private WikipediaMapper wikipediaMapper;
    private ExchangeRateMapper exchangeRateMapper;
    private InfoService infoService;

    @BeforeEach
    void setUp() {
        wikipediaClient = mock(WikipediaClient.class);
        exchangeRateClient = mock(ExchangeRateClient.class);
        wikipediaMapper = mock(WikipediaMapper.class);
        exchangeRateMapper = mock(ExchangeRateMapper.class);
        infoService = new InfoService(wikipediaClient, exchangeRateClient, wikipediaMapper, exchangeRateMapper);
    }

    @Test
    void getInfo_ForeignCity_ReturnsInfoDTO() {
        // given
        String city = "Paryż";
        String countryCode = "fr";
        LocalDate date = LocalDate.of(2026, 12, 14);
        WikipediaResponseDTO wikipediaResponse =
                new WikipediaResponseDTO(
                        city, "Stolica Francji",
                        "Opis miasta", null, null
                );

        WikipediaDTO wikipediaDTO =
                new WikipediaDTO(
                        city, "Stolica Francji",
                        "Opis miasta", null, null
                );

        ExchangeRateResponseDTO exchangeRateResponse =
                new ExchangeRateResponseDTO(
                        date, "EUR", "PLN",
                        new BigDecimal("4.25")
                );

        ExchangeRateDTO exchangeRateDTO =
                new ExchangeRateDTO(
                        date, "EUR", "PLN",
                        new BigDecimal("4.25")
                );
        InfoDTO expected = new InfoDTO(wikipediaDTO, exchangeRateDTO);
        when(wikipediaClient.getWikipedia(city)).thenReturn(wikipediaResponse);
        when(wikipediaMapper.toDto(wikipediaResponse)).thenReturn(wikipediaDTO);
        when(exchangeRateClient.getExchangeRate("EUR", "PLN")).thenReturn(exchangeRateResponse);
        when(exchangeRateMapper.toDto(exchangeRateResponse)).thenReturn(exchangeRateDTO);
        // when
        InfoDTO result = infoService.getInfo(city, countryCode);
        // then
        assertAll(
                () -> assertEquals(expected, result),
                () -> verify(wikipediaClient).getWikipedia(city),
                () -> verify(exchangeRateClient).getExchangeRate("EUR", "PLN")
        );
    }

    @Test
    void getInfo_PolishCity_ReturnsInfoDtoWithRateOne() {
        // given
        String city = "Łódź";
        String countryCode = "pl";
        WikipediaResponseDTO wikipediaResponse =
                new WikipediaResponseDTO(
                        city, "Miasto w Polsce",
                        "Opis miasta", null, null
                );
        WikipediaDTO wikipediaDTO =
                new WikipediaDTO(
                        city, "Miasto w Polsce",
                        "Opis miasta", null, null
                );
        ExchangeRateDTO exchangeRateDTO =
                new ExchangeRateDTO(
                        LocalDate.now(), "PLN", "PLN", BigDecimal.ONE
                );
        InfoDTO expected = new InfoDTO(wikipediaDTO, exchangeRateDTO);
        when(wikipediaClient.getWikipedia(city)).thenReturn(wikipediaResponse);
        when(wikipediaMapper.toDto(wikipediaResponse)).thenReturn(wikipediaDTO);
        // when
        InfoDTO result = infoService.getInfo(city, countryCode);
        // then
        assertAll(
                () -> assertEquals(expected, result),
                () -> verify(wikipediaClient).getWikipedia(city),
                () -> verifyNoInteractions(exchangeRateClient)
        );
    }

    @Test
    void getInfo_WikipediaClientError_ThrowsPartialInfoDTO() {
        // given
        String city = "Unknown city";
        String countryCode = "pl";
        when(wikipediaClient.getWikipedia(city)).thenThrow(
                new WikipediaClientException("Wikipedia article not found", HttpStatus.NOT_FOUND)
        );
        // when
        InfoDTO result = infoService.getInfo(city, countryCode);
        // then
        assertAll(
                () -> assertNull(result.wikipedia()),
                () -> assertEquals(BigDecimal.ONE, result.exchangeRate().rate()),
                () -> verify(wikipediaClient).getWikipedia(city),
                () -> verifyNoInteractions(exchangeRateClient)
        );
    }
}
