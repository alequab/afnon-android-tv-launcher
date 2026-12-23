package tv.afnon.home;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * The day in detail, opened from Today's prayers: the prayer times with the five forbidden times, and the chosen
 * and necessity times of Asr (until the sun yellows) and Isha (until the middle of the night). Three looks, drawn on
 * one canvas: OK turns to the next look and remembers it; the arrows move between the windows (or the prayers, in
 * the one prayer at a time look); Back returns.
 *
 * The forbidden times by the sun are estimates set here: 15 minutes after sunrise, 10 before Dhuhr, 15 before
 * Maghrib, after Ibn Uthaymeen (Fatawa Nur ala al-Darb, the forbidden times: a spear's length is a third or a quarter
 * of an hour, the zenith about ten to seven minutes); they show with a ≈. Every window shows its hadith, word for word
 * as checked in Shamela (Text "q.<id>" and "src.<id>"): Muslim 612 (the times of the five prayers), 681 (necessity,
 * until the next prayer's time), 831 (the three times by the sun), 832 (Duha); al-Bukhari 586 (after Fajr and Asr),
 * 1145 (the last third). Muslim in Abd al-Baqi's numbering, al-Bukhari in the Sultaniyya edition's.
 */
public class DayTimesActivity extends Screen {

    /** The looks in the order OK turns through them; the half circle comes first. */
    static final int HALF = 0, TURN = 1, BAND = 2, LOOKS = 3;
    static final int PRAYER = 0, NEED = 1, FREE = 2, STRICT = 3, SOFT = 4;
    static final int SUNRISE_MIN = 15, ZENITH_MIN = 10, YELLOW_MIN = 15;

    /** A stretch of the day; times are minutes from the base day's midnight (past 1440 is the night after). */
    static final class W {
        final String id;
        final double a, b;
        final int kind;
        final boolean strict;

        W(String id, double a, double b, int kind, boolean strict) {
            this.id = id; this.a = a; this.b = b; this.kind = kind; this.strict = strict;
        }

        boolean isStrict() { return kind == STRICT || strict; }
        boolean has(double t) { return t >= a && t < b; }
    }

    /** A page of the one prayer at a time look: one prayer's period. */
    static final class Page {
        final String tab, name, endName;
        final double a, b;
        final List<double[]> marks = new ArrayList<>();
        final List<String> markNames = new ArrayList<>();
        final List<W> segs = new ArrayList<>();
        W soft;
        String[] extra;

        Page(String tab, String name, String endName, double a, double b) {
            this.tab = tab; this.name = name; this.endName = endName; this.a = a; this.b = b;
        }
    }

    int look;
    DayView view;
    LinearLayout head;
    LinearLayout hints;
    PrayerDay day;
    long lastMinute = -1;
    // The model, refreshed each minute
    long midnight;
    double fajr, sunrise, sunriseEnd, zenith, dhuhr, asr, yellow, maghrib, isha, half, lastThird, fajrNext, now;
    double nextStart;
    String[] names;
    final List<W> wins = new ArrayList<>();
    final List<W> main = new ArrayList<>();
    final List<Page> pages = new ArrayList<>();
    int focus = -1, page = -1, nowPage = 0;

    @Override
    void build() {
        look = Math.max(0, Math.min(LOOKS - 1, prefs().getInt("day_shape", HALF)));
        newRoot();
        readClockFormat();
        compute(new Date());
        focus = -1;
        page = -1;
        defaults();

        float startX = 96;
        view = new DayView(this);
        place(view, 0, 0, 1920, 1080);

        head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(displayBold, 52, Tokens.PLASTER_100);
        title.setText(t.day("title"));
        TextView dates = text(ui400, 26, Tokens.MIST_400);
        dates.setText(hijri(day) + t.sep() + gregorian(new Date()) + t.sep() + t.city());
        head.addView(title);
        head.addView(dates);
        lineHeight(title, 1.1f);
        ((LinearLayout.LayoutParams) dates.getLayoutParams()).topMargin += Ui.ipx(8);
        head.setClipChildren(false);
        place(head, startX, 56, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        hints = new LinearLayout(this);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        place(hints, startX, 984, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        showHints();

        setContentView(root);
    }

    /** The hint line; while a window is picked, Back goes back to now. */
    void showHints() {
        List<String> h = new ArrayList<>();
        h.add(t.day(look == TURN ? "hintPrayer" : "hintMoveLR"));
        h.add(t.day("hintLook", t.day("look" + (look + 1) % LOOKS)));
        h.add(t.day(focus >= 0 ? "hintNow" : "hintBack"));
        setHints(hints, h);
    }

    /**
     * At rest nothing is picked (gold means focus, and the screen opens on now, not on a choice); the first arrow
     * picks what is happening now. The one prayer at a time look opens on the current prayer's page.
     */
    private void defaults() {
        if (look == TURN) page = nowPage;
        else focus = -1;
    }

    // ---------------------------------------------------------------- the model

    private Date noon(Date d, int addDays) {
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        c.add(Calendar.DAY_OF_MONTH, addDays);
        c.set(Calendar.HOUR_OF_DAY, 12);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    void compute(Date nowD) {
        day = new PrayerDay(this, nowD);
        // The day runs from Fajr to the next Fajr: before today's Fajr, it is still yesterday's.
        PrayerDay today = new PrayerDay(this, noon(nowD, 0));
        int back = nowD.before(today.times[PrayerDay.FAJR]) ? -1 : 0;
        Date baseNoon = noon(nowD, back);
        PrayerDay base = back == 0 ? today : new PrayerDay(this, baseNoon);
        PrayerDay next = new PrayerDay(this, noon(nowD, back + 1));
        Calendar c = Calendar.getInstance();
        c.setTime(baseNoon);
        c.set(Calendar.HOUR_OF_DAY, 0);
        midnight = c.getTimeInMillis();

        fajr = m(base.times[PrayerDay.FAJR]);
        sunrise = m(base.times[PrayerDay.SUNRISE]);
        dhuhr = m(base.times[PrayerDay.DHUHR]);
        asr = m(base.times[PrayerDay.ASR]);
        maghrib = m(base.times[PrayerDay.MAGHRIB]);
        isha = m(base.times[PrayerDay.ISHA]);
        fajrNext = m(next.times[PrayerDay.FAJR]);
        now = m(nowD);
        sunriseEnd = sunrise + SUNRISE_MIN;
        zenith = dhuhr - ZENITH_MIN;
        yellow = maghrib - YELLOW_MIN;
        double night = fajrNext - maghrib;
        half = Math.round(maghrib + night / 2);
        // On short summer nights (Zurich in June) Isha comes in after the middle of the night: it then has no chosen
        // time, only its necessity time from the start, and the middle of the night is not one of its marks.
        boolean chosen = half > isha;
        lastThird = Math.round(maghrib + night * 2 / 3);

        names = t.prayerNames();
        if (back == 0 && day.friday) names[PrayerDay.DHUHR] = t.jumuah();

        wins.clear();
        W wFajr = new W("fajr", fajr, sunrise, PRAYER, false), wAfterFajr = new W("afterFajr", fajr, sunrise, SOFT, false),
            wSun = new W("sunrise", sunrise, sunriseEnd, STRICT, false), wDuha = new W("duha", sunriseEnd, zenith, FREE, false),
            wZen = new W("zenith", zenith, dhuhr, STRICT, false), wDhuhr = new W("dhuhr", dhuhr, asr, PRAYER, false),
            wAsr = new W("asr", asr, yellow, PRAYER, false), wAfterAsr = new W("afterAsr", asr, maghrib, SOFT, false),
            wYellow = new W("yellow", yellow, maghrib, NEED, true), wMaghrib = new W("maghrib", maghrib, isha, PRAYER, false),
            wIsha = new W("isha", isha, half, PRAYER, false), wNeed = new W("ishaNeed", chosen ? half : isha, fajrNext, NEED, false);
        W[] all = {wFajr, wAfterFajr, wSun, wDuha, wZen, wDhuhr, wAsr, wAfterAsr, wYellow, wMaghrib, wIsha, wNeed};
        for (W w : all) if (w != wIsha || chosen) wins.add(w);
        main.clear();
        for (W w : wins) if (w.kind != SOFT) main.add(w);

        nextStart = fajrNext;
        for (double s : new double[] {fajr, dhuhr, asr, maghrib, isha}) if (s > now) { nextStart = s; break; }

        // One prayer at a time
        pages.clear();
        Page p = new Page(names[0], names[0], t.day("sunUp"), fajr, sunriseEnd);
        p.marks.add(new double[] {sunrise}); p.markNames.add(names[1]);
        p.segs.add(wFajr); p.segs.add(wSun); p.soft = wAfterFajr;
        pages.add(p);
        p = new Page(t.day("duha"), t.day("pageDuha"), names[2], sunrise, dhuhr);
        p.marks.add(new double[] {sunriseEnd}); p.markNames.add(t.day("sunUp"));
        p.marks.add(new double[] {zenith}); p.markNames.add(t.day("zenithMark"));
        p.segs.add(wSun); p.segs.add(wDuha); p.segs.add(wZen);
        pages.add(p);
        p = new Page(names[2], names[2], names[3], dhuhr, asr);
        p.segs.add(wDhuhr);
        pages.add(p);
        p = new Page(names[3], names[3], names[4], asr, maghrib);
        p.marks.add(new double[] {yellow}); p.markNames.add(t.day("yellowing"));
        p.segs.add(wAsr); p.segs.add(wYellow); p.soft = wAfterAsr;
        pages.add(p);
        p = new Page(names[4], names[4], names[5], maghrib, isha);
        p.segs.add(wMaghrib);
        pages.add(p);
        p = new Page(names[5], names[5], names[0], isha, fajrNext);
        if (chosen) { p.marks.add(new double[] {half}); p.markNames.add(t.day("half")); }
        p.marks.add(new double[] {lastThird}); p.markNames.add(t.day("lastThird"));
        if (chosen) p.segs.add(wIsha);
        p.segs.add(wNeed);
        p.extra = new String[] {t.day("lastThird.row"), t.day("lastThird.why"), t.day("from", tm(lastThird))};
        pages.add(p);
        nowPage = 0;
        for (int i = 0; i < pages.size(); i++) if (now >= pages.get(i).a && now < pages.get(i).b) nowPage = i;
    }

    private double m(Date d) {
        return (d.getTime() - midnight) / 60000.0;
    }

    /** A time of the day; the three edges set by estimate (SUNRISE_MIN, ZENITH_MIN, YELLOW_MIN) carry a ≈. */
    String tm(double minutes) {
        String s = clock(t, new Date(midnight + Math.round(minutes * 60000)), h24, 1f).toString();
        return estimate(minutes) ? "≈" + s : s;
    }

    boolean estimate(double minutes) {
        return minutes == sunriseEnd || minutes == zenith || minutes == yellow;
    }

    String range(double a, double b) {
        return (t.ar ? "‏" : "") + tm(a) + " – " + tm(b);
    }

    /** A stretch of time as h:mm, rounded up to the minute, as the big countdown, Home and Prayer day write it. */
    String dur(double from, double to) {
        long mm = Math.max(0, (long) Math.ceil(to - from - 1e-6));
        return t.d(String.format(Locale.US, "%d:%02d", mm / 60, mm % 60));
    }

    /** Time left as h:mm, rounded up to the minute, in this screen's digits (as Home's countdown). */
    String countdown(double to) {
        return dur(now, to);
    }

    /**
     * The forbidden time going on now (a strict one before the soft one under it), else the next one; the next day's
     * after-Fajr time when none is left. Returns its kind and the line that says it.
     */
    Object[] restriction() {
        Object[][] fs = {
            {SOFT, "r.afterFajr", fajr, sunrise}, {STRICT, "r.sunrise", sunrise, sunriseEnd},
            {STRICT, "r.zenith", zenith, dhuhr}, {SOFT, "r.afterAsr", asr, maghrib}, {STRICT, "r.yellow", yellow, maghrib},
        };
        Object[] in = null, next = null;
        for (Object[] f : fs) {
            double a = (Double) f[2], b = (Double) f[3];
            if (now >= a && now < b && (in == null || (Integer) f[0] == STRICT)) in = f;
            if (a > now && (next == null || a < (Double) next[2])) next = f;
        }
        if (in != null) return new Object[] {in[0], t.day("r.now", t.day((String) in[1]), tm((Double) in[3]))};
        if (next == null) return new Object[] {SOFT, t.day("r.next", t.day("r.afterFajr"), tm(fajrNext))};
        return new Object[] {next[0], t.day("r.next", t.day((String) next[1]), tm((Double) next[2]))};
    }

    int currentMain() {
        for (int i = 0; i < main.size(); i++) if (main.get(i).has(now)) return i;
        return -1;
    }

    String wname(W w) { return t.day(w.id); }
    String why(W w) { return t.day(w.id + ".why"); }

    // ---------------------------------------------------------------- time and keys

    @Override
    void onTick() {
        Date d = new Date();
        long minute = d.getTime() / 60000;
        if (minute == lastMinute) return;
        boolean first = lastMinute == -1;
        lastMinute = minute;
        if (first) return;
        compute(d);
        if (view != null) view.invalidate();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean up = e.getAction() == KeyEvent.ACTION_UP;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (up && look != TURN && focus >= 0) {
                focus = -1;
                showHints();
                view.invalidate();
            } else if (up) finish();
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            if (up) {
                prefs().edit().putInt("day_shape", (look + 1) % LOOKS).remove("day_look").apply();
                build();
            }
            return true;
        }
        boolean nav = k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN
            || k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT;
        if (!nav) return super.dispatchKeyEvent(e);
        if (up) return true;
        // Later in the day is Left in Arabic, where time reads right to left; Right in English.
        int later = rtl ? KeyEvent.KEYCODE_DPAD_LEFT : KeyEvent.KEYCODE_DPAD_RIGHT;
        int earlier = rtl ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT;
        int step = k == later ? 1 : k == earlier ? -1 : 0;
        if (step == 0) return true;
        if (look == TURN) {
            int np = page + step;
            if (np < 0 || np >= pages.size()) return true;
            int from = page;
            page = np;
            view.turn(from, step);
        } else {
            focus = focus < 0 ? Math.max(0, currentMain()) : Math.max(0, Math.min(main.size() - 1, focus + step));
            showHints();
            view.invalidate();
        }
        return true;
    }

    // ---------------------------------------------------------------- drawing

    interface Curve { float[] at(double t, float r); }

    final class DayView extends View {
        final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        final TextPaint text = new TextPaint(Paint.ANTI_ALIAS_FLAG);
        final Shader hatch, hatchSoft;
        final DashPathEffect dash = new DashPathEffect(new float[] {8, 6}, 0);
        /**
         * The page turn (one prayer at a time): the page left, which way, and ms since the key. The old page fades
         * in place (words in OLD_WORDS_MS, ring in OLD_RING_MS); the new ring opens as a wedge from the centre along
         * time, from the page's start going on (from its end going back); each mark's name fades in as the sweep
         * reaches it; the middle and the table's rows rise in one after another. Nothing tilts; tabs change at once.
         */
        int turnFrom = -1, turnDir = 1;
        float turnMs = TURN_END;
        static final float OLD_WORDS_MS = 60, OLD_RING_MS = 120, SWEEP_MS = 380, RISE_MS = 230, ROW_MS = 35,
            RISE_PX = 14, TURN_END = 700;
        ValueAnimator anim;

        DayView(Context c) {
            super(c);
            stroke.setStyle(Paint.Style.STROKE);
            hatch = hatchShader(10, Tokens.LAPIS_950, (Tokens.MIST_400 & 0xFFFFFF) | 0xC0000000, 3.2f);
            hatchSoft = hatchShader(13, 0, (Tokens.MIST_400 & 0xFFFFFF) | 0x6B000000, 2f);
        }

        private Shader hatchShader(int size, int bg, int line, float width) {
            Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            if (bg != 0) c.drawColor(bg);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(line);
            p.setStrokeWidth(width);
            c.drawLine(-1, size + 1, size + 1, -1, p);
            c.drawLine(-1, 1, 1, -1, p);
            c.drawLine(size - 1, size + 1, size + 1, size - 1, p);
            return new BitmapShader(b, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        }

        void turn(int from, int dir) {
            if (anim != null) anim.cancel();
            turnFrom = from;
            turnDir = dir;
            turnMs = 0;
            anim = ValueAnimator.ofFloat(0f, TURN_END);
            anim.setDuration((long) TURN_END);
            anim.setInterpolator(new LinearInterpolator());
            anim.addUpdateListener(a -> {
                turnMs = (float) a.getAnimatedValue();
                invalidate();
            });
            anim.start();
        }

        float easeOut(float x) {
            x = Math.max(0, Math.min(1, x));
            return 1 - (1 - x) * (1 - x) * (1 - x);
        }

        /** A layer at alpha a (just a save when opaque); undo with restoreToCount. */
        int layer(Canvas c, float a) {
            return a >= 1 ? c.save() : c.saveLayerAlpha(0, 0, 1920, 1080, Math.round(Math.max(0, a) * 255));
        }

        // ---- helpers, in the Arabic layout's coordinates; English mirrors them

        float X(float x) { return rtl ? x : 1920f - x; }

        /** 'R': the text's right edge at x in Arabic (its start); 'L': its left edge; 'C': centred. */
        void txt(Canvas c, String s, float x, float base, float size, Typeface tf, int color, char align) {
            if (s == null || s.isEmpty()) return;
            text.setTypeface(tf);
            text.setTextSize(size);
            text.setColor(color);
            text.setShader(null);
            Paint.Align a = align == 'C' ? Paint.Align.CENTER
                : (align == 'R') == rtl ? Paint.Align.RIGHT : Paint.Align.LEFT;
            text.setTextAlign(a);
            c.drawText(s, X(x), base, text);
        }

        float tw(String s, float size, Typeface tf) {
            text.setTypeface(tf);
            text.setTextSize(size);
            return text.measureText(s);
        }

        /** Wrapped text in a box from x (its start edge, Arabic coordinates) and width w. */
        float para(Canvas c, String s, float right, float top, float w, float size, Typeface tf, int color) {
            return para(c, s, right, top, w, size, tf, color, false);
        }

        float para(Canvas c, String s, float right, float top, float w, float size, Typeface tf, int color, boolean centre) {
            text.setTypeface(tf);
            text.setTextSize(size);
            text.setColor(color);
            text.setShader(null);
            text.setTextAlign(Paint.Align.LEFT);
            StaticLayout l = StaticLayout.Builder.obtain(s, 0, s.length(), text, (int) w)
                .setAlignment(centre ? Layout.Alignment.ALIGN_CENTER : Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(0, 1.15f).build();
            c.save();
            c.translate(rtl ? right - w : 1920f - right, top);
            l.draw(c);
            c.restore();
            return l.getHeight();
        }

        /** A window's hadith excerpt (Text "q.<id>", checked word for word) or null. */
        String quote(String id) {
            String q = t.day("q." + id);
            return q.startsWith("q.") ? null : q;
        }

        /** Its source, as «مسلم ٦١٢» / "Muslim 612", or null. */
        String source(String id) {
            String q = t.day("src." + id);
            return q.startsWith("src.") ? null : q;
        }

        /**
         * The evidence for a window: its hadith excerpt in the sacred style (Amiri, gold), word for word, and its source
         * under it. In a box of width w whose start edge is at right (Arabic coordinates); returns its bottom.
         */
        float evidence(Canvas c, String id, float right, float top, float w, float size, boolean centre) {
            String q = quote(id), src = source(id);
            if (q == null) return top;
            text.setTypeface(sacred);
            text.setTextSize(size);
            text.setColor(Tokens.GOLD_400);
            text.setShader(null);
            text.setTextAlign(Paint.Align.LEFT);
            // The excerpt is Arabic in both languages: read right to left, lined up with the column it sits in.
            Layout.Alignment al = centre ? Layout.Alignment.ALIGN_CENTER : rtl ? Layout.Alignment.ALIGN_NORMAL : Layout.Alignment.ALIGN_OPPOSITE;
            StaticLayout l = StaticLayout.Builder.obtain(q, 0, q.length(), text, (int) w)
                .setAlignment(al).setTextDirection(android.text.TextDirectionHeuristics.RTL).setLineSpacing(0, 1.3f).build();
            c.save();
            c.translate(rtl ? right - w : 1920f - right, top);
            l.draw(c);
            c.restore();
            float bottom = top + l.getHeight();
            if (src != null) txt(c, src, centre ? right - w / 2 : right, bottom + 30, 22, ui400, Tokens.MIST_400, centre ? 'C' : 'R');
            return bottom + 40;
        }

        /** A row's reason with its source after it. */
        String withSource(String why, String id) {
            String src = source(id);
            return src == null ? why : why + t.sep() + src;
        }

        /** Shapes are drawn in the Arabic coordinates and mirrored whole for English. */
        void mirror(Canvas c) {
            c.save();
            if (!rtl) c.scale(-1, 1, 960, 540);
        }

        void rect(Canvas c, float l, float tp, float r, float b, float rad, int color) {
            fill.setShader(null);
            fill.setColor(color);
            float lo = Math.min(l, r), hi = Math.max(l, r);
            c.drawRoundRect(new RectF(rtl ? lo : 1920f - hi, tp, rtl ? hi : 1920f - lo, b), rad, rad, fill);
        }

        void outline(Canvas c, float l, float tp, float r, float b, float rad, int color, float width, boolean dashed) {
            stroke.setShader(null);
            stroke.setColor(color);
            stroke.setStrokeWidth(width);
            stroke.setPathEffect(dashed ? dash : null);
            float x1 = rtl ? l : 1920f - r, x2 = rtl ? r : 1920f - l;
            c.drawRoundRect(new RectF(x1, tp, x2, b), rad, rad, stroke);
            stroke.setPathEffect(null);
        }

        void hatchRect(Canvas c, float l, float tp, float r, float b, float rad, boolean soft) {
            fill.setShader(soft ? hatchSoft : hatch);
            float x1 = rtl ? l : 1920f - r, x2 = rtl ? r : 1920f - l;
            c.drawRoundRect(new RectF(x1, tp, x2, b), rad, rad, fill);
            fill.setShader(null);
        }

        void line(Canvas c, float x1, float y1, float x2, float y2, int color, float width, boolean dashed) {
            stroke.setShader(null);
            stroke.setColor(color);
            stroke.setStrokeWidth(width);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setPathEffect(dashed ? new DashPathEffect(new float[] {4, 6}, 0) : null);
            c.drawLine(X(x1), y1, X(x2), y2, stroke);
            stroke.setPathEffect(null);
            stroke.setStrokeCap(Paint.Cap.BUTT);
        }

        /** A legend swatch with its right edge at x (Arabic coordinates), centred on y. */
        void swatch(Canvas c, int kind, float x, float y, float w, float h) {
            float l = x - w;
            if (kind == PRAYER) rect(c, l, y - h / 2, x, y + h / 2, 6, Tokens.LAPIS_700);
            else if (kind == NEED) {
                rect(c, l, y - h / 2, x, y + h / 2, 6, Tokens.LAPIS_800);
                outline(c, l, y - h / 2, x, y + h / 2, 6, Tokens.MIST_400, 2, true);
            } else if (kind == FREE) {
                rect(c, l, y - h / 2, x, y + h / 2, 6, Tokens.LAPIS_800_60);
                outline(c, l, y - h / 2, x, y + h / 2, 6, Tokens.LINE_SOFT, 2, false);
            } else if (kind == STRICT) hatchRect(c, l, y - h / 2, x, y + h / 2, 6, false);
            else if (kind == SOFT) {
                hatchRect(c, l, y - h / 2, x, y + h / 2, 6, true);
                outline(c, l, y - h / 2, x, y + h / 2, 6, (Tokens.MIST_400 & 0xFFFFFF) | 0x6B000000, 2, false);
            } else rect(c, x - 6, y - h / 2, x, y + h / 2, 2, Tokens.PLASTER_100);
        }

        int swKind(W w) { return w.isStrict() ? STRICT : w.kind; }

        Path path(Curve cv, double a, double b, float r) {
            Path p = new Path();
            int n = Math.max(2, (int) Math.ceil((b - a) / Math.max(0.5, (b - a) / 240)));
            for (int i = 0; i <= n; i++) {
                float[] q = cv.at(a + (b - a) * i / n, r);
                if (i == 0) p.moveTo(q[0], q[1]); else p.lineTo(q[0], q[1]);
            }
            return p;
        }

        void strokePath(Canvas c, Path p, float width, int color, Shader sh, boolean dashed) {
            stroke.setStrokeWidth(width);
            stroke.setColor(color);
            stroke.setShader(sh);
            stroke.setPathEffect(dashed ? dash : null);
            mirror(c);
            c.drawPath(p, stroke);
            c.restore();
            stroke.setShader(null);
            stroke.setPathEffect(null);
        }

        /** At night the current window's dim fill is close to its neighbours': a line along both its edges marks it. */
        void nightEdges(Canvas c, Curve cv, double a, double b, float R, float ring) {
            if (!Tokens.night) return;
            strokePath(c, path(cv, a, b, R + ring / 2 - 1.5f), 3, Tokens.PLASTER_100, null, false);
            strokePath(c, path(cv, a, b, R - ring / 2 + 1.5f), 3, Tokens.PLASTER_100, null, false);
        }

        /** The windows along a curve: fills, the focused one in gold, pins for the sun's times, the soft track. */
        void ring(Canvas c, Curve cv, float R, float ring, W focused) {
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            for (W w : main) {
                if (w.kind == STRICT) continue;
                double g = Math.max(0.6, (w.b - w.a) * 0.004);
                Path p = path(cv, w.a + g, w.b - g, R);
                if (w == focused && !w.isStrict()) {
                    strokePath(c, path(cv, w.a - 1, w.b + 1, R), ring + 22, Tokens.FOCUS_RING_COLOR, null, false);
                    strokePath(c, path(cv, w.a, w.b, R), ring + 14, Tokens.LAPIS_900, null, false);
                    strokePath(c, p, ring, Tokens.FOCUS_FILL, null, false);
                    continue;
                }
                int col = w == cur ? Tokens.CURRENT_FILL : w.kind == FREE ? Tokens.LAPIS_800_60 : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                strokePath(c, p, ring, col, null, false);
                if (w == cur) nightEdges(c, cv, w.a + g, w.b - g, R, ring);
                if (w.kind == NEED && w != cur) {
                    strokePath(c, path(cv, w.a + g, w.b - g, R + ring / 2 - 1), 2, Tokens.MIST_400, null, true);
                    strokePath(c, path(cv, w.a + g, w.b - g, R - ring / 2 + 1), 2, Tokens.MIST_400, null, true);
                }
                if (w.kind == FREE) {
                    strokePath(c, path(cv, w.a + g, w.b - g, R + ring / 2 - 1), 2, Tokens.LINE_SOFT, null, false);
                    strokePath(c, path(cv, w.a + g, w.b - g, R - ring / 2 + 1), 2, Tokens.LINE_SOFT, null, false);
                }
                if (w.a == nextStart) {
                    strokePath(c, path(cv, w.a + g, w.b - g, R + ring / 2 - 2), 4, Tokens.GOLD_400, null, false);
                    strokePath(c, path(cv, w.a + g, w.b - g, R - ring / 2 + 2), 4, Tokens.GOLD_400, null, false);
                }
            }
            for (W w : main) {
                if (!w.isStrict()) continue;
                Path p = path(cv, w.a, w.b, R);
                if (w == focused) {
                    strokePath(c, path(cv, w.a - 2, w.b + 2, R), ring + 48, Tokens.FOCUS_RING_COLOR, null, false);
                    strokePath(c, path(cv, w.a - 1, w.b + 1, R), ring + 40, Tokens.LAPIS_900, null, false);
                    strokePath(c, p, ring + 32, Tokens.FOCUS_FILL, null, false);
                } else {
                    strokePath(c, p, ring + 34, (Tokens.MIST_400 & 0xFFFFFF) | 0xF0000000, null, false);
                    strokePath(c, p, ring + 30, 0xFFFFFFFF, hatch, false);
                }
            }
            for (W w : wins) {
                if (w.kind != SOFT) continue;
                float r = R - ring / 2 - 22;
                strokePath(c, path(cv, w.a, w.b, r), 18, 0xFFFFFFFF, hatchSoft, false);
                int edge = (Tokens.MIST_400 & 0xFFFFFF) | 0x80000000;
                strokePath(c, path(cv, w.a, w.b, r - 9), 2, edge, null, false);
                strokePath(c, path(cv, w.a, w.b, r + 9), 2, edge, null, false);
            }
        }

        /** Now, as a plaster lamp riding the ring, ringed in the ground so it shows on any fill. */
        void nowDot(Canvas c, Curve cv, float R) {
            float[] q = cv.at(now, R);
            mirror(c);
            fill.setShader(null);
            fill.setColor(Tokens.LAPIS_900);
            c.drawCircle(q[0], q[1], 18, fill);
            fill.setColor(Tokens.PLASTER_100);
            c.drawCircle(q[0], q[1], 13, fill);
            c.restore();
        }

        /** A window's short name written along the ring's middle, upright, when the window is long enough for it. */
        void ringWord(Canvas c, Curve cv, W w, float R, String s, int color, Typeface tf) {
            text.setTypeface(tf);
            text.setTextSize(24);
            float need = text.measureText(s) + 36;
            int n = 48;
            float[] xs = new float[n + 1], ys = new float[n + 1];
            float len = 0;
            for (int i = 0; i <= n; i++) {
                float[] q = cv.at(w.a + (w.b - w.a) * i / n, R);
                xs[i] = X(q[0]);
                ys[i] = q[1];
                if (i > 0) len += (float) Math.hypot(xs[i] - xs[i - 1], ys[i] - ys[i - 1]);
            }
            if (len < need) return;
            // Written left to right on screen, so it stands upright over the top of the arc in both languages.
            boolean flip = xs[0] > xs[n];
            Path path = new Path();
            for (int i = 0; i <= n; i++) {
                int j = flip ? n - i : i;
                if (i == 0) path.moveTo(xs[j], ys[j]); else path.lineTo(xs[j], ys[j]);
            }
            text.setColor(color);
            text.setShader(null);
            text.setTextAlign(Paint.Align.CENTER);
            c.drawTextOnPath(s, path, 0, 8, text);
        }

        /** The forbidden time now or next, as one line centred on cx with its swatch at its start. */
        void restrictionLine(Canvas c, float cx, float base, char align) {
            Object[] r = restriction();
            String s = (String) r[1];
            float w = 40 + 14 + tw(s, 26, ui400), start = align == 'C' ? cx + w / 2 : cx;
            swatch(c, (Integer) r[0], start, base - 9, 40, 24);
            txt(c, s, start - 54, base, 26, ui400, Tokens.PLASTER_100, 'R');
        }

        /** A name above its time; anchor 'S' grows toward the end side from x, 'E' toward the start, 'C' centred. */
        void stacked(Canvas c, float x, float top, char anchor, String name, String time, boolean night, int color) {
            char al = anchor == 'C' ? 'C' : anchor == 'S' ? 'L' : 'R';
            if (night) txt(c, name, x, top + 26, 26, ui400, Tokens.MIST_400, al);
            else txt(c, name, x, top + 38, 38, displayBold, color, al);
            txt(c, time, x, top + 72, 26, ui400, color == Tokens.GOLD_400 ? color : Tokens.MIST_400, al);
        }

        /** Label boxes already placed on this frame, so close prayers (Maghrib and Isha in winter) never touch. */
        final List<RectF> placed = new ArrayList<>();

        RectF labelBox(float x, float top, char anchor, String name, String time, boolean night) {
            float w = Math.max(night ? tw(name, 26, ui400) : tw(name, 38, displayBold), tw(time, 26, ui400));
            float l = anchor == 'C' ? x - w / 2 : anchor == 'S' ? x : x - w;
            return new RectF(l - 22, top, l + w + 22, top + 78);
        }

        boolean free(RectF r) {
            for (RectF q : placed) if (RectF.intersects(q, r)) return false;
            return true;
        }

        /** The title and dates in the Arabic coordinates (they sit at the start side in both languages), padded. */
        RectF headBox() {
            float w = head != null && head.getWidth() > 0 ? head.getWidth() / Ui.px(1) : 720;
            float h = head != null && head.getHeight() > 0 ? head.getHeight() / Ui.px(1) : 120;
            return new RectF(1824 - w - 24, 0, 1920, 56 + h + 16);
        }

        /** No corner or edge of the box comes nearer the centre than r. */
        boolean clearOfRing(RectF b, float cx, float cy, float r) {
            float nx = Math.max(b.left, Math.min(cx, b.right)), ny = Math.max(b.top, Math.min(cy, b.bottom));
            return Math.hypot(nx - cx, ny - cy) >= r;
        }

        /** Inside the screen's safe edges and clear of the header and of everything placed so far. */
        boolean fits(RectF r) {
            return r.left >= 48 && r.right <= 1872 && r.top >= 40 && !RectF.intersects(r, headBox()) && free(r);
        }

        @Override
        protected void onDraw(Canvas c) {
            placed.clear();
            c.save();
            c.scale(Ui.px(1), Ui.px(1));
            if (look == BAND) band(c);
            else if (look == HALF) halfCircle(c);
            else turnLook(c);
            c.restore();
        }

        // ---------------------------------------------------------------- the day band

        void band(Canvas c) {
            final float L = 96, Wd = 1728, Y = 340, H = 112;
            final double span = fajrNext - fajr;
            java.util.function.DoubleUnaryOperator x = tt -> L + Wd - (tt - fajr) / span * Wd;
            W f = focus >= 0 ? main.get(focus) : null;
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            for (W w : main) {
                if (w.kind == STRICT) continue;
                float x1 = (float) x.applyAsDouble(w.b), x2 = (float) x.applyAsDouble(w.a);
                boolean foc = w == f && !w.isStrict();
                int col = foc ? Tokens.FOCUS_FILL : w == cur ? Tokens.CURRENT_FILL
                    : w.kind == FREE ? Tokens.LAPIS_800_60 : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                rect(c, x1 + 1.5f, Y, x2 - 1.5f, Y + H, 8, col);
                if (Tokens.night && w == cur && !foc) outline(c, x1 + 3, Y + 1.5f, x2 - 3, Y + H - 1.5f, 7, Tokens.PLASTER_100, 3, false);
                if (w.kind == NEED && !foc && w != cur) outline(c, x1 + 2.5f, Y + 1, x2 - 2.5f, Y + H - 1, 8, Tokens.MIST_400, 2, true);
                if (w.kind == FREE && !foc && w != cur) outline(c, x1 + 2.5f, Y + 1, x2 - 2.5f, Y + H - 1, 8, Tokens.LINE_SOFT, 2, false);
                if (w.a == nextStart && !foc) outline(c, x1 + 3, Y + 1.5f, x2 - 3, Y + H - 1.5f, 7, Tokens.GOLD_400, 3, false);
                if (foc) outline(c, x1 - 8.5f, Y - 10, x2 + 8.5f, Y + H + 10, 14, Tokens.FOCUS_RING_COLOR, 4, false);
            }
            for (W w : main) {
                if (!w.isStrict()) continue;
                float x1 = (float) x.applyAsDouble(w.b), x2 = Math.max((float) x.applyAsDouble(w.a), x1 + 12);
                if (w == f) {
                    rect(c, x1, Y - 14, x2, Y + H + 14, 4, Tokens.FOCUS_FILL);
                    outline(c, x1 - 8, Y - 22, x2 + 8, Y + H + 22, 8, Tokens.FOCUS_RING_COLOR, 4, false);
                } else {
                    hatchRect(c, x1, Y - 14, x2, Y + H + 14, 4, false);
                    outline(c, x1, Y - 14, x2, Y + H + 14, 4, (Tokens.MIST_400 & 0xFFFFFF) | 0xE6000000, 2, false);
                }
            }
            for (W w : wins) {
                if (w.kind != SOFT) continue;
                float x1 = (float) x.applyAsDouble(w.b), x2 = (float) x.applyAsDouble(w.a);
                hatchRect(c, x1 + 1.5f, Y + H + 18, x2 - 1.5f, Y + H + 40, 4, true);
                outline(c, x1 + 1.5f, Y + H + 18, x2 - 1.5f, Y + H + 40, 4, (Tokens.MIST_400 & 0xFFFFFF) | 0x6B000000, 2, false);
            }
            // Labels in rows above the band, each tied to its start by a tick. A label goes to the first free place:
            // its own row, the other row, a third row higher up; growing toward later times, then toward earlier.
            // Prayers are placed first, the night's marks after them.
            Object[][] marks = {
                {names[0], fajr, 0, 0}, {names[1], sunrise, 1, 0}, {names[2], dhuhr, 0, 0}, {names[3], asr, 1, 0},
                {names[4], maghrib, 0, 0}, {names[5], isha, 1, 0}, {names[0], fajrNext, 0, 2},
                {t.day("half"), half, 0, 1}, {t.day("lastThird"), lastThird, 1, 1},
            };
            // On short summer nights the evening crowds the band's end: the last Fajr and Isha take their places first,
            // and Maghrib, which has the free afternoon beside it, goes round them.
            // There a tick may pass close by a label, through the space kept around it but not its words.
            final float slack = half <= isha ? 10 : 0;
            if (half <= isha) {
                Object[] lastFajr = marks[6], mIsha = marks[5];
                marks[6] = marks[4];
                marks[5] = marks[3];
                marks[4] = marks[2];
                marks[3] = marks[1];
                marks[2] = marks[0];
                marks[1] = mIsha;
                marks[0] = lastFajr;
            }
            // Below the band (night marks only, their dashed ticks reach its lower edge), after the now pill and the
            // callouts have taken their places.
            final float[] rowTop = {212, 268, 156, Y + H + 52};
            List<RectF> ticks = new ArrayList<>();
            float nx = (float) x.applyAsDouble(now);
            boolean showNow = now >= fajr && now <= fajrNext;
            String nowS = t.day("nowAt", tm(now));
            float nowW = tw(nowS, 22, ui500) + 36, pc = Math.max(96 + nowW / 2, Math.min(1824 - nowW / 2, nx));
            if (showNow) {
                placed.add(new RectF(pc - nowW / 2 - 8, 492, pc + nowW / 2 + 8, 552));
                ticks.add(new RectF(nx - 5, Y + H, nx + 5, 500));
            }
            String[][] calls = {{"sunrise", "c.sunrise"}, {"zenith", "c.zenith"}, {"yellow", "c.yellow"}};
            for (String[] cl : calls) {
                W w = byId(cl[0]);
                float cx = (float) (x.applyAsDouble(w.a) + x.applyAsDouble(w.b)) / 2;
                float cw = Math.max(tw(t.day(cl[1]), 26, ui500), tw(range(w.a, w.b), 22, ui400));
                boolean end = cl[0].equals("sunrise") && cx > 1700;
                placed.add(end ? new RectF(1824 - cw - 12, 586, 1836, 660) : new RectF(cx - cw / 2 - 12, 586, cx + cw / 2 + 12, 660));
                ticks.add(new RectF(cx - 5, Y + H + 14, cx + 5, 580));
            }
            for (Object[] mk : marks) {
                String n = (String) mk[0];
                double tt = (Double) mk[1];
                int row = (Integer) mk[2], cls = (Integer) mk[3];
                float px = (float) x.applyAsDouble(tt);
                boolean night = cls == 1, next = tt == nextStart;
                if (night && tt <= isha) continue;   // short nights: not one of Isha's marks (compute)
                String time = tm(tt);
                float nw = night ? tw(n, 24, ui400) : tw(n, 36, displayBold), tmw = tw(time, 24, ui400), tot = nw + 12 + tmw;
                int[] rows = night ? new int[] {row, 1 - row, 3, 2} : new int[] {row, 1 - row, 2};
                boolean[] sides = cls == 2 ? new boolean[] {true, false} : new boolean[] {false, true};
                float top = rowTop[row], right = cls == 2 ? px + tot : px, bandTop = night ? Y + H : Y;
                RectF box = null, tick = null;
                boolean below = false;
                search:
                for (boolean earlier : sides) for (int r : rows) {
                    float tp = rowTop[r], rt = earlier ? px + tot : px;
                    RectF b = new RectF(rt - tot - 14, tp, rt + 14, tp + 46);
                    RectF k = r == 3 ? new RectF(px - 5, Y + H, px + 5, tp) : new RectF(px - 5, tp + 46, px + 5, bandTop);
                    boolean clear = fits(b);
                    for (RectF q : ticks) if (RectF.intersects(q, b)) clear = false;
                    for (RectF q : placed) if (RectF.intersects(q, k) && (k.right > q.left + slack && k.left < q.right - slack)) clear = false;
                    if (clear) { top = tp; right = rt; box = b; tick = k; below = r == 3; break search; }
                }
                // Last resort below the band: step past whatever holds the place, joined to the tick by an elbow.
                float elbow = -1;
                if (box == null && night) {
                    float tp = rowTop[3];
                    List<Float> tries = new ArrayList<>();
                    List<RectF> blocks = new ArrayList<>(placed);
                    blocks.addAll(ticks);
                    for (RectF q : blocks) if (q.top < tp + 46 && q.bottom > tp) { tries.add(q.left - 18); tries.add(q.right + 18 + tot); }
                    float best = Float.MAX_VALUE;
                    for (float rt : tries) {
                        RectF b = new RectF(rt - tot - 14, tp, rt + 14, tp + 46);
                        boolean clear = fits(b);
                        for (RectF q : ticks) if (RectF.intersects(q, b)) clear = false;
                        if (clear && Math.abs(b.centerX() - px) < best) {
                            best = Math.abs(b.centerX() - px);
                            top = tp; right = rt; box = b; tick = new RectF(b.centerX() - 5, Y + H, b.centerX() + 5, tp); below = true;
                            elbow = rt > px ? b.left + 10 : b.right - 10;
                        }
                    }
                }
                if (box == null) {
                    box = new RectF(right - tot - 14, top, right + 14, top + 46);
                    tick = new RectF(px - 5, top + 46, px + 5, bandTop);
                }
                placed.add(box);
                ticks.add(tick);
                int col = next ? Tokens.GOLD_400 : night ? Tokens.MIST_400 : Tokens.PLASTER_100;
                if (night) txt(c, n, right, top + 30, 24, ui400, col, 'R');
                else txt(c, n, right, top + 36, 36, displayBold, col, 'R');
                txt(c, time, right - nw - 12, top + 34, 24, ui400, next ? Tokens.GOLD_400 : Tokens.MIST_400, 'R');
                int lc = next ? Tokens.GOLD_400 : night ? (Tokens.MIST_400 & 0xFFFFFF) | 0x99000000 : Tokens.LINE_SOFT;
                if (elbow >= 0) {
                    // Along just under the band (over the now line, not through its pill), then down to the label.
                    line(c, px, Y + H, px, Y + H + 9, lc, 2, true);
                    line(c, px, Y + H + 9, elbow, Y + H + 9, lc, 2, true);
                    line(c, elbow, Y + H + 9, elbow, top + 4, lc, 2, true);
                } else if (below) line(c, px, Y + H, px, top + 4, lc, 2, true);
                else line(c, px, top + 46, px, bandTop, lc, 3, night);
            }
            // Now: a line across the band; the window names drawn over it below keep a clear ground of their own
            if (showNow) line(c, nx, Y - 22, nx, 500, Tokens.PLASTER_100, 4, false);
            for (W w : main) {
                if (w.kind == STRICT) continue;
                String s = t.day("s." + w.id);
                float x1 = (float) x.applyAsDouble(w.b), x2 = (float) x.applyAsDouble(w.a);
                if (s.startsWith("s.") || tw(s, 24, ui400) + 24 >= x2 - x1) continue;
                boolean foc = w == f && !w.isStrict();
                float cx = (x1 + x2) / 2, sw = tw(s, 24, foc || w == cur ? ui600 : ui400);
                if (showNow && Math.abs(nx - cx) < sw / 2 + 12) {
                    int ground = foc ? Tokens.FOCUS_FILL : w == cur ? Tokens.CURRENT_FILL : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                    if (w.kind == FREE && !foc && w != cur) {
                        rect(c, cx - sw / 2 - 10, Y + H / 2 - 20, cx + sw / 2 + 10, Y + H / 2 + 20, 8, Tokens.LAPIS_950);
                        ground = Tokens.LAPIS_800_60;
                    }
                    rect(c, cx - sw / 2 - 10, Y + H / 2 - 20, cx + sw / 2 + 10, Y + H / 2 + 20, 8, ground);
                }
                int ink = foc ? Tokens.FOCUS_TEXT : w == cur ? Tokens.CURRENT_TEXT : w.kind == NEED ? Tokens.MIST_400 : Tokens.PLASTER_100;
                txt(c, s, cx, Y + H / 2 + 9, 24, foc || w == cur ? ui600 : ui400, ink, 'C');
            }
            // Callouts for the three short windows
            for (String[] cl : calls) {
                W w = byId(cl[0]);
                float cx = (float) (x.applyAsDouble(w.a) + x.applyAsDouble(w.b)) / 2;
                line(c, cx, Y + H + 14, cx, 580, (Tokens.MIST_400 & 0xFFFFFF) | 0xB3000000, 2, false);
                boolean end = cl[0].equals("sunrise") && cx > 1700;
                txt(c, t.day(cl[1]), end ? 1824 : cx, 616, 26, ui500, Tokens.PLASTER_100, end ? 'R' : 'C');
                txt(c, range(w.a, w.b), end ? 1824 : cx, 650, 22, ui400, Tokens.MIST_400, end ? 'R' : 'C');
            }
            if (showNow) {
                rect(c, pc - nowW / 2, 500, pc + nowW / 2, 544, 22, Tokens.CURRENT_FILL);
                txt(c, nowS, pc, 530, 22, ui500, Tokens.CURRENT_TEXT, 'C');
            }
            // The window now (or the one picked) and, at the panel's end, the forbidden time now or next. The band labels
            // its windows and its callouts name the forbidden times, so no legend is needed.
            W p = f != null ? f : cur != null ? cur : main.get(0);
            rect(c, 96, 712, 1824, 944, 24, Tokens.LAPIS_800);
            txt(c, wname(p), 1776, 792, 52, displayBold, f != null && f != cur ? Tokens.GOLD_400 : Tokens.PLASTER_100, 'R');
            String r = range(p.a, p.b);
            txt(c, r, 1776, 846, 30, ui400, Tokens.PLASTER_100, 'R');
            if (p == cur) txt(c, t.day("left", dur(now, p.b)), 1776 - tw(r, 30, ui400) - 24, 846, 26, ui400, Tokens.MIST_400, 'R');
            txt(c, why(p), 1776, 894, 26, ui400, Tokens.MIST_400, 'R');
            if (f != null) evidence(c, p.id, 900, 742, 780, 28, false);
            else restrictionLine(c, 900, 846, 'R');
        }

        W byId(String id) {
            for (W w : wins) if (w.id.equals(id)) return w;
            return wins.get(0);
        }

        // ---------------------------------------------------------------- the day as a half circle

        void halfCircle(Canvas c) {
            final float CX = 960, BASE = 862, R = 520, RING = 64;
            final double span = fajrNext - fajr;
            Curve cv = (tt, r) -> {
                double ph = (tt - fajr) / span * Math.PI;
                return new float[] {(float) (CX + r * Math.cos(ph)), (float) (BASE - r * Math.sin(ph))};
            };
            W f = focus >= 0 ? main.get(focus) : null;
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            line(c, CX - R - 70, BASE + 4, CX + R + 70, BASE + 4, Tokens.LINE_SOFT, 2, false);
            ring(c, cv, R, RING, f);
            // The windows that need a word say it on the ring itself, so no legend is needed.
            for (W w : main) {
                if (w.kind != NEED && w.kind != FREE) continue;
                int ink = w == f ? Tokens.FOCUS_TEXT : w == cur ? Tokens.CURRENT_TEXT : w.kind == NEED ? Tokens.MIST_400 : Tokens.PLASTER_100;
                // The now dot keeps its place: the word takes the longer stretch of its window on either side of it.
                W at = w;
                if (w.has(now)) {
                    double pad = 30 * span / (Math.PI * R);
                    at = now - w.a > w.b - now ? new W(w.id, w.a, now - pad, w.kind, false) : new W(w.id, now + pad, w.b, w.kind, false);
                }
                ringWord(c, cv, at, R, t.day("s." + w.id), ink, w == f || w == cur ? ui600 : ui400);
            }
            nowDot(c, cv, R);
            // Each time gets a tick outside the ring and its label beside it. A label that would touch another, the
            // header or the ring slides along the arc (then a step further out) to the nearest free place, and a
            // leader joins it to its tick. Prayers first, then the night's marks.
            Object[][] marks = {
                {names[0], fajr, false}, {names[1], sunrise, false}, {names[2], dhuhr, false}, {names[3], asr, false},
                {names[4], maghrib, false}, {names[5], isha, false}, {names[0], fajrNext, false},
                {t.day("half"), half, true}, {t.day("lastThird"), lastThird, true},
            };
            final float edge = R + RING / 2f, base = edge + 36, perDeg = (float) (span / 180);
            final float[] shifts = {0, 3, -3, 6, -6, 9, -9, 12, -12, 16, -16, 20, -20, 25, -25};
            for (Object[] mk : marks) {
                String n = (String) mk[0];
                double tt = (Double) mk[1];
                boolean night = (Boolean) mk[2], next = tt == nextStart;
                if (night && tt <= isha) continue;   // short nights: not one of Isha's marks (compute)
                int col = next ? Tokens.GOLD_400 : Tokens.PLASTER_100;
                float[] t1 = cv.at(tt, edge + 18), t2 = cv.at(tt, edge + 30);
                // The two Fajrs sit at the ring's ends, which mark them already; a tick there lies on the baseline.
                if (tt != fajr && tt != fajrNext) line(c, t1[0], t1[1], t2[0], t2[1], next ? Tokens.GOLD_400 : Tokens.MIST_400, 4, false);
                RectF box = null, first = null;
                float bx = 0, by = 0, lift = 0;
                char anchor = 'C';
                search:
                for (int k = 0; k < 3; k++) for (float d : shifts) {
                    double ta = Math.max(fajr, Math.min(fajrNext, tt + d * perDeg));
                    double ph = (ta - fajr) / span * Math.PI, co = Math.cos(ph);
                    char an = Math.abs(co) < 0.2 ? 'C' : co > 0 ? 'S' : 'E';
                    float[] p = cv.at(ta, base + k * 40);
                    float y = Math.min(p[1] - (float) Math.sin(ph) * 62, BASE - 30) - 40;
                    RectF b = labelBox(p[0], y, an, n, tm(tt), night);
                    if (first == null) { first = b; bx = p[0]; by = y; anchor = an; }
                    if (fits(b) && clearOfRing(b, CX, BASE, edge + 10)) {
                        box = b; bx = p[0]; by = y; anchor = an;
                        lift = d == 0 && k == 0 ? 0 : 1;
                        break search;
                    }
                }
                if (box == null) box = first;
                placed.add(box);
                if (lift > 0) {
                    // The leader runs from the tick to the label's nearest edge, short of the text.
                    float lx = Math.max(box.left + 18, Math.min(box.right - 18, t2[0]));
                    float ly = Math.max(box.top + 6, Math.min(box.bottom - 6, t2[1]));
                    float dx = lx - t2[0], dy = ly - t2[1], len = (float) Math.hypot(dx, dy);
                    if (len > 12) {
                        float k2 = (len - 8) / len;
                        line(c, t2[0], t2[1], t2[0] + dx * k2, t2[1] + dy * k2,
                            next ? Tokens.GOLD_400 : (Tokens.MIST_400 & 0xFFFFFF) | 0xB3000000, 3, false);
                    }
                }
                stacked(c, bx, by, anchor, n, tm(tt), night, col);
            }
            // The middle says one thing big: at rest, the window now and how long it has left; with a window picked,
            // that window and why. Under it, one line for the forbidden time now or next.
            if (f == null) {
                W w = cur != null ? cur : main.get(0);
                txt(c, t.day("nowAt", tm(now)), CX, 470, 26, ui400, Tokens.MIST_400, 'C');
                txt(c, wname(w), CX, 548, 56, displayBold, Tokens.PLASTER_100, 'C');
                txt(c, countdown(w.b), CX, 676, 120, numbers, Tokens.PLASTER_100, 'C');
                txt(c, t.day("leftUntil", tm(w.b)), CX, 726, 28, ui400, Tokens.MIST_400, 'C');
                restrictionLine(c, CX, 806, 'C');
            } else {
                // A picked window: its name and times, why, and the hadith it rests on with its source.
                txt(c, range(f.a, f.b), CX, 470, 26, ui400, Tokens.MIST_400, 'C');
                txt(c, wname(f), CX, 548, 56, displayBold, Tokens.GOLD_400, 'C');
                float h = para(c, why(f), CX + 380, 572, 760, 26, ui400, Tokens.MIST_400, true);
                evidence(c, f.id, CX + 380, 572 + h + 22, 760, 30, true);
            }
        }

        // ---------------------------------------------------------------- one prayer at a time

        void turnLook(Canvas c) {
            float ms = turnMs;
            if (turnFrom >= 0 && turnFrom < pages.size() && turnFrom != page && ms < OLD_RING_MS) {
                // The page left behind fades where it is, under the new one; its labels don't push the new ones.
                placed.clear();
                turnPage(c, turnFrom, 1 - ms / OLD_RING_MS, Math.max(0, 1 - ms / OLD_WORDS_MS), 1, false, -1);
                placed.clear();
            }
            turnPage(c, page, 1, 1, ms >= SWEEP_MS ? 1 : easeOut(ms / SWEEP_MS), turnDir < 0, ms);
            tabs(c);
        }

        /** The wedge from the arc's centre that the new ring shows through: sweep 0..1 of the half turn. */
        Path wedge(float cx, float base, float sweep, boolean fromEnd) {
            Path w = new Path();
            float r = 1200;
            w.moveTo(cx, base);
            w.arcTo(new RectF(cx - r, base - r, cx + r, base + r), fromEnd ? -180 : 0, (fromEnd ? 180 : -180) * sweep, false);
            w.close();
            if (!rtl) {
                Matrix m = new Matrix();
                m.setScale(-1, 1, 960, 540);
                w.transform(m);
            }
            return w;
        }

        /**
         * One page: ring at ringA, words at wordA, the ring shown through a wedge of sweep (1 = all), and ms since
         * the turn for the names and rows coming in (below 0: all in).
         */
        void turnPage(Canvas c, int pageIndex, float ringA, float wordA, float sweep, boolean fromEnd, float ms) {
            final Page p = pages.get(pageIndex);
            final float CX = 960, BASE = 600, R = 372, RING = 72;
            Curve cv = (tt, r) -> {
                double ph = (tt - p.a) / (p.b - p.a) * Math.PI;
                return new float[] {(float) (CX + r * Math.cos(ph)), (float) (BASE - r * Math.sin(ph))};
            };
            boolean inNow = pageIndex == nowPage;
            int ringLayer = layer(c, ringA);
            line(c, CX - R - 90, BASE + 4, CX + R + 90, BASE + 4, Tokens.LINE_SOFT, 2, false);
            if (sweep < 1) c.clipPath(wedge(CX, BASE, sweep, fromEnd));
            double gap = (p.b - p.a) / 240.0;
            for (W w : p.segs) {
                double a = Math.max(w.a, p.a), b = Math.min(w.b, p.b);
                boolean cur = inNow && w.has(now);
                if (w.isStrict()) {
                    strokePath(c, path(cv, a, b, R), RING, (Tokens.MIST_400 & 0xFFFFFF) | 0xF0000000, null, false);
                    strokePath(c, path(cv, a, b, R), RING - 4, 0xFFFFFFFF, hatch, false);
                    if (w.kind == NEED) strokePath(c, path(cv, a + gap, b - gap, R + RING / 2 + 8), 3, Tokens.MIST_400, null, true);
                    continue;
                }
                int col = cur ? Tokens.CURRENT_FILL : w.kind == FREE ? Tokens.LAPIS_800_60 : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                strokePath(c, path(cv, a + gap, b - gap, R), RING, col, null, false);
                if (cur) nightEdges(c, cv, a + gap, b - gap, R, RING);
                if (w.kind == NEED && !cur) {
                    strokePath(c, path(cv, a + gap, b - gap, R + RING / 2 - 1), 2, Tokens.MIST_400, null, true);
                    strokePath(c, path(cv, a + gap, b - gap, R - RING / 2 + 1), 2, Tokens.MIST_400, null, true);
                }
                if (w.kind == FREE) {
                    strokePath(c, path(cv, a + gap, b - gap, R + RING / 2 - 1), 2, Tokens.LINE_SOFT, null, false);
                    strokePath(c, path(cv, a + gap, b - gap, R - RING / 2 + 1), 2, Tokens.LINE_SOFT, null, false);
                }
            }
            if (p.soft != null) {
                float r = R - RING / 2 - 24;
                int edge = (Tokens.MIST_400 & 0xFFFFFF) | 0x80000000;
                strokePath(c, path(cv, p.soft.a, p.soft.b, r), 20, 0xFFFFFFFF, hatchSoft, false);
                strokePath(c, path(cv, p.soft.a, p.soft.b, r - 10), 2, edge, null, false);
                strokePath(c, path(cv, p.soft.a, p.soft.b, r + 10), 2, edge, null, false);
            }
            for (int i = 0; i < p.marks.size(); i++) {
                double tt = p.marks.get(i)[0];
                float[] q1 = cv.at(tt, R - RING / 2), q2 = cv.at(tt, R + RING / 2f + 18);
                line(c, q1[0], q1[1], q2[0], q2[1], Tokens.PLASTER_100, 3, false);
            }
            if (inNow) nowDot(c, cv, R);
            c.restoreToCount(ringLayer);
            // Each mark crosses the ring; its label sits outside, sliding along the arc when the header or another
            // label is in the way, with a leader back to the mark.
            final float perDeg = (float) ((p.b - p.a) / 180), edge = R + RING / 2f;
            final float[] shifts = {0, 4, -4, 8, -8, 12, -12, 18, -18, 24, -24, 32, -32};
            for (int i = 0; i < p.marks.size(); i++) {
                double tt = p.marks.get(i)[0];
                float[] q2 = cv.at(tt, edge + 18);
                String mn = p.markNames.get(i), mt = tm(tt);
                float w = Math.max(tw(mn, 28, ui500), tw(mt, 26, ui400));
                RectF box = null, first = null;
                float lx = 0, ly = 0;
                char al = 'C';
                boolean moved = false;
                search:
                for (int k = 0; k < 3; k++) for (float d : shifts) {
                    double ta = Math.max(p.a, Math.min(p.b, tt + d * perDeg));
                    double ph = (ta - p.a) / (p.b - p.a) * Math.PI, co = Math.cos(ph);
                    char anchor = Math.abs(co) < 0.25 ? 'C' : co > 0 ? 'S' : 'E';
                    char a2 = anchor == 'C' ? 'C' : anchor == 'S' ? 'L' : 'R';
                    float[] ql = cv.at(ta, edge + 40 + k * 36);
                    float lift = (float) Math.sin(ph) * 24, top = ql[1] - 36 - lift;
                    float l = a2 == 'C' ? ql[0] - w / 2 : a2 == 'L' ? ql[0] : ql[0] - w;
                    RectF bb = new RectF(l - 16, top, l + w + 16, top + 70);
                    if (first == null) { first = bb; lx = ql[0]; ly = top; al = a2; }
                    if (fits(bb) && clearOfRing(bb, CX, BASE, edge + 8)) {
                        box = bb; lx = ql[0]; ly = top; al = a2; moved = d != 0 || k != 0;
                        break search;
                    }
                }
                if (box == null) box = first;
                placed.add(box);
                int markLayer = layer(c, wordA * markIn((tt - p.a) / (p.b - p.a), sweep, fromEnd));
                if (moved) {
                    float ex = Math.max(box.left + 18, Math.min(box.right - 18, q2[0]));
                    float ey = Math.max(box.top + 6, Math.min(box.bottom - 6, q2[1]));
                    float dx = ex - q2[0], dy = ey - q2[1], len = (float) Math.hypot(dx, dy);
                    if (len > 12) {
                        float k2 = (len - 8) / len;
                        line(c, q2[0], q2[1], q2[0] + dx * k2, q2[1] + dy * k2, (Tokens.MIST_400 & 0xFFFFFF) | 0xB3000000, 3, false);
                    }
                }
                txt(c, mn, lx, ly + 28, 28, ui500, Tokens.PLASTER_100, al);
                txt(c, mt, lx, ly + 60, 26, ui400, Tokens.MIST_400, al);
                c.restoreToCount(markLayer);
            }
            int startLayer = layer(c, wordA * markIn(0, sweep, fromEnd));
            String startName = pageIndex == 1 ? names[1] : p.name;
            txt(c, startName, CX + R, BASE + 50, 34, displayBold, Tokens.PLASTER_100, 'C');
            txt(c, tm(p.a), CX + R, BASE + 82, 26, ui400, Tokens.MIST_400, 'C');
            c.restoreToCount(startLayer);
            int endLayer = layer(c, wordA * markIn(1, sweep, fromEnd));
            txt(c, p.endName, CX - R, BASE + 50, 34, displayBold, Tokens.MIST_400, 'C');
            txt(c, tm(p.b), CX - R, BASE + 82, 26, ui400, Tokens.MIST_400, 'C');
            c.restoreToCount(endLayer);
            boolean next = pageIndex == nowPage + 1;
            // The period's name fills the arc but never touches it.
            float room = 2 * (R - RING / 2f) - 96;
            int middle = rise(c, wordA, ms, 0);
            if (inNow) {
                // The prayer now: its name, then the time its window has left, big, inside the arc.
                W cw = p.segs.get(0);
                for (W w : p.segs) if (w.has(now)) cw = w;
                float nameSize = Math.min(76, 76 * room / tw(p.name, 76, displayBold));
                txt(c, p.name, CX, 414, nameSize, displayBold, Tokens.PLASTER_100, 'C');
                txt(c, countdown(cw.b), CX, 526, 88, numbers, Tokens.PLASTER_100, 'C');
                txt(c, t.day("nowAt", tm(now)) + t.sep() + t.day("leftUntil", tm(cw.b)), CX, 570, 26, ui400, Tokens.MIST_400, 'C');
            } else {
                float nameSize = Math.min(96, 96 * room / tw(p.name, 96, displayBold));
                txt(c, p.name, CX, 470, nameSize, displayBold, next ? Tokens.GOLD_400 : Tokens.PLASTER_100, 'C');
                txt(c, range(p.a, p.b), CX, 522, 32, ui400, Tokens.PLASTER_100, 'C');
                String status = pageIndex < nowPage ? t.day("passed") : t.in(dur(now, p.a));
                txt(c, status, CX, 560, 26, ui400, Tokens.MIST_400, 'C');
            }
            c.restoreToCount(middle);
            // The period's windows
            List<Object[]> rows = new ArrayList<>();
            for (W w : p.segs) rows.add(new Object[] {swKind(w), segName(p, w), withSource(why(w), w.id), range(Math.max(w.a, p.a), Math.min(w.b, p.b)), inNow && w.has(now), w.id});
            if (p.soft != null) rows.add(new Object[] {SOFT, wname(p.soft), withSource(why(p.soft), p.soft.id), range(p.soft.a, p.soft.b), false, p.soft.id});
            if (p.extra != null) rows.add(new Object[] {FREE, p.extra[0], withSource(p.extra[1], "lastThird"), p.extra[2], false, "lastThird"});
            float yy = 716;
            if (rows.size() == 1) {
                // One window only: the arc already shows it and its times, so say why and give the hadith itself.
                Object[] r = rows.get(0);
                int one = rise(c, wordA, ms, 1);
                txt(c, why(p.segs.get(0)), CX, 744, 28, ui400, Tokens.PLASTER_100, 'C');
                evidence(c, (String) r[5], CX + 420, 770, 840, 30, true);
                c.restoreToCount(one);
                rows.clear();
            }
            int row = 0;
            for (Object[] r : rows) {
                int rowLayer = rise(c, wordA, ms, ++row);
                swatch(c, (Integer) r[0], 1660, yy + 31, 44, 26);
                // The window it is now, as its arc is drawn.
                if ((Boolean) r[4] && (Integer) r[0] == PRAYER) {
                    rect(c, 1616, yy + 18, 1660, yy + 44, 6, Tokens.CURRENT_FILL);
                    if (Tokens.night) outline(c, 1616, yy + 18, 1660, yy + 44, 6, Tokens.PLASTER_100, 2, false);
                }
                txt(c, (String) r[1], 1600, yy + 41, 28, ui500, Tokens.PLASTER_100, 'R');
                // The reason keeps clear of the times: smaller (to the 20px floor), then on two lines.
                String why = (String) r[2];
                float whyRoom = 1200 - 260 - tw((String) r[3], 26, ui400) - 40, sz = 24;
                while (sz > 20 && tw(why, sz, ui400) > whyRoom) sz -= 1;
                if (tw(why, sz, ui400) <= whyRoom) txt(c, why, 1200, yy + 40, sz, ui400, Tokens.MIST_400, 'R');
                else para(c, why, 1200, yy + 6, whyRoom, 20, ui400, Tokens.MIST_400);
                txt(c, (String) r[3], 260, yy + 40, 26, ui400, (Boolean) r[4] ? Tokens.PLASTER_100 : Tokens.MIST_400, 'L');
                line(c, 260, yy + 62, 1660, yy + 62, Tokens.night ? Tokens.LINE_SOFT : (Tokens.PLASTER_100 & 0xFFFFFF) | 0x14000000, 2, false);
                c.restoreToCount(rowLayer);
                yy += 62;
            }
        }

        /** How far a mark at f (0..1 along the page) has come in: it fades in as the sweep reaches it. */
        float markIn(double f, float sweep, boolean fromEnd) {
            if (sweep >= 1) return 1;
            double reach = fromEnd ? 1 - f : f;
            return Math.max(0, Math.min(1, (float) ((sweep - reach) / 0.1)));
        }

        /** Item i (0 the middle, then the rows) rising in: a layer moved up into place; undo with restoreToCount. */
        int rise(Canvas c, float wordA, float ms, int i) {
            float e = ms < 0 ? 1 : easeOut((ms - i * ROW_MS) / RISE_MS);
            int n = layer(c, wordA * e);
            c.translate(0, RISE_PX * (1 - e));
            return n;
        }

        void tabs(Canvas c) {
            // Tabs, one per prayer: the shown one in gold (it holds the remote), a dot on the current one
            float total = 0;
            float[] w = new float[pages.size()];
            for (int i = 0; i < pages.size(); i++) {
                w[i] = 48 + tw(pages.get(i).tab, 24, ui400) + (i == nowPage ? 20 : 0);
                total += w[i] + (i > 0 ? 12 : 0);
            }
            float right = 960 + total / 2;
            for (int i = 0; i < pages.size(); i++) {
                float l = right - w[i];
                boolean sel = i == page;
                if (sel) {
                    rect(c, l, 916, right, 968, 26, Tokens.FOCUS_FILL);
                    outline(c, l - 7, 909, right + 7, 975, 33, Tokens.FOCUS_RING_COLOR, 4, false);
                }
                float tx = right - 24;
                if (i == nowPage) {
                    mirror(c);
                    fill.setColor(sel ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
                    c.drawCircle(tx - 5, 942, 5, fill);
                    c.restore();
                    tx -= 20;
                }
                txt(c, pages.get(i).tab, tx, 950, 24, sel ? ui500 : ui400, sel ? Tokens.FOCUS_TEXT : Tokens.MIST_400, 'R');
                right = l - 12;
            }
        }

        String segName(Page p, W w) {
            if (w.id.equals("asr") || w.id.equals("isha")) return t.day("chosen");
            if (w.id.equals("ishaNeed")) return t.day("need");
            if (w.id.equals("yellow")) return t.day("needForbidden");
            return wname(w);
        }
    }
}
