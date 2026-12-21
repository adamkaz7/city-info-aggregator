package com.adamkaz7.city.controller;

import com.adamkaz7.city.dto.CityDTO;
import com.adamkaz7.city.exception.CityNotFoundException;
import com.adamkaz7.city.service.CityService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CityController.class)
public class CityControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CityService cityService;

    @Test
    void getCity_CityExists_ReturnsOk() throws Exception {
        // given
        String city = "Łódź";
        CityDTO cityDTO = new CityDTO(
                "Łódź", "Polska", "pl", 51.7592, 19.4560
        );
        when(cityService.getCity(city)).thenReturn(cityDTO);
        // when & then
        mockMvc.perform(get("/internal/city")
                        .param("query", city))
                .andExpectAll(
                        status().isOk(),
                        jsonPath("$.name").value("Łódź"),
                        jsonPath("$.country").value("Polska"),
                        jsonPath("$.lat").value(51.7592),
                        jsonPath("$.lon").value(19.4560)
                );
    }

    @Test
    void getCity_CityDoesNotExist_ReturnsNotFound() throws Exception {
        // given
        String city = "UnknownCity";
        when(cityService.getCity(city)).thenThrow(new CityNotFoundException(city));
        // when & then
        mockMvc.perform(get("/internal/city")
                        .param("query", city))
                .andExpectAll(
                        status().isNotFound(),
                        jsonPath("$.detail").value("City not found: " + city)
                );
    }

    @Test
    void getCity_QueryIsBlank_ReturnsBadRequest() throws Exception {
        // given
        String city = "";
        // when & then
        mockMvc.perform(get("/internal/city")
                        .param("query", city))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(cityService);
    }
}
