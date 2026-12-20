package org.example.util;

import org.example.dto.CurrencyCodePair;
import org.example.exception.WrongInputException;
import lombok.experimental.UtilityClass;

import java.math.BigDecimal;

@UtilityClass
public class ValidationUtil {
    private static final BigDecimal MAX_RATE = new BigDecimal("1000000");
    private static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000000");

    private static final int CURRENCY_CODE_LENGTH = 3;
    private static final int CURRENCY_PAIR_LENGTH = 6;
    private static final int MAX_CURRENCY_NAME_LENGTH = 50;
    private static final int MAX_CURRENCY_SIGN_LENGTH = 5;

    public static void validateCurrency(String name, String code, String sign) {
        if (name == null || name.isBlank() || name.trim().length() > MAX_CURRENCY_NAME_LENGTH) {
            throw new WrongInputException("имя валюты должно быть от 1 до %d символов".formatted(MAX_CURRENCY_NAME_LENGTH));
        }

        validateCurrencyCode(code);

        if (sign == null || sign.isBlank() || sign.trim().length() > MAX_CURRENCY_SIGN_LENGTH) {
            throw new WrongInputException("знак валюты должен быть от 1 до %d символов".formatted(MAX_CURRENCY_SIGN_LENGTH));
        }
    }

    public static void validateCurrencyCode(String code) {
        if ((code == null) || !code.matches("^[A-Z]{3}$")) {
            throw new WrongInputException("код валюты должен состоять из 3 английских букв");
        }

        try {
            java.util.Currency.getInstance(code);
        } catch (IllegalArgumentException e) {
            throw new WrongInputException("неизвестная валюта, валюта должна быть из ISO 4217");
        }
    }

    public static CurrencyCodePair parseAndValidateCurrencyCode(String rawPair) {
        if (rawPair == null || rawPair.length() != CURRENCY_PAIR_LENGTH) {
            throw new WrongInputException("валютная пара должна состоять из 6 символов");
        }

        String baseCode = rawPair.substring(0, CURRENCY_CODE_LENGTH);
        String targetCode = rawPair.substring(CURRENCY_CODE_LENGTH, CURRENCY_PAIR_LENGTH);

        CurrencyCodePair pair = new CurrencyCodePair(baseCode, targetCode);
        validateCurrencyCodePair(pair);

        return pair;
    }

    public static void validateCurrencyCodePair(CurrencyCodePair pair) {
        validateCurrencyCode(pair.baseCode());
        validateCurrencyCode(pair.targetCode());

        if (pair.baseCode().equals(pair.targetCode())) {
            throw new WrongInputException("валютные коды не должны быть одинаковыми");
        }
    }

    public static BigDecimal parseAndValidateRate(String rawRate) {
        BigDecimal rate = parseAndValidateBigDecimal(rawRate, "rate", MAX_RATE);
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new WrongInputException(" rate должен быть больше 0");
        }
        return rate;
    }

    public static BigDecimal parseAndValidateAmount(String rawAmount) {
        BigDecimal amount = parseAndValidateBigDecimal(rawAmount, "amount", MAX_AMOUNT);
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new WrongInputException(" amount не может быть меньше 0");
        }
        return amount;
    }

    private static BigDecimal parseAndValidateBigDecimal(String rawValue, String fieldName, BigDecimal maxValue) {
        if (rawValue == null || rawValue.isBlank()) {
            throw new WrongInputException("параметр %s отсутствует".formatted(fieldName));
        }

        BigDecimal value;
        try {
            value = new BigDecimal(rawValue);
        } catch (NumberFormatException e) {
            throw new WrongInputException(fieldName + " должно быть корректным числом");
        }

        if (value.compareTo(maxValue) > 0) {
            throw new WrongInputException(fieldName + " не должно превышать " + maxValue.toPlainString());
        }

        return value;
    }
}
