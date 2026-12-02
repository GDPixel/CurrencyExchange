package util;

import dto.CurrencyCodePair;
import exception.WrongInputException;

public final class ValidationUtil {
    private ValidationUtil() {
    }

    public static void validateCurrencyCode(String code) {
        if ((code == null) || !code.matches("^[A-Z]{3}$")) {
            throw new WrongInputException("код валюты должен состоять из 3 английских букв");
        }
    }

    public static CurrencyCodePair parseAndValidateCurrencyCode(String rawPair) {
        if (rawPair == null || rawPair.length() != 6) {
            throw new WrongInputException("Валютная пара должна состоять из 6 символов");
        }

        String baseCode = rawPair.substring(0, 3);
        String targetCode = rawPair.substring(3, 6);

        validateCurrencyCode(baseCode);
        validateCurrencyCode(targetCode);

        if (baseCode.equals(targetCode)) {
            throw new WrongInputException("Валютные коды не должны быть одинаковыми");
        }

        return new CurrencyCodePair(baseCode, targetCode);
    }
}
