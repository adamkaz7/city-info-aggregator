package com.adamkaz7.weather.client;

import com.adamkaz7.weather.config.WeatherFeignConfig;
import com.adamkaz7.weather.dto.WeatherResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "weather",
        url = "${weather.api.url}",
        configuration = WeatherFeignConfig.class,
        fallbackFactory = WeatherFallbackFactory.class
)
public interface WeatherClient {
    @GetMapping("/v1/forecast")
    WeatherResponseDTO getWeather(
            @RequestParam("latitude") double lat,
            @RequestParam("longitude") double lon,
            @RequestParam String current,
            @RequestParam String daily,
            @RequestParam String timezone,
            @RequestParam("forecast_days") int forecastDays,
            @RequestParam("temperature_unit") String temperatureUnit,
            @RequestParam("wind_speed_unit") String windSpeedUnit
    );
}
