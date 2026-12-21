package com.adamkaz7.city.client;

import com.adamkaz7.city.config.GeocodingFeignConfig;
import com.adamkaz7.city.dto.GeocodingResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "geocoding",
        url = "${geocoding.api.url}",
        configuration = GeocodingFeignConfig.class,
        fallbackFactory = GeocodingFallbackFactory.class
)
public interface GeocodingClient {
    @GetMapping("/search")
    List<GeocodingResponseDTO> searchCity(
            @RequestParam("city") String city,
            @RequestParam("format") String format,
            @RequestParam("addressdetails") String addressDetails,
            @RequestParam("limit") int limit
    );
}
