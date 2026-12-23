package tv.afnon.home;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/** Scaling from design px (1920×1080) to screen px, plus the shared motion curve and background. */
final class Ui {
    private Ui() {}

    static float scale = 1f;
    /** The viewer's text size (Settings → Display, or the first-run setup): 1 as designed, up to TEXT_MAX. */
    static float textScale = 1f;
    static final int TEXT_MIN = 100, TEXT_MAX = 130;

    static void init(Context c) {
        scale = c.getResources().getDisplayMetrics().widthPixels / 1920f;
        int pct = Prefs.of(c).getInt("text_size", TEXT_MIN);
        textScale = Math.max(TEXT_MIN, Math.min(TEXT_MAX, pct)) / 100f;
    }

    static float px(float designPx) { return designPx * scale; }

    /**
     * A text size: design px on this screen, times the viewer's text size for reading text. Display text (60 design
     * px and up: the clock, the countdown, prayer names in the arch) is already read across the room and keeps its
     * size, so the boxes around it keep their room.
     */
    static float textPx(float designPx) { return designPx * scale * (designPx >= 60 ? 1f : textScale); }

    /** The text sizes offered (percent): normal, large, largest. 115 is the most every screen was checked at. */
    static final int[] TEXT_STEPS = {100, 108, 115};
    /** Screen sizes offered (inches; the last means that and larger). */
    static final int[] SCREENS = {32, 43, 50, 55, 65};

    /**
     * The text size for a screen of {@code inches} (16:9 diagonal) seen from {@code meters}: Afnon is drawn for 3 m
     * from a 55″ screen (about 4.4 screen heights); text looks smaller in proportion to distance ÷ screen height,
     * so a smaller screen or a farther seat gets a larger step. Never below normal.
     */
    /**
     * The screen's diagonal in inches as the TV reports it (panel pixels ÷ its dpi), or -1 when that can't be true.
     * Some TVs give their real panel (the TCL C06 says 46 dpi at 1280×720: 32″); many give a made-up dpi (160, 213,
     * 320) that would mean a 9–15″ TV, so anything outside 24–110″ is ignored and the viewer picks the size.
     */
    static int detectedInches(Context c) {
        try {
            android.util.DisplayMetrics m = new android.util.DisplayMetrics();
            ((android.view.WindowManager) c.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRealMetrics(m);
            if (m.xdpi <= 0 || m.ydpi <= 0) return -1;
            double d = Math.hypot(m.widthPixels / m.xdpi, m.heightPixels / m.ydpi);
            return d >= 24 && d <= 110 ? (int) Math.round(d) : -1;
        } catch (RuntimeException e) {
            return -1;
        }
    }

    /** The nearest of the offered sizes (the last means that and larger). */
    static int nearest(int[] offered, int v) {
        int best = offered[0];
        for (int o : offered) if (Math.abs(o - v) < Math.abs(best - v) || (o == offered[offered.length - 1] && v >= o)) best = o;
        return best;
    }

    static int suggestedText(int inches, int meters) {
        double height = inches * 0.0254 * 9 / Math.sqrt(16 * 16 + 9 * 9);
        double need = meters / height / 4.38;
        return need < 1.04 ? TEXT_STEPS[0] : need < 1.12 ? TEXT_STEPS[1] : TEXT_STEPS[2];
    }

    static int ipx(float designPx) { return Math.round(designPx * scale); }

    /** motion.easing-standard: cubic-bezier(0.2, 0.8, 0.2, 1). */
    static final Interpolator EASE = new PathInterpolator(0.2f, 0.8f, 0.2f, 1f);

    /**
     * The eight-point star lattice on the lapis ground: one 96px tile (two squares, one turned 45°, and four
     * spokes) in gold-400 at 7%, repeated. Drawn once into a bitmap, so it costs nothing per frame.
     */
    static Drawable starLattice(Context c) {
        int s = Math.max(1, ipx(96));
        Bitmap b = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(b);
        cv.drawColor(Tokens.LAPIS_900);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(px(1.5f));
        p.setColor(Tokens.PATTERN_LINE);
        float k = s / 96f;
        cv.drawRect(28 * k, 28 * k, 68 * k, 68 * k, p);
        cv.save();
        cv.rotate(45, 48 * k, 48 * k);
        cv.drawRect(28 * k, 28 * k, 68 * k, 68 * k, p);
        cv.restore();
        cv.drawLine(0, 48 * k, 20 * k, 48 * k, p);
        cv.drawLine(76 * k, 48 * k, 96 * k, 48 * k, p);
        cv.drawLine(48 * k, 0, 48 * k, 20 * k, p);
        cv.drawLine(48 * k, 76 * k, 48 * k, 96 * k, p);
        BitmapDrawable d = new BitmapDrawable(c.getResources(), b);
        d.setTileModeXY(Shader.TileMode.REPEAT, Shader.TileMode.REPEAT);
        return d;
    }
}
