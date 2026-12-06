package tv.afnon.home;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * The day in detail, opened from Today's prayers: the prayer times with the five forbidden times, and the chosen
 * and necessity times of Asr (until the sun yellows) and Isha (until the middle of the night). Six looks, drawn on
 * one canvas: OK turns to the next look and remembers it; the arrows move between the windows (or the prayers, in
 * the last look); Back returns.
 *
 * The forbidden times by the sun are estimates set here: 15 minutes after sunrise, 10 before Dhuhr, 15 before
 * Maghrib. Sources: Muslim 831 (the three times by the sun), al-Bukhari 581 and Muslim 825–827 (after Fajr and Asr),
 * Muslim 612 (Asr until the sun yellows, Isha until the middle of the night).
 */
public class DayTimesActivity extends Screen {

    static final int BAND = 0, SUN = 1, LIST = 2, CIRCLE = 3, HALF = 4, TURN = 5, LOOKS = 6;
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

    /** A row of the list look: a prayer (big) or a window under it. */
    static final class Item {
        final int col;
        final boolean big;
        final int sw;
        final String name, time;
        final W w;
        final double a, b;

        Item(int col, boolean big, int sw, String name, String time, W w, double a, double b) {
            this.col = col; this.big = big; this.sw = sw; this.name = name; this.time = time; this.w = w;
            this.a = a; this.b = b;
        }
    }

    /** A page of the last look: one prayer's period. */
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
    final List<W> sunList = new ArrayList<>();
    final List<Item> items = new ArrayList<>();
    final List<Page> pages = new ArrayList<>();
    int focus = -1, page = -1, nowPage = 0;

    @Override
    void build() {
        look = Math.max(0, Math.min(LOOKS - 1, prefs().getInt("day_look", BAND)));
        newRoot();
        readClockFormat();
        compute(new Date());
        focus = -1;
        page = -1;
        defaults();

        float startX = 96;
        if (look == LIST) {
            buildArch(470, 24, 14, Tokens.MIST_400, 8);
            archCount.setGravity(Gravity.CENTER_HORIZONTAL);
            archCount.setPadding(0, 0, 0, 0);
            startX = Tokens.COURT_X;
        }
        view = new DayView(this);
        place(view, 0, 0, 1920, 1080);

        head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(displayBold, 64, Tokens.PLASTER_100);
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
        List<String> h = new ArrayList<>();
        h.add(t.day(look == SUN || look == LIST ? "hintMoveUD" : look == TURN ? "hintPrayer" : "hintMoveLR"));
        h.add(t.day("hintLook", t.day("look" + (look + 1) % LOOKS)));
        h.add(t.day("hintBack"));
        setHints(hints, h);

        setContentView(root);
        if (look == LIST) renderArch();
    }

    /** Focus starts on what is happening now. */
    private void defaults() {
        int cur = currentMain();
        W w = cur >= 0 ? main.get(cur) : null;
        if (look == SUN) focus = w == null ? 0 : sunList.indexOf(w);
        else if (look == LIST) {
            focus = 0;
            for (int i = 0; i < items.size(); i++) if (items.get(i).w == w && !items.get(i).big) { focus = i; break; }
        } else if (look == TURN) page = nowPage;
        else focus = Math.max(0, cur);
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
        lastThird = Math.round(maghrib + night * 2 / 3);

        names = t.prayerNames();
        if (back == 0 && day.friday) names[PrayerDay.DHUHR] = t.jumuah();

        wins.clear();
        W wFajr = new W("fajr", fajr, sunrise, PRAYER, false), wAfterFajr = new W("afterFajr", fajr, sunrise, SOFT, false),
            wSun = new W("sunrise", sunrise, sunriseEnd, STRICT, false), wDuha = new W("duha", sunriseEnd, zenith, FREE, false),
            wZen = new W("zenith", zenith, dhuhr, STRICT, false), wDhuhr = new W("dhuhr", dhuhr, asr, PRAYER, false),
            wAsr = new W("asr", asr, yellow, PRAYER, false), wAfterAsr = new W("afterAsr", asr, maghrib, SOFT, false),
            wYellow = new W("yellow", yellow, maghrib, NEED, true), wMaghrib = new W("maghrib", maghrib, isha, PRAYER, false),
            wIsha = new W("isha", isha, half, PRAYER, false), wNeed = new W("ishaNeed", half, fajrNext, NEED, false);
        W[] all = {wFajr, wAfterFajr, wSun, wDuha, wZen, wDhuhr, wAsr, wAfterAsr, wYellow, wMaghrib, wIsha, wNeed};
        for (W w : all) wins.add(w);
        main.clear();
        for (W w : all) if (w.kind != SOFT) main.add(w);
        sunList.clear();
        for (W w : all) sunList.add(w);

        nextStart = fajrNext;
        for (double s : new double[] {fajr, dhuhr, asr, maghrib, isha}) if (s > now) { nextStart = s; break; }

        // The list look
        items.clear();
        items.add(new Item(0, true, PRAYER, names[0], tm(fajr), wFajr, fajr, sunrise));
        items.add(new Item(0, false, SOFT, t.day("afterFajr"), t.day("until", tm(sunrise)), wAfterFajr, 0, 0));
        items.add(new Item(0, true, FREE, names[1], tm(sunrise), wSun, sunrise, dhuhr));
        items.add(new Item(0, false, STRICT, t.day("sunrise"), range(sunrise, sunriseEnd), wSun, 0, 0));
        items.add(new Item(0, false, FREE, t.day("s.duha"), range(sunriseEnd, zenith), wDuha, 0, 0));
        items.add(new Item(0, false, STRICT, t.day("zenith"), range(zenith, dhuhr), wZen, 0, 0));
        items.add(new Item(0, true, PRAYER, names[2], tm(dhuhr), wDhuhr, dhuhr, asr));
        items.add(new Item(0, false, PRAYER, t.day("dhuhr.why"), tm(asr), wDhuhr, 0, 0));
        items.add(new Item(1, true, PRAYER, names[3], tm(asr), wAsr, asr, maghrib));
        items.add(new Item(1, false, PRAYER, t.day("chosen"), range(asr, yellow), wAsr, 0, 0));
        items.add(new Item(1, false, SOFT, t.day("afterAsr"), t.day("until", tm(maghrib)), wAfterAsr, 0, 0));
        items.add(new Item(1, false, STRICT, t.day("needForbidden"), range(yellow, maghrib), wYellow, 0, 0));
        items.add(new Item(1, true, PRAYER, names[4], tm(maghrib), wMaghrib, maghrib, isha));
        items.add(new Item(1, true, PRAYER, names[5], tm(isha), wIsha, isha, fajrNext));
        items.add(new Item(1, false, PRAYER, t.day("chosen"), range(isha, half), wIsha, 0, 0));
        items.add(new Item(1, false, NEED, t.day("need"), range(half, fajrNext), wNeed, 0, 0));
        items.add(new Item(1, false, FREE, t.day("lastThird.row"), t.day("from", tm(lastThird)), null, 0, 0));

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
        p.marks.add(new double[] {half}); p.markNames.add(t.day("half"));
        p.marks.add(new double[] {lastThird}); p.markNames.add(t.day("lastThird"));
        p.segs.add(wIsha); p.segs.add(wNeed);
        p.extra = new String[] {t.day("lastThird.row"), t.day("lastThird.why"), t.day("from", tm(lastThird))};
        pages.add(p);
        nowPage = 0;
        for (int i = 0; i < pages.size(); i++) if (now >= pages.get(i).a && now < pages.get(i).b) nowPage = i;
    }

