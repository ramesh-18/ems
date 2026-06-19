package com.ems.util;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ParseHelper {
    private static final String DATE_PATTERN = "dd-MM-yyyy";

    private ParseHelper() {}

    public static Long parseDate(String input) {
        if (input == null || input.trim().isEmpty()) return null;
        SimpleDateFormat format = new SimpleDateFormat(DATE_PATTERN, Locale.ROOT);
        format.setLenient(false);
        try {
            return format.parse(input.trim()).getTime();
        } catch (ParseException e) {
            return null;
        }
    }

    public static String formatDate(Long millis) {
        if (millis == null) return "-";
        return new SimpleDateFormat(DATE_PATTERN, Locale.ROOT).format(new Date(millis));
    }

    public static String formatDateTime(Long millis) {
        if (millis == null) return "-";
        return new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.ROOT).format(new Date(millis));
    }
}
