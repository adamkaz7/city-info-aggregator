package com.adamkaz7.gateway.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class GatewayClientException extends RuntimeException {
    private final HttpStatus status;

    public GatewayClientException(String message,  HttpStatus status) {
        super(message);
        this.status = status;
    }
}
