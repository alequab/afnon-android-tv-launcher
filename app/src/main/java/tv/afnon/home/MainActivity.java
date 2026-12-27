package tv.afnon.home;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.icu.util.IslamicCalendar;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.text.style.RelativeSizeSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.Coordinates;
import com.batoulapps.adhan.Madhab;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Afnon Home: the mihrab arch on the start side, the courtyard (clock, prayer strip, apps) beside it. */
public class MainActivity extends Screen {

    // Focus nodes, in the order of design/FocusMap.dc.html. FAV is the favourites row as a whole: its tiles are
    // favTiles, one per favourite (four to six), all in view at once.
    // Section labels sit 10px above the design (478 / 722) so the focus ring and 1.06 scale never touch them.
    private static final int LABEL_ABOVE_FAV = 468, LABEL_ABOVE_MORE = 712;

    private static final int ARCH = 0, WIFI = 1, SETTINGS = 2, FAV = 3, M0 = 4, ALL = 9, RADIO = 10, NIGHT = 11, INPUTS = 12,
        LIVE = 13, PANEL = 14, FULL = 15, OTHER = 16, STOP = 17, FAST = 18, UPDATE = 19, NODES = 20;
    /**
     * The live panel (tcl-live only): the courtyard's whole width at 16:9, from just under the dates, over the prayer strip and
     * the favourites and More rows. PANEL_GAP is the room under the picture, and between the words and the buttons there.
     */
    private static final float PANEL_Y = 264, PANEL_W = Tokens.COURT_W, PANEL_H = Tokens.COURT_W * 9 / 16, PANEL_GAP = 24;

    private final View[] nodes = new View[NODES];
    private final TextView[] cellTag = new TextView[6], cellName = new TextView[6], cellTime = new TextView[6];
    private final View[] cell = new View[6];
    private final String[] nodeLabel = new String[NODES];

