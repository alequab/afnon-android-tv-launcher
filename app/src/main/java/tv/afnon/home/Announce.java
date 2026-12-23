package tv.afnon.home;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;

import java.io.IOException;

/**
 * Short spoken lines in assets/announce: «حان الآن موعد صلاة …» with the reminder in this build (Settings → Reminders → Spoken
 * reminder), and «حان الآن موعد صلاة …» when a prayer's time begins with its adhan off (Announce the time). The
 * clips are recorded on the maintainer's PC by tools/fetch-announce.sh and never committed; a missing one plays
 * nothing. Whatever is playing is lowered for the three seconds, not paused.
 */
final class Announce {
    private Announce() {}

    /**
     * Clip names by prayer index; Sunrise has none. On Friday, Dhuhr is "jumuah", and Dhuhr's own clip while there
     * is no Jumu'ah recording.
     */
    private static final String[] NAMES = {"fajr", null, "dhuhr", "asr", "maghrib", "isha"};

    private static MediaPlayer player;
    private static AudioFocusRequest focus;
    /** What to say when {@link #player} finishes; null for nothing. */
    private static Runnable next;

    /**
     * The spoken reminder before a prayer. This build says «حان الآن موعد صلاة …» there too (now_), the user's
     * choice: «اقترب…» was only ever the computer voice, and the recorded lines have no before_ clips.
     */
    static void before(Context c, int prayer, boolean friday) {
        play(c, "now_", prayer, friday);
    }

    /** «حان الآن موعد صلاة …»: now_&lt;prayer&gt;.mp3. */
    static void now(Context c, int prayer, boolean friday) {
        play(c, "now_", prayer, friday);
    }

    /** «أوشك وقت صلاة … على الانتهاء», the current prayer's time is ending: end_&lt;prayer&gt;. */
    static void ending(Context c, int prayer, boolean friday) {
        play(c, "end_", prayer, friday);
    }

    /** Says a line once the one speaking now has finished, or at once when none is: a new line cuts an old one off. */
    static void after(Runnable line) {
        if (player == null) line.run();
        else next = line;
    }

    private static void play(Context c, String kind, int prayer, boolean friday) {
        if (prayer < 0 || prayer >= NAMES.length || NAMES[prayer] == null) return;
        String[] names = friday && prayer == PrayerDay.DHUHR ? new String[] {"jumuah", "dhuhr"} : new String[] {NAMES[prayer]};
        Context app = c.getApplicationContext();
        AudioAttributes attrs = new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build();
        MediaPlayer mp = null;
        // The recorded lines are .mp3 (tools/fetch-announce.sh); a recording of someone's own voice may be .wav,
        // or .flac, the same samples in less room (tools/pack-sounds.py); both stored as they are in the APK
        // (build.gradle) so they can be opened here.
        for (String name : names) {
            for (String ext : new String[] {".mp3", ".flac", ".wav"}) {
                if (mp != null) break;
                MediaPlayer p = new MediaPlayer();
                try (AssetFileDescriptor fd = app.getAssets().openFd("announce/" + kind + name + ext)) {
                    p.setAudioAttributes(attrs);
                    p.setDataSource(fd.getFileDescriptor(), fd.getStartOffset(), fd.getLength());
                    p.prepare();
                    mp = p;
                } catch (IOException | RuntimeException e) {
                    p.release();
                }
            }
        }
        // Not recorded on this build, or unreadable: say nothing, and leave a line that is speaking alone.
        if (mp == null) return;
        stop(app);
        // May-duck: the video or radio underneath gets quieter for a moment instead of stopping.
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(attrs)
            .build();
        AudioManager am = app.getSystemService(AudioManager.class);
        if (am != null) am.requestAudioFocus(focus);
        mp.setOnCompletionListener(p -> {
            Runnable then = next;
            stop(app);
            if (then != null) then.run();
        });
        player = mp;
        mp.start();
    }

    /** Ends a line that is still speaking and gives the sound back. */
    static void stop(Context c) {
        next = null;
        if (player != null) {
            Adhans.stop(player);
            player = null;
        }
        if (focus != null) {
            AudioManager am = c.getSystemService(AudioManager.class);
            if (am != null) am.abandonAudioFocusRequest(focus);
            focus = null;
        }
    }
}
