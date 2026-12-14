package com.adamkaz7.info.controller;

import com.adamkaz7.info.dto.InfoDTO;
import com.adamkaz7.info.service.InfoService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/info")
public class InfoController {
    private final InfoService infoService;

    @GetMapping
    public InfoDTO getInfo(@RequestParam String city, @RequestParam String countryCode) {
        return infoService.getInfo(city, countryCode);
    }
}
