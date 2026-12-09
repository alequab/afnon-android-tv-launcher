package tv.afnon.home;

import android.content.Context;
import android.content.pm.PackageManager;

/**
 * Whether the TV's clock can be believed. Some TVs keep no time through a power cut: the TCL C06 starts at 1 January
 * (the epoch) and is only right once Android gets the time from the internet, hours later if the Wi-Fi is down.
 * Afnon would then show that day's prayers and call the adhan at the wrong times. A clock before this Afnon was
 * installed (or before 2026) can't be right, so Home asks for the time to be set and PrayerWatch stays quiet until
 * it is. Android's own time update fixes it by itself once online; Home sees that within a second.
 */
final class Clock {
    private Clock() {}

    /** 1 January 2026, 00:00 UTC: no Afnon ran before it. */
    static final long FLOOR = 1_767_225_600_000L;
    private static final long DAY_MS = 24 * 3_600_000L;

    /** The clock is earlier than any time Afnon can have run (a day's slack for time zones and set-backs). */
    static boolean wrong(Context c) {
        return wrong(c, System.currentTimeMillis());
    }

    static boolean wrong(Context c, long now) {
        return now < earliest(c) - DAY_MS;
    }

    /** The latest of FLOOR and when this Afnon was installed or updated (the clock was right then). */
    static long earliest(Context c) {
        long t = FLOOR;
        try {
            t = Math.max(t, c.getPackageManager().getPackageInfo(c.getPackageName(), 0).lastUpdateTime);
        } catch (PackageManager.NameNotFoundException | RuntimeException ignored) {
            // FLOOR alone.
        }
        return t;
    }
}
