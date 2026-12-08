package dto;

import model.ExchangeRate;

import java.math.BigDecimal;

public record ExchangeRateDTO(Long id, CurrencyDTO baseCurrency, CurrencyDTO targetCurrency, BigDecimal rate) {

    public static ExchangeRateDTO from(ExchangeRate exchangeRate) {
        return new ExchangeRateDTO(
                exchangeRate.getId(),
                CurrencyDTO.from(exchangeRate.getBaseCurrency()),
                CurrencyDTO.from(exchangeRate.getTargetCurrency()),
                exchangeRate.getRate());
    }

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
