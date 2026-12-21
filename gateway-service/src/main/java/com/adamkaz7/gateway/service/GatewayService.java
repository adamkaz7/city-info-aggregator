package com.adamkaz7.gateway.service;

import com.adamkaz7.gateway.client.CityClient;
import com.adamkaz7.gateway.client.InfoClient;
import com.adamkaz7.gateway.client.WeatherClient;
import com.adamkaz7.gateway.dto.CityDTO;
import com.adamkaz7.gateway.dto.CityInfoDTO;
import com.adamkaz7.gateway.dto.InfoDTO;
import com.adamkaz7.gateway.dto.MetaDTO;
import com.adamkaz7.gateway.dto.WeatherDTO;
import com.adamkaz7.gateway.exception.GatewayClientException;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayService {
    private final CityClient cityClient;
    private final WeatherClient weatherClient;
    private final InfoClient infoClient;

    public CityInfoDTO getCityInfo(String query, String units) {
        log.info("Fetching aggregated city information for: {}, units: {}", query, units);
        CityDTO city = cityClient.getCity(query);
        WeatherDTO weather = getWeather(city, units);
        InfoDTO info = getInfo(city);
        boolean degraded = weather == null
                || info == null
                || info.wikipedia() == null
                || info.exchangeRate() == null;
        return new CityInfoDTO(city, weather, info, new MetaDTO(degraded));
    }

    private WeatherDTO getWeather(CityDTO city, String units) {
        try {
            return weatherClient.getWeather(
                    city.lat(), city.lon(), units
            );
        } catch (GatewayClientException exception) {
            if (!exception.getStatus().is5xxServerError()) {
                throw exception;
            }
            log.warn("Weather service unavailable", exception);
            return null;
        } catch (RetryableException exception) {
            log.warn("Weather service connection failed", exception);
            return null;
        }
    }

    private InfoDTO getInfo(CityDTO city) {
        try {
            return infoClient.getInfo(
                    city.name(), city.countryCode()
            );
        } catch (GatewayClientException exception) {
            if (!exception.getStatus().is5xxServerError()) {
                throw exception;
            }
            log.warn("Info service unavailable", exception);
            return null;
        } catch (RetryableException exception) {
            log.warn("Info service connection failed", exception);
            return null;
        }
    }
}
