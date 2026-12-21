package com.adamkaz7.city.service;

import com.adamkaz7.city.client.GeocodingClient;
import com.adamkaz7.city.dto.CityDTO;
import com.adamkaz7.city.dto.GeocodingAddress;
import com.adamkaz7.city.dto.GeocodingResponseDTO;
import com.adamkaz7.city.exception.CityNotFoundException;
import com.adamkaz7.city.mapper.CityMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class CityServiceTest {
    private GeocodingClient geocodingClient;
    private CityMapper cityMapper;
    private CityService cityService;

    @BeforeEach
    void setUp() {
        geocodingClient = mock(GeocodingClient.class);
        cityMapper = mock(CityMapper.class);
        cityService = new CityService(geocodingClient, cityMapper);
    }

    @Test
    void getCity_CityExists_ReturnsCityDTO() {
        // given
        String city = "Łódź";
        GeocodingResponseDTO response = new GeocodingResponseDTO(
                "Łódź",
                "51.7592",
                "19.4560",
                new GeocodingAddress("Polska", "pl")
        );
        CityDTO expected = new CityDTO(
                "Łódź", "Polska", "pl", 51.7592, 19.4560
        );
        when(geocodingClient.searchCity(city, "jsonv2", "1", 5)).thenReturn(List.of(response));
        when(cityMapper.toDto(response)).thenReturn(expected);
        // when
        CityDTO result = cityService.getCity(city);
        // then
        assertAll(
                () -> assertEquals(expected, result),
                () -> verify(geocodingClient).searchCity(city, "jsonv2", "1", 5)
        );
    }

    @Test
    void getCity_CityDoesNotExist_ThrowsCityNotFoundException() {
        // given
        String city = "UnknownCity";
        when(geocodingClient.searchCity(city, "jsonv2", "1", 5)).thenReturn(List.of());
        // when & then
        CityNotFoundException exception = assertThrows(
                CityNotFoundException.class,
                () -> cityService.getCity(city)
        );
        assertEquals("City not found: " + city, exception.getMessage());
        verify(geocodingClient).searchCity(city, "jsonv2", "1", 5);
    }
}
