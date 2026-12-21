package com.adamkaz7.gateway.dto;

import java.time.LocalDate;
import java.util.List;

public record DailyWeatherDTO(
        List<LocalDate> time,
        List<Double> maxTemperatures,
        List<Double> minTemperatures,
        List<Integer> weatherCodes
) {
}
