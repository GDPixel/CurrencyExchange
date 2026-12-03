package service;

import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import dto.ExchangeDTO;
import exception.ExchangeException;
import model.Currency;
import model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;


public class ExchangeService {
    private static final int RATE_SCALE = 6;
    private static final int AMOUNT_SCALE = 2;
    private static final String PIVOT_CURRENCY_CODE = "USD";

    private static final ExchangeService INSTANCE = new ExchangeService();

    private final ExchangeRateDAO exchangeRateDAO = ExchangeRateDAO.getInstance();
    private final CurrencyDAO currencyDAO = CurrencyDAO.getInstance();

    private ExchangeService() {
    }

    public ExchangeDTO exchange(String fromCurrencyCode, String toCurrencyCode, BigDecimal amount) {
        Currency from = currencyDAO.findByCode(fromCurrencyCode)
                .orElseThrow(ExchangeException::new);
        Currency to = currencyDAO.findByCode(toCurrencyCode)
                .orElseThrow(ExchangeException::new);

        BigDecimal rate = findRate(from, to)
                .orElseThrow(ExchangeException::new);

        BigDecimal convertedAmount = amount.multiply(rate).setScale(AMOUNT_SCALE, RoundingMode.HALF_EVEN);

        return new ExchangeDTO(from, to, rate, amount, convertedAmount);
    }

    private Optional<BigDecimal> findRate(Currency from, Currency to) {
        return findDirectRate(from, to)
                .or(() -> findReverseRate(from, to))
                .or(() -> currencyDAO.findByCode(PIVOT_CURRENCY_CODE)
                        .flatMap(pivot -> findCrossRate(from, to, pivot)));
    }

    private Optional<BigDecimal> findDirectRate(Currency from, Currency to) {
        return exchangeRateDAO.findByBaseAndTargetIds(from.getId(), to.getId())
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

    public static ExchangeService getInstance() {
        return INSTANCE;
    }
}
