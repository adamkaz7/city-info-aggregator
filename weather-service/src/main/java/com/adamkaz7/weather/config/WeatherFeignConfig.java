package com.adamkaz7.weather.config;

import com.adamkaz7.weather.client.WeatherErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class WeatherFeignConfig {

    @Bean
    public ErrorDecoder weatherErrorDecoder() {
        return new WeatherErrorDecoder();
    }

    @Bean
    public Retryer weatherRetryer() {
        return new Retryer.Default(1000, 1000, 2);
    }
}
