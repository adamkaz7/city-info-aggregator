package com.adamkaz7.info.mapper;

import com.adamkaz7.info.dto.ExchangeRateDTO;
import com.adamkaz7.info.dto.ExchangeRateResponseDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ExchangeRateMapper {
    ExchangeRateDTO toDto(ExchangeRateResponseDTO response);
}
