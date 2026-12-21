package com.adamkaz7.city.mapper;

import com.adamkaz7.city.dto.CityDTO;
import com.adamkaz7.city.dto.GeocodingResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CityMapper {
    @Mapping(target = "country", source = "address.country")
    @Mapping(target = "countryCode", source = "address.countryCode")
    CityDTO toDto(GeocodingResponseDTO geocodingResponseDTO);
}
