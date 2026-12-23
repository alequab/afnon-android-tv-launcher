package tv.afnon.home;

import android.content.Context;
import android.icu.util.IslamicCalendar;

import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.HighLatitudeRule;
import com.batoulapps.adhan.Madhab;
import com.batoulapps.adhan.PrayerAdjustments;
import com.batoulapps.adhan.Qibla;
import com.batoulapps.adhan.data.DateComponents;

import java.util.Calendar;
import java.util.Date;

/** One moment's view of the prayer day: the six times, which prayer is current and which is next. */
final class PrayerDay {
    static final int FAJR = 0, SUNRISE = 1, DHUHR = 2, ASR = 3, MAGHRIB = 4, ISHA = 5;

    /** Today's times, except that after Isha the Fajr slot holds tomorrow's Fajr (it is the next prayer). */
    final Date[] times = new Date[6];
    /** Index of the current prayer, or -1 before Fajr and between Sunrise and Dhuhr. */
    final int nowIndex;
    /** Index of the next prayer (never Sunrise, which is a marker, not a prayer). */
    final int nextIndex;
    final Date nextTime;
    /** The Fajr that ends tonight's Suhoor: today's before dawn, otherwise tomorrow's. */
    final Date suhoorEnd;
    /** Jumu'ah in Dhuhr's place: Friday until its Maghrib, when the Hijri day turns to Saturday. */
    final boolean friday;
    /** Surat al-Kahf: the Hijri Friday, from Thursday's Maghrib to Friday's. */
    final boolean kahf;
    /** The Hijri day's weekday (Calendar.SUNDAY…SATURDAY), which turns at Maghrib with its date. */
    final int weekday;
    final boolean ramadan;
    /** The calendar day itself is fasted (30 Sha'ban's Maghrib is no iftar), and so is the next one. */
    final boolean ramadanDay, ramadanTomorrow;
    final int hijriDay, hijriMonth, hijriYear;
    /** Hijri days until 1 Ramadan in Rajab and Sha'ban (1 on its eve's day); -1 otherwise. */
    final int daysToRamadan;
    final double qibla;

    /** With the saved location, method, Asr school, adjustments and Hijri adjustment (Afnon Settings). */
    PrayerDay(Context c, Date now) {
        this(now, Prefs.where(c), Prefs.method(c), Prefs.madhab(c), Prefs.adjustments(c), Prefs.hijriOffset(c),
            Habous.horizon(Prefs.city(c).id));
    }

