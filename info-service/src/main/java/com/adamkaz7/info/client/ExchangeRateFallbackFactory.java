package com.adamkaz7.info.client;

import com.adamkaz7.info.exception.ExchangeRateClientException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ExchangeRateFallbackFactory implements FallbackFactory<ExchangeRateClient> {
    @Override
    public ExchangeRateClient create(Throwable cause) {
        if (cause instanceof RuntimeException exception && !(cause instanceof CallNotPermittedException)) {
            throw exception;
        }
        log.warn("Exchange rate client fallback invoked");
        return (base, quote) -> {
            throw new ExchangeRateClientException(
                    "Exchange rate API unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }
}
