package com.adamkaz7.info.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ExchangeRateResponseDTO(
        LocalDate date,
        String base,
        String quote,
        BigDecimal rate
) {
}
