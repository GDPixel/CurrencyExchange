package org.example.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@AllArgsConstructor
public class ExchangeRate {

    @Setter
    private Long id;
    private Currency baseCurrency;
    private Currency targetCurrency;

    @Setter
    private BigDecimal rate;

    public ExchangeRate(Currency baseCurrency, Currency targetCurrency, BigDecimal rate) {
        this(null, baseCurrency, targetCurrency, rate);
    }
}
