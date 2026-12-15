package org.example.service;

import org.example.dao.CurrencyDao;
import org.example.dao.ExchangeRateDao;
import org.example.dto.CurrencyDto;
import org.example.dto.ExchangeDto;
import org.example.exception.ExchangeException;
import lombok.RequiredArgsConstructor;
import org.example.model.Currency;
import org.example.model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@RequiredArgsConstructor
public class ExchangeService {
    private static final int RATE_SCALE = 6;
    private static final int AMOUNT_SCALE = 2;
    private static final String PIVOT_CURRENCY_CODE = "USD";

    private final ExchangeRateDao exchangeRateDao;
    private final CurrencyDao currencyDao;

    public ExchangeDto exchange(String fromCurrencyCode, String toCurrencyCode, BigDecimal amount) {
        Currency from = currencyDao.findByCode(fromCurrencyCode)
                .orElseThrow(ExchangeException::new);
        Currency to = currencyDao.findByCode(toCurrencyCode)
                .orElseThrow(ExchangeException::new);

        BigDecimal rate = findRate(from, to)
                .orElseThrow(ExchangeException::new);

        BigDecimal convertedAmount = amount.multiply(rate).setScale(AMOUNT_SCALE, RoundingMode.HALF_EVEN);

        return new ExchangeDto(CurrencyDto.from(from), CurrencyDto.from(to), rate, amount, convertedAmount);
    }

    private Optional<BigDecimal> findRate(Currency from, Currency to) {
        return findDirectRate(from, to)
                .or(() -> findReverseRate(from, to))
                .or(() -> currencyDao.findByCode(PIVOT_CURRENCY_CODE)
                        .flatMap(pivot -> findCrossRate(from, to, pivot)));
    }

    private Optional<BigDecimal> findDirectRate(Currency from, Currency to) {
        return exchangeRateDao.findByBaseAndTargetIds(from.getId(), to.getId())
                .map(ExchangeRate::getRate);
    }

    private Optional<BigDecimal> findReverseRate(Currency from, Currency to) {
        return findDirectRate(to, from)
                .map(rate -> BigDecimal.ONE.divide(rate, RATE_SCALE, RoundingMode.HALF_EVEN));
    }

    private Optional<BigDecimal> findCrossRate(Currency from, Currency to, Currency pivotCurrency) {
        return findDirectRate(pivotCurrency, from)
                .flatMap(baseRate -> findDirectRate(pivotCurrency, to)
                        .map(targetRate -> calculateCrossRate(baseRate, targetRate)));
    }

    private BigDecimal calculateCrossRate(BigDecimal baseRate, BigDecimal targetRate) {
        return targetRate.divide(baseRate, RATE_SCALE, RoundingMode.HALF_EVEN);
    }
}
