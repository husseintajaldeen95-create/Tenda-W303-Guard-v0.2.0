package com.tenda.w303guard;

/** Regression tests for delayed router Time Settings page loading. */
public final class RouterClockReadLogicTest {
    private static int passed;

    public static void main(String[] args) {
        retriesWhileThePageIsStillLoading();
        stopsAfterTheBoundedWait();
        validatesRouterDateAndTime();
        validatesTheWeekdayAgainstTheDate();
        System.out.println("Router clock read tests: " + passed + " passed.");
    }

    private static void retriesWhileThePageIsStillLoading() {
        check(RouterClockReadLogic.shouldRetry(1, 950L),
                "a page still loading after 950 ms is retried instead of failed");
        check(RouterClockReadLogic.shouldRetry(20, 6000L),
                "the clock reader keeps polling during the configured wait window");
    }

    private static void stopsAfterTheBoundedWait() {
        check(!RouterClockReadLogic.shouldRetry(RouterClockReadLogic.MAX_ATTEMPTS, 1000L),
                "the clock reader stops at the maximum attempt count");
        check(!RouterClockReadLogic.shouldRetry(10, RouterClockReadLogic.TIMEOUT_MS),
                "the clock reader stops at the timeout");
    }

    private static void validatesRouterDateAndTime() {
        check(RouterClockReadLogic.isValid(2026, 11, 29, 23, 55, 0, 0),
                "valid Sunday router date and time is accepted");
        check(RouterClockReadLogic.isValid(2024, 2, 29, 12, 30, 0, 4),
                "valid leap day is accepted");
        check(!RouterClockReadLogic.isValid(2025, 2, 29, 12, 30, 0, 6),
                "invalid non-leap February date is rejected");
        check(!RouterClockReadLogic.isValid(2026, 11, 29, 24, 0, 0, 0),
                "out-of-range hour is rejected");
        check(!RouterClockReadLogic.isValid(2026, 11, 29, 23, 60, 0, 0),
                "out-of-range minute is rejected");
    }

    private static void validatesTheWeekdayAgainstTheDate() {
        check(!RouterClockReadLogic.isValid(2026, 11, 29, 23, 55, 0, 1),
                "a mismatched weekday is rejected");
    }

    private static void check(boolean condition, String label) {
        if (!condition) throw new AssertionError("FAIL: " + label);
        passed++;
        System.out.println("PASS: " + label);
    }
}
