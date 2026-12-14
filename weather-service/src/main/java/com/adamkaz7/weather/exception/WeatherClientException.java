package com.adamkaz7.weather.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WeatherClientException extends RuntimeException {
    private final HttpStatus status;

    public WeatherClientException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
