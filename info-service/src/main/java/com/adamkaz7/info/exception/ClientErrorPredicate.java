package com.adamkaz7.info.exception;

import java.util.function.Predicate;

public class ClientErrorPredicate implements Predicate<Throwable> {
    @Override
    public boolean test(Throwable throwable) {
        if (throwable instanceof WikipediaClientException exception) {
            return exception.getStatus().is4xxClientError();
        }
        return throwable instanceof ExchangeRateClientException exception
                && exception.getStatus().is4xxClientError();
    }
}
