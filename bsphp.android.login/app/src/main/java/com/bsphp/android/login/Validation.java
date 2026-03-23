package com.bsphp.android.login;

import java.util.regex.Pattern;

public final class Validation {

    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");
    private static final Pattern EMAIL =
            Pattern.compile("^[A-Z0-9a-z._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private Validation() {}

    public static boolean isPhone(String text) {
        if (text == null) {
            return false;
        }
        return PHONE.matcher(text.trim()).matches();
    }

    public static boolean isEmail(String text) {
        if (text == null) {
            return false;
        }
        return EMAIL.matcher(text.trim()).matches();
    }
}
