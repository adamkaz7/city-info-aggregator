package com.adamkaz7.weather.mapper;

import com.adamkaz7.weather.dto.WeatherDTO;
import com.adamkaz7.weather.dto.WeatherResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface WeatherMapper {
    @Mapping(target = ".", source = "response.current")
    @Mapping(target = "forecast", source = "response.daily")
    @Mapping(target = "units", source = "units")
    WeatherDTO toDto(WeatherResponseDTO response, String units);
}

