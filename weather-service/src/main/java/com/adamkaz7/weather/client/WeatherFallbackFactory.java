package com.adamkaz7.weather.client;

import com.adamkaz7.weather.exception.WeatherClientException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WeatherFallbackFactory implements FallbackFactory<WeatherClient> {
    @Override
    public WeatherClient create(Throwable cause) {
        if (cause instanceof RuntimeException exception && !(cause instanceof CallNotPermittedException)) {
            throw exception;
        }
        log.warn("Weather client fallback invoked");
        return (
                lat, lon, current,
                daily, timezone, forecastDays,
                temperatureUnit, windSpeedUnit) -> {
            throw new WeatherClientException(
                    "Weather service unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }
}
