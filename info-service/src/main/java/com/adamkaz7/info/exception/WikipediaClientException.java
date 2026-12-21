package com.adamkaz7.info.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class WikipediaClientException extends RuntimeException {
    private final HttpStatus status;

    public WikipediaClientException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }
}
