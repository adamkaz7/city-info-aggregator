package com.adamkaz7.info.config;

import com.adamkaz7.info.client.ExchangeRateErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class ExchangeRateFeignConfig {
    @Bean
    public ErrorDecoder exchangeRateErrorDecoder() {
        return new ExchangeRateErrorDecoder();
    }

    @Bean
    public Retryer exchangeRateRetryer() {
        return new Retryer.Default(1000, 1000, 2);
    }
}
