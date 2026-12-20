package org.example.dto;

import org.example.model.Currency;

public record CurrencyDto(Long id, String code, String name, String sign) {

    public static CurrencyDto from(Currency currency) {
        return new CurrencyDto(currency.getId(), currency.getCode(), currency.getFullName(), currency.getSign());
    }
}
