package com.adamkaz7.gateway.client;

import com.adamkaz7.gateway.config.GatewayFeignConfig;
import com.adamkaz7.gateway.dto.InfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "info",
        url = "${info.api.url}",
        configuration = GatewayFeignConfig.class,
        fallbackFactory = InfoFallbackFactory.class
)
public interface InfoClient {
    @GetMapping("/internal/info")
    InfoDTO getInfo(
            @RequestParam String city,
            @RequestParam String countryCode
    );
}
