package com.adamkaz7.weather.client;

import com.adamkaz7.weather.exception.WeatherClientException;
import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
public class WeatherErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        FeignException exception = FeignException.errorStatus(methodKey, response);
        log.warn("Weather client error. Method: {}, Status: {}", methodKey, response.status());
        return switch (response.status()) {
            case 403 -> new WeatherClientException(
                    "Weather API refused the request",
                    HttpStatus.BAD_GATEWAY
            );
            case 429 -> new WeatherClientException(
                    "Weather API rate limit exceeded",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
            case 503 -> new RetryableException(
                    response.status(),
                    exception.getMessage(),
                    response.request().httpMethod(),
                    exception,
                    (Long) null,
                    response.request()
            );
            default -> new WeatherClientException(
                    "Unexpected error occurred while communicating with weather API",
                    HttpStatus.BAD_GATEWAY
            );
        };
    }
}
