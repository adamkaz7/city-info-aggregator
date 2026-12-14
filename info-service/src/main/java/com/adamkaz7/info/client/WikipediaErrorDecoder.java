package com.adamkaz7.info.client;

import com.adamkaz7.info.exception.WikipediaClientException;
import feign.FeignException;
import feign.Response;
import feign.RetryableException;
import feign.codec.ErrorDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;

@Slf4j
public class WikipediaErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        FeignException exception = FeignException.errorStatus(methodKey, response);
        log.warn("Wikipedia client error. Method: {}, Status: {}", methodKey, response.status());
        return switch (response.status()) {
            case 403 -> new WikipediaClientException(
                    "Wikipedia API refused the request",
                    HttpStatus.BAD_GATEWAY
            );
            case 404 -> new WikipediaClientException(
                    "Wikipedia article not found",
                    HttpStatus.NOT_FOUND
            );
            case 429 -> new WikipediaClientException(
                    "Wikipedia API rate limit exceeded",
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
            default -> new WikipediaClientException(
                    "Unexpected error occurred while communicating with Wikipedia API",
                    HttpStatus.BAD_GATEWAY
            );
        };
    }
}
