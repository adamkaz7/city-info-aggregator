package com.adamkaz7.city.service;

import com.adamkaz7.city.client.GeocodingClient;
import com.adamkaz7.city.dto.CityDTO;
import com.adamkaz7.city.dto.GeocodingResponseDTO;
import com.adamkaz7.city.exception.CityNotFoundException;
import com.adamkaz7.city.mapper.CityMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CityService {
    private final GeocodingClient geocodingClient;
    private final CityMapper cityMapper;

    public CityDTO getCity(String city) {
        log.info("Fetching city information for: {}", city);
        List<GeocodingResponseDTO> results = geocodingClient.searchCity(city, "jsonv2", "1", 5);
        if (results.isEmpty()) {
            throw new CityNotFoundException(city);
        }
        return cityMapper.toCityDTO(results.getFirst());
    }
}
