package com.adamkaz7.gateway.service;

import com.adamkaz7.gateway.client.CityClient;
import com.adamkaz7.gateway.client.InfoClient;
import com.adamkaz7.gateway.client.WeatherClient;
import com.adamkaz7.gateway.dto.CityDTO;
import com.adamkaz7.gateway.dto.CityInfoDTO;
import com.adamkaz7.gateway.dto.ExchangeRateDTO;
import com.adamkaz7.gateway.dto.InfoDTO;
import com.adamkaz7.gateway.dto.MetaDTO;
import com.adamkaz7.gateway.dto.WeatherDTO;
import com.adamkaz7.gateway.dto.WikipediaDTO;
import com.adamkaz7.gateway.exception.GatewayClientException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

public class GatewayServiceTest {
    private CityClient cityClient;
    private WeatherClient weatherClient;
    private InfoClient infoClient;
    private GatewayService gatewayService;

    @BeforeEach
    void setUp() {
        cityClient = mock(CityClient.class);
        weatherClient = mock(WeatherClient.class);
        infoClient = mock(InfoClient.class);
        gatewayService = new GatewayService(cityClient, weatherClient, infoClient);
    }

    @Test
    void getCityInfo_ValidCity_ReturnsCityInfoDTO() {
        // given
        String query = "Paris";
        String units = "metric";
        CityDTO city = new CityDTO("Paryż", "Francja", "fr", 48.85, 2.35);
        WeatherDTO weather = new WeatherDTO(10.0, 0, 15.0, units, null);
        WikipediaDTO wikipedia = new WikipediaDTO(
                "Paryż", "Stolica Francji", "Opis miasta",
                null, null);
        ExchangeRateDTO exchangeRate = new ExchangeRateDTO(
                LocalDate.of(2026, 12, 14),
                "EUR", "PLN", new BigDecimal("4.25"));
        InfoDTO info = new InfoDTO(wikipedia, exchangeRate);
        CityInfoDTO expected = new CityInfoDTO(city, weather, info, new MetaDTO(false));
        when(cityClient.getCity(query)).thenReturn(city);
        when(weatherClient.getWeather(48.85, 2.35, units)).thenReturn(weather);
        when(infoClient.getInfo("Paryż", "fr")).thenReturn(info);
        // when
        CityInfoDTO result = gatewayService.getCityInfo(query, units);
        // then
        assertAll(
                () -> assertEquals(expected, result),
                () -> verify(cityClient).getCity(query),
                () -> verify(weatherClient).getWeather(48.85, 2.35, units),
                () -> verify(infoClient).getInfo("Paryż", "fr")
        );
    }

    @Test
    void getCityInfo_CityClientError_ThrowsGatewayClientException() {
        // given
        String query = "Unknown";
        String units = "metric";
        when(cityClient.getCity(query)).thenThrow(new GatewayClientException("City not found", HttpStatus.NOT_FOUND));
        // when
        GatewayClientException exception = assertThrows(
                GatewayClientException.class,
                () -> gatewayService.getCityInfo(query, units)
        );
        assertAll(
                () -> assertEquals("City not found", exception.getMessage()),
                () -> assertEquals(HttpStatus.NOT_FOUND, exception.getStatus()),
                () -> verifyNoInteractions(weatherClient, infoClient)
        );
    }
}
