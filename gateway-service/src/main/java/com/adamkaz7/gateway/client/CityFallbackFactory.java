package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.exception.GatewayClientException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CityFallbackFactory implements FallbackFactory<CityClient> {
    @Override
    public CityClient create(Throwable cause) {
        if (cause instanceof RuntimeException exception && !(cause instanceof CallNotPermittedException)) {
            throw exception;
        }
        log.warn("City client fallback invoked");
        return query -> {
            throw new GatewayClientException(
                    "City service unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }
}
