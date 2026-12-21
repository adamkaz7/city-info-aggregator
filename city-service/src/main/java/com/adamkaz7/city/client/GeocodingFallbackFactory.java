package com.adamkaz7.city.client;

import com.adamkaz7.city.exception.GeocodingClientException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class GeocodingFallbackFactory implements FallbackFactory<GeocodingClient> {
    @Override
    public GeocodingClient create(Throwable cause) {
        if (cause instanceof RuntimeException exception && !(cause instanceof CallNotPermittedException)) {
            throw exception;
        }
        log.warn("Geocoding client fallback invoked");
        return (city, format, addressDetails, limit) -> {
            throw new GeocodingClientException(
                    "Geocoding service unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }
}
