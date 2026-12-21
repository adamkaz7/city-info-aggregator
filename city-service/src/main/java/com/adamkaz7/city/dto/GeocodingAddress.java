package com.adamkaz7.city.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GeocodingAddress(
        String country,

        @JsonProperty("country_code")
        String countryCode
) {
}
