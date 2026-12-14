package com.adamkaz7.city.config;

import com.adamkaz7.city.client.GeocodingErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

public class GeocodingFeignConfig {

    @Bean
    public ErrorDecoder geocodingErrorDecoder() {
        return new GeocodingErrorDecoder();
    }

    @Bean
    @Profile("wiremock")
    public Retryer geocodingRetryer() {
        return new Retryer.Default(1000, 1000, 2);
    }
}
