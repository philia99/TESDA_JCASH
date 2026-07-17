package com.jcash.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateUtil {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("MMM dd, yyyy  hh:mm a");

    private static final DateTimeFormatter SHORT_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static String formatDisplay(LocalDateTime dt) {
        if (dt == null) return "—";
        return dt.format(DISPLAY_FORMAT);
    }

    public static String formatShort(LocalDateTime dt) {
        if (dt == null) return "—";
        return dt.format(SHORT_FORMAT);
    }

    public static LocalDateTime now() {
        return LocalDateTime.now();
    }
}