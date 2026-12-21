package com.adamkaz7.gateway.exception;

import java.util.function.Predicate;

public class ClientErrorPredicate implements Predicate<Throwable> {
    @Override
    public boolean test(Throwable throwable) {
        return throwable instanceof GatewayClientException exception
                && exception.getStatus().is4xxClientError();
    }
}
