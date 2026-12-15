package org.example.dto;

import java.math.BigDecimal;

public record ExchangeDto(CurrencyDto targetCurrency, CurrencyDto baseCurrency, BigDecimal rate, BigDecimal amount,
                          BigDecimal convertedAmount) {

    @Override
    public String toString() {
        return "ExchangeDto{" +
               "baseCurrency=" + baseCurrency +
               ", targetCurrency=" + targetCurrency +
               ", rate=" + rate +
               ", amount=" + amount +
               ", convertedAmount=" + convertedAmount +
               '}';
    }
}
