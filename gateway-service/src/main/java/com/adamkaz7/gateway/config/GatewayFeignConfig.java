package com.adamkaz7.gateway.config;

import com.adamkaz7.gateway.client.GatewayErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class GatewayFeignConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return new GatewayErrorDecoder();
    }
}
