package com.adamkaz7.city.mapper;

import com.adamkaz7.city.dto.CityDTO;
import com.adamkaz7.city.dto.GeocodingResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class CityMapper {
    public CityDTO toCityDTO(GeocodingResponseDTO response) {
        return new CityDTO(
                response.name(),
                response.address().country(),
                Double.parseDouble(response.lat()),
                Double.parseDouble(response.lon())
        );
    }
}
