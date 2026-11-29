package com.tenda.w303guard;

import java.util.GregorianCalendar;

/** Retry and validation rules for reading the Tenda router clock page. */
public final class RouterClockReadLogic {
    private RouterClockReadLogic() { }

    /** Poll the iframe until it is ready instead of assuming a fixed load time. */
    public static final long POLL_INTERVAL_MS = 300L;
    public static final long TIMEOUT_MS = 15000L;
    public static final int MAX_ATTEMPTS = 50;

    public static boolean shouldRetry(int attempts, long elapsedMs) {
        return attempts < MAX_ATTEMPTS && elapsedMs < TIMEOUT_MS;
    }

    /** Seconds are optional on firmware pages; the caller supplies zero if absent. */
    public static boolean isValid(int year, int month, int day, int hour, int minute, int second, int weekday) {
        if (year < 2000 || year > 2099 || month < 1 || month > 12
                || day < 1 || day > 31 || hour < 0 || hour > 23
                || minute < 0 || minute > 59 || second < 0 || second > 59
                || weekday < 0 || weekday > 6) return false;
        GregorianCalendar calendar = new GregorianCalendar();
        calendar.setLenient(false);
        calendar.clear();
        calendar.set(year, month - 1, day, hour, minute, second);
        try {
            calendar.getTime();
            return calendar.get(GregorianCalendar.DAY_OF_WEEK) - 1 == weekday;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
