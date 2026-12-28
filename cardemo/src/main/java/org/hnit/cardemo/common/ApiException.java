package org.hnit.cardemo.common;

public class ApiException extends RuntimeException {
    public final int code;

    public ApiException(int code, String message) {
        super(message);
        this.code = code;
    }

    public static void require(boolean valid, String message) {
        if (!valid) throw new ApiException(400, message);
    }

    public static boolean validText(String value, int max) {
        return value != null && !value.isBlank() && value.length() <= max;
    }
}
