package com.synthalorian.clockwidget;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ExactAlarmPolicyTest {

    @Test
    public void belowApi31IsAlwaysExactEvenIfFlagIsFalse() {
        assertEquals(ExactAlarmPolicy.MODE_EXACT, ExactAlarmPolicy.chooseMode(26, false));
        assertEquals(ExactAlarmPolicy.MODE_EXACT, ExactAlarmPolicy.chooseMode(30, false));
        assertEquals(ExactAlarmPolicy.MODE_EXACT, ExactAlarmPolicy.chooseMode(30, true));
    }

    @Test
    public void api31PlusUsesExactOnlyWhenGranted() {
        assertEquals(ExactAlarmPolicy.MODE_EXACT, ExactAlarmPolicy.chooseMode(31, true));
        assertEquals(ExactAlarmPolicy.MODE_EXACT, ExactAlarmPolicy.chooseMode(36, true));
        assertEquals(ExactAlarmPolicy.MODE_INEXACT, ExactAlarmPolicy.chooseMode(31, false));
        assertEquals(ExactAlarmPolicy.MODE_INEXACT, ExactAlarmPolicy.chooseMode(34, false));
        assertEquals(ExactAlarmPolicy.MODE_INEXACT, ExactAlarmPolicy.chooseMode(36, false));
    }

    @Test
    public void promptShownOnlyWhenDegradedToInexact() {
        assertFalse(ExactAlarmPolicy.shouldPromptForPermission(30, false));
        assertFalse(ExactAlarmPolicy.shouldPromptForPermission(34, true));
        assertTrue(ExactAlarmPolicy.shouldPromptForPermission(34, false));
    }

    @Test
    public void nextTickIsNextMinuteBoundaryPlusOffset() {
        long minute = 60_000L;
        long t0 = 1_700_000_000_000L - (1_700_000_000_000L % minute); // a minute boundary
        assertEquals(t0 + minute + 300, ExactAlarmPolicy.nextTickMillis(t0));
        assertEquals(t0 + minute + 300, ExactAlarmPolicy.nextTickMillis(t0 + 1));
        assertEquals(t0 + minute + 300, ExactAlarmPolicy.nextTickMillis(t0 + 59_999));
        assertEquals(t0 + 2 * minute + 300, ExactAlarmPolicy.nextTickMillis(t0 + minute));
    }

    @Test
    public void nextTickIsAlwaysInTheFutureAndWithinTwoMinutes() {
        for (long now = 1_700_000_000_123L; now < 1_700_000_000_123L + 300_000L; now += 7_919L) {
            long next = ExactAlarmPolicy.nextTickMillis(now);
            assertTrue(next > now);
            assertTrue(next - now <= 60_000L + ExactAlarmPolicy.TICK_OFFSET_MS);
        }
    }
}
