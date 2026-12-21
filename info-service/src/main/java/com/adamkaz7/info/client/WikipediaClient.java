package com.adamkaz7.info.client;

import com.adamkaz7.info.config.WikipediaFeignConfig;
import com.adamkaz7.info.dto.WikipediaResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "wikipedia",
        url = "${wikipedia.api.url}",
        configuration = WikipediaFeignConfig.class,
        fallbackFactory = WikipediaFallbackFactory.class
)
public interface WikipediaClient {

    @GetMapping("/api/rest_v1/page/summary/{title}")
    WikipediaResponseDTO getWikipedia(@PathVariable String title);
}
