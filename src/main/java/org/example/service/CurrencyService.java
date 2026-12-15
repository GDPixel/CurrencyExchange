package org.example.service;

import org.example.dao.CurrencyDao;
import org.example.dto.CurrencyDto;
import org.example.exception.CurrencyNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.model.Currency;

import java.util.List;

@RequiredArgsConstructor
public class CurrencyService {
    private final CurrencyDao currencyDao;

    public List<CurrencyDto> getAll() {
        return currencyDao.findAll().stream()
                .map(CurrencyDto::from)
                .toList();

    }

    public CurrencyDto getByCode(String code) {
        var currency = currencyDao.findByCode(code)
                .orElseThrow(() -> new CurrencyNotFoundException("Валюта " + code + " не найдена"));

        return CurrencyDto.from(currency);
    }

    public CurrencyDto create(String code, String name, String sign) {
        Currency currency = new Currency(code, name, sign);
        currency = currencyDao.save(currency);
        return CurrencyDto.from(currency);
    }
}
