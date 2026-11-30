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

    public static boolean isValid(String str) {
        return str.length() == 6;
    }

}
