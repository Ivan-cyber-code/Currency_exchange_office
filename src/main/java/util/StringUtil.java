package util;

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

    public static boolean isValidCodeExchangeRate(String str) {
        return str.length() == 6 && isValidCodeCurrency(str);
    }

    public static boolean isValidCodeCurrency(String currencyCode) {
        return isValidLength(currencyCode) && isValidSymbols(currencyCode);
    }

    private static boolean isValidSymbols(String currencyCode) {
        return currencyCode.matches("[A-Za-z]+");
    }

    private static boolean isValidLength(String currencyCode) {
        return currencyCode.length() == 3;
    }
}
