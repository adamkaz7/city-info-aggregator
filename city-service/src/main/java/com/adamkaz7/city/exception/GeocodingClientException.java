package com.adamkaz7.city.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GeocodingClientException extends RuntimeException {
    private final HttpStatus status;

    public GeocodingClientException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
