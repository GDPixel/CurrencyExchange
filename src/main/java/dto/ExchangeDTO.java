package dto;

import model.Currency;

import java.math.BigDecimal;

public record ExchangeDTO(CurrencyDTO targetCurrency, CurrencyDTO baseCurrency, BigDecimal rate, BigDecimal amount,
                          BigDecimal convertedAmount) {

    @Override
    public String toString() {
        return "ExchangeDTO{" +
               "baseCurrency=" + baseCurrency +
               ", targetCurrency=" + targetCurrency +
               ", rate=" + rate +
               ", amount=" + amount +
               ", convertedAmount=" + convertedAmount +
               '}';
    }
}
