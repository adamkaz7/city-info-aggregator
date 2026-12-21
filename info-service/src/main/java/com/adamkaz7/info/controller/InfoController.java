package com.adamkaz7.info.controller;

import com.adamkaz7.info.dto.InfoDTO;
import com.adamkaz7.info.service.InfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Info", description = "City information and exchange rates")
@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/info")
public class InfoController {
    private final InfoService infoService;

    @Operation(summary = "Get city information and exchange rate")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "City information retrieved"),
            @ApiResponse(responseCode = "404", description = "Wikipedia article or exchange rate not found",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "503", description = "External API unavailable or rate limit exceeded",
                    content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping
    public InfoDTO getInfo(@RequestParam @NotBlank String city, @RequestParam @NotBlank String countryCode) {
        return infoService.getInfo(city, countryCode);
    }
}