    private TextView clock, gdate, hdate, wifiName;
    /** Live, Radio and Wi-Fi: kept clear of the clock by fitHeader. */
    private LinearLayout headerPills;
    private LinearLayout hints;
    private PrayerDay day;
    private long lastMinute = -1;
    /**
     * The favourites row: its tiles and app names, and the last focused tile. Its size, four to six, drives the
     * tiles' width and every move into and out of the row.
     */
    private final List<FocusTile> favTiles = new ArrayList<>();
    private final List<String> favNames = new ArrayList<>();
    private int lastFav;
    private boolean archFocused;
    /** What Home was built with, so it rebuilds when All apps changes favourites or apps come and go. */
    private String builtApps = "";
    /**
     * The apps of the last build, with their names and icons: a night-mode switch rebuilds with them instead of
     * asking the package manager again, which is slow on this TV.
     */
    private List<String> favApps, moreApps;
    private int appCount;
    private final java.util.Map<String, Drawable> icons = new java.util.HashMap<>();
    private final java.util.Map<String, String> names = new java.util.HashMap<>();
    private boolean sameApps;
    /** The reminder card (design/Home.dc.html, mode "approach") and the prayer it is for. */
    private LinearLayout card;
    private FocusTile cardOk, cardDay;
    /** The card up is an update's, opened from its chip, not a prayer's reminder. */
    private boolean updateCard;
    /** What had the focus when the card came up: it goes back there. */
    private View cardFrom;
    private Date cardFor;
    /** The chips under the header's end: a coming fast (its banner again on OK) and a newer release of this fork. */
    private Icon fastChipIcon;
    private TextView fastChipText, updateChipText;
    /** Unread: gold outline and gold words until the chip is opened (not a fill: a gold fill means focus). */
    private boolean fastUnread, updateUnread;
    private Fasts.Due chipFast;
    /** The hints show Close while a fast's banner opened from its chip is up; put back when it goes. */
    private boolean pinnedHints;
    /** The radio's header pill and, while open, its card. */
    private Icon radioIcon, playIcon;
    private RadioBars pillBars, cardBars;
    private TextView radioLabel, cardTitle, cardStatus, playLabel;
    private LinearLayout radioCard;
    /** Dims Home behind the radio card. */
    private View radioScrim;
    /** The card's buttons from the start side: Play/Stop, Station, Screen off. */
    private FocusTile cardPlay, cardStation, cardDark;
    /** The Inputs side panel (design/Inputs.dc.html) while open, and its rows top to bottom. */
    private FrameLayout inputsPanel;
    private final List<FocusTile> inputRows = new ArrayList<>();
    private final Radio.Listener onRadio = state -> styleRadio();
    /**
     * Live from Makkah and Madinah (tcl-live only): the player, the header pill, its card while open, and the panel
     * (nodes[PANEL]) with the place and its state beside it while one is on.
     */
    private final Live.Listener onLive = state -> styleLive();
    private final Live live = Live.get(onLive);
    /** The picture is folded away to show the apps, its sound still on; the Live pill or Back opens it again. */
    private boolean folded;
    /** A reminder came up over the full screen, which comes back once the card has gone. */
    private boolean fullAfterCard;
    private Icon liveIcon;
    private TextView liveLabel, panelName, panelStatus, otherLabel;
    /** Under the panel's end corner: Full screen, the other mosque and Stop (nodes FULL, OTHER, STOP). */
    private LinearLayout panelSide, panelButtons;
    private View favLabel, moreLabel;
    /** The name under the focused icon-only header button. */
    private TextView iconName;
    /** The panel filling the screen (nodes[FULL] toggles it), where it sits otherwise, and the fading hint. */
    private boolean fullScreen;
    private ViewGroup.LayoutParams panelPlace;
    private TextView fullHint;
    /** Full screen's quality bar while it shows: its buttons, lowest first, and their picture heights. */
    private LinearLayout qualityBar;
    /** The bar's holder under the panel, and whether it was asked for in full screen (it goes back there after). */
    private FrameLayout qualityBox;
    private boolean qualityFromFull;
    private FocusTile[] qualityButtons;
    private int[] qualityHeights;
    /** Test only (--ez bar true): the quality bar once the video plays. */
    private boolean barWhenPlaying;
    /** Test only (shiftTo): how far Home's clock is moved. */
    private long shift;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        fresh = true;
        runTest(getIntent());
        sizeSetupOnce();
    }

    /**
     * First run (and the first run after the update that brought it): Settings opens once on the size rows, so the
     * text suits the screen and how far away the viewer sits. Afterwards it is in Settings → Display & language.
     */
    private void sizeSetupOnce() {
        if (Prefs.of(this).getBoolean("size_set", false)) return;
        android.content.SharedPreferences.Editor e = Prefs.of(this).edit().putBoolean("size_set", true);
        // Where the TV reports a believable size, the text size is already suggested for it at 3 m, so even Back
        // straight away leaves a sensible size; the distance can't be known and is asked.
        int d = Ui.detectedInches(this);
        if (d > 0 && !Prefs.of(this).contains("text_size")) e.putInt("text_size", Ui.suggestedText(Ui.nearest(Ui.SCREENS, d), 3));
        e.apply();
        startSafely(new Intent(this, SettingsActivity.class).putExtra(SettingsActivity.EXTRA_SIZE_SETUP, true));
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        // The Home key closes what was opened over Home, and ends a test's wrong clock.
        closeOverlays();
        testWrongClock = false;
        boolean changed = loadSettings(intent);
        if (changed) build();
        // Home key from anywhere: back to Home with focus on the arch (FocusMap: Home key). Posted, because the
        // window puts back its previously focused view when it regains focus after onNewIntent.
        root.post(() -> nodes[ARCH].requestFocus());
        runTest(intent);
    }

    /**
     * Checking reminders on the TV without waiting for a prayer: `--es test reminder` shows Home's card now, with
     * the spoken reminder if it is on; `banner`, `call`, `announce` and `standby` come from the remote buttons
     * service 8 s later, time enough to open another app. `wake` (with `--ei seconds N`, 120 by default) turns the
     * TV on for the coming prayer N seconds from now, after it has been put in standby (Wake.test). `inputs` presses
     * the Inputs button; `inputs-panel` opens Afnon's panel even where the TV has its own inputs screen.
     * `--es station <id>` (ids in Radio.STATIONS) picks a radio station as Settings does, before any test runs.
     * `--es live makkah|madinah|off` starts or stops the live panel as its card does; with `--ei quality 1080`
     * (360, 480…) it saves that quality first, as the quality bar does; `--ez full true` fills the screen, and
     * `--ez bar true` also opens the quality bar once the video plays.
     */
    private void runTest(Intent i) {
        // Source on a TV without its own inputs screen (RemoteKeys): Afnon's panel. After onNewIntent's focus post.
        if (i != null && i.getBooleanExtra(Inputs.EXTRA_PANEL, false)) {
            i.removeExtra(Inputs.EXTRA_PANEL);
            root.post(() -> showInputsPanel(Inputs.list(this)));
        }
        String station = i == null ? null : i.getStringExtra("station");
        if (station != null) {
            i.removeExtra("station");
            for (int k = 0; k < Radio.STATIONS.length; k++) if (Radio.STATIONS[k].id.equals(station)) Radio.switchTo(this, k);
        }
        String place = i == null ? null : i.getStringExtra("live");
        if (place != null) {
            int quality = i.getIntExtra("quality", 0);
            boolean bar = i.getBooleanExtra("bar", false), full = bar || i.getBooleanExtra("full", false);
            for (String x : new String[] {"live", "quality", "bar", "full"}) i.removeExtra(x);
            // Posted: it plays once Home is resumed (an intent pauses Home for a moment, and onPause stops it).
            root.post(() -> {
                if ("off".equals(place)) {
                    live.stop();
                    return;
                }
                if (quality > 0) Prefs.setLiveQuality(this, quality);
                startLive("madinah".equals(place) ? Live.MADINAH : Live.MAKKAH);
                if (full) enterFullScreen();
                barWhenPlaying = bar;
            });
        }
        String kind = i == null ? null : i.getStringExtra("test");
        if (kind == null) return;
        i.removeExtra("test");
        if ("reminder".equals(kind)) root.post(() -> {
            showReminder();
            if (Prefs.remindVoice(this)) Announce.before(this, day.nextIndex, day.friday);
        });
        else if ("clock".equals(kind)) { testWrongClock = true; render(true); }
        else if ("friday".equals(kind) || "ramadan".equals(kind) || "now".equals(kind) || kind.startsWith("at:")) shiftTo(kind);
        else if ("radio".equals(kind)) Radio.toggle(this);
        // One spoken line now, to hear a clip: --ei prayer 0..5 (Fajr..Isha); --ez end true for «أوشك…» (its time
        // is ending), --ez before true for «اقترب…»; else «حان الآن…».
        else if ("say".equals(kind)) {
            int prayer = i.getIntExtra("prayer", PrayerDay.FAJR);
            boolean friday = i.getBooleanExtra("friday", false);   // --ez friday true: as on a Friday (Jumu'ah)
            if (i.getBooleanExtra("end", false)) Announce.ending(this, prayer, friday);
            else if (i.getBooleanExtra("before", false)) Announce.before(this, prayer, friday);
            else Announce.now(this, prayer, friday);
        }
        else if ("wake".equals(kind)) Wake.test(this, i.getIntExtra("seconds", 120), i.getStringExtra("via"));
        else if ("inputs".equals(kind)) root.post(() -> { if (nodes[INPUTS] != null) nodes[INPUTS].performClick(); });
        else if ("inputs-panel".equals(kind)) root.post(() -> {
            List<Inputs.Source> sources = Inputs.list(this);
            if (!sources.isEmpty()) showInputsPanel(sources);
        });
        else if (RemoteKeys.watch != null) RemoteKeys.watch.test(kind, 8000);
    }

    /**
     * Test only: Home's clock jumps to the coming Friday at 10:30 (Jumu'ah next) or to 15 Ramadan at 16:30
     * (iftar next) and keeps ticking from there; "now" puts it back. Nothing else in Afnon is shifted.
     */
    private void shiftTo(String kind) {
        Calendar c = Calendar.getInstance();
        if ("friday".equals(kind)) {
            while (c.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) c.add(Calendar.DAY_OF_MONTH, 1);
            c.set(Calendar.HOUR_OF_DAY, 10);
            c.set(Calendar.MINUTE, 30);
        } else if ("ramadan".equals(kind)) {
            IslamicCalendar h = new IslamicCalendar();
            h.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
            if (h.get(IslamicCalendar.MONTH) > IslamicCalendar.RAMADAN) h.add(IslamicCalendar.YEAR, 1);
            h.set(IslamicCalendar.MONTH, IslamicCalendar.RAMADAN);
            h.set(IslamicCalendar.DAY_OF_MONTH, 15);
            c.setTime(h.getTime());
            c.set(Calendar.HOUR_OF_DAY, 16);
            c.set(Calendar.MINUTE, 30);
        }
        // "at:<epoch ms>": any moment, to see Home's fast note on the evening before a fast.
        else if (kind.startsWith("at:")) c.setTimeInMillis(Long.parseLong(kind.substring(3)));
        shift = "now".equals(kind) ? 0 : c.getTimeInMillis() - System.currentTimeMillis();
        AfnonDream.testShift = kind.startsWith("at:") ? shift : 0;
        lastMinute = -1;
        day = null;
    }

    private Date now() {
        return new Date(System.currentTimeMillis() + shift);
    }

    /** From onCreate to the first onResume. */
    private boolean fresh;

    @Override
    protected void onResume() {
        RemoteKeys.ensureOn(this);
        if (!builtApps.equals(appsKey())) build();
        // Built a moment ago (onCreate): everything on it is of this minute already.
        if (!fresh) {
            lastMinute = -1;
            updateWifi();
        }
        fresh = false;
        super.onResume();
        Reminders.home = this::showReminder;
        Radio.listen(onRadio);
        styleRadio();
    }

    @Override
    protected void onPause() {
        // Never left over another app.
        closePinnedFast();
        Reminders.home = null;
        Radio.unlisten(onRadio);
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        live.forget(onLive);
        super.onDestroy();
    }

    @Override
    void onTick() {
        render(false);
        // The prayer the card was about has arrived (the call takes over) or the card outlived its prayer.
        if (card != null && day != null && !day.nextTime.equals(cardFor)) dismissReminder();
    }

    // ---------------------------------------------------------------- layout

    @Override
    void build() {
        newRoot();
        card = null;   // a reminder card went with the old root
        tick.removeCallbacks(cardKeys);
        clockCard.clear();   // and the wrong clock's card, which render puts back on this one while it is needed
        clockButton = null;
        radioCard = null;
        nodes[PANEL] = null;   // and the live panel, put back at the end while it plays
        nodes[FULL] = null;
        nodes[OTHER] = null;
        nodes[STOP] = null;
        panelButtons = null;
        fullScreen = false;
        fullHint = null;
        // The package manager is slow on this TV; a palette switch keeps the apps (and icons) it already has.
        if (!sameApps || favApps == null) {
            favApps = Apps.slots(this, t);
            moreApps = Apps.more(this, t, 5);
            appCount = Apps.installed(this).size();
            builtApps = appsKey();
            icons.clear();
            names.clear();
        }
        sameApps = false;
        inputsPanel = null;
        buildArch(488, 26, 12, Tokens.GOLD_200, 8);

        nodes[ARCH] = archButton();

        // Courtyard: clock and dates, then Radio, Wi-Fi, Inputs, night mode and Settings at the end side.
        LinearLayout when = new LinearLayout(this);
        when.setOrientation(LinearLayout.VERTICAL);
        // 88px: with the Inputs button the header row holds the clock at its widest (12:58 م, ~313px), Live and Radio
        // with their words and the Wi-Fi icon, 28px apart (measured on the TCL; 96px left Radio no room for its word).
        clock = text(numbers, 88, Tokens.PLASTER_100);
        clock.setIncludeFontPadding(false);
        clock.setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        clock.setFontFeatureSettings("tnum");
        // Under the clock the Hijri date (with the city) first, then the Gregorian, smaller and in mist.
        hdate = text(ui400, 26, Tokens.PLASTER_100);
        gdate = text(ui400, 24, Tokens.MIST_400);
        when.addView(clock);
        // Its own width: in the row's (match_parent) a longer date set later (Ramadan's) wrapped at the old width.
        hdate.setSingleLine(true);
        when.addView(hdate, new LinearLayout.LayoutParams(-2, -2));
        // The Gregorian date's line also holds the coming fast's chip, after the date it is about (renderChips).
        float reach = FocusTile.REACH;
        LinearLayout dateLine = new LinearLayout(this);
        dateLine.setGravity(Gravity.CENTER_VERTICAL);
        dateLine.setClipChildren(false);
        dateLine.addView(gdate);
        nodes[FAST] = fastChip();
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-2, Ui.ipx(48 + 2 * reach));
        flp.setMarginStart(Ui.ipx(24 - reach));
        dateLine.addView(nodes[FAST], flp);
        when.addView(dateLine, new LinearLayout.LayoutParams(-2, -2));
        ((LinearLayout.LayoutParams) hdate.getLayoutParams()).topMargin = Ui.ipx(6);
        ((LinearLayout.LayoutParams) dateLine.getLayoutParams()).topMargin = Ui.ipx(6 - reach);
        lineHeight(clock, 1f);
        when.setClipChildren(false);
        place(when, Tokens.COURT_X, 56, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        // Live, Radio and Wi-Fi side by side, ending 20px before the Inputs button (or the night button, on a TV
        // without inputs); then the night button and Settings, 20px apart.
        nodes[LIVE] = livePill();
        nodes[INPUTS] = inputsButton();
        nodes[RADIO] = radioPill();
        nodes[WIFI] = wifiPill();
        LinearLayout pills = new LinearLayout(this);
        headerPills = pills;
        pills.setClipChildren(false);
        pills.addView(nodes[LIVE], new LinearLayout.LayoutParams(-2, Ui.ipx(72 + 2 * reach)));
        for (View pill : new View[] {nodes[RADIO], nodes[WIFI]}) {
            LinearLayout.LayoutParams plp2 = new LinearLayout.LayoutParams(-2, Ui.ipx(72 + 2 * reach));
            plp2.setMarginStart(Ui.ipx(20 - 2 * reach));
            pills.addView(pill, plp2);
        }
        FrameLayout.LayoutParams plp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        plp.setMarginEnd(Ui.ipx(1920 - (Tokens.COURT_X + Tokens.COURT_W) + (nodes[INPUTS] != null ? 3 : 2) * (72 + 20) - reach));
        plp.topMargin = Ui.ipx(56 - reach);
        root.addView(pills, plp);
        nodes[NIGHT] = nightButton();
        nodes[SETTINGS] = settingsButton();
        fitHeader();

        // Under the header's end, below Settings: a newer release of this fork, while there is one (renderChips).
        nodes[UPDATE] = updateChip();
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(-2, Ui.ipx(48 + 2 * reach), Gravity.TOP | Gravity.END);
        clp.setMarginEnd(Ui.ipx(1920 - (Tokens.COURT_X + Tokens.COURT_W) - reach));
        clp.topMargin = Ui.ipx(56 + 72 + 20 - reach);
        root.addView(nodes[UPDATE], clp);

        // The prayer strip: information only, never focusable.
        float cw = (Tokens.COURT_W - 5 * 12) / 6f;
        for (int i = 0; i < 6; i++) {
            LinearLayout v = new LinearLayout(this);
            v.setOrientation(LinearLayout.VERTICAL);
            v.setPadding(Ui.ipx(20), Ui.ipx(14), Ui.ipx(20), Ui.ipx(8));
            cellTag[i] = text(ui400, 20, Tokens.PLASTER_100);
            cellTag[i].setSingleLine(true);
            cellName[i] = text(ui400, 26, Tokens.PLASTER_100);
            cellTime[i] = text(ui400, 34, Tokens.PLASTER_100);
            cellTime[i].setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
            cellTime[i].setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            cellTime[i].setFontFeatureSettings("tnum");
            cellTime[i].setSingleLine(true);
            // The time's font padding would take the room the tag (Now / Next) needs above the name.
            cellTime[i].setIncludeFontPadding(false);
            // The tag (Now / Next) and the name read as one pair at the top; the time stands alone at the foot. An
            // empty tag still holds its line, so the six names stay level.
            v.addView(cellTag[i], new LinearLayout.LayoutParams(-1, -2));
            v.addView(cellName[i], new LinearLayout.LayoutParams(-1, -2));
            v.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
            v.addView(cellTime[i], new LinearLayout.LayoutParams(-1, -2));
            lineHeight(cellName[i], 1.1f);
            lineHeight(cellTime[i], 1.1f);
            v.setClipChildren(false);
            cell[i] = v;
            place(v, Tokens.COURT_X + i * (cw + 12), 290, cw, 146);
        }

        TextView fav = caps(text(ui400, 22, Tokens.MIST_400));
        fav.setText(t.fav());
        place(fav, Tokens.COURT_X, LABEL_ABOVE_FAV, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        favLabel = fav;
        buildFavourites();

        TextView more = caps(text(ui400, 22, Tokens.MIST_400));
        more.setText(t.more());
        place(more, Tokens.COURT_X, LABEL_ABOVE_MORE, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        moreLabel = more;
        float mw = (Tokens.COURT_W - 5 * 20) / 6f;
        for (int i = 0; i < 5; i++) {
            nodes[M0 + i] = moreTile(i < moreApps.size() ? moreApps.get(i) : null, M0 + i, Tokens.COURT_X + i * (mw + 20), 764, mw);
        }
        // All apps comes right after the last app in More, so the row has no empty tiles before it. With no apps in
        // More, its label would promise what isn't there: the label goes and All apps rises into its place.
        boolean noMore = moreApps.isEmpty();
        if (noMore) more.setVisibility(View.GONE);
        nodes[ALL] = allAppsTile(Tokens.COURT_X + Math.min(5, moreApps.size()) * (mw + 20), noMore ? LABEL_ABOVE_MORE : 764, mw);

        // The header's icon-only buttons (Inputs, Night, Settings) name themselves under the focused one.
        iconName = text(ui400, 22, Tokens.MIST_400);
        iconName.setGravity(Gravity.CENTER_HORIZONTAL);
        iconName.setSingleLine(true);
        iconName.setVisibility(View.INVISIBLE);
        placeEnd(iconName, 1920 - (Tokens.COURT_X + Tokens.COURT_W) - 104, 142, 280, ViewGroup.LayoutParams.WRAP_CONTENT);

        hints = new LinearLayout(this);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        place(hints, Tokens.COURT_X, 962, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        for (int i = 0; i < NODES; i++) {
            final int n = i;
            if (nodes[i] == null) continue;   // the live panel, made when it shows
            nodes[i].setOnFocusChangeListener((v, has) -> { if (has) onNodeFocused(n); else if (n == ARCH) setArchFocused(false); });
        }

        setContentView(root);
        lastMinute = -1;
        render(true);
        // A rebuild in front (night mode, language) gets no onResume to fill in the network's name.
        updateWifi();
        // The live video carries on through a rebuild in front (night mode): a new panel, the same player.
        styleLive();
        nodes[ARCH].requestFocus();
    }

    private View archButton() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(0, Tokens.GOLD_400_60, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        Icon compass = new Icon(this, Icon.COMPASS, 1.8f);
        TextView label = text(ui400, 26, Tokens.PLASTER_100);
        label.setText(t.today());
        row.addView(compass, new LinearLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(14));
        row.addView(label, lp);
        b.addView(row, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            label.setTextColor(c);
            compass.setColor(c);
        });
        b.setOnClickListener(v -> startActivity(new Intent(this, PrayerDayActivity.class)));
        nodeLabel[ARCH] = t.today();
        placeTile(b, 176, 904, 440, 72);
        return b;
    }

    private View wifiPill() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(22), 0, Ui.ipx(22), 0);
        Icon icon = new Icon(this, Icon.WIFI, 2f);
        wifiName = text(ui400, 24, Tokens.PLASTER_100);
        wifiName.setTextDirection(View.TEXT_DIRECTION_LTR);
        // The header row also holds the Live pill now: a long network name is cut short, clear of the clock.
        wifiName.setSingleLine(true);
        wifiName.setEllipsize(TextUtils.TruncateAt.END);
        wifiName.setMaxWidth(Ui.ipx(200));
        row.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(14));
        row.addView(wifiName, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            wifiName.setTextColor(c);
            icon.setColor(c);
        });
        b.setOnClickListener(v -> startSafely(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        nodeLabel[WIFI] = t.network();
        return b;
    }

    private View settingsButton() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        Icon gear = new Icon(this, Icon.GEAR, 1.8f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(34), Ui.ipx(34), Gravity.CENTER);
        b.addView(gear, lp);
        b.setContentDescription(t.settings());
        b.setLook(f -> gear.setColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> startSafely(new Intent(this, SettingsActivity.class)));
        nodeLabel[SETTINGS] = t.settings();
        placeEnd(b, 1920 - (Tokens.COURT_X + Tokens.COURT_W), 56, 72, 72);
        return b;
    }

    /**
     * Night mode, beside Settings: a full moon with a star while it is off, a sun while it is on. OK switches at
     * once: every colour comes from {@link Tokens}, so Home is built again in the new palette (with the apps it
     * already has) and focus stays here.
     */
    private View nightButton() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        Icon icon = new Icon(this, Tokens.night ? Icon.SUN : Icon.NIGHT, 1.8f);
        b.addView(icon, new FrameLayout.LayoutParams(Ui.ipx(34), Ui.ipx(34), Gravity.CENTER));
        String label = Tokens.night ? t.nightOff() : t.nightOn();
        b.setContentDescription(label);
        b.setLook(f -> icon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> {
            Prefs.setNight(this, !Tokens.night);
            loadSettings(null);
            // Back to day: the icons kept for the rebuild drop night mode's filter (each was mutated for it).
            if (!Tokens.night) for (Drawable d : icons.values()) if (d != null) d.setColorFilter(null);
            sameApps = true;
            build();
            nodes[NIGHT].requestFocus();
        });
        nodeLabel[NIGHT] = label;
        placeEnd(b, 1920 - (Tokens.COURT_X + Tokens.COURT_W) + 72 + 20, 56, 72, 72);
        return b;
    }

    /**
     * The round Inputs button before the night button, for remotes without a Source button. Opens what the Source button
     * opens, the TV's own inputs screen; where the firmware has none (the stock launcher gone, say), Afnon's panel
     * of the TV's sources. Null (no button) where it has neither.
     */
    private View inputsButton() {
        if (Inputs.list(this).isEmpty() && Inputs.screen(this) == null) return null;
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        Icon icon = new Icon(this, Icon.INPUT, 1.8f);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(34), Ui.ipx(34), Gravity.CENTER);
        b.addView(icon, lp);
        b.setContentDescription(t.inputs());
        b.setLook(f -> icon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> {
            Intent screen = Inputs.screen(this);
            if (screen != null) startSafely(screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            else showInputsPanel(Inputs.list(this));
        });
        nodeLabel[INPUTS] = t.inputs();
        placeEnd(b, 1920 - (Tokens.COURT_X + Tokens.COURT_W) + 2 * (72 + 20), 56, 72, 72);
        return b;
    }

    /**
     * The favourites row at the design's place (520): every favourite in view, four to six tiles sharing the
     * courtyard's width. Four are the design's 248 px tiles, exactly as before; five and six are narrower, with a
     * little less padding and smaller names so they still read. Icons only (Settings → Display) puts a large
     * icon in the middle of each; six leave little room round it, so there an icon
     * that fills its square is the tile, as tall as the row.
     */
    private void buildFavourites() {
        boolean iconsOnly = Prefs.favIconsOnly(this);
        int count = Math.max(Apps.FAVOURITE_SLOTS, Math.min(favApps.size(), Apps.FAVOURITES_MAX));
        float gap = Tokens.LAYOUT_GAP_FAVOURITES, h = Tokens.LAYOUT_TILE_FAVOURITE_HEIGHT;
        float w = (Tokens.COURT_W - (count - 1) * gap) / count;
        if (iconsOnly && count == Apps.FAVOURITES_MAX) {
            w = h;
            gap = (Tokens.COURT_W - count * w) / (count - 1);
        }
        favTiles.clear();
        favNames.clear();
        // Only a TV with fewer than four apps leaves a place empty: no tile there, rather than an empty box.
        for (int i = 0; i < Math.min(count, favApps.size()); i++) {
            String pkg = favApps.get(i);
            FocusTile b = favouriteTile(pkg, iconsOnly, count, w);
            placeTile(b, Tokens.COURT_X + i * (w + gap), 520, w, h);
            final int index = i;
            b.setOnFocusChangeListener((v, has) -> { if (has) onFavFocused(index); });
            favTiles.add(b);
            favNames.add(appName(pkg));
        }
        lastFav = 0;
    }

    private FocusTile favouriteTile(String pkg, boolean iconsOnly, int count, float w) {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_TILE);
        ImageView icon = new ImageView(this);
        if (!icons.containsKey(pkg)) {
            Drawable large = iconsOnly ? Apps.largeIcon(this, pkg) : null;
            icons.put(pkg, large != null ? large : Apps.icon(this, pkg));
        }
        Apps.showIcon(icon, icons.get(pkg));
        String name = appName(pkg);
        // TalkBack reads this in both modes; as icons only it is the tile's only name.
        b.setContentDescription(name);
        if (iconsOnly) {
            // The name moves to the hints; the icon takes the tile, or with six is the tile, with its corners. A round
            // or see-through icon keeps the tile behind it.
            boolean whole = count == Apps.FAVOURITES_MAX && Apps.fillsSquare(icons.get(pkg));
            float radius = Ui.px(whole ? Tokens.RADIUS_TILE : Tokens.RADIUS_CELL);
            if (whole) b.setRest(0, 0, 0);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View v, Outline o) {
                    o.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radius);
                }
            });
            icon.setClipToOutline(true);
            int size = whole ? -1 : Ui.ipx(112);
            b.addView(icon, new FrameLayout.LayoutParams(size, size, Gravity.CENTER));
        } else {
            // Four as in the design; five and six a step smaller each, so names keep most of their letters. The
            // icon is what an eye finds first from the sofa, the name under it (Arabic's dots need its room). Six have 15 at the
            // sides, not 16: on a 720p panel "Prime Video" and "Downloader" missed by half a pixel and ended in "…".
            int step = count - Apps.FAVOURITE_SLOTS, pad = step == 2 ? 15 : 24 - 4 * step;
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setPadding(Ui.ipx(pad), Ui.ipx(16), Ui.ipx(pad), Ui.ipx(14));
            float size = (Apps.isLatin(name) ? 28 : 30) - 2 * step;
            TextView label = text(ui500, size, Tokens.PLASTER_100);
            label.setText(name);
            atStart(label);
            fit(label, size, 20, Ui.px(w - 2 * pad));
            label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            col.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(60), Ui.ipx(60)));
            col.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
            col.addView(label, new LinearLayout.LayoutParams(-1, -2));
            b.addView(col, new FrameLayout.LayoutParams(-1, -1));
            b.setLook(f -> label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        }
        b.setOnClickListener(v -> Apps.launch(this, pkg));
        return b;
    }

    /** Focuses favourite i, kept within the row. */
    private void focusFav(int i) {
        if (favTiles.isEmpty()) return;
        favTiles.get(Math.max(0, Math.min(favTiles.size() - 1, i))).requestFocus();
    }

    private String appName(String pkg) {
        if (pkg == null) return "";
        if (!names.containsKey(pkg)) names.put(pkg, Apps.name(this, t, pkg));
        return names.get(pkg);
    }

    private View moreTile(String pkg, int node, float x, float y, float w) {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_CELL);
        String name = appName(pkg);
        TextView label = text(ui400, 22, Tokens.PLASTER_100);
        label.setText(name);
        label.setMaxLines(2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        // A single long word ("Downloader") shrinks to the floor rather than break in the middle.
        for (String word : name.split(" ")) while (label.getTextSize() > Ui.px(20) && label.getPaint().measureText(word) > Ui.px(w - 36) - 2)
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, Math.max(Ui.px(20), label.getTextSize() - Ui.px(0.5f)));
        label.setPadding(Ui.ipx(18), Ui.ipx(18), Ui.ipx(18), Ui.ipx(18));
        label.setGravity(Gravity.BOTTOM | Gravity.START);
        atStart(label);
        b.addView(label, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> { if (pkg != null) Apps.launch(this, pkg); });
        nodeLabel[node] = name;
        placeTile(b, x, y, w, 112);
        if (pkg == null) b.setVisibility(View.GONE);
        return b;
    }

    private View allAppsTile(float x, float y, float w) {
        // A tile like the apps beside it (a dashed box read as an empty slot): the grid icon and the count on top,
        // the name on one line under them.
        FocusTile b = new FocusTile(this, Tokens.RADIUS_CELL);
        FrameLayout box = new FrameLayout(this);
        box.setPadding(Ui.ipx(14), Ui.ipx(16), Ui.ipx(14), Ui.ipx(14));
        Icon grid = new Icon(this, Icon.GRID, 2f);
        grid.setColor(Tokens.PLASTER_100);
        box.addView(grid, new FrameLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30), Gravity.TOP | Gravity.START));
        TextView count = text(ui400, 22, Tokens.MIST_400);
        count.setText(t.d(String.valueOf(appCount)));
        box.addView(count, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END));
        TextView label = text(ui400, 20, Tokens.PLASTER_100);
        label.setText(t.allShort());
        // Larger text (Ui.textScale) would cut «كل التطبيقات», and "Semua aplikasi" is longer still: shrunk to fit.
        fit(label, 20, 18, Ui.px(w - 28));
        box.addView(label, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM | Gravity.START));
        b.addView(box, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> {
            int fg = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            label.setTextColor(fg);
            grid.setColor(fg);
            count.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.MIST_400);
        });
        b.setOnClickListener(v -> startActivity(new Intent(this, AllAppsActivity.class)));
        nodeLabel[ALL] = t.allTitle();
        placeTile(b, x, y, w, 112);
        return b;
    }

    // ---------------------------------------------------------------- live content

    /** Called every second. Recomputes the prayer day once a minute; the countdown changes every call. */
    /** Over Home while the TV's clock can't be right (Clock): what's wrong and the way to the TV's date and time. */
    private final List<View> clockCard = new ArrayList<>();
    /** Test only: `--es test clock` shows the card as if the clock were wrong, until Home is opened again. */
    private boolean testWrongClock;
    private FocusTile clockButton;

    private void showClockCard() {
        View ground = new View(this);
        ground.setBackgroundColor(Tokens.LAPIS_900);
        ground.setClickable(true);
        place(ground, 0, 0, 1920, 1080);
        clockCard.add(ground);
        TextView title = text(displayBold, 56, Tokens.PLASTER_100);
        title.setText(t.clockWrongTitle());
        title.setGravity(Gravity.CENTER_HORIZONTAL);
        title.setIncludeFontPadding(false);
        place(title, 360, 330, 1200, ViewGroup.LayoutParams.WRAP_CONTENT);
        clockCard.add(title);
        TextView body = text(ui400, 28, Tokens.MIST_400);
        body.setText(t.clockWrongBody());
        body.setGravity(Gravity.CENTER_HORIZONTAL);
        lineHeightPx(body, Ui.ipx(28 * 1.6f));
        place(body, 360, 450, 1200, ViewGroup.LayoutParams.WRAP_CONTENT);
        clockCard.add(body);
        FocusTile b = new FocusTile(this, 32);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        TextView label = text(ui500, 28, Tokens.PLASTER_100);
        label.setText(t.clockSet());
        label.setGravity(Gravity.CENTER);
        b.addView(label, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> {
            Intent i = new Intent(Settings.ACTION_DATE_SETTINGS);
            if (i.resolveActivity(getPackageManager()) == null) i = new Intent(Settings.ACTION_SETTINGS);
            startSafely(i);
        });
        placeTile(b, 960 - 240, 660, 480, 80);
        clockCard.add(b);
        clockButton = b;
        // After Home's own focus posts (onNewIntent puts it on the arch), or the arch would hold it under the card.
        root.post(b::requestFocus);
    }

    private void hideClockCard() {
        for (View v : clockCard) root.removeView(v);
        clockCard.clear();
        clockButton = null;
        if (nodes[ARCH] != null) nodes[ARCH].requestFocus();
    }

    private void render(boolean force) {
        // A clock before Afnon was installed is wrong (the TCL starts at 1 January after a power cut): no prayer
        // times from it, until the internet or the viewer sets it. Test clocks (shift) are never "wrong".
        boolean wrongClock = testWrongClock || (shift == 0 && Clock.wrong(this));
        if (wrongClock && clockCard.isEmpty()) showClockCard();
        else if (!wrongClock && !clockCard.isEmpty()) { hideClockCard(); force = true; }
        if (wrongClock) return;
        Date now = now();
        long minute = now.getTime() / 60000;
        if (force || minute != lastMinute || day == null) {
            lastMinute = minute;
            day = new PrayerDay(this, now);
            renderMinute(now);
        }
        if (secondsUntil(day.nextTime, now) == 0) {
            // The prayer time has arrived: move on to the next one at once.
            day = new PrayerDay(this, new Date(now.getTime() + 1000));
            renderMinute(now);
        }
        renderCountdown(day, now, archFocused, true);
        // The pinned banner's two minutes ran out: the hints go back to normal.
        if (pinnedHints && (RemoteKeys.watch == null || !RemoteKeys.watch.pinnedFast())) pinnedGone();
        // The update chip's percentage while it downloads.
        int st = Updates.state();
        if (st == Updates.DOWNLOADING || st == Updates.INSTALLING) renderChips(now);
    }

    private void renderMinute(Date now) {
        readClockFormat();
        clock.setText(displayTime(now, 0.4f));
        gdate.setText(gregorian(now));
        renderChips(now);
        hdate.setText(hijri(day) + t.sep() + t.city());

        String[] names = t.prayerNames();
        if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
        String nextTime = time(day.nextTime, 1f).toString();
        String label = t.nextPrayer(), name = names[day.nextIndex];
        // When the next prayer's adhan is off (all of them, or its own bell), the arch says so instead of
        // promising one: «4:53 ص · الأذان متوقف · قلقيلية».
        boolean adhanOn = Prefs.adhan(this) && Prefs.bell(this, day.nextIndex);
        String sub = (adhanOn ? t.adhanAt() + " " + nextTime : nextTime + t.sep() + t.bell(false)) + t.sep() + t.city();
        // Friday's Al-Kahf and the days to Ramadan, or the suhoor, share the arch's second line.
        String sub2 = dayNote(t, day, now, time(day.suhoorEnd, 1f));
        if (day.friday && day.nextIndex == PrayerDay.DHUHR) label = t.jumuahLabel();
        if (day.ramadan && day.nextIndex == PrayerDay.MAGHRIB) {
            label = t.iftarIn();
            name = t.iftar();
            sub = t.prayerNames()[PrayerDay.MAGHRIB] + " " + nextTime + t.sep() + t.city();
        }
        archLabel.setText(label);
        archName.setText(name);
        archSub.setText(t.d(sub));
        archSub2.setText(t.d(sub2));
        fit(archSub2, 24, 20, Ui.px(ARCH_INFO_W));
        archSub2.setVisibility(sub2.isEmpty() ? View.GONE : View.VISIBLE);
        tightArch = !sub2.isEmpty();

        // The times as large as the cells allow: Marcellus sits lower and lighter than the old Alexandria, so a fixed
        // 34px read small. The widest of the six, ص/م and all, sets one size for the strip (at most 44px).
        // Western digits in Marcellus, as Prayer day and the arch; Eastern digits keep Alexandria's own numerals (Amiri's
        // tall line would squeeze the tag and the name above them in a 146px cell).
        boolean eastern = t.ar && t.eastern;
        float room = Ui.px((Tokens.COURT_W - 5 * 12) / 6f - 40), timeSize = Ui.px(eastern ? 40 : 44);
        android.text.TextPaint tp = new android.text.TextPaint(cellTime[0].getPaint());
        tp.setTypeface(eastern ? ui600 : numbers);
        // More than one pass: as the digits shrink the ص/م keeps its own floor, so it takes a larger share.
        for (int pass = 0; pass < 4; pass++) for (int i = 0; i < 6; i++) {
            CharSequence s = eastern ? time(day.times[i], cellMarker(timeSize)) : displayTime(day.times[i], cellMarker(timeSize));
            tp.setTextSize(timeSize);
            float wNow = android.text.Layout.getDesiredWidth(s, tp);
            if (wNow > room) timeSize = Math.max(Ui.px(30), timeSize * room / wNow * 0.99f);
        }
        for (int i = 0; i < 6; i++) {
            String tag = i == day.nowIndex ? t.nowTag() : (i == day.nextIndex ? t.nextTag() : "");
            // After Isha the Fajr shown is tomorrow's; the Maghrib is always today's.
            boolean tomorrows = i == PrayerDay.FAJR && day.times[i].after(day.times[PrayerDay.MAGHRIB]);
            if (i == PrayerDay.FAJR && (tomorrows ? day.ramadanTomorrow : day.ramadanDay)) tag = t.suhoorTag();
            if (day.ramadanDay && i == PrayerDay.MAGHRIB) tag = t.iftarTag();
            boolean past = i != day.nextIndex && !day.times[i].after(now);
            int bg, fg, ring = 0;
            boolean bold;
            if (i == day.nowIndex) { bg = Tokens.CURRENT_FILL; fg = Tokens.CURRENT_TEXT; bold = true; }
            else if (i == day.nextIndex) { bg = 0; fg = Tokens.GOLD_400; ring = Tokens.GOLD_400; bold = true; }
            else if (past) { bg = Tokens.LAPIS_800_60; fg = Tokens.MIST_400; bold = false; }
            else { bg = Tokens.LAPIS_800; fg = Tokens.PLASTER_100; bold = false; }
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(Ui.px(Tokens.RADIUS_CELL));
            g.setColor(bg);
            if (ring != 0) g.setStroke(Ui.ipx(3), ring);
            cell[i].setBackground(g);
            cellTag[i].setText(tag);
            cellName[i].setText(names[i]);
            if (cellTime[i].getTextSize() != timeSize) {
                cellTime[i].setTextSize(TypedValue.COMPLEX_UNIT_PX, timeSize);
                lineHeight(cellTime[i], 1.1f);
            }
            // The times in the display numbers, as on Prayer day and in the arch (Marcellus with Western digits).
            cellTime[i].setText(eastern ? time(day.times[i], cellMarker(timeSize)) : displayTime(day.times[i], cellMarker(timeSize)));
            Typeface tf = bold ? ui600 : ui400;
            for (TextView v : new TextView[] {cellTag[i], cellName[i], cellTime[i]}) v.setTextColor(fg);
            cellTag[i].setTypeface(ui400);
            cellName[i].setTypeface(tf);
            cellTime[i].setTypeface(eastern ? tf : numbers);
            if (!t.ar) cellTag[i].setLetterSpacing(0.2f);
            fit(cellTag[i], 20, 18, room);
        }
    }

    /** ص/م (AM/PM) half the digits' size, never under the 20px floor, read from a sofa. */
    private float cellMarker(float timeSize) {
        return Math.max(0.5f, Ui.px(22) / timeSize);
    }

    /**
     * The pills (Live, Radio, Wi-Fi) never come within 28px of the clock at its widest (12:58 م, 23:58): they give up
     * their words one at a time (Wi-Fi's network name, Radio's, Live's), keeping their icons, until they fit. Run when Home is built and whenever a pill's words change.
     */
    private void fitHeader() {
        if (headerPills == null || clock == null || wifiName == null) return;
        android.text.TextPaint cp = new android.text.TextPaint(clock.getPaint());
        Calendar c = Calendar.getInstance();
        float widest = 0;
        for (int h : new int[] {0, 10, 12, 20, 23}) for (int m : new int[] {0, 8, 58}) {
            c.set(Calendar.HOUR_OF_DAY, h);
            c.set(Calendar.MINUTE, m);
            widest = Math.max(widest, android.text.Layout.getDesiredWidth(displayTime(c.getTime(), 0.4f), cp));
        }
        float buttons = (nodes[INPUTS] != null ? 3 : 2) * (72 + 20);
        float room = Ui.px(Tokens.COURT_W - buttons - 28) - widest;
        wifiName.setMaxWidth(Ui.ipx(200));
        wifiName.setVisibility(View.VISIBLE);
        if (radioLabel != null) radioLabel.setVisibility(View.VISIBLE);
        if (liveLabel != null) liveLabel.setVisibility(View.VISIBLE);
        // The network's name goes first (the Wi-Fi icon says enough), then Radio's word, then Live's.
        for (int step = 0; step < 3 && pillsWidth() > room; step++) {
            if (step == 0) wifiName.setVisibility(View.GONE);
            else if (step == 1 && radioLabel != null) radioLabel.setVisibility(View.GONE);
            else if (step == 2 && liveLabel != null) liveLabel.setVisibility(View.GONE);
        }
    }

    private float pillsWidth() {
        headerPills.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        return headerPills.getMeasuredWidth() - 2 * Ui.px(FocusTile.REACH);
    }

    private void updateWifi() {
        if (wifiName == null) return;
        String ssid = ssid();
        String was = wifiName.getText().toString();
        wifiName.setText(ssid == null ? "Wi-Fi" : ssid);
        if (!was.contentEquals(wifiName.getText())) fitHeader();
    }

    // ---------------------------------------------------------------- chips

    /** A chip: icon and words in a pill, as the header's; unread ones (styleChip) in gold. */
    private FocusTile chip(Icon icon, TextView label, java.util.function.BooleanSupplier unread) {
        FocusTile b = new FocusTile(this, 24);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(22), 0, Ui.ipx(26), 0);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(12));
        label.setSingleLine(true);
        row.addView(label, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            label.setTextColor(f ? Tokens.FOCUS_TEXT : unread.getAsBoolean() ? Tokens.GOLD_400 : Tokens.PLASTER_100);
            icon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        });
        b.setVisibility(View.GONE);
        return b;
    }

    /**
     * The coming fast («غدًا الاثنين: ثاني الأيام البيض»): OK shows its full banner again, until OK or Back closes
     * it (dispatchKeyEvent), Home is pressed or Home goes behind another app.
     */
    private View fastChip() {
        fastChipIcon = new Icon(this, Icon.MOON, 1.8f);
        fastChipText = text(ui400, 24, Tokens.PLASTER_100);
        FocusTile b = chip(fastChipIcon, fastChipText, () -> fastUnread);
        b.setContentDescription(t.fastChip());
        b.setOnClickListener(v -> {
            if (chipFast == null || RemoteKeys.watch == null) return;
            Prefs.of(this).edit().putString("fast_opened", chipFast.key).apply();
            fastUnread = false;
            styleChip(FAST, false);
            RemoteKeys.watch.showFast(t, chipFast, true, false);
            showPicture(false);
            pinnedHints = true;
            List<String> h = new ArrayList<>();
            h.add(t.hintOkClose());
            h.add(t.hintClose());
            setHints(hints, h);
        });
        nodeLabel[FAST] = t.fastChip();
        return b;
    }

    /** A newer release of this fork («تحديث 0.9.0.2»): OK opens a card with what's new, Update now and Later. */
    private View updateChip() {
        Icon icon = new Icon(this, Icon.STAR, 1.8f);
        updateChipText = text(ui400, 24, Tokens.PLASTER_100);
        FocusTile b = chip(icon, updateChipText, () -> updateUnread);
        b.setContentDescription(t.updateRow());
        b.setOnClickListener(v -> showUpdateCard());
        nodeLabel[UPDATE] = t.updateRow();
        return b;
    }

    /** Each minute (each second while an update downloads): which chips show, their words, and read or not. */
    private void renderChips(Date now) {
        if (nodes[FAST] == null || day == null) return;
        chipFast = Fasts.upcoming(this, day, now);
        if (chipFast != null) {
            fastChipIcon.setKind(Fasts.icon(chipFast.kind));
            fastChipText.setText(t.fastHome(chipFast.kind, chipFast.hijriDay, fastWeekday(t, day, chipFast), chipFast.tomorrow));
            fastUnread = !chipFast.key.equals(Prefs.of(this).getString("fast_opened", ""));
            styleChip(FAST, fastUnread);
        }
        showChip(FAST, chipFast != null);
        String v = Updates.offered(this);
        if (v != null) {
            int st = Updates.state();
            boolean busy = st == Updates.DOWNLOADING || st == Updates.INSTALLING || st == Updates.FAILED || st == Updates.NOT_ALLOWED;
            updateChipText.setText(busy ? t.updateValue(st, Updates.percent(), v) : t.updateChip(v));
            updateUnread = !v.equals(Prefs.of(this).getString("update_seen", ""));
            styleChip(UPDATE, updateUnread);
        }
        showChip(UPDATE, v != null);
    }

    /** Unread: a gold outline (and gold words, in the chip's look); read: the header pills' soft line. */
    private void styleChip(int n, boolean unread) {
        FocusTile c = (FocusTile) nodes[n];
        c.setRest(Tokens.LAPIS_800, unread ? Tokens.GOLD_400 : Tokens.LINE_SOFT, unread ? 3 : 2);
        if (!c.isFocused()) {
            TextView label = n == FAST ? fastChipText : updateChipText;
            label.setTextColor(unread ? Tokens.GOLD_400 : Tokens.PLASTER_100);
        }
    }

    /** The fast's banner opened from the chip has gone (OK, Back, Home, or its two minutes): normal hints again. */
    private void pinnedGone() {
        if (!pinnedHints) return;
        pinnedHints = false;
        showPicture(true);
        int n = currentNode();
        if (n >= 0) onNodeFocused(n);
    }

    /**
     * What was opened over Home goes: a list, the radio's or an update's card, the inputs, a fast's banner. The Home key left them
     * there. A prayer's reminder came by itself and stays until it is answered.
     */
    private void closeOverlays() {
        closePinnedFast();
        leaveFullScreen();
        closeRadioCard(false);
        closeInputsPanel(false);
        if (card != null && updateCard) dismissReminder();
    }

    private void closePinnedFast() {
        if (RemoteKeys.watch != null && RemoteKeys.watch.pinnedFast()) RemoteKeys.watch.hideBanner();
        pinnedGone();
    }

    private void showChip(int n, boolean on) {
        View c = nodes[n];
        if (on == (c.getVisibility() == View.VISIBLE)) return;
        if (!on && c.isFocused()) nodes[ARCH].requestFocus();
        c.setVisibility(on ? View.VISIBLE : View.GONE);
    }

    private boolean shown(int n) {
        return nodes[n] != null && nodes[n].getVisibility() == View.VISIBLE;
    }

    private static final int NOTE_LINES = 4;

    /** As many of the release's notes, from the first, as fit the card whole; a first one too long is cut at its end. */
    private static String wholeNotes(String notes, android.text.TextPaint paint, int width) {
        String fits = null;
        for (String note : notes.split("\n")) {
            String more = fits == null ? note : fits + "\n" + note;
            int lines = android.text.StaticLayout.Builder.obtain(more, 0, more.length(), paint, width).build().getLineCount();
            if (fits != null && lines > NOTE_LINES) break;
            fits = more;
        }
        return fits;
    }

    /** The update's card at the bottom end, like the reminder's: what's new, Update now (focused) and Later. */
    private void showUpdateCard() {
        String v = Updates.offered(this);
        if (v == null) return;
        if (card != null) dismissReminder();
        closeRadioCard(false);
        closeInputsPanel(false);
        cardFrom = root.findFocus();
        updateCard = true;
        Prefs.of(this).edit().putString("update_seen", v).apply();
        updateUnread = false;
        styleChip(UPDATE, false);
        cardFor = day.nextTime;

        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.ipx(36), Ui.ipx(32), Ui.ipx(36), Ui.ipx(32));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Tokens.CARD_FILL);
        bg.setCornerRadius(Ui.px(24));
        bg.setStroke(Ui.ipx(6), Tokens.ON_PLASTER_BORDER);
        card.setBackground(bg);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        TextView label = caps(text(ui400, 20, Tokens.ON_PLASTER_LABEL));
        label.setText(t.updateRow());
        TextView title = text(displayBold, 48, Tokens.CARD_TEXT);
        title.setText(t.updateOffer(v));
        // A test build's longer version («0.10.0.1 تجريبي 2») shrinks to stay on one line.
        float room = Ui.px(680 - 2 * 36);
        fit(title, 48, 32, room);
        String notes = Updates.notes(this, t.ar);
        TextView sub = text(ui400, 22, Tokens.ON_PLASTER_SECONDARY);
        // Room between the lines: Arabic tails and marks touch at the font's own spacing.
        sub.setLineSpacing(0, 1.2f);
        sub.setText(notes != null ? wholeNotes(notes, sub.getPaint(), Math.round(room)) : t.updateWhere());
        sub.setMaxLines(NOTE_LINES);
        sub.setEllipsize(TextUtils.TruncateAt.END);
        card.addView(label);
        card.addView(title);
        card.addView(sub);
        lineHeight(title, 1.15f);
        ((LinearLayout.LayoutParams) sub.getLayoutParams()).topMargin += Ui.ipx(6);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setClipChildren(false);
        cardOk = cardButton(t.updateNow(), true);
        cardOk.setOnClickListener(x -> {
            dismissReminder();
            Updates.installOffered(this);
            renderChips(now());
        });
        cardDay = cardButton(t.updateLater(), false);
        cardDay.setOnClickListener(x -> {
            Updates.later(this);
            dismissReminder();
            renderChips(now());
        });
        float r = FocusTile.REACH;
        buttons.addView(cardOk, new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r)));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r));
        dlp.setMarginStart(Ui.ipx(24 - 2 * r));
        buttons.addView(cardDay, dlp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.topMargin = Ui.ipx(24 - r);
        blp.setMarginStart(-Ui.ipx(r));
        card.addView(buttons, blp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(680), -2, Gravity.BOTTOM | Gravity.END);
        lp.setMarginEnd(Ui.ipx(96));
        lp.bottomMargin = Ui.ipx(56);
        root.addView(card, lp);
        setNodesFocusable(false);
        ready = true;   // opened with OK, so it takes the next one
        cardOk.requestFocus();
        List<String> h = new ArrayList<>();
        // Only Back: OK does what the focused button says, and the card leaves the line little room.
        h.add(t.hintClose());
        setHints(hints, h);
    }

    // ---------------------------------------------------------------- focus

    /** A favourite took focus: its name in the hints, the only place it shows as icons only. */
    private void onFavFocused(int i) {
        lastFav = i;
        if (iconName != null) iconName.setVisibility(View.INVISIBLE);
        setArchFocused(false);
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(t.open(favNames.get(i))));
        h.add(moreApps.isEmpty() ? t.hintAllApps() : t.hintMore());
        setHints(hints, h);
    }

    /** Every focus node and favourite on or off at once, while a card or panel holds the focus. */
    private void setNodesFocusable(boolean on) {
        for (View n : nodes) if (n != null) n.setFocusable(on);
        for (View f : favTiles) f.setFocusable(on);
        showPicture(on);
    }

    private void onNodeFocused(int n) {
        if (n == FAV) { onFavFocused(lastFav); return; }
        // The update chip may stand there, under Settings and its neighbours; the hint line still names them then.
        boolean named = (n == INPUTS || n == NIGHT || n == SETTINGS) && !shown(UPDATE);
        if (iconName != null) {
            if (named) {
                int step = n == SETTINGS ? 0 : n == NIGHT ? 1 : 2;
                FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) iconName.getLayoutParams();
                lp.setMarginEnd(Ui.ipx(1920 - (Tokens.COURT_X + Tokens.COURT_W) + step * (72 + 20) - 104));
                iconName.setLayoutParams(lp);
                iconName.setText(nodeLabel[n]);
                fit(iconName, 22, 20, Ui.px(280));   // "Nyalakan mode malam" at the largest text
            }
            iconName.setVisibility(named ? View.VISIBLE : View.INVISIBLE);
        }
        setArchFocused(n == ARCH);
        List<String> h = new ArrayList<>();
        if (n == ARCH) {
            h.add(t.hintOk(t.today()));
            h.add(nodes[PANEL] != null ? t.hintLive() : t.hintApps());
        } else if (n == RADIO || n == NIGHT || n == INPUTS || n == LIVE || n == FAST || n == UPDATE) {
            // Header buttons and the chips: OK and what it does, nothing about the favourites.
            h.add(t.hintOk(nodeLabel[n]));
        } else if (n == PANEL) {
            h.add(t.hintOk(live.state() == Live.FAILED ? t.liveRetry() : t.fullScreen()));
            h.add(t.hintLiveButtons());
        } else if (n == FULL || n == OTHER || n == STOP) {
            h.add(t.hintOk(n == FULL ? t.fullScreen() : n == STOP ? t.radioStop() : otherLabel.getText().toString()));
            h.add(t.hintAppsDown());
        } else if (n >= M0) {
            h.add(t.hintOk(n == ALL ? nodeLabel[n] : t.open(nodeLabel[n])));
            h.add(t.hintFavs());
        } else {
            h.add(t.hintOk(nodeLabel[n]));
        }
        setHints(hints, h);
    }

    private void setArchFocused(boolean f) {
        archFocused = f;
        if (arch != null) render(false);
    }

    // ---------------------------------------------------------------- radio

    /** The header pill: "Radio" with a broadcast icon when off; level bars and "On air" (gold outline) when on. */
    private View radioPill() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(22), 0, Ui.ipx(22), 0);
        FrameLayout glyph = new FrameLayout(this);
        radioIcon = new Icon(this, Icon.RADIO, 2f);
        glyph.addView(radioIcon, new FrameLayout.LayoutParams(-1, -1));
        pillBars = new RadioBars(this, 3);
        glyph.addView(pillBars, new FrameLayout.LayoutParams(Ui.ipx(22), Ui.ipx(22), Gravity.CENTER));
        radioLabel = text(ui400, 24, Tokens.PLASTER_100);
        radioLabel.setSingleLine(true);
        row.addView(glyph, new LinearLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(14));
        row.addView(radioLabel, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        nodes[RADIO] = b;
        b.setLook(f -> styleRadio());
        b.setOnClickListener(v -> showRadioCard());
        nodeLabel[RADIO] = t.station(Radio.station(this));
        return b;
    }

    /** Puts the pill and the open card in step with the radio. */
    private void styleRadio() {
        if (radioLabel == null || nodes[RADIO] == null) return;
        nodeLabel[RADIO] = t.station(Radio.station(this));
        int state = Radio.state();
        boolean on = Radio.on(), playing = state == Radio.PLAYING;
        boolean focused = nodes[RADIO].isFocused();
        // The pill keeps to a short word; "retrying" reads as connecting there, the card says more.
        int shown = state == Radio.RETRYING ? Radio.CONNECTING : state;
        String wasRadio = radioLabel.getText().toString();
        radioLabel.setText(on ? t.radioStatus(shown) : t.radio());
        if (!wasRadio.contentEquals(radioLabel.getText())) fitHeader();
        radioIcon.setVisibility(on ? View.GONE : View.VISIBLE);
        pillBars.setVisibility(on ? View.VISIBLE : View.GONE);
        pillBars.setLive(playing);
        int fg = focused ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
        radioLabel.setTextColor(fg);
        radioIcon.setColor(fg);
        pillBars.setColor(focused ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        ((FocusTile) nodes[RADIO]).setRest(Tokens.LAPIS_800, on ? Tokens.GOLD_400_60 : Tokens.LINE_SOFT, 2);
        if (radioCard != null) {
            cardTitle.setText(t.station(Radio.station(this)));
            cardStatus.setText(t.stationWhere(Radio.station(this)) + t.sep() + t.radioStatus(state));
            cardBars.setLive(playing);
            // Lit only while it is on (the One Lamp Rule).
            cardBars.setColor(on ? Tokens.GOLD_400 : Tokens.MIST_400);
            cardStatus.setTextColor(on ? Tokens.PLASTER_100 : Tokens.MIST_400);
            playLabel.setText(on ? t.radioStop() : t.radioPlay());
            playIcon.setKind(on ? Icon.STOP : Icon.PLAY);
        }
    }

    /**
     * The card under the pill: the station, its state and live bars; Play/Stop (focused), Station and Screen off.
     * Station opens Settings' station list over Home; playing radio moves to each pick. Back
     * closes the card and the radio carries on. Built like the reminder card, in the lapis of the header.
     */
    private void showRadioCard() {
        if (radioCard != null || card != null || inputsPanel != null) return;
        radioCard = new LinearLayout(this);
        radioCard.setOrientation(LinearLayout.VERTICAL);
        radioCard.setPadding(Ui.ipx(36), Ui.ipx(30), Ui.ipx(36), Ui.ipx(30));
        GradientDrawable bg = new GradientDrawable();
        // One step darker at night, where its small words need the contrast.
        bg.setColor(Tokens.night ? Tokens.LAPIS_800 : Tokens.LAPIS_700);
        bg.setCornerRadius(Ui.px(24));
        bg.setStroke(Ui.ipx(2), Tokens.GOLD_400_60);
        radioCard.setBackground(bg);
        radioCard.setClipChildren(false);
        radioCard.setClipToPadding(false);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        cardBars = new RadioBars(this, 5);
        top.addView(cardBars, new LinearLayout.LayoutParams(Ui.ipx(72), Ui.ipx(64)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView label = caps(text(ui400, 20, Tokens.MIST_400));
        label.setText(t.radio());
        cardTitle = text(displayBold, 48, Tokens.PLASTER_100);
        cardTitle.setText(t.station(Radio.station(this)));
        cardStatus = text(ui400, 24, Tokens.MIST_400);
        words.addView(label);
        words.addView(cardTitle);
        words.addView(cardStatus);
        lineHeight(cardTitle, 1.15f);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1);
        wlp.setMarginStart(Ui.ipx(28));
        top.addView(words, wlp);
        radioCard.addView(top);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setClipChildren(false);
        playIcon = new Icon(this, Icon.PLAY, 2f);
        playLabel = text(ui400, 24, Tokens.PLASTER_100);
        cardPlay = radioButton(playIcon, playLabel, t.radioPlay());
        cardPlay.setOnClickListener(v -> Radio.toggle(this));
        cardStation = radioButton(new Icon(this, Icon.RADIO, 2f), text(ui400, 24, Tokens.PLASTER_100), t.stationRow());
        cardStation.setOnClickListener(v -> chooseStation(this::styleRadio));
        cardDark = radioButton(new Icon(this, Icon.MOON, 2f), text(ui400, 24, Tokens.PLASTER_100), t.screenOff());
        cardDark.setOnClickListener(v -> {
            closeRadioCard(true);
            ScreenOffActivity.start(this);
        });
        // One size for the three words, as large as the card's width allows with the longer of Play and Stop.
        TextView[] says = {playLabel, (TextView) ((LinearLayout) cardStation.getChildAt(0)).getChildAt(1), (TextView) ((LinearLayout) cardDark.getChildAt(0)).getChildAt(1)};
        for (float size = 24; size >= 19; size -= 0.5f) {
            float total = 3 * (24 + 26 + 12 + 26) + 2 * 24;
            for (TextView w : says) w.setTextSize(TypedValue.COMPLEX_UNIT_PX, Ui.textPx(size));
            android.graphics.Paint p = playLabel.getPaint();
            total = Ui.px(total) + Math.max(p.measureText(t.radioPlay()), p.measureText(t.radioStop())) + p.measureText(t.stationRow()) + p.measureText(t.screenOff());
            if (total <= Ui.px(720 - 2 * 36) - 6) break;
        }
        float r = FocusTile.REACH;
        buttons.addView(cardPlay, new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r)));
        for (FocusTile b : new FocusTile[] {cardStation, cardDark}) {
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r));
            blp.setMarginStart(Ui.ipx(24 - 2 * r));
            buttons.addView(b, blp);
        }
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.topMargin = Ui.ipx(28 - r);
        blp.setMarginStart(-Ui.ipx(r));
        radioCard.addView(buttons, blp);

        TextView note = text(ui400, 20, Tokens.MIST_400);
        // Too long for one line: broken between its two sentences, not before the last word.
        String says2 = t.radioNote();
        if (note.getPaint().measureText(says2) > Ui.px(720 - 2 * 36) - 2) says2 = says2.replace(t.sep(), "\n");
        // Room between its two lines: Arabic tails and marks touch at the font's own spacing.
        note.setLineSpacing(0, 1.25f);
        note.setText(says2);
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
        nlp.topMargin = Ui.ipx(20 - r);
        radioCard.addView(note, nlp);

        // Hangs from the header, end-aligned with the Settings button, over the dates and the prayer strip.
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(720), -2, Gravity.TOP | Gravity.END);
        lp.setMarginEnd(Ui.ipx(1920 - (Tokens.COURT_X + Tokens.COURT_W)));
        lp.topMargin = Ui.ipx(56 + 72 + 24);
        radioScrim = new View(this);
        radioScrim.setBackgroundColor(Tokens.SCRIM_PANEL);
        root.addView(radioScrim, new FrameLayout.LayoutParams(-1, -1));
        root.addView(radioCard, lp);
        if (hints != null) hints.bringToFront();
        setNodesFocusable(false);
        styleRadio();
        cardPlay.requestFocus();
        cardHints(cardPlay);
    }

    /** The hints for the radio card's focused button. */
    private void cardHints(View focused) {
        if (hints == null) return;
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(focused == cardDark ? t.screenOff() : focused == cardStation ? t.stationRow()
            : (Radio.on() ? t.radioStop() : t.radioPlay())));
        h.add(t.hintClose());
        setHints(hints, h);
    }

    @Override
    LinearLayout hintLine() {
        return hints;
    }

    /** The station list over the card: the card's buttons step aside, then Station takes focus back. */
    @Override
    void onChooser(boolean open) {
        if (radioCard == null) return;
        for (View b : new View[] {cardPlay, cardStation, cardDark}) b.setFocusable(!open);
        if (!open) cardStation.requestFocus();
    }

    /** A 68px pill on the card with an icon: lapis at rest, gold when focused. */
    private FocusTile radioButton(Icon icon, TextView v, String label) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(Tokens.LAPIS_900, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(24), 0, Ui.ipx(26), 0);
        v.setText(label);
        v.setSingleLine(true);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(26), Ui.ipx(26)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(12));
        row.addView(v, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            v.setTextColor(c);
            icon.setColor(c);
            if (f) cardHints(b);
        });
        return b;
    }

    private void closeRadioCard(boolean focusPill) {
        if (radioCard == null) return;
        if (chooser != null) closeChooser();
        root.removeView(radioCard);
        root.removeView(radioScrim);
        radioCard = null;
        radioScrim = null;
        setNodesFocusable(true);
        if (focusPill) nodes[RADIO].requestFocus();
    }

    // ---------------------------------------------------------------- live from Makkah and Madinah (tcl-live only)

    /** The header pill: «مباشر» with a screen icon; a gold outline while it is on, and which one is heard while its picture is folded away. */
    private View livePill() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(22), 0, Ui.ipx(22), 0);
        liveIcon = new Icon(this, Icon.LIVE, 2f);
        liveLabel = text(ui400, 24, Tokens.PLASTER_100);
        liveLabel.setText(t.live());
        liveLabel.setSingleLine(true);
        row.addView(liveIcon, new LinearLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(14));
        row.addView(liveLabel, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            liveLabel.setTextColor(c);
            liveIcon.setColor(c);
        });
        b.setOnClickListener(v -> onLivePill());
        nodeLabel[LIVE] = t.live();
        return b;
    }

    /**
     * The pill's OK: the mosque watched last when nothing plays (the other one and Stop are under the panel); the picture again when it
     * is folded away; else focus goes down to the other mosque's button. The radio stops.
     */
    private void onLivePill() {
        if (card != null || radioCard != null) return;
        if (live.state() == Live.OFF) live.start(this, Prefs.livePlace(this));
        else if (folded) unfoldLive();
        else if (nodes[OTHER] != null) nodes[OTHER].requestFocus();
    }

    /** Down from the panel's buttons: the picture folds away and the apps come back, with the sound still on. */
    private void foldLive() {
        folded = true;
        closeLivePanel();
        styleLive();
        if (favTiles.isEmpty()) nodes[ALL].requestFocus();
        else focusFav(lastFav);
    }

    private void unfoldLive() {
        folded = false;
        styleLive();
        if (nodes[PANEL] != null) nodes[PANEL].requestFocus();
    }

    /** Makkah or Madinah on the panel (the radio stops); focus goes to the panel. */
    private void startLive(int which) {
        if (card != null || radioCard != null) return;
        folded = false;
        live.start(this, which);
        if (nodes[PANEL] != null) nodes[PANEL].requestFocus();
    }

    /** Puts the pill and the panel in step with the live video: OFF takes the panel away. */
    private void styleLive() {
        int s = live.state();
        boolean on = s != Live.OFF && s != Live.FAILED, playing = s == Live.PLAYING;
        if (s == Live.OFF) folded = false;
        if (nodes[LIVE] != null) {
            ((FocusTile) nodes[LIVE]).setRest(Tokens.LAPIS_800, on ? Tokens.GOLD_400_60 : Tokens.LINE_SOFT, 2);
            String word = folded && on ? t.livePlaces()[live.place()] : t.live();
            if (!word.contentEquals(liveLabel.getText())) {
                liveLabel.setText(word);
                fitHeader();
            }
        }
        if (s == Live.OFF) {
            closeLivePanel();
            return;
        }
        if (folded) return;
        if (nodes[PANEL] == null) showLivePanel();
        // While the picture is on the screensaver waits: the TV saw no use of the remote, and covered it after its idle time.
        nodes[PANEL].setKeepScreenOn(on);
        panelName.setText(t.livePlaces()[live.place()]);
        otherLabel.setText(t.livePlaces()[1 - live.place()]);
        panelStatus.setText(t.liveStatus(s, live.retrying()));
        panelStatus.setTextColor(s == Live.FAILED ? Tokens.PLASTER_100 : Tokens.MIST_400);
        // Only a video that plays can fill the screen; while it doesn't, the words beside the buttons are longer too.
        if (!playing && nodes[FULL].isFocused()) nodes[PANEL].requestFocus();
        nodes[FULL].setVisibility(playing ? View.VISIBLE : View.GONE);
        fitLiveWords();
        if (s == Live.FAILED) exitFullScreen();
        // In full screen there are no words beside it: a dropped stream was only a black screen.
        else if (fullScreen && !playing) flash(t.liveStatus(s, live.retrying()), 60_000);
        else if (fullScreen && fullHint != null) fullHint.postDelayed(fadeHint, 1500);
        // The hints of the panel and the other mosque's button change with it.
        int n = currentNode();
        if (n == PANEL || n == OTHER) onNodeFocused(n);
        if (s == Live.PLAYING && barWhenPlaying && fullScreen) {
            barWhenPlaying = false;
            showQualityBar();
        }
    }

    /** The words under the panel keep clear of the buttons at the other end of their line. */
    private void fitLiveWords() {
        panelButtons.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        panelName.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        float taken = panelButtons.getMeasuredWidth() - Ui.px(FocusTile.REACH) + panelName.getMeasuredWidth();
        fit(panelStatus, 22, 20, Ui.px(PANEL_W - 20 - PANEL_GAP) - taken);
    }

    /**
     * At 1080p this TV draws the video above everything Afnon draws, so a card over the panel would lie hidden under it: the
     * picture steps aside, with its sound still on, while something is open over it.
     */
    private void showPicture(boolean on) {
        if (nodes[PANEL] == null) return;
        ((ViewGroup) nodes[PANEL]).getChildAt(0).setVisibility(on || live.height() < 1080 ? View.VISIBLE : View.INVISIBLE);
    }

    /**
     * The panel: the video at 16:9 across the courtyard, where the prayer strip and the favourites and More rows
     * are (hidden while it shows), and under it the place and its state, with its buttons, on one line. The arch (with the
     * next prayer and its countdown), the clock and the dates stay. It is the focus node for the rows it covers;
     * OK fills the screen. Its Stop button ends it, never Back, and Down from the buttons shows the apps. A SurfaceView,
     * so the TV's video plane draws it; the view itself doesn't scale on focus.
     */
    private void showLivePanel() {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_BADGE);
        b.setFocusScale(1f);
        b.setRest(0, 0, 0);
        SurfaceView video = new SurfaceView(this);
        video.getHolder().addCallback(new SurfaceHolder.Callback() {
            @Override
            public void surfaceCreated(SurfaceHolder h) {
                live.setSurface(h);
            }

            @Override
            public void surfaceChanged(SurfaceHolder h, int format, int width, int height) {
            }

            @Override
            public void surfaceDestroyed(SurfaceHolder h) {
                live.surfaceGone(h);
            }
        });
        b.addView(video, new FrameLayout.LayoutParams(-1, -1));
        // OK fills the screen; on a stream that couldn't play, it tries again.
        b.setOnClickListener(v -> {
            if (live.state() == Live.FAILED && live.place() >= 0) live.start(this, live.place());
            else enterFullScreen();
        });
        b.setOnFocusChangeListener((v, has) -> { if (has) onNodeFocused(PANEL); });
        b.setFocusable(radioCard == null && card == null && chooser == null);
        nodes[PANEL] = b;
        placeTile(b, Tokens.COURT_X, PANEL_Y, PANEL_W, PANEL_H);

        panelSide = new LinearLayout(this);
        panelSide.setGravity(Gravity.CENTER_VERTICAL);
        panelName = text(ui500, 26, Tokens.PLASTER_100);
        panelStatus = text(ui400, 22, Tokens.MIST_400);
        panelSide.addView(panelName);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.setMarginStart(Ui.ipx(20));
        panelSide.addView(panelStatus, slp);
        // Under the panel: the words at its start corner, the buttons at its end corner, centred on one line.
        float under = PANEL_Y + PANEL_H + PANEL_GAP;
        place(panelSide, Tokens.COURT_X, under, ViewGroup.LayoutParams.WRAP_CONTENT, 56);

        // Under the panel's end corner, as on LG: Full screen, the other mosque (switched here, without the card)
        // and Stop, a round button.
        otherLabel = text(ui400, 22, Tokens.PLASTER_100);
        TextView fullLabel = text(ui400, 22, Tokens.PLASTER_100);
        fullLabel.setText(t.fullScreen());
        nodes[FULL] = panelPill(FULL, Icon.EXPAND, fullLabel, v -> enterFullScreen());
        nodes[OTHER] = panelPill(OTHER, Icon.LIVE, otherLabel, v -> {
            if (live.place() < 0) return;
            Prefs.setLivePlace(this, 1 - live.place());
            live.start(this, 1 - live.place());
        });
        nodes[STOP] = panelPill(STOP, Icon.STOP, null, v -> live.stop());
        nodes[STOP].setContentDescription(t.radioStop());
        panelButtons = new LinearLayout(this);
        panelButtons.setClipChildren(false);
        float reach = FocusTile.REACH;   // each pill holds its own ring, so the row is that much larger all round
        for (int n : new int[] {FULL, OTHER, STOP}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(n == STOP ? Ui.ipx(56 + 2 * reach) : -2, -1);
            if (n != FULL) lp.setMarginStart(Ui.ipx(32 - 2 * reach));   // clear of each other's ring, also when one grows
            panelButtons.addView(nodes[n], lp);
        }
        placeEnd(panelButtons, 1920 - (Tokens.COURT_X + Tokens.COURT_W) - reach, under - reach, ViewGroup.LayoutParams.WRAP_CONTENT, 56 + 2 * reach);

        rowsShown(false);
    }

    /** A 56px pill like the header's under the panel: its icon, and its words unless label is null (round). */
    private FocusTile panelPill(int node, int glyph, TextView label, View.OnClickListener ok) {
        FocusTile b = new FocusTile(this, 28);
        b.setRest(Tokens.LAPIS_800, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        if (label != null) row.setPadding(Ui.ipx(24), 0, Ui.ipx(28), 0);
        Icon icon = new Icon(this, glyph, 2f);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(24), Ui.ipx(24)));
        if (label != null) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMarginStart(Ui.ipx(12));
            row.addView(label, lp);
        }
        b.addView(row, new FrameLayout.LayoutParams(label != null ? -2 : -1, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            if (label != null) label.setTextColor(c);
            icon.setColor(c);
        });
        b.setOnClickListener(ok);
        b.setOnFocusChangeListener((v, has) -> { if (has) onNodeFocused(node); });
        b.setFocusable(nodes[PANEL].isFocusable());
        return b;
    }

    /**
     * The video fills the screen: the same player and surface, its panel laid out over everything and drawn last
     * (translationZ), with nothing else showing but a hint that fades after a few seconds. Back or OK returns.
     */
    private void enterFullScreen() {
        View panel = nodes[PANEL];
        if (panel == null || fullScreen || live.state() == Live.FAILED) return;
        fullScreen = true;
        // The remote stays on the video: the button that opened it hides below, and the focus went to one under the video, which
        // was drawn over it, as every focused tile is raised. Higher than any of them, the video covers all of Home.
        panel.requestFocus();
        panel.setTranslationZ(2);
        panelPlace = panel.getLayoutParams();
        panel.setPadding(0, 0, 0, 0);
        panel.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        // Its video covers whatever was drawn before it; the two views added after it step aside, so only the
        // hint and the quality bar (added after these) draw over the video.
        panelButtons.setVisibility(View.INVISIBLE);
        panelSide.setVisibility(View.INVISIBLE);
        fullHint = text(ui400, 24, Tokens.PLASTER_100);
        fullHint.setPadding(Ui.ipx(28), Ui.ipx(12), Ui.ipx(28), Ui.ipx(12));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Tokens.SCRIM_PANEL);
        bg.setCornerRadius(Ui.px(36));
        fullHint.setBackground(bg);
        // At the top: the channels put their captions (the reciter, the surah) along the bottom.
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        lp.topMargin = Ui.ipx(Tokens.SPACE_SAFE_BLOCK);
        fullHint.setTranslationZ(3);
        root.addView(fullHint, lp);
        flash(t.fullScreenHint(), 4000);
    }

    /** Full screen's hint, or the quality just picked, for a moment (a post waits, as for the quality bar). */
    private void flash(String s, long ms) {
        if (fullHint == null) return;
        fullHint.setText(s);
        fullHint.removeCallbacks(fadeHint);
        fullHint.animate().cancel();
        fullHint.setAlpha(1);
        fullHint.postDelayed(fadeHint, ms);
    }

    private final Runnable fadeHint = () -> {
        if (fullHint != null) fullHint.animate().alpha(0).setDuration(Tokens.MOTION_OVERLAY_FADE_MS);
    };

    /**
     * The quality bar: «الجودة», then each rendition the stream's master playlist offers (lowest first) with what an
     * hour of it costs in data; the one playing is outlined in gold and focused. ◀▶ move, OK picks it (saved for next
     * time, also for the panel), Back closes the bar. It fades away after a few seconds without a key.
     *
     * It sits under the panel, never over the video: at 1080p the TCL puts the video on a hardware plane above the
     * app's own drawing, so a bar over full screen was there but couldn't be seen. Asked for in full screen, the video
     * steps back to the panel while the bar is open and fills the screen again when it closes.
     */
    private void showQualityBar() {
        List<Live.Rendition> list = live.renditions();
        if (qualityBar != null || list.isEmpty() || nodes[PANEL] == null) return;
        qualityFromFull = fullScreen;
        if (fullScreen) exitFullScreen();
        qualityBar = new LinearLayout(this);
        qualityBar.setGravity(Gravity.CENTER_VERTICAL);
        qualityBar.setPadding(Ui.ipx(32), Ui.ipx(14), Ui.ipx(24), Ui.ipx(14));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Tokens.SCRIM_PANEL);
        bg.setCornerRadius(Ui.px(Tokens.RADIUS_PANEL));
        qualityBar.setBackground(bg);
        qualityBar.setClipChildren(false);
        qualityBar.setClipToPadding(false);
        TextView label = text(ui500, 24, Tokens.GOLD_400);
        label.setText(t.quality());
        qualityBar.addView(label);
        qualityButtons = new FocusTile[list.size()];
        qualityHeights = new int[list.size()];
        float r = FocusTile.REACH;
        FocusTile current = null;
        for (int i = 0; i < list.size(); i++) {
            Live.Rendition q = list.get(i);
            boolean on = q.height == live.height();
            FocusTile b = new FocusTile(this, 18);
            b.setRest(on ? Tokens.LAPIS_900 : Tokens.LAPIS_800, on ? Tokens.GOLD_400 : Tokens.LINE_SOFT, 2);
            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            col.setPadding(Ui.ipx(24), Ui.ipx(8), Ui.ipx(24), Ui.ipx(8));
            TextView name = text(ui500, 26, Tokens.PLASTER_100);
            name.setText(t.quality(q.height));
            TextView cost = text(ui400, 20, Tokens.MIST_400);
            cost.setText(t.perHour(q.bandwidth));
            col.addView(name);
            col.addView(cost);
            b.addView(col, new FrameLayout.LayoutParams(-2, -2));
            b.setLook(f -> {
                name.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
                cost.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.MIST_400);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMarginStart(Ui.ipx(i == 0 ? 24 - r : 12 - 2 * r));
            qualityBar.addView(b, lp);
            qualityButtons[i] = b;
            qualityHeights[i] = q.height;
            if (on) current = b;
        }
        // Centred under the panel, where its words and buttons were (they and the key hints step aside meanwhile).
        qualityBox = new FrameLayout(this);
        qualityBox.setClipChildren(false);
        qualityBox.addView(qualityBar, new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER_HORIZONTAL));
        place(qualityBox, Tokens.COURT_X, PANEL_Y + PANEL_H + 4, PANEL_W, ViewGroup.LayoutParams.WRAP_CONTENT);
        panelSide.setVisibility(View.INVISIBLE);
        panelButtons.setVisibility(View.INVISIBLE);
        if (hints != null) hints.setVisibility(View.INVISIBLE);
        (current != null ? current : qualityButtons[0]).requestFocus();
        keepQualityBar();
    }

    /**
     * The bar fades away after a few seconds without a key; each key starts the wait again. The wait is a post, not
     * the fade's start delay: with the TV's animations off (animator duration scale 0) a delay is skipped too, and
     * the bar closed as it opened.
     */
    /** How long the quality bar waits for a key before it goes (and full screen comes back). */
    private static final long QUALITY_BAR_MS = 10_000;

    private void keepQualityBar() {
        LinearLayout bar = qualityBar;
        if (bar == null) return;
        bar.removeCallbacks(fadeQualityBar);
        bar.animate().cancel();
        bar.setAlpha(1);
        bar.postDelayed(fadeQualityBar, QUALITY_BAR_MS);
    }

    private final Runnable fadeQualityBar = () -> {
        LinearLayout bar = qualityBar;
        if (bar == null) return;
        bar.animate().alpha(0).setDuration(Tokens.MOTION_OVERLAY_FADE_MS)
            .withEndAction(() -> { if (qualityBar == bar) closeQualityBar(); });
    };

    private void closeQualityBar() {
        if (qualityBar == null) return;
        qualityBar.removeCallbacks(fadeQualityBar);
        qualityBar.animate().cancel();
        root.removeView(qualityBox);
        qualityBox = null;
        qualityBar = null;
        qualityButtons = null;
        qualityHeights = null;
        if (hints != null) hints.setVisibility(View.VISIBLE);
        if (panelSide != null) panelSide.setVisibility(View.VISIBLE);
        if (panelButtons != null) panelButtons.setVisibility(View.VISIBLE);
        if (nodes[FULL] != null) nodes[FULL].requestFocus();
        if (qualityFromFull) {
            qualityFromFull = false;
            enterFullScreen();
        }
    }

    /** That rendition on the same player (a short pause), saved; its height shows for a moment. */
    private void pickQuality(int i) {
        int h = qualityHeights[i];
        closeQualityBar();
        live.setQuality(this, h);
        flash(t.quality(live.height()), 2500);
    }

    /** Back to the panel for good, also from the quality bar that full screen opened (that one returns to it by itself). */
    private void leaveFullScreen() {
        qualityFromFull = false;
        closeQualityBar();
        exitFullScreen();
    }

    /** Back to the panel on Home, still playing, with focus on Full screen. */
    private void exitFullScreen() {
        if (!fullScreen) return;
        closeQualityBar();
        fullScreen = false;
        if (fullHint != null) {
            fullHint.animate().cancel();
            root.removeView(fullHint);
            fullHint = null;
        }
        View panel = nodes[PANEL];
        if (panel == null) return;
        int r = Ui.ipx(FocusTile.REACH);
        panel.setPadding(r, r, r, r);
        panel.setTranslationZ(0);
        panel.setLayoutParams(panelPlace);
        panelSide.setVisibility(View.VISIBLE);
        panelButtons.setVisibility(View.VISIBLE);
        nodes[shown(FULL) ? FULL : PANEL].requestFocus();
    }

    /** The prayer strip and the favourites and More rows: hidden under the live panel, back as they were after. */
    private void rowsShown(boolean shown) {
        int v = shown ? View.VISIBLE : View.INVISIBLE;
        for (View c : cell) c.setVisibility(v);
        // Tiles with no app (nodeLabel "") stay gone (no empty boxes, as when Home is built).
        for (View f : favTiles) f.setVisibility(v);
        for (int i = M0; i <= ALL; i++) nodes[i].setVisibility(i != ALL && nodeLabel[i].isEmpty() ? View.GONE : v);
        favLabel.setVisibility(v);
        moreLabel.setVisibility(moreApps.isEmpty() ? View.GONE : v);
    }

    /** The panel goes and the strip and rows it covered come back; focus on it moves to the Live pill. */
    private void closeLivePanel() {
        View panel = nodes[PANEL];
        if (panel == null) return;
        boolean focused = panel.isFocused() || nodes[FULL].isFocused() || nodes[OTHER].isFocused()
            || nodes[STOP].isFocused() || (qualityButtons != null && java.util.Arrays.asList(qualityButtons).contains(getCurrentFocus()));
        if (fullScreen) {
            fullScreen = false;
            if (fullHint != null) root.removeView(fullHint);
            fullHint = null;
        }
        if (qualityBar != null) {
            qualityBar.removeCallbacks(fadeQualityBar);
            qualityBar.animate().cancel();
            root.removeView(qualityBox);
            if (hints != null) hints.setVisibility(View.VISIBLE);
        }
        qualityBox = null;
        qualityBar = null;
        qualityButtons = null;
        qualityHeights = null;
        qualityFromFull = false;
        root.removeView(panelButtons);
        panelButtons = null;
        nodes[FULL] = null;
        nodes[OTHER] = null;
        nodes[STOP] = null;
        nodes[PANEL] = null;
        rowsShown(true);
        root.removeView(panel);
        root.removeView(panelSide);
        panelSide = null;
        if (focused) nodes[LIVE].requestFocus();
    }

    // ---------------------------------------------------------------- inputs

    /**
     * design/Inputs.dc.html: a 600px panel on the end side over a scrim, one row per source with its badge, name
     * and whether something is plugged in. OK switches to it, Back closes; the first row takes focus.
     */
    private void showInputsPanel(List<Inputs.Source> sources) {
        // The button can outlive the sources it was made for (none listed now): nothing to show.
        if (inputsPanel != null || card != null || sources.isEmpty()) return;
        closeRadioCard(false);
        inputsPanel = new FrameLayout(this);
        inputsPanel.setBackgroundColor(Tokens.SCRIM_PANEL);
        inputsPanel.setClipChildren(false);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPaddingRelative(Ui.ipx(56), Ui.ipx(56), Ui.ipx(48), Ui.ipx(56));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Tokens.LAPIS_800);
        bg.setStroke(Ui.ipx(2), Tokens.GOLD_400_60);
        panel.setBackground(bg);
        panel.setClipChildren(false);
        panel.setClipToPadding(false);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Icon mihrab = new Icon(this, Icon.MIHRAB, 1.4f);
        mihrab.setColor(Tokens.GOLD_400);
        head.addView(mihrab, new LinearLayout.LayoutParams(Ui.ipx(56), Ui.ipx(56)));
        TextView title = text(displayBold, 56, Tokens.PLASTER_100);
        title.setText(t.inputs());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.setMarginStart(Ui.ipx(18));
        head.addView(title, tlp);
        lineHeight(title, 1.1f);
        panel.addView(head);

        // The rows scroll if a TV lists more than fit; moving focus to a row brings it into view.
        float r = FocusTile.REACH;
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setClipChildren(false);
        inputRows.clear();
        for (Inputs.Source s : sources) {
            FocusTile row = inputRow(s);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.ipx(104 + 2 * r));
            if (!inputRows.isEmpty()) lp.topMargin = Ui.ipx(14 - 2 * r);
            rows.addView(row, lp);
            inputRows.add(row);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(rows);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, 0, 1);
        slp.topMargin = Ui.ipx(32 - r);
        slp.setMarginStart(-Ui.ipx(r));
        slp.setMarginEnd(-Ui.ipx(r));
        panel.addView(scroll, slp);

        LinearLayout panelHints = new LinearLayout(this);
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(t.inputSwitch()));
        h.add(t.hintClose());
        setHints(panelHints, h);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-2, -2);
        hlp.topMargin = Ui.ipx(24);
        panel.addView(panelHints, hlp);

        inputsPanel.addView(panel, new FrameLayout.LayoutParams(Ui.ipx(600), -1, Gravity.END));
        root.addView(inputsPanel, new FrameLayout.LayoutParams(-1, -1));
        setNodesFocusable(false);
        inputRows.get(0).requestFocus();
    }

    /**
     * One source: a badge (H1, AV…), its name over Connected / Not connected, and a dot that is filled when on.
     * Where the TV doesn't report it, just the badge and the name.
     */
    private FocusTile inputRow(Inputs.Source s) {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_ROW);
        b.setRest(0, 0, 0).setFocusScale(Tokens.FOCUS_SCALE_ROW);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(24), 0, Ui.ipx(24), 0);

        TextView badge = text(ui600, 20, Tokens.PLASTER_100);
        badge.setText(s.badge);
        badge.setGravity(Gravity.CENTER);
        // H1, AV…; a longer tag (COMP, DVI) shrinks into its box.
        fit(badge, 20, 16, Ui.px(72 - 12));
        badge.setTextDirection(View.TEXT_DIRECTION_LTR);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(Tokens.LAPIS_900);
        badgeBg.setCornerRadius(Ui.px(Tokens.RADIUS_BADGE));
        badge.setBackground(badgeBg);
        row.addView(badge, new LinearLayout.LayoutParams(Ui.ipx(72), Ui.ipx(48)));

        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        boolean known = s.connected != null, on = !known || s.connected;
        int rest = on ? Tokens.PLASTER_100 : Tokens.MIST_400;
        TextView name = text(ui500, 30, rest);
        name.setText(s.tuner ? t.inputChannels() : s.name);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        atStart(name);
        TextView status = text(ui400, 20, rest);
        status.setText(on ? t.inputOn() : t.inputOff());
        words.addView(name);
        if (known) words.addView(status);
        lineHeight(name, 1.2f);
        if (known) ((LinearLayout.LayoutParams) status.getLayoutParams()).topMargin += Ui.ipx(4);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1);
        wlp.setMarginStart(Ui.ipx(20));
        wlp.setMarginEnd(Ui.ipx(20));
        row.addView(words, wlp);

        View dot = new View(this);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dot.setBackground(dotBg);
        if (known) row.addView(dot, new LinearLayout.LayoutParams(Ui.ipx(14), Ui.ipx(14)));

        b.addView(row, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> {
            int fg = f ? Tokens.FOCUS_TEXT : rest;
            name.setTextColor(fg);
            status.setTextColor(fg);
            badge.setTextColor(f ? Tokens.GOLD_400 : Tokens.PLASTER_100);
            badgeBg.setStroke(f ? 0 : Ui.ipx(1), Tokens.LINE_SOFT);
            if (on) {
                dotBg.setColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
                dotBg.setStroke(0, 0);
            } else {
                dotBg.setColor(0);
                dotBg.setStroke(Ui.ipx(2), f ? Tokens.FOCUS_TEXT : Tokens.MIST_400);
            }
        });
        b.setOnClickListener(v -> {
            closeInputsPanel(true);
            startSafely(new Intent(s.open).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        return b;
    }

    private void closeInputsPanel(boolean focusButton) {
        if (inputsPanel == null) return;
        root.removeView(inputsPanel);
        inputsPanel = null;
        inputRows.clear();
        setNodesFocusable(true);
        if (focusButton && nodes[INPUTS] != null) nodes[INPUTS].requestFocus();
    }

    // ---------------------------------------------------------------- reminder card

    /** The reminder's pause is over: its buttons can be focused, and Got it is. */
    private final Runnable cardKeys = () -> {
        ready = true;
        cardOk.setFocusable(true);
        cardDay.setFocusable(true);
        cardOk.requestFocus();
    };

    /**
     * "Asr in 13 minutes" at the bottom end, over the apps; after a short pause ({@link #stray}) it takes focus until Got
     * it, Today's prayers or Back.
     */
    private void showReminder() {
        if (card != null) dismissReminder();
        // Under the full screen the card couldn't be seen, and the quality bar would have taken its keys.
        boolean full = fullScreen || qualityFromFull;
        leaveFullScreen();
        fullAfterCard = full;
        closeRadioCard(false);
        closeInputsPanel(false);
        cardFrom = root.findFocus();
        updateCard = false;
        Date now = new Date();
        day = new PrayerDay(this, now);
        cardFor = day.nextTime;
        readClockFormat();

        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.ipx(36), Ui.ipx(32), Ui.ipx(36), Ui.ipx(32));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Tokens.CARD_FILL);
        bg.setCornerRadius(Ui.px(24));
        bg.setStroke(Ui.ipx(6), Tokens.ON_PLASTER_BORDER);
        card.setBackground(bg);
        card.setClipChildren(false);
        card.setClipToPadding(false);

        String[] names = t.prayerNames();
        if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
        TextView label = caps(text(ui400, 20, Tokens.ON_PLASTER_LABEL));
        label.setText(t.apLabel());
        TextView title = text(displayBold, 52, Tokens.CARD_TEXT);
        title.setText(numbersIn(this, t, t.apTitle(names[day.nextIndex], Reminders.minutesLeft(day, now), durationUp(secondsUntil(day.nextTime, now)))));
        TextView sub = text(ui400, 24, Tokens.ON_PLASTER_SECONDARY);
        sub.setText(t.apSub(time(day.nextTime, 1f)));
        card.addView(label);
        card.addView(title);
        card.addView(sub);
        lineHeight(title, 1.15f);
        ((LinearLayout.LayoutParams) sub.getLayoutParams()).topMargin += Ui.ipx(6);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setClipChildren(false);
        cardOk = cardButton(t.apOk(), true);
        cardOk.setOnClickListener(v -> dismissReminder());
        cardDay = cardButton(t.dayTitle(), false);
        cardDay.setOnClickListener(v -> {
            dismissReminder();
            startSafely(new Intent(this, PrayerDayActivity.class));
        });
        float r = FocusTile.REACH;
        buttons.addView(cardOk, new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r)));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r));
        dlp.setMarginStart(Ui.ipx(24 - 2 * r));
        buttons.addView(cardDay, dlp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.topMargin = Ui.ipx(24 - r);
        blp.setMarginStart(-Ui.ipx(r));
        card.addView(buttons, blp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(680), -2, Gravity.BOTTOM | Gravity.END);
        lp.setMarginEnd(Ui.ipx(96));
        lp.bottomMargin = Ui.ipx(56);
        // It came by itself: an OK pressed just now was meant for the tile the remote was on. Its buttons are off before the tiles
        // are, or the focus would go to the first of them.
        ready = false;
        cardOk.setFocusable(false);
        cardDay.setFocusable(false);
        tick.postDelayed(cardKeys, Tokens.MOTION_KEY_PAUSE_MS);
        root.addView(card, lp);
        setNodesFocusable(false);
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(t.apOk()));
        h.add(t.hintBackHome().replace(t.home(), t.dismiss()));
        setHints(hints, h);
    }

    /** A 68px pill on the cream card: lapis (Got it) or outlined; gold when focused. */
    private FocusTile cardButton(String label, boolean filled) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(filled ? Tokens.LAPIS_900 : 0, Tokens.ON_PLASTER_BUTTON_BORDER, filled ? 0 : 2).setRing(Tokens.CARD_TEXT);
        TextView v = text(ui400, 24, filled ? Tokens.PLASTER_100 : Tokens.CARD_TEXT);
        v.setText(label);
        v.setGravity(Gravity.CENTER);
        v.setPadding(Ui.ipx(32), 0, Ui.ipx(32), 0);
        b.addView(v, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> v.setTextColor(f ? Tokens.FOCUS_TEXT : (filled ? Tokens.PLASTER_100 : Tokens.CARD_TEXT)));
        return b;
    }

    private void dismissReminder() {
        if (card == null) return;
        tick.removeCallbacks(cardKeys);
        root.removeView(card);
        card = null;
        setNodesFocusable(true);
        // Back to the tile or button the remote was on, not always to the arch; that is for one that has gone meanwhile.
        View from = cardFrom;
        cardFrom = null;
        if (from == null || !from.isAttachedToWindow() || !from.isShown() || !from.requestFocus()) nodes[ARCH].requestFocus();
        if (fullAfterCard) enterFullScreen();
        fullAfterCard = false;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        // The clock card: every remote key goes to its one button (nothing under the card may act); OK opens it.
        if (clockButton != null && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN
                || k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT || k == KeyEvent.KEYCODE_DPAD_CENTER
                || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
            clockButton.requestFocus();
            boolean isOk = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
            if (isOk && e.getAction() == KeyEvent.ACTION_UP) clockButton.performClick();
            return true;
        }
        // Source, where the firmware leaves it to the app in front (CVTE) and nothing else opens the source menu.
        if (k == KeyEvent.KEYCODE_TV_INPUT) {
            Intent source = FirmwareKeys.sourceMenu(this);
            if (source != null) {
                if (e.getAction() == KeyEvent.ACTION_UP && !e.isCanceled()) {
                    try {
                        startActivity(source.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (RuntimeException ignored) {
                        // Not exported or gone after all; the key just does nothing.
                    }
                }
                return true;
            }
        }
        // A fast's banner opened from its chip: OK (pressed again) or Back closes it, and so does moving on with the arrows.
        // It used to stay over Home while the remote moved under it, and the next OK, meant for an app, only closed it.
        boolean okKey = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
        if (RemoteKeys.watch != null && RemoteKeys.watch.pinnedFast()) {
            if (k == KeyEvent.KEYCODE_BACK || okKey) {
                if (e.getAction() == KeyEvent.ACTION_UP) closePinnedFast();
                return true;
            }
            boolean arrow = k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT
                || k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN;
            if (arrow && e.getAction() == KeyEvent.ACTION_DOWN) closePinnedFast();
        }
        // The live video: Back or OK in full screen returns to the panel, ▲▼ or Menu open the quality bar (under the
        // panel). With the bar open: ◀▶ move along it (mirrored in Arabic), OK picks, Back closes it first.
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN, up = e.getAction() == KeyEvent.ACTION_UP;
        boolean sideways = k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean upDown = k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN;
        if (qualityBar != null) {
            keepQualityBar();
            int i = java.util.Arrays.asList(qualityButtons).indexOf(getCurrentFocus());
            if (k == KeyEvent.KEYCODE_BACK) {
                if (up) closeQualityBar();
            } else if (ok) {
                if (up && i >= 0) pickQuality(i);
            } else if (sideways) {
                boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
                if (down) qualityButtons[i < 0 ? 0 : Math.max(0, Math.min(qualityButtons.length - 1, i + (toEnd ? 1 : -1)))].requestFocus();
            } else if (!upDown) {
                return super.dispatchKeyEvent(e);
            }
            return true;
        }
        if (fullScreen) {
            if (k == KeyEvent.KEYCODE_BACK || ok) {
                if (up) exitFullScreen();
                return true;
            }
            if (upDown || k == KeyEvent.KEYCODE_MENU) {
                if (down) showQualityBar();
                return true;
            }
            if (sideways) return true;
            return super.dispatchKeyEvent(e);
        }
        // The station list (from the radio card): Back steps back, Up/Down move through it.
        if (chooser != null) return chooserKey(e);
        if (inputsPanel != null) {
            if (k == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) closeInputsPanel(true);
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) {
                int i = inputRows.indexOf(getCurrentFocus());
                int to = i < 0 ? 0 : i + (k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1);
                if (e.getAction() == KeyEvent.ACTION_DOWN && to >= 0 && to < inputRows.size()) inputRows.get(to).requestFocus();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) return true;
            return super.dispatchKeyEvent(e);
        }
        if (radioCard != null) {
            if (k == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) closeRadioCard(true);
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
                // Play, Station, Screen off from the start side; toward the end is Left in Arabic.
                boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
                if (e.getAction() == KeyEvent.ACTION_DOWN) {
                    View[] row = {cardPlay, cardStation, cardDark};
                    int i = java.util.Arrays.asList(row).indexOf(getCurrentFocus());
                    row[i < 0 ? 0 : Math.max(0, Math.min(row.length - 1, i + (toEnd ? 1 : -1)))].requestFocus();
                }
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) return true;
            return super.dispatchKeyEvent(e);
        }
        if (card != null) {
            if (stray(e)) return true;
            if (k == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) dismissReminder();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
                // Got it sits at the start; toward the end is Today's prayers (Left in Arabic).
                boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
                if (e.getAction() == KeyEvent.ACTION_DOWN) (toEnd ? cardDay : cardOk).requestFocus();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) return true;
            return super.dispatchKeyEvent(e);
        }
        if (k == KeyEvent.KEYCODE_BACK) {
            // Back on Home brings back a folded picture, else returns focus to the arch. It never leaves Home, and never stops
            // the live video, which ended by accident that way: its Stop button does.
            if (e.getAction() == KeyEvent.ACTION_UP) {
                if (folded) unfoldLive();
                else nodes[ARCH].requestFocus();
            }
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT
                || k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (e.getAction() == KeyEvent.ACTION_DOWN) move(k);
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    /** design/FocusMap.dc.html, written for LTR; in Arabic every Left/Right swaps. */
    private void move(int key) {
        if (rtl && key == KeyEvent.KEYCODE_DPAD_LEFT) key = KeyEvent.KEYCODE_DPAD_RIGHT;
        else if (rtl && key == KeyEvent.KEYCODE_DPAD_RIGHT) key = KeyEvent.KEYCODE_DPAD_LEFT;
        int from = currentNode();
        if (from < 0) { nodes[ARCH].requestFocus(); return; }
        boolean left = key == KeyEvent.KEYCODE_DPAD_LEFT, right = key == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean up = key == KeyEvent.KEYCODE_DPAD_UP, down = key == KeyEvent.KEYCODE_DPAD_DOWN;
        // The header reaches the favourites' second, next-to-last and last tile, however many there are (four to six;
        // focusFav keeps to the row on a TV with fewer apps).
        int to = -1, fav = -1;
        int n = favTiles.size(), last = n - 1;
        // While the live panel shows it stands for the favourites and More rows it covers.
        boolean panel = nodes[PANEL] != null;
        boolean fullShown = panel && nodes[FULL].getVisibility() == View.VISIBLE;
        if (down && (from == FULL || from == OTHER || from == STOP)) {
            foldLive();
            return;
        }
        switch (from) {
            case ARCH: if (right && !panel) fav = 0; else to = right ? PANEL : up ? LIVE : -1; break;
            // With the live panel, Down from Live goes straight to it; the fast chip is Up from the panel.
            case LIVE:
                if (down && !panel && !shown(FAST)) fav = 0;
                else to = left ? ARCH : right ? RADIO : down ? (panel ? PANEL : FAST) : -1;
                break;
            case RADIO:
                if (down && !panel && !shown(FAST)) fav = 1;
                else to = left ? LIVE : right ? WIFI : down ? (shown(FAST) ? FAST : PANEL) : -1;
                break;
            case WIFI:
                if (down && !panel) fav = n > 4 ? last - 1 : 2;
                else to = left ? RADIO : right ? (nodes[INPUTS] != null ? INPUTS : NIGHT) : down ? PANEL : -1;
                break;
            case INPUTS: if (down) fav = last; to = left ? WIFI : right ? NIGHT : down ? belowHeader(panel) : -1; break;
            case NIGHT: if (down) fav = last; to = left ? (nodes[INPUTS] != null ? INPUTS : WIFI) : right ? SETTINGS : down ? belowHeader(panel) : -1; break;
            case SETTINGS: if (down) fav = last; to = left ? NIGHT : down ? belowHeader(panel) : -1; break;
            case PANEL: to = left ? ARCH : up ? (shown(FAST) ? FAST : LIVE) : down ? (fullShown ? FULL : OTHER) : -1; break;
            // Full screen, the other mosque and Stop sit under the panel's end corner, in the row of the arch's
            // foot button. Full screen is hidden while the video couldn't play.
            case FULL: to = left ? ARCH : right ? OTHER : up ? PANEL : -1; break;
            case OTHER: to = left ? (fullShown ? FULL : ARCH) : right ? STOP : up ? PANEL : -1; break;
            case STOP: to = left ? OTHER : up ? PANEL : -1; break;
            // The fast chip on the date's line, at the courtyard's start; the update chip under Settings.
            case FAST: if (down) fav = 0; to = left ? ARCH : up ? LIVE : down && panel ? PANEL : -1; break;
            case UPDATE: if (down) fav = last; to = up ? SETTINGS : down && panel ? PANEL : -1; break;
            case FAV: {
                int i = favTiles.indexOf(getCurrentFocus());
                if (left) { if (i == 0) to = ARCH; else fav = i - 1; }
                else if (right) { if (i < last) fav = i + 1; }
                // The way back up from each header button lands on the tile it came down to.
                else if (up) {
                    int end = Math.max(3, last);
                    to = i == end ? (shown(UPDATE) ? UPDATE : SETTINGS) : i == end - 1 ? WIFI
                        : i > 0 ? RADIO : shown(FAST) ? FAST : LIVE;
                }
                // Down to the More tile below: four skip the middle, five keep to their own side of it, six sit
                // straight over the six below.
                else to = moreBelow((n <= 4 ? new int[] {0, 1, 3, 4} : n == 5 ? new int[] {0, 1, 3, 4, 5}
                    : new int[] {0, 1, 2, 3, 4, 5})[i]);
                break;
            }
            default: {
                // More holds only real apps, then All apps: ALL stands right after the last one shown.
                int i = from == ALL ? moreCount() : from - M0;
                if (left) to = i == 0 ? ARCH : M0 + i - 1;
                else if (right) to = from == ALL ? -1 : i + 1 < moreCount() ? from + 1 : ALL;
                else if (up) fav = lastFav;
            }
        }
        if (to >= 0) {
            if (shown(to)) nodes[to].requestFocus();
        } else if (fav >= 0) {
            focusFav(fav);
        }
    }

    /** The apps shown in More (its first tiles; the rest are gone). */
    private int moreCount() {
        int n = 0;
        while (n < 5 && shown(M0 + n)) n++;
        return n;
    }

    /** The More tile under column {@code col}, or All apps where the apps run out before it. */
    private int moreBelow(int col) {
        return col < moreCount() ? M0 + col : ALL;
    }

    /** Down from the header's end: the update chip if it shows, else the live panel; -1 for the last favourite. */
    private int belowHeader(boolean panel) {
        return shown(UPDATE) ? UPDATE : panel ? PANEL : -1;
    }

    private int currentNode() {
        View f = getCurrentFocus();
        // Nothing focused is no node: nodes[FAV] is never set, so the loop below would answer FAV for it.
        if (f == null) return -1;
        if (favTiles.contains(f)) return FAV;
        for (int i = 0; i < NODES; i++) if (nodes[i] == f) return i;
        return -1;
    }

    // ---------------------------------------------------------------- apps

    private String appsKey() {
        return Apps.favourites(this) + "|" + Apps.installed(this).size();
    }
}
