package com.synthalorian.clockwidget;

/**
 * Pure decision logic for the minute tick, kept free of Android classes so it
 * can be unit-tested on the JVM.
 *
 * The widget wants an exact alarm every minute. On Android 12+ the exact-alarm
 * permission (SCHEDULE_EXACT_ALARM) is user-controlled and is denied by default
 * on Android 14+ for fresh installs, so the widget must degrade gracefully.
 */
final class ExactAlarmPolicy {

    static final int MODE_EXACT = 0;
    static final int MODE_INEXACT = 1;

    /** First Android release where exact alarms need a user grant (Android 12, API 31). */
    static final int FIRST_SDK_WITH_EXACT_ALARM_GATE = 31;

    /** Small offset past the minute boundary so the clock never shows the old minute. */
    static final long TICK_OFFSET_MS = 300L;

    private static final long MINUTE_MS = 60_000L;

    private ExactAlarmPolicy() { }

    /**
     * @param sdkInt              Build.VERSION.SDK_INT
     * @param canScheduleExact    AlarmManager.canScheduleExactAlarms() (ignored below API 31)
     */
    static int chooseMode(int sdkInt, boolean canScheduleExact) {
        if (sdkInt < FIRST_SDK_WITH_EXACT_ALARM_GATE) {
            return MODE_EXACT;
        }
        return canScheduleExact ? MODE_EXACT : MODE_INEXACT;
    }

    /** True when the settings prompt ("Alarms & reminders") should be offered to the user. */
    static boolean shouldPromptForPermission(int sdkInt, boolean canScheduleExact) {
        return chooseMode(sdkInt, canScheduleExact) == MODE_INEXACT;
    }

    /** Epoch millis of the next minute boundary after {@code nowMillis}, plus a small offset. */
    static long nextTickMillis(long nowMillis) {
        long nextMinute = (Math.floorDiv(nowMillis, MINUTE_MS) + 1) * MINUTE_MS;
        return nextMinute + TICK_OFFSET_MS;
    }
}
