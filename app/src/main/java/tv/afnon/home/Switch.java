package tv.afnon.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

/**
 * Settings' switch, in its rows and in a list of switches (Turn the TV on). On: gold track, lapis knob at the end.
 * Off: lapis-700 track, mist knob at the start. On a gold row the on track turns lapis so it still shows.
 */
final class Switch extends View {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private boolean on, focused;

    Switch(Context c, boolean on, boolean focused) {
        super(c);
        this.on = on;
        this.focused = focused;
    }

    /** A switch in a list (Turn the TV on) follows its item's value and focus without being rebuilt. */
    void set(boolean on, boolean focused) {
        if (on == this.on && focused == this.focused) return;
        this.on = on;
        this.focused = focused;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float w = getWidth(), h = getHeight(), r = h / 2;
        // On at rest is the current choice's fill, as a picked segment (plaster by day, dim at night): gold means focus,
        // so only the focused row's switch shows gold.
        p.setColor(on ? (focused ? Tokens.LAPIS_900 : Tokens.CURRENT_FILL) : Tokens.LAPIS_700);
        c.drawRoundRect(0, 0, w, h, r, r, p);
        // Off, and on at night, the track is nearly the row's own colour: an outline shows where the knob sits in it.
        if (!on || (Tokens.night && !focused)) {
            float line = Ui.px(2);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(line);
            p.setColor(focused ? Tokens.FOCUS_TEXT : Tokens.MIST_400);
            c.drawRoundRect(line / 2, line / 2, w - line / 2, h - line / 2, r - line / 2, r - line / 2, p);
            p.setStyle(Paint.Style.FILL);
        }
        float knob = h * 18 / 48, inset = h * 6 / 48;
        boolean atEnd = on;
        boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
        float cx = (atEnd != rtl) ? w - inset - knob : inset + knob;
        p.setColor(on ? (focused ? Tokens.GOLD_400 : Tokens.CURRENT_TEXT) : Tokens.MIST_400);
        c.drawCircle(cx, r, knob, p);
    }
}
