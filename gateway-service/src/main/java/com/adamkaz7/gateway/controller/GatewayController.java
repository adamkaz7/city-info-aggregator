package com.adamkaz7.gateway.controller;

import com.adamkaz7.gateway.dto.CityInfoDTO;
import com.adamkaz7.gateway.service.GatewayService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Cities", description = "Aggregated city information")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cities")
public class GatewayController {
    private final GatewayService gatewayService;

    @Operation(summary = "Get city information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "City information found"),
            @ApiResponse(responseCode = "206", description = "Partial city information returned",
                    content = @Content(schema = @Schema(implementation = CityInfoDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request parameters",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "City not found",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{city}")
    public ResponseEntity<CityInfoDTO> getCityInfo(
            @PathVariable @NotBlank String city,
            @RequestParam(defaultValue = "metric") String units
    ) {
        CityInfoDTO response = gatewayService.getCityInfo(city, units);
        if (response.meta().degraded()) {
            return ResponseEntity
                    .status(HttpStatus.PARTIAL_CONTENT)
                    .body(response);
        }
        return ResponseEntity.ok(response);
    }
}
