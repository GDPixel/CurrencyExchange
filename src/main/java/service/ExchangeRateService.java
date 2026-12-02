package service;

import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import dto.ExchangeRateDTO;
import exception.CurrencyNotFoundException;
import exception.ExchangeRateNotFoundException;
import model.Currency;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExchangeRateService {
    private static final ExchangeRateService INSTANCE = new ExchangeRateService();
    private final CurrencyDAO currencyDAO = CurrencyDAO.getInstance();
    private final ExchangeRateDAO exchangeRateDAO = ExchangeRateDAO.getInstance();

    private ExchangeRateService() {
    }

    public List<ExchangeRateDTO> getAll() {
        List<ExchangeRate> exchangeRates = exchangeRateDAO.findAll();
        List<ExchangeRateDTO> exchangeRateDTOs = new ArrayList<>();

        for (ExchangeRate exchangeRate : exchangeRates) {
            var maybeBaseCurrency = currencyDAO.findById(exchangeRate.getBaseCurrencyId());
            var maybeTargetCurrency = currencyDAO.findById(exchangeRate.getTargetCurrencyId());
            if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
                ExchangeRateDTO exchangeRateDTO = new ExchangeRateDTO(exchangeRate.getId(),
                        maybeBaseCurrency.get(),
                        maybeTargetCurrency.get(),
                        exchangeRate.getRate());
                exchangeRateDTOs.add(exchangeRateDTO);
            }
        }
        return exchangeRateDTOs;
    }

    public ExchangeRateDTO getByCodePair(String baseCurrencyCode, String targetCurrencyCode) {
        var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
        var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
        if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
            Currency baseCurrency = maybeBaseCurrency.get();
            Currency targetCurrency = maybeTargetCurrency.get();
            var maybeExchangeRate = exchangeRateDAO.findByBaseAndTargetIds(baseCurrency.getId(), targetCurrency.getId());
            if (maybeExchangeRate.isPresent()) {
                ExchangeRate exchangeRate = maybeExchangeRate.get();
                return new ExchangeRateDTO(exchangeRate.getId(),
                        baseCurrency,
                        targetCurrency,
                        exchangeRate.getRate());
            } else {
                throw new ExchangeRateNotFoundException("Обменный курс для пары не найден");
            }
        } else {
            throw new ExchangeRateNotFoundException("Обменный курс для пары не найден");
        }
    }

    public ExchangeRateDTO create(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
        var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
        if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
            Currency baseCurrency = maybeBaseCurrency.get();
            Currency targetCurrency = maybeTargetCurrency.get();

            ExchangeRate exchangeRate = new ExchangeRate();
            exchangeRate.setBaseCurrencyId(baseCurrency.getId());
            exchangeRate.setTargetCurrencyId(targetCurrency.getId());
            exchangeRate.setRate(rate);

            exchangeRate = exchangeRateDAO.save(exchangeRate);
            return new ExchangeRateDTO(exchangeRate.getId(),
                    baseCurrency,
                    targetCurrency,
                    exchangeRate.getRate());
        } else {
            throw new CurrencyNotFoundException("Одна (или обе) валюты из валютной пары не существует в БД");
        }
    }

    public ExchangeRateDTO updateRate(String baseCurrencyCode, String targetCurrencyCode, BigDecimal rate) {
        var maybeBaseCurrency = currencyDAO.findByCode(baseCurrencyCode);
        var maybeTargetCurrency = currencyDAO.findByCode(targetCurrencyCode);
        if (maybeBaseCurrency.isPresent() && maybeTargetCurrency.isPresent()) {
            Currency baseCurrency = maybeBaseCurrency.get();
            Currency targetCurrency = maybeTargetCurrency.get();
            var maybeExchangeRate = exchangeRateDAO.findByBaseAndTargetIds(baseCurrency.getId(), targetCurrency.getId());
            if (maybeExchangeRate.isPresent()) {
                ExchangeRate exchangeRate = maybeExchangeRate.get();
                exchangeRate.setRate(rate);
                exchangeRateDAO.update(exchangeRate);
                return new ExchangeRateDTO(exchangeRate.getId(),
                        baseCurrency,
                        targetCurrency,
                        exchangeRate.getRate());
            } else {
                throw new ExchangeRateNotFoundException("Валютная пара отсутствует в базе данных");
            }
        } else {
            throw new ExchangeRateNotFoundException("Валютная пара отсутствует в базе данных");
        }
    }

    public static ExchangeRateService getInstance() {
        return INSTANCE;
    }
}
