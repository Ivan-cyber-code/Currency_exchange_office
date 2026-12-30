package util;

import java.math.BigDecimal;

public class StringUtil {
    public static boolean isBlank(String... strings) {
        if (strings == null || strings.length == 0) {
            return true;
        }
        for (String str : strings) {
            if (str == null || str.isBlank()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isValidCodeExchangeRate(String codeExchangeRate) {
        return isValidLengthCodeExchangeRate(codeExchangeRate) && isValidSymbols(codeExchangeRate);
    }

    private static boolean isValidLengthCodeExchangeRate(String codeExchangeRate) {
        return codeExchangeRate.length() == 6;
    }

    public static boolean isValidCodeCurrency(String currencyCode) {
        return isValidLengthCodeCurrency(currencyCode) && isValidSymbols(currencyCode);
    }

    private static boolean isValidSymbols(String currencyCode) {
        return currencyCode.matches("[A-Z]+");
    }

    private static boolean isValidLengthCodeCurrency(String currencyCode) {
        return currencyCode.length() == 3;
    }

    public static boolean isCurrenciesValidCode(String baseCurrencyCode, String targetCurrencyCode) {
        return !baseCurrencyCode.equalsIgnoreCase(targetCurrencyCode) && StringUtil.isValidCodeCurrency(targetCurrencyCode) && StringUtil.isValidCodeCurrency(baseCurrencyCode);
    }

    public static boolean isRateValid(String bigDecimal) {
        if (!isRateDigit(bigDecimal)) {
            return false;
        }
        return isRatePositive(bigDecimal);
    }

    private static boolean isRateDigit(String bigDecimal) {
        return bigDecimal.matches("\\d+(\\.\\d+)?");
    }

    private static boolean isRatePositive(String bigDecimal) {
        return new BigDecimal(bigDecimal).compareTo(BigDecimal.ZERO) >= 0;
    }
}
