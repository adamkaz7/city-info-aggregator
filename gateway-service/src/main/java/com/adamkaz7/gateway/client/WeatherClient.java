package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.config.GatewayFeignConfig;
import com.adamkaz7.gateway.dto.WeatherDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "weather",
        url = "${weather.api.url}",
        configuration = GatewayFeignConfig.class,
        fallbackFactory = WeatherFallbackFactory.class
)
public interface WeatherClient {
    @GetMapping("/internal/weather")
    WeatherDTO getWeather(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam String units
    );
}
