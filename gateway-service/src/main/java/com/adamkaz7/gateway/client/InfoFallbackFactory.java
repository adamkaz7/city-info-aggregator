package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.exception.GatewayClientException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class InfoFallbackFactory implements FallbackFactory<InfoClient> {
    @Override
    public InfoClient create(Throwable cause) {
        if (cause instanceof RuntimeException exception && !(cause instanceof CallNotPermittedException)) {
            throw exception;
        }
        log.warn("Info client fallback invoked");
        return (city, countryCode) -> {
            throw new GatewayClientException(
                    "Info service unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }
}
