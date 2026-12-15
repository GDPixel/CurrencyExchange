package org.example.service;

import org.example.dao.CurrencyDao;
import org.example.dao.ExchangeRateDao;
import org.example.dto.ExchangeRateDto;
import org.example.exception.CurrencyNotFoundException;
import org.example.exception.ExchangeRateNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.model.Currency;
import org.example.model.ExchangeRate;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class ExchangeRateService {
    private final CurrencyDao currencyDao;
    private final ExchangeRateDao exchangeRateDao;

    public List<ExchangeRateDto> getAll() {
        return exchangeRateDao.findAll().stream()
                .map(ExchangeRateDto::from)
                .toList();
    }

    public ExchangeRateDto getByCodePair(String baseCurrencyCode, String targetCurrencyCode) {
        return exchangeRateDao.findByCodePair(baseCurrencyCode, targetCurrencyCode)
                .map(ExchangeRateDto::from)
                .orElseThrow(() -> new ExchangeRateNotFoundException("Обменный курс для пары не найден"));
    }

    public ExchangeRateDto create(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        Currency baseCurrency = currencyDao.findByCode(baseCurrencyCode)
                .orElseThrow(() -> new CurrencyNotFoundException("Валюта " + baseCurrencyCode + " из валютной пары не существует в БД"));
        Currency targetCurrency = currencyDao.findByCode(targetCurrencyCode)
                .orElseThrow(() -> new CurrencyNotFoundException("Валюта " + targetCurrencyCode + " из валютной пары не существует в БД"));

        var exchangeRate = new ExchangeRate(baseCurrency, targetCurrency, rate);
        exchangeRate = exchangeRateDao.save(exchangeRate);
        return ExchangeRateDto.from(exchangeRate);
    }

    public ExchangeRateDto updateRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRate exchangeRate = exchangeRateDao.findByCodePair(baseCurrencyCode,targetCurrencyCode)
                        .orElseThrow(()-> new ExchangeRateNotFoundException("Валютная пара отсутствует в базе данных"));

        exchangeRate.setRate(rate);
        exchangeRateDao.update(exchangeRate);

        return ExchangeRateDto.from(exchangeRate);
    }
}
