package tv.afnon.home;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.os.ParcelFileDescriptor;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * What the phone installer (installer/) reads and sets, over ADB's shell. One stable contract, so a new Afnon
 * needs no new installer: the installer asks the TV for its cities, apps and buttons instead of keeping copies.
 * Guarded by android.permission.DUMP, which the shell holds and ordinary apps can't, so only ADB reaches it.
 *
 * <pre>
 * content query --uri content://tv.afnon.home.setup/info     {"version","api","city","locale","adhan",...}
 * content query --uri content://tv.afnon.home.setup/cities   [{"id","ar","en","countryAr","countryEn","region"}]
 * content query --uri content://tv.afnon.home.setup/regions  [{"ar","en"}]
 * content query --uri content://tv.afnon.home.setup/apps     [{"p","ar","en","fav"}]   fav: slot 0-5 (0-3 before API 4), or -1
 * content query --uri content://tv.afnon.home.setup/keys     [{"key","p"}]
 * content query --uri content://tv.afnon.home.setup/prefs    every saved setting, {"name":value} (API 5)
 * content read  --uri content://tv.afnon.home.setup/icon/&lt;package&gt;   a 96 px PNG
 * content insert --uri content://tv.afnon.home.setup/settings --bind name:s:&lt;name&gt; --bind value:s:&lt;value&gt;
 *     city (an id from cities) · locale (ar|en|id|system; id since API 4) ·
 *     favourites (packages, comma-separated, at most 6; at most 4 before API 4) ·
 *     keys (KEY=package pairs, comma-separated; KEY is a keycode name or number) · adhan · remind_voice ·
 *     announce (on|off) · wifi_name (API 2: the Wi-Fi network's name as `cmd wifi status` gives it, kept for the
 *     network the TV is on now, for Home's pill where Location is off; the insert returns null off Wi-Fi) ·
 *     update_channel (API 3: stable|dev, Afnon's updates; info gives it as "channel") ·
 *     key_filter (API 5: auto|on|off, see FirmwareKeys) · redirects (API 5: from=to package pairs, see Redirects)
 * info's "asset" (API 4): this build's file in a release, afnon.apk or afnon-live.apk, which share a version.
 * </pre>
 * Each query is one row with one column, "json". Bump {@link #API} when the contract changes; never break it.
 */
public final class SetupProvider extends ContentProvider {
    /**
     * 4: this fork's 2 and 3 (wifi_name, update_channel) with egyjs's 2 (six favourites, locale id). 5: prefs,
     * key_filter and redirects, which took `run-as` while releases were debuggable.
     */
    static final int API = 5;
    private static final int ICON_PX = 96;

    @Override
    public boolean onCreate() {
        warmUp(getContext());
        return true;
    }

    /**
     * Android makes providers before any screen, so this runs first: what Home reads next and the TV is slow to load the
     * first time (the language's names and sorting, today's Hijri date) loads on a spare core while Android still
     * opens the screen. Home waits only for what isn't ready yet; nothing depends on it.
     */
    private static void warmUp(Context c) {
        if (c == null) return;
        new Thread(() -> {
            try {
                Text t = Screen.loadText(c);
                new java.text.SimpleDateFormat("d MMMM yyyy", t.locale()).format(new java.util.Date());
                new PrayerDay(c, new java.util.Date());
                java.text.Collator.getInstance(t.locale());
            } catch (RuntimeException ignored) {
                // Home loads it itself.
            }
        }, "warm-up").start();
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] args, String sort) {
        Context c = getContext();
        if (c == null) return null;
        Object json;
        try {
            switch (first(uri)) {
                case "info": json = info(c); break;
                case "cities": json = cities(); break;
                case "regions": json = regions(); break;
                case "apps": json = apps(c); break;
                case "keys": json = keys(c); break;
                case "prefs": json = new JSONObject(Prefs.of(c).getAll()); break;
                default: return null;
            }
        } catch (JSONException e) {
            return null;
        }
        MatrixCursor out = new MatrixCursor(new String[] {"json"});
        out.addRow(new Object[] {json.toString()});
        return out;
    }

    private static JSONObject info(Context c) throws JSONException {
        String version;
        try {
            version = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            version = "";
        }
        return new JSONObject()
            .put("version", version)
            .put("api", API)
            .put("channel", Updates.dev(c) ? "dev" : "stable")
            .put("asset", Updates.ASSET)
            .put("city", Prefs.city(c).id)
            .put("locale", Prefs.of(c).getString("locale", "system"))
            .put("adhan", Prefs.adhan(c))
            .put("remind_voice", Prefs.remindVoice(c))
            .put("announce", Prefs.announce(c));
    }

    private static JSONArray cities() throws JSONException {
        JSONArray a = new JSONArray();
        for (Prefs.City city : Prefs.CITIES) {
            a.put(new JSONObject().put("id", city.id).put("ar", city.ar).put("en", city.en)
                .put("countryAr", city.countryAr).put("countryEn", city.countryEn).put("region", Prefs.region(city)));
        }
        return a;
    }

    private static JSONArray regions() throws JSONException {
        String[] ar = new Text(true, false).regions(), en = new Text(false, false).regions();
        JSONArray a = new JSONArray();
        for (int i = 0; i < ar.length; i++) a.put(new JSONObject().put("ar", ar[i]).put("en", en[i]));
        return a;
    }

    private static JSONArray apps(Context c) throws JSONException {
        Text ar = new Text(true, false), en = new Text(false, false);
        List<String> favs = Apps.slots(c, en);
        JSONArray a = new JSONArray();
        for (String p : Apps.installed(c)) {
            a.put(new JSONObject().put("p", p).put("ar", Apps.name(c, ar, p)).put("en", Apps.name(c, en, p))
                .put("fav", favs.indexOf(p)));
        }
        return a;
    }

    private static JSONArray keys(Context c) throws JSONException {
        JSONArray a = new JSONArray();
        for (String[] k : RemoteKeys.keys(c)) a.put(new JSONObject().put("key", k[0]).put("p", k[1]));
        return a;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        Context c = getContext();
        if (c == null || values == null || !"settings".equals(first(uri))) return null;
        String name = values.getAsString("name"), value = values.getAsString("value");
        if (name == null || value == null) return null;
        boolean on = "on".equals(value) || "true".equals(value) || "1".equals(value);
        switch (name) {
            case "city":
                for (int i = 0; i < Prefs.CITIES.length; i++) if (Prefs.CITIES[i].id.equals(value)) Prefs.setCity(c, i);
                break;
            case "locale":
                if (Arrays.asList("ar", "en", "id", "system").contains(value)) Prefs.of(c).edit().putString("locale", value).apply();
                break;
            case "favourites": {
                List<String> favs = new ArrayList<>();
                for (String p : value.split(",")) if (!p.trim().isEmpty() && favs.size() < Apps.FAVOURITES_MAX) favs.add(p.trim());
                Apps.saveFavourites(c, favs);
                break;
            }
            case "keys":
                Prefs.of(c).edit().putString("keys", value).commit();
                new Handler(Looper.getMainLooper()).post(RemoteKeys::reload);
                break;
            case "key_filter":
                if (!Arrays.asList("auto", "on", "off").contains(value)) return null;
                Prefs.of(c).edit().putString("key_filter", value).commit();
                new Handler(Looper.getMainLooper()).post(RemoteKeys::reload);
                break;
            case "redirects": Prefs.of(c).edit().putString("redirects", value).apply(); break;
            case "adhan": Prefs.setAdhan(c, on); break;
            case "remind_voice": Prefs.setRemindVoice(c, on); break;
            case "announce": Prefs.setAnnounce(c, on); break;
            case "update_channel":
                if (!"dev".equals(value) && !"stable".equals(value)) return null;
                Updates.setDev(c, "dev".equals(value));
                break;
            case "wifi_name":
                if (!WifiName.remember(c, value.trim())) return null;
                break;
            default: return null;
        }
        return uri;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        Context c = getContext();
        List<String> parts = uri.getPathSegments();
        if (c == null || parts.size() != 2 || !"icon".equals(parts.get(0))) throw new FileNotFoundException(uri.toString());
        Drawable d = Apps.icon(c, parts.get(1));
        if (d == null) throw new FileNotFoundException(parts.get(1));
        Bitmap b = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, ICON_PX, ICON_PX);
        d.draw(new Canvas(b));
        try {
            ParcelFileDescriptor[] pipe = ParcelFileDescriptor.createPipe();
            new Thread(() -> {
                try (OutputStream out = new ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])) {
                    b.compress(Bitmap.CompressFormat.PNG, 100, out);
                } catch (IOException ignored) {
                    // The reader went away.
                }
            }).start();
            return pipe[0];
        } catch (IOException e) {
            throw new FileNotFoundException(e.getMessage());
        }
    }

    private static String first(Uri uri) {
        List<String> parts = uri.getPathSegments();
        return parts.isEmpty() ? "" : parts.get(0);
    }

    @Override public String getType(Uri uri) { return null; }
    @Override public int delete(Uri uri, String selection, String[] args) { return 0; }
    @Override public int update(Uri uri, ContentValues values, String selection, String[] args) { return 0; }
}
