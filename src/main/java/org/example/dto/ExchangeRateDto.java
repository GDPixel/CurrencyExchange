package org.example.dto;

import org.example.model.ExchangeRate;

import java.math.BigDecimal;

public record ExchangeRateDto(Long id, CurrencyDto baseCurrency, CurrencyDto targetCurrency, BigDecimal rate) {

    public static ExchangeRateDto from(ExchangeRate exchangeRate) {
        return new ExchangeRateDto(
                exchangeRate.getId(),
                CurrencyDto.from(exchangeRate.getBaseCurrency()),
                CurrencyDto.from(exchangeRate.getTargetCurrency()),
                exchangeRate.getRate());
    }

    @Override
    public String toString() {
        return "ExchangeRateDto{" +
               "id=" + id +
               ", baseCurrency=" + baseCurrency +
               ", targetCurrency=" + targetCurrency +
               ", rate=" + rate +
               '}';
    }
}
