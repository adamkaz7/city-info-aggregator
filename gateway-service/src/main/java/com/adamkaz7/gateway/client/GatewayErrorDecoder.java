package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.exception.GatewayClientException;
import feign.Response;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
public class GatewayErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        log.warn("Gateway client error. Method: {}, Status: {}",  methodKey, response.status());
        return switch (response.status()) {
            case 400 -> new GatewayClientException(
                    "Invalid request",
                    HttpStatus.BAD_REQUEST
            );
            case 404 -> new GatewayClientException(
                    "Requested data not found",
                    HttpStatus.NOT_FOUND
            );
            case 429, 503 -> new GatewayClientException(
                    "Service unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
            case 504 -> new GatewayClientException(
                    "Service timeout",
                    HttpStatus.GATEWAY_TIMEOUT
            );
            default -> new GatewayClientException(
                    "Error communicating with internal service",
                    HttpStatus.BAD_GATEWAY
            );
        };
    }
}
