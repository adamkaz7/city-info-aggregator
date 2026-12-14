package com.adamkaz7.info.config;

import com.adamkaz7.info.client.WikipediaErrorDecoder;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class WikipediaFeignConfig {

    @Bean
    public ErrorDecoder wikipediaErrorDecoder() {
        return new WikipediaErrorDecoder();
    }

    @Bean
    public Retryer wikipediaRetryer() {
        return new Retryer.Default(1000, 1000, 2);
    }
}
