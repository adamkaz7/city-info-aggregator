package com.adamkaz7.gateway.controller;

import com.adamkaz7.gateway.dto.CityDTO;
import com.adamkaz7.gateway.dto.CityInfoDTO;
import com.adamkaz7.gateway.dto.ExchangeRateDTO;
import com.adamkaz7.gateway.dto.InfoDTO;
import com.adamkaz7.gateway.dto.MetaDTO;
import com.adamkaz7.gateway.dto.WeatherDTO;
import com.adamkaz7.gateway.dto.WikipediaDTO;
import com.adamkaz7.gateway.exception.GatewayClientException;
import com.adamkaz7.gateway.service.GatewayService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GatewayController.class)
public class GatewayControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GatewayService gatewayService;

    @Test
    void getCityInfo_CityExists_ReturnsOk() throws Exception {
        // given
        CityDTO city = new CityDTO("Paryż", "Francja", "fr", 48.85, 2.35);
        WeatherDTO weather = new WeatherDTO(10.0, 0, 15.0, "metric", null);
        WikipediaDTO wikipedia = new WikipediaDTO(
                "Paryż", "Stolica Francji", "Opis miasta",
                null, null);
        ExchangeRateDTO exchangeRate = new ExchangeRateDTO(
                LocalDate.of(2026, 12, 14),
                "EUR", "PLN", new BigDecimal("4.25"));
        InfoDTO info = new InfoDTO(wikipedia, exchangeRate);
        CityInfoDTO cityInfoDTO = new CityInfoDTO(city, weather, info, new MetaDTO(false));
        when(gatewayService.getCityInfo("Paris", "metric")).thenReturn(cityInfoDTO);
        // when & then
        mockMvc.perform(get("/api/cities/{city}", "Paris"))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.city.name").value("Paryż"),
                        jsonPath("$.weather.temperature").value(10.0),
                        jsonPath("$.info.wikipedia.title").value("Paryż"),
                        jsonPath("$.info.exchangeRate.rate").value(4.25)
                );
    }

    @Test
    void getCityInfo_CityNotFound_ReturnsNotFound() throws Exception {
        // given
        when(gatewayService.getCityInfo("Unknown", "metric"))
                .thenThrow(new GatewayClientException("City not found", HttpStatus.NOT_FOUND));
        // when & then
        mockMvc.perform(get("/api/cities/{city}", "Unknown"))
                .andExpectAll(
                        status().isNotFound(),
                        jsonPath("$.status").value(404),
                        jsonPath("$.detail").value("City not found")
                );
    }

    @Test
    void getCityInfo_MissingCity_ReturnsNotFound() throws Exception {
        // when & then
        mockMvc.perform(get("/api/cities"))
                .andExpect(status().isNotFound());
        verifyNoInteractions(gatewayService);
    }
}
