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
        int status = response.status();
        if (status == 429 || (status >= 500 && status < 600)) {
            return new RetryableException(
                    status,
                    exception.getMessage(),
                    response.request().httpMethod(),
                    exception,
                    (Long) null,
                    response.request()
            );
        }
        return switch (status) {
            case 403 -> new WeatherClientException(
                    "Geocoding API refused the request",
                    HttpStatus.BAD_GATEWAY
            );
            default -> new WeatherClientException(
                    "Unexpected error occurred while communicating with geocoding API",
                    HttpStatus.BAD_GATEWAY
            );
        };
    }
}
