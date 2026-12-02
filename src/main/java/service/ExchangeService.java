package service;

import dao.CurrencyDAO;
import dao.ExchangeRateDAO;
import dto.ExchangeDTO;
import exception.ExchangeException;
import model.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class ExchangeService {
    private static final int SCALE = 6;
    private static final String PIVOT_CURRENCY = "USD";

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

        BigDecimal rate = null;
        BigDecimal convertedAmount = null;
        // if A -> B exist
        var mayBeExchangeRate = exchangeRateDAO.findByBaseAndTargetIds(from.getId(), to.getId());
        if (mayBeExchangeRate.isPresent()) {
            rate = mayBeExchangeRate.get().getRate();
            convertedAmount = amount.multiply(rate);
            return new ExchangeDTO(from, to, rate, amount, convertedAmount);
        }

        // if B -> A exist
        mayBeExchangeRate = exchangeRateDAO.findByBaseAndTargetIds(to.getId(), from.getId());
        if (mayBeExchangeRate.isPresent()) {
            rate = mayBeExchangeRate.get().getRate();
            rate = BigDecimal.ONE.divide(rate,SCALE, RoundingMode.HALF_EVEN);
            convertedAmount = amount.multiply(rate);
            return new ExchangeDTO(from, to, rate, amount, convertedAmount);
        }

        // if USD->A and USD->B => A -> B
        var mayBePivotCurrency = currencyDAO.findByCode(PIVOT_CURRENCY);
        if (mayBePivotCurrency.isPresent()) {
            Long PivotCurrencyId = mayBePivotCurrency.get().getId();
            var mayBeExchangeRatePivotCurrencyToTo = exchangeRateDAO.findByBaseAndTargetIds(PivotCurrencyId, to.getId());
            var mayBeExchangeRatePivotCurrencyToFrom = exchangeRateDAO.findByBaseAndTargetIds(PivotCurrencyId, from.getId());
            if (mayBeExchangeRatePivotCurrencyToFrom.isPresent() && mayBeExchangeRatePivotCurrencyToTo.isPresent()) {
                BigDecimal ratePivotCurrencyToTo = mayBeExchangeRatePivotCurrencyToTo.get().getRate();
                BigDecimal ratePivotCurrencyToFrom = mayBeExchangeRatePivotCurrencyToFrom.get().getRate();
                rate = ratePivotCurrencyToTo.multiply(ratePivotCurrencyToFrom);
                convertedAmount = amount.multiply(rate);
                return new ExchangeDTO(from, to, rate, amount, convertedAmount);
            }
        }

        throw new ExchangeException();
    }

    public static ExchangeService getInstance() {
        return INSTANCE;
    }
}
