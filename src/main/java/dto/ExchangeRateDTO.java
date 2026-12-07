package dto;

import model.Currency;

import java.math.BigDecimal;

public record ExchangeRateDTO(Long id, CurrencyDTO baseCurrency, CurrencyDTO targetCurrency, BigDecimal rate) {

    @Override
    public String toString() {
        return "ExchangeRateDTO{" +
               "id=" + id +
               ", baseCurrency=" + baseCurrency +
               ", targetCurrency=" + targetCurrency +
               ", rate=" + rate +
               '}';
    }
}
