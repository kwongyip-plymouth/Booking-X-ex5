package com.comp2000hk.bookingx.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Dates {
    public static final LocalDate DEMO_TODAY = LocalDate.of(2026, 11, 21);
    /* The demo date is 21 Nov 2026 */
    public static final int FIRST_YEAR = 2021;
    public static final int LAST_YEAR = 2031;

    private static final Locale LOCALE = Locale.UK;
    private static final DateTimeFormatter HEADING =
            DateTimeFormatter.ofPattern("d MMM yyyy (EEE)", LOCALE);
    private static final DateTimeFormatter DAY =
            DateTimeFormatter.ofPattern("d MMM yyyy", LOCALE);
    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("HH:mm", LOCALE);

    private Dates() {
    }

    public static String heading(LocalDate date) {
        return date.format(HEADING);
    }

    public static String day(LocalDate date) {
        return date.format(DAY);
    }

    public static String time(LocalTime time) {
        return time.format(TIME);
    }

    public static LocalTime parseTime(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return LocalTime.parse(text.trim(), TIME);
    }

    public static long noonMillis(LocalDate date) {
        return date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
    }
    /* Set as noon, so a calendar widget does not slip a day across a timezone boundary. */
}

