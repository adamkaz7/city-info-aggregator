package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.config.GatewayFeignConfig;
import com.adamkaz7.gateway.dto.CityDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "city",
        url = "${city.api.url}",
        configuration = GatewayFeignConfig.class,
        fallbackFactory = CityFallbackFactory.class)
public interface CityClient {
    @GetMapping("/internal/city")
    CityDTO getCity(@RequestParam String query);
}