    private double m(Date d) {
        return (d.getTime() - midnight) / 60000.0;
    }

    String tm(double minutes) {
        return clock(t, new Date(midnight + Math.round(minutes * 60000)), h24, 1f).toString();
    }

    String range(double a, double b) {
        return (t.ar ? "‏" : "") + tm(a) + " – " + tm(b);
    }

    String dur(double from, double to) {
        long mm = Math.max(0, Math.round(to - from));
        long h = mm / 60;
        return t.d(h > 0 ? String.format(Locale.US, "%d:%02d", h, mm % 60) : mm + (t.ar ? " د" : " min"));
    }

    int currentMain() {
        for (int i = 0; i < main.size(); i++) if (main.get(i).has(now)) return i;
        return -1;
    }

    String wname(W w) { return t.day(w.id); }
    String why(W w) { return t.day(w.id + ".why"); }

    // ---------------------------------------------------------------- the list look's arch

    private void renderArch() {
        int cur = currentMain();
        if (cur < 0) return;
        W w = main.get(cur);
        String[] parts = wname(w).split(" · |، ");
        archLabel.setText(t.day("nowAt", tm(now)) + (parts.length > 1 ? t.sep() + parts[1] : ""));
        archName.setText(parts[0]);
        archCount.setText(dur(now, w.b));
        archSub.setText(t.day("until", tm(w.b)));
        int i = main.indexOf(w);
        W nx = i + 1 < main.size() ? main.get(i + 1) : null;
        archSub2.setText(nx != null && nx.isStrict() ? t.day("thenForbidden", tm(nx.b)) : "");
        arch.setState(ArchView.REST);
    }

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
        if (look == LIST) renderArch();
        if (view != null) view.invalidate();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean up = e.getAction() == KeyEvent.ACTION_UP;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (up) finish();
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            if (up) {
                prefs().edit().putInt("day_look", (look + 1) % LOOKS).apply();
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
        int step = 0;
        if (look == SUN || look == LIST) step = k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : k == KeyEvent.KEYCODE_DPAD_UP ? -1 : 0;
        else step = k == later ? 1 : k == earlier ? -1 : 0;
        if (step == 0) return true;
        if (look == TURN) {
            int np = page + step;
            if (np < 0 || np >= pages.size()) return true;
            page = np;
            view.turn(step);
        } else {
            int n = look == SUN ? sunList.size() : look == LIST ? items.size() : main.size();
            focus = Math.max(0, Math.min(n - 1, focus + step));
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
        float turnAngle = 0, turnAlpha = 1;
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

        void turn(int dir) {
            if (anim != null) anim.cancel();
            anim = ValueAnimator.ofFloat(1f, 0f);
            anim.setDuration(260);
            anim.addUpdateListener(a -> {
                float v = (float) a.getAnimatedValue();
                turnAngle = dir * 24f * v;
                turnAlpha = 1f - v;
                invalidate();
            });
            anim.start();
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
        void para(Canvas c, String s, float right, float top, float w, float size, Typeface tf, int color) {
            text.setTypeface(tf);
            text.setTextSize(size);
            text.setColor(color);
            text.setTextAlign(Paint.Align.LEFT);
            StaticLayout l = StaticLayout.Builder.obtain(s, 0, s.length(), text, (int) w)
                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setLineSpacing(0, 1.15f).build();
            c.save();
            c.translate(rtl ? right - w : 1920f - right, top);
            l.draw(c);
            c.restore();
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

        /** The windows along a curve: fills, the focused one in gold, pins for the sun's times, the soft track. */
        void ring(Canvas c, Curve cv, float R, float ring, W focused) {
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            for (W w : main) {
                if (w.kind == STRICT) continue;
                double g = Math.max(0.6, (w.b - w.a) * 0.004);
                Path p = path(cv, w.a + g, w.b - g, R);
                if (w == focused && !w.isStrict()) {
                    strokePath(c, path(cv, w.a - 1, w.b + 1, R), ring + 22, Tokens.PLASTER_100, null, false);
                    strokePath(c, path(cv, w.a, w.b, R), ring + 14, Tokens.LAPIS_900, null, false);
                    strokePath(c, p, ring, Tokens.GOLD_400, null, false);
                    continue;
                }
                int col = w == cur ? Tokens.CURRENT_FILL : w.kind == FREE ? Tokens.LAPIS_800_60 : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                strokePath(c, p, ring, col, null, false);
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
                    strokePath(c, path(cv, w.a - 2, w.b + 2, R), ring + 48, Tokens.PLASTER_100, null, false);
                    strokePath(c, path(cv, w.a - 1, w.b + 1, R), ring + 40, Tokens.LAPIS_900, null, false);
                    strokePath(c, p, ring + 32, Tokens.GOLD_400, null, false);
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

        /** The hand at now: plaster outside the ring, dark across it so it shows on any fill. */
        void hand(Canvas c, Curve cv, float R, float ring) {
            float[] a = cv.at(now, R - ring / 2 - 34), b = cv.at(now, R + ring / 2 + 16);
            float[] m1 = cv.at(now, R - ring / 2 + 3), m2 = cv.at(now, R + ring / 2 - 3);
            mirror(c);
            stroke.setShader(null);
            stroke.setStrokeCap(Paint.Cap.ROUND);
            stroke.setColor(Tokens.PLASTER_100);
            stroke.setStrokeWidth(6);
            c.drawLine(a[0], a[1], b[0], b[1], stroke);
            stroke.setStrokeCap(Paint.Cap.BUTT);
            stroke.setColor(Tokens.LAPIS_900);
            c.drawLine(m1[0], m1[1], m2[0], m2[1], stroke);
            fill.setColor(Tokens.PLASTER_100);
            c.drawCircle(a[0], a[1], 9, fill);
            c.restore();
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
            else if (look == SUN) sun(c);
            else if (look == LIST) list(c);
            else if (look == CIRCLE) circle(c);
            else if (look == HALF) halfCircle(c);
            else turnLook(c);
            c.restore();
        }

        // ---------------------------------------------------------------- A: the day band

        void band(Canvas c) {
            final float L = 96, Wd = 1728, Y = 340, H = 112;
            final double span = fajrNext - fajr;
            java.util.function.DoubleUnaryOperator x = tt -> L + Wd - (tt - fajr) / span * Wd;
            W f = main.get(focus);
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            for (W w : main) {
                if (w.kind == STRICT) continue;
                float x1 = (float) x.applyAsDouble(w.b), x2 = (float) x.applyAsDouble(w.a);
                boolean foc = w == f && !w.isStrict();
                int col = foc ? Tokens.GOLD_400 : w == cur ? Tokens.CURRENT_FILL
                    : w.kind == FREE ? Tokens.LAPIS_800_60 : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                rect(c, x1 + 1.5f, Y, x2 - 1.5f, Y + H, 8, col);
                if (w.kind == NEED && !foc && w != cur) outline(c, x1 + 2.5f, Y + 1, x2 - 2.5f, Y + H - 1, 8, Tokens.MIST_400, 2, true);
                if (w.kind == FREE && !foc && w != cur) outline(c, x1 + 2.5f, Y + 1, x2 - 2.5f, Y + H - 1, 8, Tokens.LINE_SOFT, 2, false);
                if (w.a == nextStart && !foc) outline(c, x1 + 3, Y + 1.5f, x2 - 3, Y + H - 1.5f, 7, Tokens.GOLD_400, 3, false);
                if (foc) outline(c, x1 - 8.5f, Y - 10, x2 + 8.5f, Y + H + 10, 14, Tokens.PLASTER_100, 4, false);
            }
            for (W w : main) {
                if (!w.isStrict()) continue;
                float x1 = (float) x.applyAsDouble(w.b), x2 = Math.max((float) x.applyAsDouble(w.a), x1 + 12);
                if (w == f) {
                    rect(c, x1, Y - 14, x2, Y + H + 14, 4, Tokens.GOLD_400);
                    outline(c, x1 - 8, Y - 22, x2 + 8, Y + H + 22, 8, Tokens.PLASTER_100, 4, false);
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
                    for (RectF q : placed) if (RectF.intersects(q, k)) clear = false;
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
                else line(c, px, top + 46, px, bandTop, lc, 2, night);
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
                    int ground = foc ? Tokens.GOLD_400 : w == cur ? Tokens.CURRENT_FILL : w.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                    if (w.kind == FREE && !foc && w != cur) {
                        rect(c, cx - sw / 2 - 10, Y + H / 2 - 20, cx + sw / 2 + 10, Y + H / 2 + 20, 8, Tokens.LAPIS_950);
                        ground = Tokens.LAPIS_800_60;
                    }
                    rect(c, cx - sw / 2 - 10, Y + H / 2 - 20, cx + sw / 2 + 10, Y + H / 2 + 20, 8, ground);
                }
                int ink = foc || w == cur ? Tokens.LAPIS_900 : w.kind == NEED ? Tokens.MIST_400 : Tokens.PLASTER_100;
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
                rect(c, pc - nowW / 2, 500, pc + nowW / 2, 544, 22, Tokens.PLASTER_100);
                txt(c, nowS, pc, 530, 22, ui500, Tokens.LAPIS_900, 'C');
            }
            // The focused window
            rect(c, 96, 712, 1824, 944, 24, Tokens.LAPIS_800);
            txt(c, wname(f), 1776, 792, 52, displayBold, Tokens.PLASTER_100, 'R');
            String r = range(f.a, f.b);
            txt(c, r, 1776, 846, 30, ui400, Tokens.PLASTER_100, 'R');
            if (f == cur) txt(c, t.day("left", dur(now, f.b)), 1776 - tw(r, 30, ui400) - 24, 846, 26, ui400, Tokens.MIST_400, 'R');
            txt(c, why(f), 1776, 894, 26, ui400, Tokens.MIST_400, 'R');
            int[][] leg = {{PRAYER, NEED}, {STRICT, SOFT}, {FREE, -1}};
            String[][] legN = {{"l.prayer", "l.need"}, {"l.strict", "l.soft"}, {"l.free", "l.now"}};
            for (int i = 0; i < 3; i++) for (int j = 0; j < 2; j++) {
                float xr = j == 0 ? 744 : 424, yy = 784 + i * 48;
                swatch(c, leg[i][j], xr, yy, leg[i][j] == -1 ? 6 : 44, 26);
                txt(c, t.day(legN[i][j]), xr - (leg[i][j] == -1 ? 6 : 44) - 14, yy + 8, 22, ui400, Tokens.PLASTER_100, 'R');
            }
        }

        W byId(String id) {
            for (W w : wins) if (w.id.equals(id)) return w;
            return wins.get(0);
        }

        // ---------------------------------------------------------------- B: the sun's path

        void sun(Canvas c) {
            final float CX = 680, RX = 380, H = 580, RD = 300, RN = 190;
            final double sunriseNext = sunrise + 1440;
            Curve cv = (tt, k) -> {
                if (tt >= sunrise && tt <= maghrib) {
                    double p = Math.PI * (tt - sunrise) / (maghrib - sunrise);
                    return new float[] {(float) (CX + (RX - k) * Math.cos(p)), (float) (H - (RD - k) * Math.sin(p))};
                }
                double u = tt < sunrise ? tt + 1440 : tt;
                double p = Math.PI * (u - maghrib) / (sunriseNext - maghrib);
                return new float[] {(float) (CX - (RX - k) * Math.cos(p)), (float) (H + (RN - k) * Math.sin(p))};
            };
            W f = sunList.get(focus);
            line(c, 200, H, 1160, H, Tokens.LINE_SOFT, 2, false);
            for (W w0 : wins) {
                // Fajr is drawn at dawn, so the night ends where the day begins.
                double a = w0.id.equals("fajr") || w0.id.equals("afterFajr") ? fajrNext : w0.a;
                double b = w0.id.equals("fajr") || w0.id.equals("afterFajr") ? sunriseNext : w0.b;
                if (w0.kind == SOFT) {
                    strokePath(c, path(cv, a, b, 46), 16, 0xFFFFFFFF, hatchSoft, false);
                    strokePath(c, path(cv, a, b, 38), 2, (Tokens.MIST_400 & 0xFFFFFF) | 0x6B000000, null, false);
                    continue;
                }
                if (w0.kind == STRICT) continue;
                Path p = path(cv, a + 1, b - 1, 0);
                if (w0 == f) {
                    strokePath(c, path(cv, a, b, 0), 48, Tokens.PLASTER_100, null, false);
                    strokePath(c, path(cv, a, b, 0), 40, Tokens.LAPIS_900, null, false);
                    strokePath(c, p, 34, Tokens.GOLD_400, null, false);
                    continue;
                }
                int col = w0.kind == FREE ? Tokens.LAPIS_800_60 : w0.kind == NEED ? Tokens.LAPIS_800 : Tokens.LAPIS_700;
                strokePath(c, p, 34, col, null, false);
                if (w0.kind == NEED) {
                    strokePath(c, path(cv, a + 1, b - 1, 17), 2, Tokens.MIST_400, null, true);
                    strokePath(c, path(cv, a + 1, b - 1, -17), 2, Tokens.MIST_400, null, true);
                }
                if (w0.a == nextStart) {
                    strokePath(c, path(cv, a + 1, b - 1, 16), 3, Tokens.GOLD_400, null, false);
                    strokePath(c, path(cv, a + 1, b - 1, -16), 3, Tokens.GOLD_400, null, false);
                }
            }
            for (W w : wins) {
                if (!w.isStrict()) continue;
                Path p = path(cv, w.a, w.b, 0);
                if (w == f) {
                    strokePath(c, p, 64, Tokens.PLASTER_100, null, false);
                    strokePath(c, p, 54, Tokens.GOLD_400, null, false);
                } else {
                    strokePath(c, p, 58, (Tokens.MIST_400 & 0xFFFFFF) | 0xE6000000, null, false);
                    strokePath(c, p, 54, 0xFFFFFFFF, hatch, false);
                }
            }
            // Labels pushed outward from the arc; at the horizon they sit beside it
            Object[][] labs = {
                {sunrise, names[1], 0f, true, false}, {dhuhr, names[2], 40f, false, false}, {asr, names[3], 58f, false, false},
                {maghrib, names[4], 0f, true, false}, {isha, names[5], 44f, false, false}, {half, t.day("half"), 34f, false, true},
                {lastThird, t.day("lastThird"), 34f, false, true}, {fajrNext, names[0], 44f, false, false},
            };
            for (Object[] lb : labs) {
                double tt = (Double) lb[0];
                String n = (String) lb[1];
                float out = (Float) lb[2];
                boolean beside = (Boolean) lb[3], night = (Boolean) lb[4], next = tt == nextStart;
                float[] p0 = cv.at(tt, 0), p1 = cv.at(tt, -out);
                int col = next ? Tokens.GOLD_400 : night ? Tokens.MIST_400 : Tokens.PLASTER_100;
                String time = tm(tt);
                float nw = night ? tw(n, 22, ui400) : tw(n, 34, displayBold), tot = nw + 10 + tw(time, 22, ui400);
                float x0, base;
                if (beside) {
                    x0 = p0[0] < CX ? p0[0] - 40 : p0[0] + 40 + tot;
                    base = p0[1] - 30;
                } else {
                    line(c, p0[0], p0[1], (p0[0] + p1[0]) / 2, (p0[1] + p1[1]) / 2, next ? Tokens.GOLD_400 : Tokens.LINE_SOFT, 2, false);
                    x0 = p1[0] >= CX ? p1[0] + tot : p1[0];
                    base = p1[1] + (p1[1] < H ? -20 : -6) + 30;
                }
                if (night) txt(c, n, x0, base, 22, ui400, col, 'R');
                else txt(c, n, x0, base, 34, displayBold, col, 'R');
                txt(c, time, x0 - nw - 10, base, 22, ui400, next ? Tokens.GOLD_400 : Tokens.MIST_400, 'R');
            }
            String[][] inl = {{"sunrise", "c.sunrise"}, {"zenith", "c.zenith"}, {"yellow", "c.yellow"}};
            for (String[] il : inl) {
                W w = byId(il[0]);
                float[] q = cv.at((w.a + w.b) / 2, 96);
                txt(c, t.day(il[1]), q[0], q[1] + 8, 22, ui500, w == f ? Tokens.GOLD_400 : Tokens.PLASTER_100, 'C');
            }
            // The sun, now
            float[] s = cv.at(now, 0);
            mirror(c);
            fill.setShader(null);
            fill.setColor(Tokens.LAPIS_900);
            c.drawCircle(s[0], s[1], 36, fill);
            fill.setColor(Tokens.PLASTER_100);
            c.drawCircle(s[0], s[1], 30, fill);
            c.restore();
            txt(c, wname(f), CX, 486, 44, displayBold, Tokens.PLASTER_100, 'C');
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            txt(c, range(f.a, f.b) + (f == cur ? t.sep() + t.day("left", dur(now, f.b)) : ""), CX, 530, 24, ui400, Tokens.MIST_400, 'C');
            // The list, in the day's order
            float top = 224;
            for (int i = 0; i < sunList.size(); i++) {
                W w = sunList.get(i);
                float y = top + i * 62;
                boolean foc = i == focus, isCur = w == cur;
                if (foc) {
                    rect(c, 1284, y, 1824, y + 58, 16, Tokens.GOLD_400);
                    outline(c, 1276, y - 8, 1832, y + 66, 22, Tokens.PLASTER_100, 4, false);
                } else if (isCur) rect(c, 1284, y, 1824, y + 58, 16, Tokens.CURRENT_FILL);
                int ink = foc || isCur ? Tokens.LAPIS_900 : w.a == nextStart && w.kind == PRAYER ? Tokens.GOLD_400 : Tokens.PLASTER_100;
                swatch(c, swKind(w), 1804, y + 29, 34, 22);
                txt(c, wname(w), 1754, y + 38, 24, foc || isCur ? ui600 : ui400, ink, 'R');
                txt(c, range(w.a, w.b), 1302, y + 37, 22, ui400, foc || isCur ? Tokens.LAPIS_900 : Tokens.MIST_400, 'L');
            }
            int[] lk = {PRAYER, NEED, STRICT, SOFT};
            String[] ln = {"l.prayer", "l.need", "l.strict", "l.soft"};
            float xr = 1120;
            for (int i = 0; i < 4; i++) {
                swatch(c, lk[i], xr, 920, 44, 26);
                String s2 = t.day(ln[i]);
                txt(c, s2, xr - 56, 928, 22, ui400, Tokens.PLASTER_100, 'R');
                xr -= 56 + tw(s2, 22, ui400) + 40;
            }
        }

        // ---------------------------------------------------------------- C: the list beside the arch

        void list(Canvas c) {
            float[] colRight = {1160, 616};
            float[] y = {262, 262};
            txt(c, t.day("g.day"), colRight[0], 244, 24, ui400, Tokens.MIST_400, 'R');
            txt(c, t.day("g.night"), colRight[1], 244, 24, ui400, Tokens.MIST_400, 'R');
            for (int i = 0; i < items.size(); i++) {
                Item it = items.get(i);
                float r = colRight[it.col], l = r - 520;
                boolean foc = i == focus;
                if (it.big) {
                    float top = y[it.col] + 14, bot = top + 80;
                    boolean cur = now >= it.a && now < it.b && it.sw != FREE, next = it.a == nextStart;
                    int fillC = foc ? Tokens.GOLD_400 : cur ? Tokens.CURRENT_FILL : it.sw == FREE ? Tokens.LAPIS_800_60 : Tokens.LAPIS_800;
                    rect(c, l, top, r, bot, 16, fillC);
                    if (foc) outline(c, l - 8, top - 8, r + 8, bot + 8, 22, Tokens.PLASTER_100, 4, false);
                    else if (next) outline(c, l + 1.5f, top + 1.5f, r - 1.5f, bot - 1.5f, 15, Tokens.GOLD_400, 3, false);
                    int ink = foc || cur ? Tokens.LAPIS_900 : next ? Tokens.GOLD_400 : it.sw == FREE ? Tokens.MIST_400 : Tokens.PLASTER_100;
                    txt(c, it.name, r - 20, top + 52, it.sw == FREE ? 30 : 34, displayBold, ink, 'R');
                    txt(c, it.time, l + 18, top + 50, 26, ui400, foc || cur ? Tokens.LAPIS_900 : Tokens.PLASTER_100, 'L');
                    y[it.col] = bot;
                } else {
                    float top = y[it.col], bot = top + 58, rr = r - 36;
                    line(c, rr + 18, top - 6, rr + 18, bot + 6, Tokens.LINE_SOFT, 2, false);
                    if (foc) {
                        rect(c, l, top + 2, rr, bot - 2, 16, Tokens.GOLD_400);
                        outline(c, l - 8, top - 6, rr + 8, bot + 6, 22, Tokens.PLASTER_100, 4, false);
                    }
                    swatch(c, it.sw, rr - 20, top + 29, 30, 20);
                    int ink = foc ? Tokens.LAPIS_900 : it.w == null ? Tokens.MIST_400 : Tokens.PLASTER_100;
                    txt(c, it.name, rr - 64, top + 38, 24, foc ? ui600 : ui400, ink, 'R');
                    txt(c, it.time, l + 16, top + 37, 22, ui400, foc ? Tokens.LAPIS_900 : Tokens.MIST_400, 'L');
                    y[it.col] = bot;
                }
            }
        }

        // ---------------------------------------------------------------- D: the day as a circle

        void circle(Canvas c) {
            final float CX = 590, CY = 572, R = 284, RING = 60;
            final double noon = (sunrise + maghrib) / 2;
            Curve cv = (tt, r) -> {
                double th = (noon - tt) / 1440 * 2 * Math.PI;
                return new float[] {(float) (CX + r * Math.sin(th)), (float) (CY - r * Math.cos(th))};
            };
            W f = main.get(focus);
            ring(c, cv, R, RING, f);
            hand(c, cv, R, RING);
            Object[][] marks = {
                {names[0], fajr, false}, {names[1], sunrise, false}, {names[2], dhuhr, false}, {names[3], asr, false},
                {names[4], maghrib, false}, {names[5], isha, false}, {t.day("half"), half, true}, {t.day("lastThird"), lastThird, true},
            };
            for (Object[] mk : marks) {
                double tt = (Double) mk[1];
                double s = Math.sin((noon - tt) / 1440 * 2 * Math.PI);
                float[] p = null;
                char anchor = 'C';
                float y = 0;
                RectF box = null;
                for (int k = 0; k < 4; k++) {
                    p = cv.at(tt, R + 70 + k * 44);
                    boolean top = p[1] < CY, mid = Math.abs(s) < 0.35;
                    anchor = mid && top ? 'C' : s > 0 ? 'S' : 'E';
                    y = p[1] + (mid ? (top ? -14 : 18) : 0) - 40;
                    box = labelBox(p[0], y, anchor, (String) mk[0], tm(tt), (Boolean) mk[2]);
                    if (free(box)) break;
                }
                placed.add(box);
                stacked(c, p[0], y, anchor, (String) mk[0], tm(tt), (Boolean) mk[2],
                    tt == nextStart ? Tokens.GOLD_400 : Tokens.PLASTER_100);
            }
            centre(c, f, CX, CY - 112, 60);
            // The side: the focused window, then today's forbidden times
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            rect(c, 1204, 216, 1824, 470, 24, Tokens.LAPIS_800);
            txt(c, wname(f), 1788, 290, 48, displayBold, Tokens.PLASTER_100, 'R');
            txt(c, range(f.a, f.b) + (f == cur ? t.sep() + t.day("left", dur(now, f.b)) : ""), 1788, 340, 28, ui400, Tokens.PLASTER_100, 'R');
            para(c, why(f), 1788, 362, 548, 26, ui400, Tokens.MIST_400);
            forbiddenRows(c, 1824, 620, 524);
            int[] lk = {PRAYER, NEED, STRICT, SOFT};
            String[] ln = {"l.prayer", "l.need", "l.strict", "l.soft"};
            for (int i = 0; i < 4; i++) {
                float xr = i % 2 == 0 ? 1824 : 1500, yy = 878 + (i / 2) * 44;
                swatch(c, lk[i], xr, yy, 44, 26);
                txt(c, t.day(ln[i]), xr - 58, yy + 8, 22, ui400, Tokens.PLASTER_100, 'R');
            }
        }

        /** Today's five forbidden times as rows, starting at y with the heading. */
        void forbiddenRows(Canvas c, float right, float w, float y) {
            txt(c, t.day("forbiddenToday"), right, y, 30, ui500, Tokens.PLASTER_100, 'R');
            Object[][] rows = {
                {SOFT, "f.afterFajr", t.day("until", tm(sunrise)), fajr, sunrise},
                {STRICT, "f.sunrise", range(sunrise, sunriseEnd), sunrise, sunriseEnd},
                {STRICT, "f.zenith", range(zenith, dhuhr), zenith, dhuhr},
                {SOFT, "f.afterAsr", t.day("until", tm(maghrib)), asr, maghrib},
                {STRICT, "f.yellow", range(yellow, maghrib), yellow, maghrib},
            };
            float yy = y + 20;
            for (Object[] r : rows) {
                boolean on = now >= (Double) r[3] && now < (Double) r[4];
                swatch(c, (Integer) r[0], right, yy + 29, 40, 24);
                txt(c, t.day((String) r[1]), right - 58, yy + 39, 28, on ? ui600 : ui400, Tokens.PLASTER_100, 'R');
                txt(c, (String) r[2], right - w, yy + 38, 26, ui400, on ? Tokens.PLASTER_100 : Tokens.MIST_400, 'L');
                line(c, right - w, yy + 58, right, yy + 58, (Tokens.PLASTER_100 & 0xFFFFFF) | 0x14000000, 2, false);
                yy += 58;
            }
        }

        /** The focused window's name, big, with its time under it. */
        void centre(Canvas c, W f, float cx, float top, float big) {
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            String[] parts = wname(f).split(" · |، ");
            txt(c, f == cur ? t.day("nowAt", tm(now)) : range(f.a, f.b), cx, top + 28, 26, ui400, Tokens.MIST_400, 'C');
            txt(c, parts[0], cx, top + 28 + big + 10, big, displayBold, f == cur ? Tokens.PLASTER_100 : Tokens.GOLD_400, 'C');
            if (parts.length > 1) txt(c, parts[1], cx, top + 28 + big + 56, 30, ui400, Tokens.PLASTER_100, 'C');
            if (f == cur) txt(c, t.day("left", dur(now, f.b)), cx, top + 28 + big + 100, 28, ui400, Tokens.MIST_400, 'C');
        }

        // ---------------------------------------------------------------- E: the day as a half circle

        void halfCircle(Canvas c) {
            final float CX = 960, BASE = 862, R = 520, RING = 64;
            final double span = fajrNext - fajr;
            Curve cv = (tt, r) -> {
                double ph = (tt - fajr) / span * Math.PI;
                return new float[] {(float) (CX + r * Math.cos(ph)), (float) (BASE - r * Math.sin(ph))};
            };
            W f = main.get(focus);
            line(c, CX - R - 70, BASE + 4, CX + R + 70, BASE + 4, Tokens.LINE_SOFT, 2, false);
            ring(c, cv, R, RING, f);
            hand(c, cv, R, RING);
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
                int col = next ? Tokens.GOLD_400 : Tokens.PLASTER_100;
                float[] t1 = cv.at(tt, edge + 18), t2 = cv.at(tt, edge + 30);
                // The two Fajrs sit at the ring's ends, which mark them already; a tick there lies on the baseline.
                if (tt != fajr && tt != fajrNext) line(c, t1[0], t1[1], t2[0], t2[1], next ? Tokens.GOLD_400 : Tokens.MIST_400, 3, false);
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
                            next ? Tokens.GOLD_400 : (Tokens.MIST_400 & 0xFFFFFF) | 0xB3000000, 2, false);
                    }
                }
                stacked(c, bx, by, anchor, n, tm(tt), night, col);
            }
            W cur = currentMain() >= 0 ? main.get(currentMain()) : null;
            txt(c, f == cur ? t.day("nowAt", tm(now)) : range(f.a, f.b), CX, 470, 26, ui400, Tokens.MIST_400, 'C');
            txt(c, wname(f), CX, 546, 64, displayBold, f == cur ? Tokens.PLASTER_100 : Tokens.GOLD_400, 'C');
            txt(c, f == cur ? t.day("left", dur(now, f.b)) + t.sep() + why(f) : why(f), CX, 600, 28, ui400, Tokens.MIST_400, 'C');
            // The five forbidden times as pills: 2, 2 and 1
            Object[][] chips = {
                {STRICT, t.day("c.sunrise"), range(sunrise, sunriseEnd), sunrise, sunriseEnd},
                {STRICT, t.day("c.zenith"), range(zenith, dhuhr), zenith, dhuhr},
                {STRICT, t.day("c.yellow"), range(yellow, maghrib), yellow, maghrib},
                {SOFT, t.day("f.afterFajr"), t.day("until", tm(sunrise)), fajr, sunrise},
                {SOFT, t.day("f.afterAsr"), t.day("until", tm(maghrib)), asr, maghrib},
            };
            int[][] rowsOf = {{0, 1}, {2, 3}, {4}};
            // The pills stay inside the ring (clear of the soft track along its inside): a row too wide for its
            // height steps the text down, to the twenty pixel floor at most.
            final float inner = R - RING / 2f - 44;
            float yy = 646;
            for (int[] row : rowsOf) {
                float room = (float) Math.sqrt(Math.max(0, inner * inner - (BASE - yy) * (BASE - yy))) * 2;
                float size = 24, total = 0, pad = 22;
                float[] w = new float[row.length];
                while (true) {
                    total = 0;
                    for (int i = 0; i < row.length; i++) {
                        Object[] ch = chips[row[i]];
                        w[i] = pad + 34 + 12 + tw((String) ch[1], size, ui500) + 12 + tw((String) ch[2], size, ui400) + pad;
                        total += w[i] + (i > 0 ? 16 : 0);
                    }
                    if (total <= room || size <= 20) break;
                    size -= 1;
                    pad = 18;
                }
                float right = CX + total / 2;
                for (int i = 0; i < row.length; i++) {
                    Object[] ch = chips[row[i]];
                    boolean on = now >= (Double) ch[3] && now < (Double) ch[4];
                    float l = right - w[i];
                    rect(c, l, yy, right, yy + 56, 28, Tokens.LAPIS_800);
                    if (on) outline(c, l + 1, yy + 1, right - 1, yy + 55, 27, Tokens.PLASTER_100, 2, false);
                    swatch(c, (Integer) ch[0], right - pad, yy + 28, 34, 22);
                    float nx = right - pad - 34 - 12;
                    txt(c, (String) ch[1], nx, yy + 37, size, ui500, Tokens.PLASTER_100, 'R');
                    txt(c, (String) ch[2], nx - tw((String) ch[1], size, ui500) - 12, yy + 37, size, ui400, Tokens.MIST_400, 'R');
                    right = l - 16;
                }
                yy += 70;
            }
            int[] lk = {PRAYER, NEED, STRICT, SOFT, -1};
            String[] ln = {"l.prayer", "l.need", "l.strict", "l.soft", "l.now"};
            float total = 0;
            for (int i = 0; i < 5; i++) total += (lk[i] == -1 ? 6 : 44) + 12 + tw(t.day(ln[i]), 22, ui400) + (i > 0 ? 36 : 0);
            float xr = CX + total / 2;
            for (int i = 0; i < 5; i++) {
                float sw = lk[i] == -1 ? 6 : 44;
                swatch(c, lk[i], xr, 920, sw, 26);
                String s = t.day(ln[i]);
                txt(c, s, xr - sw - 12, 928, 22, ui400, Tokens.PLASTER_100, 'R');
                xr -= sw + 12 + tw(s, 22, ui400) + 36;
            }
        }

        // ---------------------------------------------------------------- F: one prayer at a time

        void turnLook(Canvas c) {
            final Page p = pages.get(page);
            final float CX = 960, BASE = 600, R = 372, RING = 72;
            Curve cv = (tt, r) -> {
                double ph = (tt - p.a) / (p.b - p.a) * Math.PI;
                return new float[] {(float) (CX + r * Math.cos(ph)), (float) (BASE - r * Math.sin(ph))};
            };
            boolean inNow = page == nowPage;
            int pageIndex = page;
            c.save();
            c.rotate(rtl ? turnAngle : -turnAngle, rtl ? CX : 1920 - CX, BASE);
            int alpha = Math.round(turnAlpha * 255);
            c.saveLayerAlpha(0, 0, 1920, 1080, alpha);
            line(c, CX - R - 90, BASE + 4, CX + R + 90, BASE + 4, Tokens.LINE_SOFT, 2, false);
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
            // Each mark crosses the ring; its label sits outside, sliding along the arc when the header or another
            // label is in the way, with a leader back to the mark.
            final float perDeg = (float) ((p.b - p.a) / 180), edge = R + RING / 2f;
            final float[] shifts = {0, 4, -4, 8, -8, 12, -12, 18, -18, 24, -24, 32, -32};
            for (int i = 0; i < p.marks.size(); i++) {
                double tt = p.marks.get(i)[0];
                float[] q1 = cv.at(tt, R - RING / 2), q2 = cv.at(tt, edge + 18);
                line(c, q1[0], q1[1], q2[0], q2[1], Tokens.PLASTER_100, 3, false);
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
                if (moved) {
                    float ex = Math.max(box.left + 18, Math.min(box.right - 18, q2[0]));
                    float ey = Math.max(box.top + 6, Math.min(box.bottom - 6, q2[1]));
                    float dx = ex - q2[0], dy = ey - q2[1], len = (float) Math.hypot(dx, dy);
                    if (len > 12) {
                        float k2 = (len - 8) / len;
                        line(c, q2[0], q2[1], q2[0] + dx * k2, q2[1] + dy * k2, (Tokens.MIST_400 & 0xFFFFFF) | 0xB3000000, 2, false);
                    }
                }
                txt(c, mn, lx, ly + 28, 28, ui500, Tokens.PLASTER_100, al);
                txt(c, mt, lx, ly + 60, 26, ui400, Tokens.MIST_400, al);
            }
            String startName = pageIndex == 1 ? names[1] : p.name;
            txt(c, startName, CX + R, BASE + 50, 34, displayBold, Tokens.PLASTER_100, 'C');
            txt(c, tm(p.a), CX + R, BASE + 82, 26, ui400, Tokens.MIST_400, 'C');
            txt(c, p.endName, CX - R, BASE + 50, 34, displayBold, Tokens.MIST_400, 'C');
            txt(c, tm(p.b), CX - R, BASE + 82, 26, ui400, Tokens.MIST_400, 'C');
            if (inNow) hand(c, cv, R, RING);
            boolean next = pageIndex == nowPage + 1;
            // The period's name fills the arc but never touches it.
            float nameSize = Math.min(96, 96 * (2 * (R - RING / 2f) - 96) / tw(p.name, 96, displayBold));
            txt(c, p.name, CX, 470, nameSize, displayBold, next ? Tokens.GOLD_400 : Tokens.PLASTER_100, 'C');
            txt(c, range(p.a, p.b), CX, 522, 32, ui400, Tokens.PLASTER_100, 'C');
            String status;
            if (inNow) {
                W cw = p.segs.get(0);
                for (W w : p.segs) if (w.has(now)) cw = w;
                status = t.day("nowAt", tm(now)) + t.sep() + t.day("left", dur(now, cw.b));
            } else status = pageIndex < nowPage ? t.day("passed") : t.in(dur(now, p.a));
            txt(c, status, CX, 560, 26, ui400, inNow ? Tokens.PLASTER_100 : Tokens.MIST_400, 'C');
            // The period's windows
            List<Object[]> rows = new ArrayList<>();
            for (W w : p.segs) rows.add(new Object[] {swKind(w), segName(p, w), why(w), range(Math.max(w.a, p.a), Math.min(w.b, p.b)), inNow && w.has(now)});
            if (p.soft != null) rows.add(new Object[] {SOFT, wname(p.soft), why(p.soft), range(p.soft.a, p.soft.b), false});
            if (p.extra != null) rows.add(new Object[] {FREE, p.extra[0], p.extra[1], p.extra[2], false});
            float yy = 716;
            for (Object[] r : rows) {
                swatch(c, (Integer) r[0], 1660, yy + 31, 44, 26);
                txt(c, (String) r[1], 1600, yy + 41, 28, ui500, Tokens.PLASTER_100, 'R');
                txt(c, (String) r[2], 1200, yy + 40, 24, ui400, Tokens.MIST_400, 'R');
                txt(c, (String) r[3], 260, yy + 40, 26, ui400, (Boolean) r[4] ? Tokens.PLASTER_100 : Tokens.MIST_400, 'L');
                line(c, 260, yy + 62, 1660, yy + 62, (Tokens.PLASTER_100 & 0xFFFFFF) | 0x14000000, 2, false);
                yy += 62;
            }
            c.restore();
            c.restore();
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
                    rect(c, l, 916, right, 968, 26, Tokens.GOLD_400);
                    outline(c, l - 7, 909, right + 7, 975, 33, Tokens.PLASTER_100, 4, false);
                }
                float tx = right - 24;
                if (i == nowPage) {
                    mirror(c);
                    fill.setColor(sel ? Tokens.LAPIS_900 : Tokens.PLASTER_100);
                    c.drawCircle(tx - 5, 942, 5, fill);
                    c.restore();
                    tx -= 20;
                }
                txt(c, pages.get(i).tab, tx, 950, 24, sel ? ui500 : ui400, sel ? Tokens.LAPIS_900 : Tokens.MIST_400, 'R');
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
