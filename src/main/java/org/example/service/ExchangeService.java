package org.example.service;

import org.example.dao.ExchangeRateDao;
import org.example.dto.CurrencyDto;
import org.example.dto.ExchangeDto;
import org.example.exception.ExchangeException;
import lombok.RequiredArgsConstructor;
import org.example.model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@RequiredArgsConstructor
public class ExchangeService {
    private static final int RATE_SCALE = 6;
    private static final int AMOUNT_SCALE = 2;
    private static final String PIVOT_CURRENCY_CODE = "USD";
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_EVEN;

    private final ExchangeRateDao exchangeRateDao;

    public ExchangeDto exchange(String fromCode, String toCode, BigDecimal amount) {
        ExchangeRate rate = findRate(fromCode, toCode)
                .orElseThrow(ExchangeException::new);

        BigDecimal convertedAmount = amount.multiply(rate.getRate()).setScale(AMOUNT_SCALE, ROUNDING_MODE);

        return new ExchangeDto(
                CurrencyDto.from(rate.getBaseCurrency()),
                CurrencyDto.from(rate.getTargetCurrency()),
                rate.getRate(),
                amount,
                convertedAmount
        );
    }

    private Optional<ExchangeRate> findRate(String fromCode, String toCode) {
        return findDirectRate(fromCode, toCode)
                .or(() -> findReverseRate(fromCode, toCode))
                .or(() -> findCrossRate(fromCode, toCode));
    }

    private Optional<ExchangeRate> findDirectRate(String fromCode, String toCode) {
        return exchangeRateDao.findByCodePair(fromCode, toCode);
    }

    private Optional<ExchangeRate> findReverseRate(String fromCode, String toCode) {
        return findDirectRate(toCode, fromCode)
                .map(rate -> new ExchangeRate(
                        rate.getTargetCurrency(),
                        rate.getBaseCurrency(),
                        calculateReverseRate(rate.getRate())
                ));
    }

    private BigDecimal calculateReverseRate(BigDecimal rate) {
        return BigDecimal.ONE.divide(rate, RATE_SCALE, ROUNDING_MODE);
    }

    private Optional<ExchangeRate> findCrossRate(String fromCode, String toCode) {
        Optional<ExchangeRate> baseRateOpt = findDirectRate(PIVOT_CURRENCY_CODE, fromCode);
        if (baseRateOpt.isEmpty()) {
            return Optional.empty();
        }

        Optional<ExchangeRate> targetRateOpt = findDirectRate(PIVOT_CURRENCY_CODE, toCode);
        if (targetRateOpt.isEmpty()) {
            return Optional.empty();
        }

        ExchangeRate baseRate = baseRateOpt.get();
        ExchangeRate targetRate = targetRateOpt.get();
        BigDecimal crossRate = calculateCrossRate(baseRate.getRate(), targetRate.getRate());

        return Optional.of(new ExchangeRate(
                baseRate.getTargetCurrency(),
                targetRate.getTargetCurrency(),
                crossRate
        ));
    }

    private BigDecimal calculateCrossRate(BigDecimal baseRate, BigDecimal targetRate) {
        return targetRate.divide(baseRate, RATE_SCALE, ROUNDING_MODE);
    }
}