    /** {@code horizon}: the city's {sunrise, Maghrib} arc minutes below the horizon (see {@link Habous#horizon}). */
    PrayerDay(Date now, Coordinates where, Method method, Madhab madhab, int[] adjust, int hijriOffset, int[] horizon) {
        CalculationParameters params = method.parameters();
        params.madhab = madhab;
        // Minutes added to each time (Settings → Adjust the times), to match a mosque's timetable.
        params.adjustments = new PrayerAdjustments(adjust[FAJR], adjust[SUNRISE], adjust[DHUHR], adjust[ASR],
            adjust[MAGHRIB], adjust[ISHA]);
        // Beyond 48° (London, Paris, Berlin…) Fajr is no earlier than a seventh of the night before sunrise and
        // Isha no later than a seventh after Maghrib, as meypod/al-azan does; adhan's default, the middle of the
        // night, put both near 1 a.m. on summer nights, when the sun never reaches their angles. North or south;
        // nearer the equator nothing changes.
        if (Math.abs(where.latitude) > 48) params.highLatitudeRule = HighLatitudeRule.SEVENTH_OF_THE_NIGHT;
        // Umm al-Qura's Isha is 2 hours after Maghrib in Ramadan, not 1½, as Saudi Arabia's calendar and al-azan
        // have it. An evening belongs to the next Hijri day, so this runs from the first night of Ramadan (the
        // first tarawih) to the last, and not on the night of Eid. The Hijri offset moves it with the date shown.
        if (method == Method.UMM_AL_QURA && hijri(localDay(now) + 1 + hijriOffset)[1] == IslamicCalendar.RAMADAN) {
            params.ishaInterval = 120;
        }
        Date[] today = method.times(where, DateComponents.from(now), params, horizon);
        for (int i = 0; i < 6; i++) times[i] = minute(today[i]);

        int latest = -1;
        for (int i = 0; i < 6; i++) if (!times[i].after(now)) latest = i;
        nowIndex = latest == SUNRISE ? -1 : latest;

        int next = -1;
        for (int i = 0; i < 6; i++) {
            if (i != SUNRISE && times[i].after(now)) { next = i; break; }
        }
        Calendar c = Calendar.getInstance();
        c.setTime(now);
        c.add(Calendar.DAY_OF_MONTH, 1);
        Date tomorrowFajr = minute(method.times(where, DateComponents.from(c.getTime()), params, horizon)[FAJR]);
        if (next == -1) {
            next = FAJR;
            times[FAJR] = tomorrowFajr;
        }
        nextIndex = next;
        nextTime = times[next];
        suhoorEnd = times[FAJR].after(now) ? times[FAJR] : tomorrowFajr;

        c.setTime(now);
        int dow = c.get(Calendar.DAY_OF_WEEK);
        // The Hijri day begins at Maghrib: from then until midnight its date and weekday are the next day's
        // (Friday evening is ليلة السبت). Ramadan follows it, so its first night has a suhoor and Eid's night none.
        int eve = now.before(times[MAGHRIB]) ? 0 : 1;
        weekday = (dow - 1 + eve) % 7 + 1;
        // Jumu'ah ends with Friday at its Maghrib, and doesn't start on Thursday evening (that Dhuhr has passed).
        friday = dow == Calendar.FRIDAY && eve == 0;
        kahf = weekday == Calendar.FRIDAY;

        long today0 = localDay(now) + hijriOffset;
        int[] h = hijri(today0 + eve);
        hijriDay = h[2];
        hijriMonth = h[1];
        hijriYear = h[0];
        ramadan = hijriMonth == IslamicCalendar.RAMADAN;
        ramadanDay = hijri(today0)[1] == IslamicCalendar.RAMADAN;
        ramadanTomorrow = hijri(today0 + 1)[1] == IslamicCalendar.RAMADAN;
        // Home's countdown from 1 Rajab: Hijri days to 1 Ramadan on the same calendar (Umm al-Qura with the offset),
        // so it agrees with the date line above it; -1 outside Rajab and Sha'ban.
        int left = -1;
        if (hijriMonth == IslamicCalendar.RAJAB || hijriMonth == IslamicCalendar.SHABAN) {
            long first = today0 + eve - hijriDay + 1;
            for (int month = hijriMonth; month != IslamicCalendar.RAMADAN; month++) first = nextMonth(first);
            left = (int) (first - today0 - eve);
        }
        daysToRamadan = left;

        qibla = new Qibla(where).direction;
    }

    /** The calendar day of a moment in the TV's own time zone, as the prayer times are, counted from 1 January 1970. */
    private static long localDay(Date d) {
        long ms = d.getTime();
        return Math.floorDiv(ms + java.util.TimeZone.getDefault().getOffset(ms), DAY_MS);
    }

    private static final long DAY_MS = 24 * 3_600_000L;

    /** Hijri dates already worked out, by {@link #localDay}. */
    private static final java.util.Map<Long, int[]> HIJRI = new java.util.HashMap<>();

    /**
     * {year, month (IslamicCalendar.MUHARRAM…), day} of a calendar day in Umm al-Qura. Remembered: a day's date never
     * changes, Android adds up some 150 years of months to find one, and the same few are asked every 15 seconds.
     */
    static int[] hijri(long localDay) {
        synchronized (HIJRI) {
            int[] known = HIJRI.get(localDay);
            if (known != null) return known;
            IslamicCalendar h = new IslamicCalendar(android.icu.util.TimeZone.GMT_ZONE);
            h.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
            h.setTimeInMillis(localDay * DAY_MS + DAY_MS / 2);
            int[] date = {h.get(IslamicCalendar.YEAR), h.get(IslamicCalendar.MONTH), h.get(IslamicCalendar.DAY_OF_MONTH)};
            // A year of days at most, for a TV that is never turned off.
            if (HIJRI.size() > 400) HIJRI.clear();
            HIJRI.put(localDay, date);
            return date;
        }
    }

    /** The first day of the Hijri month after the one that starts on this day: 29 or 30 days on. */
    private static long nextMonth(long first) {
        return hijri(first + 29)[2] == 1 ? first + 29 : first + 30;
    }

    /**
     * The time on its whole minute. adhan-java keeps the milliseconds of the moment it was asked, so the same
     * prayer came out a little different on every check, and "already shown" never matched: the reminder and the
     * call kept coming back after being closed.
     */
    private static Date minute(Date d) {
        return new Date(d.getTime() / 60_000 * 60_000);
    }
}
