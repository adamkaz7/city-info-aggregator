package com.adamkaz7.gateway.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExchangeRateDTO(
        LocalDate date,
        String base,
        String quote,
        BigDecimal rate
) {
}
