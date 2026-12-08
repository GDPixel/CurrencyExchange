package service;

import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import dto.ExchangeRateDTO;
import exception.CurrencyNotFoundException;
import exception.ExchangeRateNotFoundException;
import lombok.RequiredArgsConstructor;
import model.Currency;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
public class ExchangeRateService {
    private final CurrencyDAO currencyDAO;
    private final ExchangeRateDAO exchangeRateDAO;

    public List<ExchangeRateDTO> getAll() {
        return exchangeRateDAO.findAll().stream()
                .map(ExchangeRateDTO::from)
                .toList();
    }

    public ExchangeRateDTO getByCodePair(String baseCurrencyCode, String targetCurrencyCode) {
        return exchangeRateDAO.findByCodePair(baseCurrencyCode, targetCurrencyCode)
                .map(ExchangeRateDTO::from)
                .orElseThrow(() -> new ExchangeRateNotFoundException("Обменный курс для пары не найден"));
    }

    public ExchangeRateDTO create(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        Currency baseCurrency = currencyDAO.findByCode(baseCurrencyCode)
                .orElseThrow(() -> new CurrencyNotFoundException(baseCurrencyCode + " валюта из валютной пары не существует в БД"));
        Currency targetCurrency = currencyDAO.findByCode(targetCurrencyCode)
                .orElseThrow(() -> new CurrencyNotFoundException(targetCurrencyCode + " валюта из валютной пары не существует в БД"));

        ExchangeRate exchangeRate = new ExchangeRate();
        exchangeRate.setBaseCurrency(baseCurrency);
        exchangeRate.setTargetCurrency(targetCurrency);
        exchangeRate.setRate(rate);

        exchangeRate = exchangeRateDAO.save(exchangeRate);
        return ExchangeRateDTO.from(exchangeRate);
    }

    public ExchangeRateDTO updateRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        ExchangeRate exchangeRate = exchangeRateDAO.findByCodePair(baseCurrencyCode,targetCurrencyCode)
                        .orElseThrow(()-> new ExchangeRateNotFoundException("Валютная пара отсутствует в базе данных"));

        exchangeRate.setRate(rate);
        exchangeRateDAO.update(exchangeRate);

        return ExchangeRateDTO.from(exchangeRate);
    }
}
