package com.adamkaz7.info.controller;

import com.adamkaz7.info.dto.ExchangeRateDTO;
import com.adamkaz7.info.dto.InfoDTO;
import com.adamkaz7.info.dto.WikipediaDTO;
import com.adamkaz7.info.exception.WikipediaClientException;
import com.adamkaz7.info.service.InfoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InfoController.class)
public class InfoControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InfoService infoService;

    @Test
    void getInfo_CityExists_ReturnsOk() throws Exception {
        // given
        String city = "Paryż";
        String countryCode = "fr";
        WikipediaDTO wikipediaDTO = new WikipediaDTO(
                city, "Stolica Francji", "Opis miasta", null, null
        );
        ExchangeRateDTO exchangeRateDTO = new ExchangeRateDTO(
                LocalDate.of(2026, 12, 14),
                "EUR", "PLN", new BigDecimal("4.25")
        );
        InfoDTO infoDTO = new InfoDTO(wikipediaDTO, exchangeRateDTO);
        when(infoService.getInfo(city, countryCode)).thenReturn(infoDTO);
        // when & then
        mockMvc.perform(get("/internal/info")
                        .param("city", city)
                        .param("countryCode", countryCode))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.wikipedia.title").value("Paryż"),
                        jsonPath("$.wikipedia.description").value("Stolica Francji"),
                        jsonPath("$.exchangeRate.base").value("EUR"),
                        jsonPath("$.exchangeRate.quote").value("PLN"),
                        jsonPath("$.exchangeRate.rate").value(4.25)
                );
    }

    @Test
    void getInfo_CityDoesNotExist_ReturnsNotFound() throws Exception {
        // given
        String city = "UnknownCity";
        String countryCode = "pl";
        when(infoService.getInfo(city, countryCode))
                .thenThrow(new WikipediaClientException(
                        "Wikipedia article not found",
                        HttpStatus.NOT_FOUND
                ));
        // when & then
        mockMvc.perform(get("/internal/info")
                        .param("city", city)
                        .param("countryCode", countryCode))
                .andExpectAll(
                        status().isNotFound(),
                        jsonPath("$.detail").value("Wikipedia article not found")
                );
    }
}