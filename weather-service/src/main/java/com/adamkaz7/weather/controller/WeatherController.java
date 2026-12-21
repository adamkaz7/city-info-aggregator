package com.adamkaz7.weather.controller;

import com.adamkaz7.weather.dto.WeatherDTO;
import com.adamkaz7.weather.service.WeatherService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Weather", description = "Weather data for a location")
@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/weather")
public class WeatherController {
    private final WeatherService weatherService;

    @Operation(summary = "Get weather by coordinates")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Weather data retrieved"),
            @ApiResponse(responseCode = "503", description = "Weather provider unavailable",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public WeatherDTO getWeather(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "metric") String units
    ) {
        return weatherService.getWeather(lat, lon, units);
    }
}
