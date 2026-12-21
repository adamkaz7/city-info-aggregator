package com.adamkaz7.info.service;

import com.adamkaz7.info.client.ExchangeRateClient;
import com.adamkaz7.info.client.WikipediaClient;
import com.adamkaz7.info.dto.ExchangeRateDTO;
import com.adamkaz7.info.dto.ExchangeRateResponseDTO;
import com.adamkaz7.info.dto.InfoDTO;
import com.adamkaz7.info.dto.WikipediaDTO;
import com.adamkaz7.info.dto.WikipediaResponseDTO;
import com.adamkaz7.info.exception.ExchangeRateClientException;
import com.adamkaz7.info.exception.WikipediaClientException;
import com.adamkaz7.info.mapper.ExchangeRateMapper;
import com.adamkaz7.info.mapper.WikipediaMapper;
import feign.RetryableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Currency;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class InfoService {
    private final WikipediaClient wikipediaClient;
    private final ExchangeRateClient exchangeRateClient;
    private final WikipediaMapper wikipediaMapper;
    private final ExchangeRateMapper exchangeRateMapper;

    public InfoDTO getInfo(String city, String countryCode) {
        log.info("Fetching information for city: {}, country code: {}", city, countryCode);
        WikipediaDTO wikipedia = getWikipedia(city);
        ExchangeRateDTO exchangeRate = getExchangeRate(countryCode);
        return new InfoDTO(wikipedia, exchangeRate);
    }

    private WikipediaDTO getWikipedia(String city) {
        try {
            WikipediaResponseDTO response = wikipediaClient.getWikipedia(city);
            return wikipediaMapper.toDto(response);
        } catch (WikipediaClientException exception) {
            if (!exception.getStatus().is5xxServerError() && exception.getStatus() != HttpStatus.NOT_FOUND) {
                throw exception;
            }
            log.warn("Wikipedia unavailable for city: {}", city);
            return null;
        } catch (RetryableException exception) {
            log.warn("Wikipedia connection failed", exception);
            return null;
        }
    }

    private ExchangeRateDTO getExchangeRate(String countryCode) {
        String currency = Currency.getInstance(
                Locale.of("", countryCode.toUpperCase(Locale.ROOT))
        ).getCurrencyCode();
        if ("PLN".equals(currency)) {
            return new ExchangeRateDTO(
                    LocalDate.now(), "PLN", "PLN", BigDecimal.ONE
            );
        }
        try {
            ExchangeRateResponseDTO response = exchangeRateClient.getExchangeRate(currency, "PLN");
            return exchangeRateMapper.toDto(response);
        } catch (ExchangeRateClientException exception) {
            if (!exception.getStatus().is5xxServerError() && exception.getStatus() != HttpStatus.NOT_FOUND) {
                throw exception;
            }
            log.warn("Exchange rate unavailable for currency: {}", currency);
            return null;
        } catch (RetryableException exception) {
            log.warn("Exchange rate connection failed: {}", currency);
            return null;
        }
    }
}
