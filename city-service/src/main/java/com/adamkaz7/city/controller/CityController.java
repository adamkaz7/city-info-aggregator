package com.adamkaz7.city.controller;

import com.adamkaz7.city.dto.CityDTO;
import com.adamkaz7.city.service.CityService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/city")
public class CityController {
    private final CityService cityService;

    @GetMapping
    public ResponseEntity<CityDTO> getCity(@RequestParam @NotBlank String query) {
        return ResponseEntity.ok(cityService.getCity(query));
    }
}
