package com.adamkaz7.info.client;

import com.adamkaz7.info.config.ExchangeRateFeignConfig;
import com.adamkaz7.info.dto.ExchangeRateResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "exchange-rate",
        url = "${exchange-rate.api.url}",
        configuration = ExchangeRateFeignConfig.class,
        fallbackFactory = ExchangeRateFallbackFactory.class
)
public interface ExchangeRateClient {

    @GetMapping("/v2/rate/{base}/{quote}")
    ExchangeRateResponseDTO getExchangeRate(@PathVariable String base, @PathVariable String quote);
}
