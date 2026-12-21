package com.adamkaz7.info.client;

import com.adamkaz7.info.exception.WikipediaClientException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WikipediaFallbackFactory implements FallbackFactory<WikipediaClient> {
    @Override
    public WikipediaClient create(Throwable cause) {
        if (cause instanceof RuntimeException exception && !(cause instanceof CallNotPermittedException)) {
            throw exception;
        }
        log.warn("Wikipedia client fallback invoked");
        return title -> {
            throw new WikipediaClientException(
                    "Wikipedia API unavailable",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        };
    }
}
