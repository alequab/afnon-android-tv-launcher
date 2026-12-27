package tv.afnon.installer;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * An LG TV: which of its two Afnons it takes, then the steps for that one. An LG takes apps from its own store or from
 * a computer, so nothing is installed from here. The steps can be sent on to that computer, with the TV's address and
 * the newest version already in their commands.
 */
final class Lg {
    /** The two LG editions: an app for any LG TV, and the Home screen of a rooted one. */
    static final String LITE = "alequab/afnon-webos", HOME = "alequab/afnon-lg";
    /** What the commands name until GitHub has said which version is the newest, and until an address is typed. */
    private static final String LITE_VERSION = "1.0.2", NO_ADDRESS = "TV_IP";

    private final MainActivity a;
    private String version = LITE_VERSION, address = NO_ADDRESS;
    /** Each command on the page and how it reads now: typed again when the address or the version changes. */
    private final List<Runnable> commands = new ArrayList<>();
    /** The steps, to be sent as text. */
    private final List<View[]> steps = new ArrayList<>();
    private final List<Integer> titles = new ArrayList<>();

    Lg(MainActivity a) {
        this.a = a;
    }

    /** Which LG: as it was sold, or rooted. */
    void start() {
        page(R.string.lg_title, R.string.lg_lead, a::showKinds);
        a.add(a.choice(R.string.lg_sold, R.string.lg_sold_body, () -> new Lg(a).lite()), 20);
        a.add(a.choice(R.string.lg_rooted, R.string.lg_rooted_body, () -> new Lg(a).home()), 12);
        a.foot(Ui.secondary(a, a.getString(R.string.back), v -> a.go(a::showKinds)));
    }

    /** Afnon LG Lite, through LG's Developer Mode (its README, "Install from GitHub"). */
    void lite() {
        page(R.string.lite_title, R.string.lite_lead, () -> new Lg(a).start());
        LinearLayout store = Ui.card(a);
        store.addView(Ui.label(a, a.getString(R.string.lite_store_title)));
        store.addView(Ui.small(a, a.getString(R.string.lite_store_body)), Ui.wide(a, 8));
        a.add(store, 18);
        step(R.string.lite_1_title, words(R.string.lite_1_body), onTv("Developer Mode"),
                words(R.string.lite_1_account), link("https://webostv.developer.lge.com"),
                words(R.string.lite_1_then), onTv("Dev Mode Status"));
        step(R.string.lite_2_title, words(R.string.lite_2_body), onTv("Key Server"));
        step(R.string.lite_3_title, words(R.string.lite_3_body), link("https://nodejs.org"),
                link("https://github.com/" + LITE + "/releases/latest"));
        step(R.string.lite_4_title, words(R.string.lite_4_body), addressField(), command(() ->
                "npm install -g @webos-tools/cli\n"
                + "ares-setup-device --add lg -i host=" + address + " -i port=9922 -i username=prisoner\n"
                + "ares-novacom --device lg --getkey\n"
                + "ares-install --device lg tv.afnon.lg_" + version + "_all.ipk"));
        step(R.string.lite_5_title, words(R.string.lite_5_body));
        foot(R.string.lite_title);
        int g = a.gen;
        a.work.execute(() -> {
            String tag = Setup.latestTag(LITE);
            if (tag != null) a.post(g, () -> {
                version = tag.replaceFirst("^v", "");
                retype();
            });
        });
    }

    /** Afnon LG, the Home screen of a rooted TV (its README, "Install"). */
    void home() {
        page(R.string.home_title, R.string.home_lead, () -> new Lg(a).start());
        step(R.string.home_1_title, words(R.string.home_1_body), link("https://cani.rootmy.tv"));
        step(R.string.home_2_title, words(R.string.home_2_body), link("https://nodejs.org"),
                command(() -> "npm install -g @webos-tools/cli"));
        step(R.string.home_3_title, words(R.string.home_3_body),
                link("https://github.com/" + HOME + "/archive/refs/heads/main.zip"),
                link("https://github.com/" + LITE + "/archive/refs/heads/main.zip"),
                words(R.string.home_3_then));
        step(R.string.home_4_title, words(R.string.home_4_body),
                command(() -> "powershell -ExecutionPolicy Bypass -File tools\\fetch-adhans.ps1"),
                words(R.string.home_4_then));
        step(R.string.home_5_title, words(R.string.home_5_body), addressField(),
                command(() -> "powershell -ExecutionPolicy Bypass -File tools\\install-tv.ps1 -Tv " + address),
                words(R.string.home_5_then));
        step(R.string.home_6_title, words(R.string.home_6_body));
        foot(R.string.home_title);
    }

    // The page

    private void page(int title, int lead, Runnable back) {
        a.frame(MainActivity.NONE, Hero.Mode.TV, a.getString(title), a.getString(lead));
        a.back = () -> a.go(back);
    }

    private void step(int title, View... lines) {
        titles.add(title);
        steps.add(lines);
        a.add(a.step(steps.size(), title, lines), steps.size() == 1 ? 18 : 10);
    }

    private void foot(int title) {
        a.foot(Ui.primary(a, a.getString(R.string.lg_send), v -> send(title)));
        a.foot(Ui.secondary(a, a.getString(R.string.back), v -> a.onBackPressed()));
    }

    private TextView words(int s) {
        return Ui.small(a, a.getString(s));
    }

    /** What the TV itself shows. LG's Developer Mode app is in English only. */
    private TextView onTv(String s) {
        return Ui.latin(Ui.path(a, s));
    }

    private TextView link(String url) {
        TextView t = Ui.link(a, url.replaceFirst("^https://", ""), v -> {
            try {
                a.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (ActivityNotFoundException noBrowser) {
                // The address stays on the page, to type elsewhere.
            }
        });
        t.setTag(url);
        return t;
    }

    private TextView command(Supplier<String> now) {
        TextView t = Ui.command(a, now.get());
        commands.add(() -> t.setText(now.get()));
        return t;
    }

    /** The TV's address, typed: it goes into the commands as it is typed, and is kept for the next time. */
    private EditText addressField() {
        EditText field = Ui.field(a, R.string.lg_address);
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        field.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable e) {
                String typed = e.toString().replaceAll("[^0-9A-Za-z.:-]", "");
                address = typed.isEmpty() ? NO_ADDRESS : typed;
                a.getPreferences(MainActivity.MODE_PRIVATE).edit().putString("last_lg", typed).apply();
                retype();
            }
        });
        field.setText(a.getPreferences(MainActivity.MODE_PRIVATE).getString("last_lg", ""));
        return field;
    }

    private void retype() {
        for (Runnable r : commands) r.run();
    }

    // For the computer

    /** The page as plain text: each step's title, words, links and commands, in order. */
    String text(int title) {
        StringBuilder text = new StringBuilder(a.getString(title)).append('\n');
        for (int i = 0; i < steps.size(); i++) {
            text.append('\n').append(i + 1).append(". ").append(a.getString(titles.get(i))).append('\n');
            for (View v : steps.get(i)) {
                if (v instanceof EditText) continue;
                text.append(v.getTag() instanceof String ? (String) v.getTag() : ((TextView) v).getText()).append('\n');
            }
        }
        return text.toString();
    }

    private void send(int title) {
        Intent i = new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text(title));
        a.startActivity(Intent.createChooser(i, null));
    }
}
