package tv.afnon.home;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Madhab;

/**
 * Interface strings for both locales, taken from the `t` tables in design/Home.dc.html. Indonesian is
 * {@link TextId}, which overrides each string here and is otherwise English (left to right, Latin fonts).
 */
class Text {
    final boolean ar;
    /** Eastern Arabic digits (٠١٢٣). Its own setting; defaults to on in Arabic. */
    final boolean eastern;
    /** American spelling in English (favorites, colors), when the city chosen in Location is in the United States. */
    final boolean us;

    /** The language code: "ar", "en" or "id". */
    final String lang;

    Text(boolean ar, boolean eastern) {
        this(ar, eastern, false);
    }

    Text(boolean ar, boolean eastern, boolean us) {
        this(ar, eastern, us, ar ? "ar" : "en");
    }

    Text(boolean ar, boolean eastern, boolean us, String lang) {
        this.ar = ar;
        this.eastern = eastern;
        this.us = us;
        this.lang = lang;
    }

    /**
     * English as written here (British), or in American spelling. Only the words the interface uses differ, so
     * a new string with one of them goes through this too.
     */
    String us(String s) {
        if (!us) return s;
        return s.replace("avourite", "avorite").replace("AVOURITE", "AVORITE")
            .replace("olour", "olor").replace("OLOUR", "OLOR");
    }

    /** Dates (month and weekday names) and A-to-Z order follow this. */
    java.util.Locale locale() {
        return ar ? java.util.Locale.forLanguageTag("ar-EG-u-nu-latn") : java.util.Locale.UK;
    }

    /** A city's name in this language. */
    String cityOf(Prefs.City c) {
        return ar ? c.ar : c.en;
    }

    /** A city's country in this language. */
    String countryOf(Prefs.City c) {
        return ar ? c.countryAr : c.countryEn;
    }

    String d(String s) {
        if (!eastern) return s;
        // "·" beside Eastern digits reads as a zero (٠); Arabic punctuation takes its own comma instead.
        s = s.replace(" · ", "، ");
        StringBuilder b = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            b.append(c >= '0' && c <= '9' ? (char) ('٠' + (c - '0')) : c);
        }
        return b.toString();
    }

    /** The " · " between parts of a line; a comma where "·" would sit beside Eastern digits. */
    String sep() { return d(" · "); }

    /** The arch verse's reference (An-Nisa 4:103), in the screen's digits like every other number. */
    String ref() { return ar ? d("النساء 103") : d("An-Nisa 4:103"); }
    String nextPrayer() { return ar ? "الصلاة القادمة" : "NEXT PRAYER"; }
    String today() { return ar ? "مواقيت اليوم والقبلة" : "Today & Qibla"; }
    String settings() { return ar ? "الإعدادات" : "Settings"; }
    /** The saved city in this language; set by {@link Screen#loadText}. */
    String cityName = "";
    String city() { return cityName; }
    String fav() { return ar ? "المفضلة" : us("FAVOURITES"); }
    String more() { return ar ? "المزيد" : "MORE"; }
    /** Home's tile: the label over the count. */
    String ampm(boolean am) { return ar ? (am ? "ص" : "م") : (am ? "AM" : "PM"); }
    String adhanAt() { return ar ? "الأذان" : "Adhan at"; }
    String nowTag() { return ar ? "الآن" : "NOW"; }
    String nextTag() { return ar ? "التالية" : "NEXT"; }
    String jumuahLabel() { return ar ? "صلاة الجمعة" : "JUMU'AH"; }
    String jumuah() { return ar ? "الجمعة" : "Jumu'ah"; }
    // Home while the TV's clock can't be right (Clock).
    String clockWrongTitle() { return ar ? "ساعة التلفاز غير مضبوطة" : "The TV's clock isn't set"; }
    String clockWrongBody() {
        return ar ? "لذلك توقفت مواقيت الصلاة والأذان حتى تُضبط. يضبطها التلفاز وحده حين يتصل بالإنترنت، أو تُضبط يدويًا من إعدادات التاريخ والوقت."
            : "So prayer times and the adhan are paused until it is. The TV sets it by itself once it is online, or set it by hand in Date & time.";
    }
    String clockSet() { return ar ? "ضبط التاريخ والوقت" : "Set date & time"; }
    String kahf() { return ar ? "سورة الكهف اليوم" : "Surat Al-Kahf today"; }
    /** Beside something else on the arch's line (Screen.dayNote), which has no room for both in full in English. */
    String kahfShort() { return ar ? "سورة الكهف اليوم" : "Al-Kahf today"; }
    /** Home's countdown to Ramadan, from 1 Rajab: one and two in words, 3-10 أيام, 11 and up يومًا. */
    String ramadanIn(int days) {
        if (!ar) return days == 1 ? "Ramadan tomorrow" : d("Ramadan in " + days + " days");
        if (days == 1) return "رمضان غدًا";
        if (days == 2) return "رمضان بعد يومين";
        return d("رمضان بعد " + days + (days <= 10 ? " أيام" : " يومًا"));
    }
    String iftarIn() { return ar ? "الإفطار بعد" : "IFTAR IN"; }
    String iftar() { return ar ? "الإفطار" : "Iftar"; }
    String iftarTag() { return ar ? "الإفطار" : "IFTAR"; }
    String suhoorTag() { return ar ? "الإمساك" : "SUHOOR"; }
    /** A Ramadan day, after its Fajr: the suhoor meant is tomorrow's. */
    String suhoorTomorrow(String time) { return d(ar ? "سحور الغد حتى " + time : "Tomorrow's suhoor ends " + time); }
    String suhoorEnds(String time) { return d(ar ? "السحور حتى " + time : "Suhoor ends " + time); }
    String comingSoon() { return ar ? "هذه الشاشة قادمة في التحديث التالي" : "This screen comes in the next update"; }

    String hintOk(String what) { return "OK  " + what; }
    String hintApps() { return ar ? "◀  التطبيقات" : "▶  Apps"; }
    String hintMore() { return ar ? "▼  المزيد" : "▼  More"; }
    String hintAllApps() { return ar ? "▼  كل التطبيقات" : "▼  All apps"; }
    String hintFavs() { return ar ? "▲  المفضلة" : us("▲  Favourites"); }
    String open(String app) { return ar ? "فتح " + app : "Open " + app; }
    String network() { return ar ? "إعدادات الشبكة" : "Network settings"; }

    // Inputs panel (design/Inputs.dc.html)
    String inputs() { return ar ? "مصادر الإدخال" : "Inputs"; }
    String inputSwitch() { return ar ? "تبديل" : "Switch"; }
    /** The panel's first row: the TV's own channels, from its built-in receiver. */
    String inputChannels() { return ar ? "قنوات التلفاز" : "TV channels"; }
    String inputOn() { return ar ? "متصل" : "Connected"; }
    String inputOff() { return ar ? "غير متصل" : "Not connected"; }

    // Screensaver (design/Screensaver.dc.html)
    /**
     * "in 27 min". Arabic counts take their proper forms: دقيقة واحدة، دقيقتين، ٣–١٠ دقائق، ١١+ دقيقة. An hour
     * or more reads as h:mm, as on Prayer day.
     */
    String inMinutes(long minutes, String hoursAndMinutes) {
        if (minutes >= 60) return in(hoursAndMinutes);
        if (!ar) return d("in " + minutes + " min");
        if (minutes <= 1) return "بعد دقيقة واحدة";
        if (minutes == 2) return "بعد دقيقتين";
        return d("بعد " + minutes + (minutes <= 10 ? " دقائق" : " دقيقة"));
    }

    // Reminder and call to prayer (design/Home.dc.html approach/now, design/ApproachVideo.dc.html)
    String apLabel() { return ar ? "اقتربت الصلاة" : "PRAYER APPROACHING"; }
    /** "Asr in 13 minutes". */
    String apTitle(String prayer, long minutes, String hoursAndMinutes) {
        if (!ar && minutes < 60) return d(prayer + " in " + minutes + (minutes == 1 ? " minute" : " minutes"));
        return prayer + " " + inMinutes(minutes, hoursAndMinutes);
    }
    String apSub(CharSequence time) { return d((ar ? "الأذان " : "Adhan at ") + time + (ar ? " · رجوع للإغلاق" : " · Back to dismiss")); }
    String apOk() { return ar ? "حسنًا" : "Got it"; }
    /** The prayer banner's gold pill, as the fast banner's suhoor pill; its gold bar shows how long it stays. */
    String adhanPill(CharSequence time) { return d((ar ? "الأذان " : "Adhan ") + time); }
    String bannerSub(CharSequence time, int seconds) {
        return d((ar ? "الأذان " : "Adhan ") + time + (ar ? " · يختفي خلال " + seconds + " ث" : " · hides in " + seconds + " s"));
    }
    // A voluntary fast tomorrow (Fasts), said the evening before.
    String fastLabel() { return ar ? "تذكير بالصيام" : "FASTING REMINDER"; }
    /** hijriDay is the fast's: the White Days are named first, second and last. */
    String fastTitle(int kind, int hijriDay) {
        switch (kind) {
            case Fasts.WHITE_DAYS:
                if (hijriDay == 13) return ar ? "غدًا أول الأيام البيض" : "First White Day tomorrow";
                if (hijriDay == 14) return ar ? "غدًا ثاني الأيام البيض" : "Second White Day tomorrow";
                return ar ? "غدًا آخر الأيام البيض" : "Last White Day tomorrow";
            case Fasts.DHUL_HIJJAH: return ar ? "غدًا من أيام ذي الحجة" : "Dhul-Hijjah fast tomorrow";
            case Fasts.ARAFAH: return ar ? "غدًا يوم عرفة" : "Arafah fast tomorrow";
            case Fasts.TASUA: return ar ? "غدًا يوم تاسوعاء" : "Tasu'a fast tomorrow";
            case Fasts.ASHURA: return ar ? "غدًا يوم عاشوراء" : "Ashura fast tomorrow";
            case Fasts.SHAWWAL: return ar ? "تبدأ غدًا ست من شوال" : "Six of Shawwal tomorrow";
            case Fasts.MONDAY: return ar ? "غدًا صيام الاثنين" : "Monday's fast tomorrow";
            default: return ar ? "غدًا صيام الخميس" : "Thursday's fast tomorrow";
        }
    }
    /** A line under the title, beside the dots; null for none. */
    String fastDetail(int kind, int hijriDay) {
        switch (kind) {
            case Fasts.DHUL_HIJJAH: return d(ar ? "اليوم " + hijriDay + " من 9، وآخرها يوم عرفة" : "Day " + hijriDay + " of 9, ending with Arafah");
            case Fasts.ARAFAH: return ar ? "لغير الحاج" : "For those not on Hajj";
            case Fasts.TASUA: return ar ? "وبعده يوم عاشوراء" : "Ashura the day after";
            case Fasts.SHAWWAL: return ar ? "ستة أيام، متتابعة أو متفرقة، حتى آخر شوال" : "Six days, together or apart, by the end of Shawwal";
            default: return null;
        }
    }
    /**
     * The hadith on the fast's virtue, checked word for word in the Shamela library (Humaidi's al-Jam' bayna
     * al-Sahihayn, Sahih Muslim, Sunan al-Tirmidhi), and its source; English gives the meaning.
     */
    String fastVirtue(int kind) {
        switch (kind) {
            case Fasts.WHITE_DAYS: return ar ? "«إذا صمت من الشهر ثلاثة أيام فصم ثلاث عشرة وأربع عشرة وخمس عشرة»"
                : "“If you fast three days of the month, fast the 13th, 14th and 15th.”";
            case Fasts.DHUL_HIJJAH: return ar ? "«ما العمل في أيام أفضل منها في هذه»"
                : "“No deeds on other days are better than deeds on these.”";
            case Fasts.ARAFAH: return ar ? "«صيام يوم عرفة، أحتسب على الله أن يكفر السنة التي قبله، والسنة التي بعده»"
                : "“Fasting the day of Arafah, I hope from Allah, expiates the year before it and the year after it.”";
            case Fasts.TASUA: return ar ? "«لئن بقيت إلى قابل لأصومن التاسع»"
                : "“If I live until next year, I will fast the ninth.”";
            case Fasts.ASHURA: return ar ? "«صيام يوم عاشوراء، أحتسب على الله أن يكفر السنة التي قبله»"
                : "“Fasting the day of Ashura, I hope from Allah, expiates the year before it.”";
            case Fasts.SHAWWAL: return ar ? "«من صام رمضان ثم أتبعه ستا من شوال، كان كصيام الدهر»"
                : "“Whoever fasts Ramadan and follows it with six of Shawwal, it is as fasting the whole year.”";
            case Fasts.MONDAY: return ar ? "«ذاك يوم ولدت فيه، ويوم بعثت، أو أنزل علي فيه»"
                : "“That is a day on which I was born, and a day on which I was sent, or revelation came to me.”";
            case Fasts.THURSDAY: return ar ? "«تعرض الأعمال يوم الاثنين والخميس، فأحب أن يعرض عملي وأنا صائم»"
                : "“Deeds are presented on Monday and Thursday, and I love that my deeds be presented while I am fasting.”";
            default: return null;
        }
    }
    String fastSource(int kind) {
        switch (kind) {
            case Fasts.WHITE_DAYS:
            case Fasts.THURSDAY: return ar ? "رواه الترمذي" : "al-Tirmidhi";
            case Fasts.DHUL_HIJJAH: return ar ? "رواه البخاري" : "al-Bukhari";
            default: return ar ? "رواه مسلم" : "Muslim";
        }
    }
    /** The fast's weekday and Hijri date ("الاثنين 13 جمادى الآخرة"), at the start of the banner's last row. */
    String fastDate(String weekday, int hijriDay, int hijriMonth) {
        return d(weekday + " " + hijriDay + " " + hijriMonths()[hijriMonth]);
    }
    /**
     * Home's chip and the screensaver's line: which fast, and which day of it, with its weekday while it is
     * tomorrow ("غدًا الاثنين: ثاني الأيام البيض"), or "today" from midnight until its Fajr. An empty weekday leaves
     * it out: after Maghrib the date beside it already carries that weekday, and "Thursday … tomorrow, Thu" reads as
     * a contradiction.
     */
    String fastHome(int kind, int hijriDay, String weekday, boolean tomorrow) {
        String name;
        switch (kind) {
            case Fasts.WHITE_DAYS:
                name = hijriDay == 13 ? (ar ? "أول الأيام البيض" : "First White Day")
                    : hijriDay == 14 ? (ar ? "ثاني الأيام البيض" : "Second White Day")
                    : (ar ? "آخر الأيام البيض" : "Last White Day");
                break;
            case Fasts.DHUL_HIJJAH: name = d(ar ? "صيام " + hijriDay + " ذي الحجة" : hijriDay + " Dhul-Hijjah fast"); break;
            case Fasts.ARAFAH: name = ar ? "يوم عرفة" : "Arafah fast"; break;
            case Fasts.TASUA: name = ar ? "يوم تاسوعاء" : "Tasu'a fast"; break;
            case Fasts.ASHURA: name = ar ? "يوم عاشوراء" : "Ashura fast"; break;
            case Fasts.SHAWWAL: name = ar ? "ست من شوال" : "Six of Shawwal"; break;
            case Fasts.MONDAY: name = ar ? "صيام الاثنين" : "Monday's fast"; break;
            default: name = ar ? "صيام الخميس" : "Thursday's fast";
        }
        // Monday's and Thursday's own fast: the weekday is already its name.
        boolean weekly = kind == Fasts.MONDAY || kind == Fasts.THURSDAY || weekday.isEmpty();
        if (ar) return (tomorrow ? (weekly ? "غدًا: " : "غدًا " + weekday + ": ") : "اليوم: ") + name;
        // English abbreviates the weekday, so the banner's title fits one line.
        String wd = weekday.length() > 3 ? weekday.substring(0, 3) : weekday;
        return name + (tomorrow ? (weekly ? " tomorrow" : " tomorrow, " + wd) : " today");
    }
    /**
     * A fast that falls on a Monday or Thursday: one fast, both intentions. Ibn Baz, asked whether one may intend the
     * Monday and a White Day together, answered for voluntary fasts «وافق خيرًا على خير» (Fatawa Nur ala al-Darb,
     * ed. al-Shuway'ir, 16/434-435; checked in the Shamela library).
     */
    String fastBoth(String weekday) {
        return ar ? "يوافق يوم " + weekday + "، فاجمع فيه بين النيتين" : "Also a " + weekday + ": one fast, both intentions";
    }
    String fastBothSource() {
        return ar ? "«وافق خيرًا على خير» ابن باز، فتاوى نور على الدرب" : "“Good upon good”: Ibn Baz, Fatawa Nur ala al-Darb";
    }
    /** Home's chip, read aloud by TalkBack: what OK on it does. */
    String fastChip() { return ar ? "تذكير الصيام" : "Fasting reminder"; }
    String fastRow() { return ar ? "تذكير الصيام" : "Fasting reminders"; }
    String fastHelp() { return ar ? "بعد كل صلاة قبل الصيام، والاثنين والخميس بعد المغرب" : "After each prayer before it; Mon and Thu after Maghrib"; }
    /** The row's list, in the order of Fasts' switches. */
    String[] fastSwitches() {
        return ar ? new String[] {d("الأيام البيض (13 و14 و15)"), d("أيام ذي الحجة (1 إلى 8)"), "يوم عرفة", "تاسوعاء", "عاشوراء", "ست من شوال", "الاثنين والخميس"}
                  : new String[] {"White Days (13, 14, 15)", "Days of Dhul-Hijjah (1 to 8)", "Day of Arafah", "Tasu'a", "Ashura", "Six of Shawwal", "Mondays and Thursdays"};
    }
    /** How many are on, as the row's value. */
    String fastValue(int on, int all) {
        if (on == 0) return wakeOff();
        if (on == all) return ar ? "الكل" : "All";
        return d(ar ? on + " من " + all : on + " of " + all);
    }
    String nowLabel() { return ar ? "حان الآن وقت صلاة" : "IT'S TIME FOR"; }
    String play() { return ar ? "تشغيل الأذان" : "Play adhan"; }
    String stop() { return ar ? "إيقاف الأذان" : "Stop adhan"; }
    String dismiss() { return ar ? "إغلاق" : "Dismiss"; }
    // Radio: Home's pill and card, the screen-off view, the screensaver line and the Settings section.
    String radio() { return ar ? "الإذاعة" : "Radio"; }
    String station(Radio.Station s) { return d(ar ? s.ar : s.en); }
    String stationWhere(Radio.Station s) { return d(ar ? s.whereAr : s.whereEn); }
    /** A station in a list: its name and place, since several are called إذاعة القرآن الكريم. */
    String stationChoice(Radio.Station s) { return s.reciter ? station(s) : station(s) + sep() + stationWhere(s); }
    String stationRow() { return ar ? "المحطة" : "Station"; }
    String[] stationGroups() {
        return ar ? new String[] {"إذاعات القرآن الكريم", "القرّاء"} : new String[] {"Quran radio stations", "Reciters"};
    }
    String radioStatus(int s) {
        switch (s) {
            case Radio.PLAYING: return ar ? "على الهواء" : "On air";
            case Radio.CONNECTING: return ar ? "جارٍ الاتصال…" : "Connecting…";
            case Radio.RETRYING: return ar ? "انقطع البث · نعيد المحاولة" : "Signal lost · retrying";
            case Radio.PAUSED: return ar ? "متوقفة للأذان" : "Paused for the adhan";
            default: return ar ? "متوقفة" : "Off";
        }
    }
    String radioPlay() { return ar ? "تشغيل" : "Play"; }
    String radioStop() { return ar ? "إيقاف" : "Stop"; }
    String screenOff() { return ar ? "إطفاء الشاشة" : "Screen off"; }
    String radioNote() {
        return d(ar ? "تستمر في الرئيسية وشاشة التوقف · تتوقف إذا شغّل تطبيق آخر صوتًا"
                    : "Keeps playing on Home and the screensaver · stops when another app plays sound");
    }
    String screenOffNote() {
        return d(ar ? "الشاشة مطفأة والإذاعة تعمل · اضغط أي زر للعودة" : "Screen off, radio playing · press any key to come back");
    }
    String hintClose() { return ar ? "رجوع  إغلاق" : "Back  Close"; }
    // Live from Makkah and Madinah (tcl-live only): Home's Live pill, its card and the video panel.
    String live() { return ar ? "مباشر" : "Live"; }
    String liveTitle() { return ar ? "الحرمان الشريفان" : "Makkah & Madinah"; }
    /** In the order of Live.MAKKAH, Live.MADINAH. */
    String[] livePlaces() { return ar ? new String[] {"مكة المكرمة", "المدينة المنورة"} : new String[] {"Makkah", "Madinah"}; }
    String liveStatus(int s) {
        return liveStatus(s, false);
    }
    /** retrying: connecting again after the stream dropped (Live.retrying). */
    String liveStatus(int s, boolean retrying) {
        if (s == Live.CONNECTING && retrying) return ar ? "انقطع البث، جارٍ إعادة الاتصال…" : "Dropped, reconnecting…";
        switch (s) {
            case Live.PLAYING: return ar ? "على الهواء" : "On air";
            case Live.FAILED: return ar ? "تعذّر تشغيل البث · OK للمحاولة مجددًا" : "Couldn't play · OK to try again";
            case Live.PAUSED: return ar ? "متوقف للأذان" : "Paused for the adhan";
            default: return ar ? "جارٍ الاتصال…" : "Connecting…";
        }
    }
    // Home's hints while the panel shows: to it from the arch, down to its buttons, and from them down to the apps.
    String hintLive() { return ar ? "◀  مباشر" : "▶  Live"; }
    String hintLiveButtons() { return ar ? "▼  الأزرار" : "▼  Buttons"; }
    String hintAppsDown() { return ar ? "▼  التطبيقات" : "▼  Apps"; }
    String liveRetry() { return ar ? "إعادة المحاولة" : "Try again"; }
    String fullScreen() { return ar ? "ملء الشاشة" : "Full screen"; }
    String fullScreenHint() {
        return ar ? "رجوع للخروج من ملء الشاشة     ▲  الجودة" : "Back to exit full screen     ▲  Quality";
    }
    String quality() { return ar ? "الجودة" : "Quality"; }
    /** A rendition by its picture height: "480p". */
    String quality(int height) { return d(height + "p"); }
    /** What an hour of a rendition costs in data, from its bits per second: "~650 MB/h", "~3.4 GB/h". */
    String perHour(long bitsPerSecond) {
        double mb = bitsPerSecond * 3600.0 / 8 / 1_000_000;
        boolean gb = mb >= 1000;
        String n = gb ? String.format(java.util.Locale.US, "%.1f", mb / 1000) : String.valueOf(Math.round(mb / 10) * 10);
        if (eastern) n = n.replace('.', '٫');
        return d("~" + n + (gb ? (ar ? " جيجا/ساعة" : " GB/h") : (ar ? " ميجا/ساعة" : " MB/h")));
    }
    String hintOkClose() { return ar ? "OK  إغلاق" : "OK  Close"; }
    String sectionRadio() { return ar ? "الإذاعة" : "Radio"; }
    String radioRowHelp(Radio.Station s) { return stationWhere(s) + (ar ? " · تحتاج إلى الإنترنت" : " · needs the internet"); }
    String afterAdhanRow() { return ar ? "بعد الأذان" : "After the adhan"; }
    String afterAdhanHelp() { return ar ? "تتوقف الإذاعة والبث المباشر أثناء الأذان ثم…" : "The radio and Live pause for the adhan, then…"; }
    String[] afterAdhanChoices() { return ar ? new String[] {"تُستأنف", "تبقى متوقفة"} : new String[] {"Resumes", "Stays off"}; }
    String radioDarkRow() { return ar ? "إطفاء الشاشة أثناء الاستماع" : "Screen off while listening"; }
    String radioDarkHelp() {
        return d(ar ? "تستمر الإذاعة · أي زر يعيد الشاشة"
                    : "The radio plays on · any key wakes it");
    }
    String[] radioDarkChoices() {
        return ar ? new String[] {"مع شاشة التوقف", "بعدها بـ 15 د", "أبدًا"} : new String[] {"With screensaver", "15 min later", "Never"};
    }

    /** The call screen's hint: how it closes by itself (Settings → Reminders); 0 is when the adhan ends. */
    String nowHint(int minutes) {
        if (minutes == 0) return d(ar ? "رجوع للإغلاق · يُغلق تلقائيًا بعد الأذان" : "Back to dismiss · closes by itself after the adhan");
        return d(ar ? "رجوع للإغلاق · يُغلق تلقائيًا بعد " + (minutes == 1 ? "دقيقة" : minutes + " دقائق")
                    : "Back to dismiss · closes by itself after " + minutes + " min");
    }
    String callCloseRow() { return ar ? "إغلاق شاشة الأذان" : "Close the call screen"; }
    String callCloseHelp() { return ar ? "ثم تعود إلى ما كنت تشاهده" : "Then back to what you were watching"; }
    /** In the order of the row's minutes: 0 (after the adhan), 1, 5, 10. */
    String[] callCloseChoices() {
        return ar ? new String[] {"بعد الأذان", "1 د", "5 د", "10 د"} : new String[] {"After adhan", "1 min", "5 min", "10 min"};
    }
    String wakeRow() { return ar ? "تشغيل التلفاز للأذان" : "Turn the TV on for the adhan"; }
    String wakeHelp() { return ar ? "يعمل التلفاز وحده من وضع الاستعداد ليؤذّن" : "Wakes the TV from standby to play the adhan"; }
    /** When Android has taken away Afnon's exact alarms (Android 12+), so nothing can wake the TV. */
    String wakeBlocked() {
        return ar ? "لا يعمل: النظام يمنع أفنون من ضبط المنبّهات" : "Not working: Android blocks Afnon's alarms";
    }
    String wakeOff() { return ar ? "إيقاف" : "Off"; }
    String wakeAll() { return ar ? "كل الصلوات" : "All prayers"; }
    /** The row's list, in the order of Wake.PRAYERS. */
    String[] wakePrayers() {
        return ar ? new String[] {"الفجر", "الظهر / الجمعة", "العصر", "المغرب", "العشاء"}
                  : new String[] {"Fajr", "Dhuhr / Jumu'ah", "Asr", "Maghrib", "Isha"};
    }
    String voiceRow() { return ar ? "صوت الأذان" : "Adhan voice"; }
    String voiceHelp() { return ar ? "لكل الصلوات عدا الفجر · يُسمع عند التنقل في القائمة" : "Every prayer but Fajr · plays as you move through the list"; }
    String fajrVoiceRow() { return ar ? "أذان الفجر" : "Fajr adhan"; }
    String fajrVoiceHelp() { return ar ? "يُفضَّل أذان فيه «الصلاة خير من النوم»" : "Best with “prayer is better than sleep”"; }

    // All apps (design/AllApps.dc.html)
    /** The same on Home's tile, which is narrow. */
    String allShort() { return allTitle(); }
    String allTitle() { return ar ? "كل التطبيقات" : "All apps"; }
    String back() { return ar ? "رجوع" : "Back"; }
    /** "Asr in", followed by the countdown. */
    String chip(String prayer) { return ar ? prayer + " بعد" : prayer + " in"; }
    String favNote(int position) {
        String[] ord = {"الأول", "الثاني", "الثالث", "الرابع", "الخامس", "السادس"};
        return ar ? "في المفضلة · " + ord[position - 1] : d(us("In favourites · position " + position));
    }
    String notFav() { return ar ? "اضغط مطولًا على OK لوضعه في المفضلة" : us("Hold OK to put it in favourites"); }
    String hintOpen() { return ar ? "OK  فتح" : "OK  Open"; }
    String hintHold() { return ar ? "اضغط OK مطولًا  ترتيب المفضلة أو الحذف" : "Hold OK  Arrange or uninstall"; }
    String moveEarlier() { return ar ? "تقديمه في المفضلة" : us("Move earlier in favourites"); }
    String moveLater() { return ar ? "تأخيره في المفضلة" : us("Move later in favourites"); }
    String putInPlaceOf(String app) { return ar ? "ضعه في المفضلة مكان " + app : us("Put in favourites instead of " + app); }
    String addFav() { return ar ? "أضفه إلى المفضلة" : us("Add to favourites"); }
    String removeFav() { return ar ? "أزله من المفضلة" : us("Remove from favourites"); }
    String uninstall() { return ar ? "إلغاء تثبيت التطبيق" : "Uninstall"; }
    String cancel() { return ar ? "إلغاء" : "Cancel"; }
    String favourite() { return ar ? "مفضل" : us("Favourite"); }

    // Prayer day (design/PrayerDay.dc.html)
    String dayTitle() { return ar ? "مواقيت اليوم" : "Today's prayers"; }
    String home() { return ar ? "الرئيسية" : "Home"; }
    String school(Madhab m) {
        if (m == Madhab.HANAFI) return ar ? "العصر: الحنفي" : "Asr: Hanafi";
        return ar ? "العصر: الجمهور (شافعي)" : "Asr: standard (Shafi‘i)";
    }

    String methodName(Method m) {
        switch (m.id) {
            case "UMM_AL_QURA": return ar ? "أم القرى، مكة المكرمة" : "Umm al-Qura, Makkah";
            case "MUSLIM_WORLD_LEAGUE": return ar ? "رابطة العالم الإسلامي" : "Muslim World League";
            case "KARACHI": return ar ? "جامعة العلوم الإسلامية، كراتشي" : "University of Islamic Sciences, Karachi";
            case "DUBAI": return ar ? "دبي" : "Dubai";
            case "KUWAIT": return ar ? "الكويت" : "Kuwait";
            case "QATAR": return ar ? "قطر" : "Qatar";
            case "NORTH_AMERICA": return ar ? "الجمعية الإسلامية لأمريكا الشمالية" : "ISNA, North America";
            case "MOON_SIGHTING_COMMITTEE": return ar ? "لجنة رؤية الهلال" : "Moonsighting Committee";
            case "SINGAPORE": return ar ? "سنغافورة" : "Singapore";
            case "OMAN_AWQAF": return ar ? "وزارة الأوقاف والشؤون الدينية، سلطنة عُمان" : "Ministry of Awqaf, Oman";
            case "MOROCCO_HABOUS": return ar ? "وزارة الأوقاف والشؤون الإسلامية، المملكة المغربية" : "Ministry of Habous, Morocco";
            default: return ar ? "الهيئة المصرية العامة للمساحة" : "Egyptian General Authority of Survey";
        }
    }

    /**
     * "Fajr angle 19.5° · Isha 17.5°", or Isha as minutes after Maghrib where the method fixes it that way, and
     * the minutes a method adds to Dhuhr, Asr and Maghrib, naming only the ones it changes.
     */
    String methodAngles(Method m) {
        CalculationParameters p = m.parameters();
        String fajr = (ar ? "زاوية الفجر " : "Fajr angle ") + deg(p.fajrAngle);
        String isha = p.ishaInterval > 0
            ? (ar ? "العشاء بعد المغرب بـ " + p.ishaInterval + " دقيقة" : "Isha " + p.ishaInterval + " min after Maghrib")
                // PrayerDay makes Umm al-Qura's 120 in Ramadan.
                + (m == Method.UMM_AL_QURA ? (ar ? " (120 في رمضان)" : " (120 in Ramadan)") : "")
            : (ar ? "العشاء " : "Isha ") + deg(p.ishaAngle);
        int[] add = m.dayAdjustments();
        int plus = add[0];
        String extra = "";
        if (plus == 0 || plus != add[1] || plus != add[2]) {
            String[] names = prayerNames();
            for (int i = 0; i < 3; i++) if (add[i] != 0) extra += " · " + names[PrayerDay.DHUHR + i] + " " + ltr("+" + add[i]) + (ar ? " د" : " min");
        } else extra = ar ? " · " + ltr("+" + plus) + (plus == 1 ? " دقيقة" : plus == 2 ? " دقيقتان" : plus <= 10 ? " دقائق" : " دقيقة") + " للظهر والعصر والمغرب"
                 : " · Dhuhr, Asr and Maghrib +" + plus + " min";
        return d(fajr + " · " + isha + extra);
    }

    /** Kept left to right inside an Arabic line, where a sign or a ° would otherwise change sides ("°135", "5+"). */
    static String ltr(String s) { return "\u2066" + s + "\u2069"; }
    static String deg(double v) { return ltr(trim(v) + "°"); }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v);
    }

    // Settings (design/Settings.dc.html)
    String sectionPrayer() { return ar ? "مواقيت الصلاة" : "Prayer times"; }
    String sectionAdjust() { return ar ? "تعديل المواقيت" : "Adjust the times"; }
    /** A time's adjustment between its − and + buttons: "+2", "0", "-3" (minutes). */
    String minutesSigned(int n) {
        // Left-to-right embedding: in an Arabic line the sign would otherwise land after the number ("2+").
        return "\u202A" + d(n > 0 ? "+" + n : String.valueOf(n)) + "\u202C";
    }
    /** Under each time's name: what it is with the adjustment (Fajr is tomorrow's after Isha), and what the buttons do. */
    String adjustTimeHelp(String time, boolean tomorrow) {
        return d(ar ? (tomorrow ? "غدًا " : "اليوم ") + time + " · بالدقائق، حتى 30 قبله أو بعده"
                    : (tomorrow ? "Tomorrow " : "Today ") + time + " · in minutes, up to 30 earlier or later");
    }
    String sectionReminders() { return ar ? "التنبيهات والأذان" : "Reminders & adhan"; }
    String sectionDisplay() { return ar ? "العرض واللغة" : "Display & language"; }
    String sectionNetwork(String ssid) { return ssid == null ? (ar ? "الشبكة" : "Network") : (ar ? "الشبكة · " : "Network · ") + ssid; }
    String sectionDevice() { return ar ? "إعدادات الجهاز" : "Device settings"; }
    String sectionNews() { return ar ? "ما الجديد" : "What's new"; }
    /** A release's heading on the What's new page: «أفنون 0.5» / "Afnon 0.5", in the chosen digits. */
    String newsVersion(String version) {
        return (ar ? "أفنون " : "Afnon ") + version(version);
    }
    /** A version number in the chosen digits, with the Arabic decimal mark beside Eastern digits. */
    /** A version as shown: "0.9.0.2", and a dev build "0.9.0.2 تجريبي 3" / "0.9.0.2 dev 3". */
    String version(String v) {
        int i = v == null ? -1 : v.indexOf("-dev.");
        String core = i < 0 ? v : v.substring(0, i), out = eastern ? d(core).replace('.', '٫') : core;
        return i < 0 ? out : out + (ar ? " تجريبي " : " dev ") + d(v.substring(i + 5));
    }
    /**
     * Settings → What's new, newest release first: each group is a version (its heading, newsVersion), then a few
     * short lines, the same lines in the same order in both languages. Each line goes through d(), so its numbers
     * follow the digits setting. Each release puts its group on top (gh.md, release step 3).
     */
    String[][] news() {
        if (ar) return new String[][] {
            {"0.12.0.1",
                "شاشة الأذان: ضغطتان على «إيقاف الأذان» لا تعيدان تشغيله",
                "الإعدادات: ما غيّرته ولم تحفظه بزر OK يعود كما كان إذا خرجت بزر الرئيسية",
                "الرئيسية لم تعد تُغلق إذا ضُغط السهم السفلي ولا شيء محدد"},
            {"0.12",
                "من أول رجب، تعدّ الرئيسية الأيام إلى رمضان",
                "شاشة التوقف: لم يعد الأذان يفوت إذا دخل وقت الصلاة وهي تعمل",
                "شاشة الأذان والتنبيه: لا يعمل زرّا OK والرجوع في أول ثانيتين ونصف، فلا يتوقف الأذان بالخطأ",
                "مواقيت اليوم: زر OK يفتح خياري الأذان، فلا تُوقفه ضغطة زائدة",
                "زر الرئيسية يغلق النوافذ والقوائم المفتوحة",
                "قائمة أصوات الأذان تُفتح دون صوت",
                "المفضلة أيقونات فقط: أيقونات أكبر"},
            {"0.11.2",
                "تلفاز TCL: لم يعد أفنون يمسح أزرار الريموت التي ضبطها التلفاز أو تطبيقات أخرى"},
            {"0.11.1",
                "لم تعد نقاط الحروف والحركات تُقطع",
                "رمضان: «سحور الغد» نهارًا، ووسما الإمساك والإفطار يصحّان في أول الشهر وآخره",
                "القبلة: مع تحديد اتجاه الغرفة، الرقم هو مقدار الالتفاف من التلفاز",
                "طريقة الحساب تذكر فقط الصلوات التي تزيد عليها دقائق",
                "تلميحات الأزرار تبدأ بالزر، وعلامة الدرجة بعد الرقم",
                "الوضع الليلي: الصف المحدد في مصادر الإدخال صار مقروءًا",
                "أندرويد 8: لم تعد الرئيسية تُغلق عند فتحها"},
            {"0.11",
                "سبعة أطقم ألوان من الإعدادات ← العرض واللغة",
                "شاشة التوقف: آيات القرآن الكريم بترتيب المصحف أو النزول، أو آية لكل يوم",
                "حتى ستة تطبيقات في المفضلة، ويمكن عرضها أيقونات فقط",
                "اللغة الإندونيسية",
                "الإنجليزية بالتهجئة الأمريكية لمدن الولايات المتحدة",
                "تطبيقات المفضلة غير المثبتة مؤقتًا لم تعد تُنسى"},
            {"0.10.0.2",
                "الإعدادات: ترى كل لون على الشاشة كلها قبل حفظه",
                "محطات الإذاعة: تجرّبها واحدة بعد أخرى، والقائمة تبقى مفتوحة",
                "السهمان الأيمن والأيسر ينقلان ثمانية صفوف في القوائم الطويلة",
                "يوم الجمعة تظهر سورة الكهف والأيام الباقية إلى رمضان معًا"},
            {"0.10.0.1",
                "أفنون يفتح أسرع ويستهلك ذاكرة أقل",
                "شاشة «تفاصيل اليوم»: أوقات النهي والاختيار، ونصف الليل والثلث الآخر",
                "حجم الخط يُقترح من حجم الشاشة وبُعد مكان الجلوس",
                "إذا كانت ساعة التلفاز غير مضبوطة، يقول أفنون ذلك بدل عرض مواقيت خاطئة",
                "قناة تحديث تجريبية لمن أرادها، من الإعدادات"},
            {"0.10",
                "كل التطبيقات: اضغط مطولًا على تطبيق ثبّته واختر إلغاء التثبيت"},
            {"0.9.0.1",
                "تذكير الصيام قبل يومه، مع زر بجانب التاريخ لمن فاته",
                "إذا وافق الصيام الاثنين أو الخميس، يذكّر بالجمع بين النيتين",
                "المحراب يبيّن أن أذان الصلاة القادمة متوقف",
                "تحديث أفنون من التلفاز، ولا يُثبَّت شيء إلا بموافقتك"},
            {"0.8.2",
                "قائمة مصادر الإدخال تبدأ بقنوات التلفاز (الريسيفر المدمج)، ولم يعد فيها مصدر AV"},
            {"0.8.1",
                "تلفاز شاومي: زر المصادر في الريموت يفتح قائمة مصادر الإدخال",
                "الأرقام الكبيرة بخط Marcellus مع الأرقام الغربية، والعدّ التنازلي ثابت لا يتحرك كل ثانية"},
            {"0.8",
                "تعديل المواقيت: كل وقت حتى 30 دقيقة قبله أو بعده، لمطابقة تقويم مسجدك",
                "التاريخ الهجري ويومه يتغيّران عند المغرب، ومعهما رمضان وتذكير سورة الكهف",
                "أم القرى: العشاء بعد المغرب بساعتين في رمضان",
                "المدن فوق خط العرض 48: الفجر والعشاء في حدود سُبع الليل من الشروق والمغرب",
                "أذانان جديدان: المسجد النبوي، وراغب مصطفى غلوش",
                "الوضع الليلي: ألوان أهدأ وأخفت للمشاهدة ليلًا، من الزر بجانب الإعدادات في الرئيسية "
                    + "أو من الإعدادات ← العرض واللغة",
                "أيقونات التطبيقات الأخرى أخفت ودافئة قليلًا في الوضع الليلي",
                "زر «المحطة» في بطاقة الإذاعة في الرئيسية",
                "من السعودية: إذاعة القرآن الكريم وإذاعة نداء الإسلام",
                "من عُمان: إذاعة القرآن الكريم",
                "المغرب: طريقة وزارة الأوقاف والشؤون الإسلامية و44 مدينة",
                "ثماني مدن أخرى في كندا منها هاليفاكس، وكوبنهاغن في الدنمارك",
                "زر «مصادر الإدخال» في الرئيسية، لأجهزة التحكم التي ليس فيها زر المصدر",
                "تلفاز TCL: زر المصدر في الريموت يُبقي شريط المصادر مفتوحًا",
                "القوائم لم تعد تقطع العنصر الأخير أو المحدد"},
            {"0.7",
                "عُمان: طريقة وزارة الأوقاف والشؤون الدينية، وإحدى عشرة مدينة أخرى",
                "إندونيسيا: 44 مدينة أخرى، وألباني في نيويورك",
                "يعود الأذان للعمل بعد أن يوقف تطبيق تنظيف أفنون",
                "لم تعد قائمة التطبيقات تعرض مداخل النظام الخاصة بالهاتف"},
            {"0.6",
                "مثبّت أفنون: ثبّت أفنون على التلفاز من هاتفك، دون حاسوب",
                "يعمل شاشةً رئيسية على Android TV وGoogle TV الأصليين",
                "لا يتوقف على تلفاز فيه أقل من أربعة تطبيقات"},
            {"0.5",
                "التنبيه قبل الصلاة بـ 5 أو 10 أو 15 أو 20 أو 30 دقيقة",
                "تذكير صوتي: «اقترب موعد صلاة …»",
                "«حان الآن موعد صلاة …» للصلاة التي أذانها متوقف",
                "تُغلق شاشة الأذان عند انتهائه، أو بعد 1 أو 5 أو 10 دقائق",
                "التاريخ الهجري أولًا، في الرئيسية ومواقيت اليوم",
                "مرجع الآية «النساء 103» بالأرقام المختارة"},
        };
        return new String[][] {
            {"0.12.0.1",
                "The call: pressing Stop twice no longer plays the adhan again",
                "Settings: a value you changed but did not save with OK goes back when you leave with the Home key",
                "Home no longer closes if Down is pressed while nothing is selected"},
            {"0.12",
                "From 1 Rajab, Home counts the days to Ramadan",
                "Screensaver: the adhan is no longer missed when a prayer begins while it shows",
                "The call and the reminder: OK and Back do nothing for the first 2.5 seconds, so the adhan isn't stopped by mistake",
                "Today & Qibla: OK opens the adhan's two choices, so an extra press doesn't turn it off",
                "The Home key closes open panels and lists",
                "The list of adhan voices opens in silence",
                "Favourites as icons only: larger icons"},
            {"0.11.2",
                "TCL: Afnon no longer clears the remote buttons that the TV or other apps set up"},
            {"0.11.1",
                "Arabic dots and vowel marks are no longer cut off",
                "Ramadan: tomorrow's suhoor by day, and the right suhoor and iftar tags on the first and last days",
                "Qibla: with the room direction set, the number is how far to turn from the TV",
                "Calculation method names only the prayers it adds minutes to",
                "Arabic key hints start with the key, and ° follows its number",
                "Night mode: the focused row in Inputs can be read",
                "Android 8: Home no longer closes as it opens"},
            {"0.11",
                "Seven colour schemes, in Settings → Display & language",
                "Screensaver: the Quran's verses, first to last or as revealed, or one verse a day",
                "Up to six favourite apps, which can show as icons only",
                "Bahasa Indonesia",
                "American English for cities in the United States",
                "Favourite apps that are not installed for a while are no longer forgotten"},
            {"0.10.0.2",
                "Settings: see each colour on the whole screen before saving it",
                "Radio stations: try one after another while the list stays open",
                "The left and right arrows move eight rows at a time in long lists",
                "On Fridays, Al-Kahf and the days left to Ramadan show together"},
            {"0.10.0.1",
                "Afnon opens faster and uses less memory",
                "A Day in detail screen: forbidden and chosen times, midnight and the last third of the night",
                "Text size suggested from the screen's size and how far you sit",
                "When the TV's clock isn't set, Afnon says so instead of showing wrong prayer times",
                "A dev update channel for those who want it, in Settings"},
            {"0.10",
                "All apps: hold OK on an app you installed and choose Uninstall"},
            {"0.9.0.1",
                "Fasting reminders before the day, and a button beside the date if you missed one",
                "When a fast falls on a Monday or Thursday, a line on joining both intentions",
                "The arch says when the next prayer's adhan is off",
                "Updates from the TV itself; nothing installs without your OK"},
            {"0.8.2",
                "The Inputs list starts with TV channels (the built-in receiver), and AV is no longer in it"},
            {"0.8.1",
                "Xiaomi TVs: the remote's Input button opens the list of inputs",
                "With Western digits the big numbers are in Marcellus, and the countdown no longer shifts every second"},
            {"0.8",
                "Adjust the times: each up to 30 minutes earlier or later, to match your mosque's timetable",
                "The Hijri date and its weekday turn at Maghrib, and Ramadan and the Al-Kahf reminder with them",
                "Umm al-Qura: Isha 2 hours after Maghrib in Ramadan",
                "Cities above 48°: Fajr and Isha within a seventh of the night of sunrise and Maghrib",
                "Two new adhans: Al-Masjid an-Nabawi and Ragheb Mustafa Ghalwash",
                "Night mode: calmer, dimmer colours for watching at night, from the button beside Home's Settings or "
                    + "Settings → Display & language",
                "Other apps' icons dimmer and a little warm in night mode",
                "A Station button on Home's radio card",
                "From Saudi Arabia: Holy Quran Radio and Nida Al-Islam Radio",
                "From Oman: Holy Quran Radio",
                "Morocco: the Ministry of Habous's method and 44 cities",
                "Eight more cities in Canada, Halifax among them, and Copenhagen in Denmark",
                "An Inputs button on Home, for remotes without a Source button",
                "TCL: the remote's Source button keeps the input bar open",
                "Lists no longer cut off their last or selected item"},
            {"0.7",
                "Oman: the Ministry of Awqaf's method and eleven more Omani cities",
                "Indonesia: 44 more cities; and Albany, New York",
                "The call to prayer comes back on after a TV cleaner force-stops Afnon",
                "Phone-only system entries no longer show in the app list"},
            {"0.6",
                "Afnon Installer: set up Afnon on a TV from your phone, no computer needed",
                "Works as Home on stock Android TV and Google TV",
                "No crash on a TV with fewer than four apps"},
            {"0.5",
                "Reminders 5, 10, 15, 20 or 30 minutes before each prayer",
                "Spoken reminder: «اقترب موعد صلاة …»",
                "«حان الآن موعد صلاة …» when a prayer's adhan is off",
                "The call screen closes when the adhan ends, or after 1, 5 or 10 minutes",
                "The Hijri date first, on Home and Today's prayers",
                "The verse reference «النساء 103» in the digits you chose"},
        };
    }
    String preview() { return ar ? "العصر اليوم بهذه الإعدادات" : "Asr today with these settings"; }
    String location() { return ar ? "الموقع" : "Location"; }
    String country() { return ar ? "الدولة" : "Country"; }
    String region() { return ar ? "المنطقة" : "Region"; }
    /** Location's first step, in the order of Prefs.REGIONS. */
    String[] regions() {
        return ar ? new String[] {"الدول العربية", "آسيا", "أوروبا", "الأمريكتان", "أفريقيا", "أوقيانوسيا"}
            : new String[] {"Arab world", "Asia", "Europe", "Americas", "Africa", "Oceania"};
    }
    String locationHelp(double lat, double lng) {
        String ns = lat >= 0 ? (ar ? "ش" : "N") : (ar ? "ج" : "S");
        String ew = lng >= 0 ? (ar ? "ق" : "E") : (ar ? "غ" : "W");
        return d(ltr(String.format(java.util.Locale.US, "%.2f°", Math.abs(lat))) + " " + ns + " · " + ltr(String.format(java.util.Locale.US, "%.2f°", Math.abs(lng))) + " " + ew
            + (ar ? " · يُختار من القائمة" : " · chosen from the list"));
    }
    String place(String city, String country) { return city + (ar ? "، " : ", ") + country; }
    String method() { return ar ? "طريقة الحساب" : "Calculation method"; }
    String asrSchool() { return ar ? "مذهب العصر" : "Asr school"; }
    String asrSchoolHelp() { return ar ? "يغيّر وقت العصر فقط" : "Only changes the Asr time"; }
    String[] asrSchools() { return ar ? new String[] {"الجمهور", "الحنفي"} : new String[] {"Standard", "Hanafi"}; }
    String hijriAdjust() { return ar ? "تعديل التاريخ الهجري" : "Hijri date adjustment"; }
    String hijriToday(String date) { return (ar ? "اليوم: " : "Today: ") + date; }
    String days(int n) {
        String sign = n > 0 ? "+" : "";
        if (!ar) return d(sign + n + (Math.abs(n) == 1 ? " day" : " days"));
        return d(sign + n + (Math.abs(n) == 2 ? " يومان" : " يوم"));
    }
    String roomRow() { return roomTitle(); }
    String roomHelp() { return ar ? "لمعرفة القبلة بالنسبة لمكان جلوسك" : "So the Qibla is shown from where you sit"; }
    String notSet() { return ar ? "لم يُحدَّد" : "Not set"; }
    String remind() { return ar ? "التنبيه قبل الصلاة" : "Remind me before prayer"; }
    String remindHelp() { return ar ? "على الرئيسية وفوق الفيديو" : "On Home and over video"; }
    String[] remindChoices() {
        return ar ? new String[] {"5 د", "10 د", "15 د", "20 د", "30 د", "إيقاف"}
                  : new String[] {"5 min", "10 min", "15 min", "20 min", "30 min", "Off"};
    }
    String remindVoiceRow() { return ar ? "تذكير صوتي" : "Spoken reminder"; }
    /** This build says «حان الآن» with the reminder (Announce.before plays the now_ line). */
    String remindVoiceHelp() { return ar ? "«حان الآن موعد صلاة …» مع التذكير" : "Says «حان الآن موعد صلاة …» with the reminder"; }
    String announceRow() { return ar ? "إعلان دخول الوقت" : "Announce the time"; }
    String announceHelp() {
        return ar ? "«حان الآن موعد صلاة …» للصلاة التي أذانها متوقف" : "Says «حان الآن موعد صلاة …» when a prayer's adhan is off";
    }
    String adhanRow() { return ar ? "الأذان" : "Adhan"; }
    String adhanHelp() { return ar ? "يُشغَّل عند دخول الوقت · يمكن إيقافه لكل صلاة" : "Plays when the time begins · can be muted per prayer"; }
    // Settings → Display & language: the text size for where the viewer sits (Ui.suggestedText).
    String screenSizeRow() { return ar ? "حجم الشاشة" : "Screen size"; }
    String screenSizeHelp() { return ar ? "قطرها بالبوصة، كما على علبة التلفاز" : "Its diagonal in inches, as on the TV's box"; }
    /** What the TV reports (Ui.detectedInches): in words in Arabic, where a ″ after the number would jump sides. */
    String screenSizeDetected(int inches) {
        return ar ? d("يقول التلفاز إن قطره " + inches + " بوصة، ويمكن تغييره") : "The TV says it is " + inches + "″; change it if not";
    }
    /** A screen size choice: 43″; the last one means that size and larger. */
    String inches(int n, boolean andUp) { return "⁦" + d(n + "″" + (andUp ? "+" : "")) + "⁩"; }
    String distanceRow() { return ar ? "بُعد مكان الجلوس" : "Seat distance"; }
    String distanceHelp() { return ar ? "من الشاشة، تقريبًا" : "From the screen, roughly"; }
    /** A distance choice: 3 م / 3 m; the last one means that far and farther. */
    String meters(int n, boolean andUp) {
        if (ar) return d(n + " م") + (andUp ? " فأكثر" : "");
        return n + (andUp ? "+" : "") + " m";
    }
    String textSizeRow() { return ar ? "حجم الخط" : "Text size"; }
    String sizeRow() { return ar ? "حجم الشاشة والخط" : "Screen and text size"; }
    String sizeHelp() { return ar ? "حجم الخط يُقترح من حجم الشاشة وبُعد مكان الجلوس" : "Text size is suggested from the screen and how far you sit"; }
    String homePreview() { return ar ? "معاينة الرئيسية" : "Home preview"; }
    String[] textSizes() { return ar ? new String[] {"عادي", "كبير", "الأكبر"} : new String[] {"Normal", "Large", "Largest"}; }
    String textSizeHelp(String suggested) {
        return ar ? "المقترح لهذه الشاشة والمسافة: " + suggested : "Suggested for this screen and distance: " + suggested;
    }
    String language() { return ar ? "اللغة" : "Language"; }
    String languageHelp() { return ar ? "«التلفاز» يتبع لغة التلفاز" : "“TV” follows the TV's language"; }
    String[] languages() { return new String[] {ar ? "التلفاز" : "TV", "العربية", "English", "Indonesia"}; }
    String digits() { return ar ? "الأرقام" : "Digits"; }
    String clockRow() { return ar ? "الساعة" : "Clock"; }
    String clockHelp() { return ar ? "«التلفاز» يتبع إعداد الوقت في التلفاز" : "“TV” follows the TV's time setting"; }
    String[] clocks() { return ar ? new String[] {"التلفاز", "12 س", "24 س"} : new String[] {"TV", "12 h", "24 h"}; }
    // Colour schemes: Settings → Display → Colours. themes() names Tokens.THEMES, in the same order.
    String themeRow() { return ar ? "الألوان" : us("Colours"); }
    String themeHelp() { return ar ? "للوضع الليلي ألوانه الخاصة" : us("Night mode keeps its own colours"); }
    /** Over the colours' live view: by day, and while night mode is on. */
    String themeLead() { return ar ? "تنقّل بينها لترى كل لون على الشاشة قبل حفظه" : "Move through them to see each one on the screen before you save it"; }
    String themeNight() { return ar ? "الوضع الليلي يعمل الآن بألوانه الخاصة، وهذه ألوان النهار" : us("Night mode is on, with its own colours. These are the colours for the day"); }
    String[] themes() {
        return ar ? new String[] {"لازوردي", "زمردي", "زمردي داكن", "فيروزي", "عنابي", "برقوقي", "أسود الكسوة"}
            : new String[] {"Lapis", "Emerald", "Deep emerald", "Turquoise", "Burgundy", "Plum", "Kiswa black"};
    }
    // Night mode: Settings → Display, and the moon button beside Home's Settings.
    String nightRow() { return ar ? "الوضع الليلي" : "Night mode"; }
    String nightHelp() { return ar ? "ألوان أهدأ وأخفت للمشاهدة ليلًا" : us("Calmer, dimmer colours for watching at night"); }
    String homeOnWakeRow() { return ar ? "افتح أفنون عند تشغيل التلفاز" : "Open Afnon when the TV turns on"; }
    String homeOnWakeHelp() {
        return ar ? "بدل آخر تطبيق كان مفتوحًا، تظهر الصلاة القادمة أولًا" : "Instead of the last app, the next prayer comes first";
    }
    String nightOn() { return ar ? "تشغيل الوضع الليلي" : "Turn on night mode"; }
    String nightOff() { return ar ? "إيقاف الوضع الليلي" : "Turn off night mode"; }
    // Settings → Display → Screensaver, and its verses (Mushaf).
    String saverRow() { return ar ? "شاشة التوقف" : "Screensaver"; }
    /** In Prefs.SAVER_* order. */
    String[] savers() {
        return ar ? new String[] {"الصلاة القادمة", "آيات القرآن بترتيب المصحف", "آيات القرآن بترتيب النزول",
            "آية اليوم"}
            : new String[] {"Next prayer", "Quran, first surah to last", "Quran, in order of revelation",
                "Verse of the day"};
    }
    String saverPrayerHelp() { return ar ? "الوقت والتاريخ والصلاة القادمة" : "The time, the date and the next prayer"; }
    /** Where the verses carry on from. */
    String saverVerseHelp(int surah, int ayah) { return ar ? "يتابع من " + verseRef(surah, ayah) : "Carries on from " + verseRef(surah, ayah); }
    String saverDayHelp() { return ar ? "آية واحدة طوال اليوم، والتي تليها غدًا" : "The same verse all day, the next one tomorrow"; }
    /** The verses' second list: carry on, or start from a surah. */
    String saverStart() { return ar ? "البدء من" : "Start from"; }
    String saverResume(int surah, int ayah) { return ar ? "المتابعة من " + verseRef(surah, ayah) : "Carry on from " + verseRef(surah, ayah); }
    String surahChoice(int surah) { return d(surah + ". " + (ar ? Mushaf.SURAH_AR : Mushaf.SURAH_EN)[surah - 1]); }
    String saverTimeRow() { return ar ? "الوقت والصلاة القادمة تحت الآية" : "Time and next prayer under the verse"; }
    String saverTimeHelp() { return ar ? "عند الإيقاف تظهر الآية وحدها" : "Off: the verse alone"; }
    /** A verse's reference, as the arch's (ref): "Al-Baqarah 2:255", «البقرة ٢٥٥». */
    String verseRef(int surah, int ayah) {
        return d(ar ? Mushaf.SURAH_AR[surah - 1] + " " + ayah : Mushaf.SURAH_EN[surah - 1] + " " + surah + ":" + ayah);
    }
    String favIconsRow() { return ar ? "المفضلة أيقونات فقط" : us("Favourites as icons only"); }
    String favIconsHelp() { return ar ? "اسم التطبيق في التلميح أسفل الشاشة" : "The app's name shows in the hints below"; }
    String networkRow() { return ar ? "إعدادات الشبكة في التلفاز" : "TV network settings"; }
    String networkHelp() { return ar ? "واي فاي وإيثرنت" : "Wi-Fi and Ethernet"; }
    String deviceRow() { return ar ? "إعدادات التلفاز" : "TV settings"; }
    String deviceHelp() { return ar ? "الصورة والصوت والتطبيقات والنظام" : "Picture, sound, apps and system"; }
    // Settings → Device → Afnon updates (Updates): one check a day, and OK there; nothing installs without OK.
    String updateRow() { return ar ? "تحديث أفنون" : "Afnon updates"; }
    String channelRow() { return ar ? "قناة التحديث" : "Update channel"; }
    String[] channels() { return ar ? new String[] {"ثابتة", "تجريبية"} : new String[] {"Stable", "Dev"}; }
    String channelHelp(boolean dev, String current) {
        if (dev) return ar ? "نسخ الاختبار أيضًا، قبل صدورها للجميع" : "Test builds too, before everyone gets them";
        // Back on stable with a dev build: Android won't go to a lower version, so it waits for the release.
        if (current != null && current.contains("-dev.")) return ar ? "هذه نسخة تجريبية؛ يحل محلها الإصدار الثابت التالي"
            : "This is a test build; the next stable release replaces it";
        return ar ? "الإصدارات المكتملة فقط" : "Finished releases only";
    }
    /** The daily check's banner and Home's chip and card: a newer release, installed only on OK. */
    String updateOffer(String latest) { return ar ? "الإصدار " + version(latest) + " متاح" : "Version " + version(latest) + " is out"; }
    String updateWhere() { return ar ? "من زر التحديث في الرئيسية أو من الإعدادات" : "From Home's update button, or Settings"; }
    String updateChip(String latest) { return ar ? "تحديث " + version(latest) : "Update " + version(latest); }
    String updateNow() { return ar ? "تحديث الآن" : "Update now"; }
    String updateLater() { return ar ? "لاحقًا" : "Later"; }
    String updateDownloading(int percent) { return d((ar ? "جارٍ التنزيل " : "Downloading ") + percent) + (eastern ? "٪" : "%"); }
    String updateInstalling() { return ar ? "جارٍ التثبيت…" : "Installing…"; }
    String updateHelp(int state, int failure, String current, String latest) {
        String now = version(current);
        switch (state) {
            case Updates.LATEST: return ar ? "الإصدار " + now + " هو الأحدث" : "Version " + now + " is the latest";
            case Updates.AVAILABLE: return ar ? "الإصدار " + now + sep() + "الإصدار " + version(latest) + " متاح"
                : "Version " + now + sep() + version(latest) + " is out";
            case Updates.DOWNLOADING:
            case Updates.INSTALLING: return ar ? "يعود أفنون وحده بعد التثبيت" : "Afnon comes back by itself once installed";
            case Updates.NOT_ALLOWED: return ar ? "شغّل إعداد أفنون مرة أخرى للسماح بالتحديث" : "Run Afnon's setup again to allow updates";
            case Updates.FAILED:
                if (failure == Updates.OFFLINE) return ar ? "تعذّر الوصول إلى GitHub، تحقّق من الإنترنت" : "Couldn't reach GitHub; check the internet";
                if (failure == Updates.DOWNLOAD) return ar ? "انقطع التنزيل" : "The download stopped";
                return ar ? "رفض التلفاز تثبيت التحديث" : "The TV refused the update";
            default: return ar ? "الإصدار " + now + sep() + "يتحقق مرة يوميًا، ولا يُثبَّت شيء دون OK"
                : "Version " + now + sep() + "checks once a day, installs only on OK";
        }
    }
    String updateValue(int state, int percent, String latest) {
        switch (state) {
            case Updates.CHECKING: return ar ? "جارٍ التحقّق…" : "Checking…";
            case Updates.LATEST: return ar ? "محدَّث" : "Up to date";
            case Updates.AVAILABLE: return ar ? "تحديث إلى " + version(latest) : "Update to " + version(latest);
            case Updates.DOWNLOADING: return d((ar ? "جارٍ التنزيل " : "Downloading ") + percent) + (eastern ? "٪" : "%");
            case Updates.INSTALLING: return ar ? "جارٍ التثبيت…" : "Installing…";
            case Updates.FAILED:
            case Updates.NOT_ALLOWED: return ar ? "حاول مجددًا" : "Try again";
            default: return ar ? "تحقّق" : "Check";
        }
    }
    String hintMove() { return ar ? "▲▼  تنقل" : "▲▼  Move"; }
    /** The adhan voices: moving plays them. */
    String hintListen() { return ar ? "▲▼  استماع" : "▲▼  Listen"; }
    /** A list longer than it shows: as many rows at a time. */
    String hintFaster() { return ar ? "\u2066◀▶\u2069  تنقل أسرع" : "◀▶  Move faster"; }
    /** What lies beside the open list (the stations' other group). */
    String hintSide(String what) { return "\u2066◀▶\u2069  " + what; }
    String hintChange() { return ar ? "\u2066◀▶\u2069  تغيير القيمة" : "◀▶  Change value"; }
    String hintChoose() { return ar ? "OK  اختيار" : "OK  Choose"; }
    String hintBackMenu() { return ar ? "رجوع  القائمة" : "Back  Menu"; }
    String hintEdit() { return ar ? "OK  تعديل" : "OK  Edit"; }
    String hintSwitch() { return ar ? "OK  تشغيل/إيقاف" : "OK  On/Off"; }
    String hintSave() { return ar ? "OK  حفظ" : "OK  Save"; }
    String hintBackCancel() { return ar ? "رجوع  إلغاء" : "Back  Cancel"; }
    String saved() { return ar ? "✓  تم الحفظ" : "✓  Saved"; }
    String qibla() { return ar ? "القبلة" : "QIBLA"; }
    String north() { return ar ? "الشمال ▲" : "▲ North"; }
    String qiblaHint() { return ar ? "وجّه الشمال على البوصلة نحو الشمال الحقيقي" : "Line up the compass north with true north"; }
    String bellToggle() { return ar ? "تشغيل/إيقاف الأذان لهذه الصلاة" : "Adhan on/off for this prayer"; }
    String hintBackHome() { return ar ? "رجوع  الرئيسية" : "Back  Home"; }
    String bell(boolean on) { return ar ? (on ? "الأذان مفعّل" : "الأذان متوقف") : (on ? "Adhan on" : "Adhan off"); }
    String rowNow() { return ar ? "الآن" : "now"; }
    /** Sunrise is masculine in Arabic (الشروق مضى); the prayers are feminine (الصلاة مضت). */
    String passed(boolean sunrise) { return ar ? (sunrise ? "مضى" : "مضت") : "passed"; }
    String in(String duration) { return d(ar ? "بعد " + duration : "in " + duration); }

    /** "South-east · from Cairo" for a bearing in degrees from true north. */
    String qiblaDirection(double bearing) {
        return octant(bearing) + (ar ? " · من " : " · from ") + city();
    }

    String octant(double bearing) {
        String[] names = ar ? new String[] {"شمال", "شمال شرق", "شرق", "جنوب شرق", "جنوب", "جنوب غرب", "غرب", "شمال غرب"}
                            : new String[] {"North", "North-east", "East", "South-east", "South", "South-west", "West", "North-west"};
        return names[sector(bearing)];
    }

    /**
     * Where the Qibla is for someone facing the TV, from its angle clockwise from straight ahead. Right and left
     * are the viewer's own, so they never mirror with the layout.
     */
    String qiblaRelative(double clockwise) {
        String[] where = ar
            ? new String[] {"أمامك", "أمامك إلى اليمين", "على يمينك", "خلفك إلى اليمين", "خلفك", "خلفك إلى اليسار", "على يسارك", "أمامك إلى اليسار"}
            : new String[] {"ahead of you", "ahead, to your right", "to your right", "behind, to your right", "behind you",
                            "behind, to your left", "to your left", "ahead, to your left"};
        return (ar ? "القبلة " : "Qibla is ") + where[sector(clockwise)];
    }

    /** "North-west · 320°". */
    String bearingLabel(int degrees) { return d(octant(degrees) + " · " + deg(degrees)); }

    String facingLine(int facing) { return (ar ? "تجلس مواجهًا: " : "You face: ") + bearingLabel(facing); }
    String tvMarker() { return ar ? "التلفاز ▲" : "▲ TV"; }
    String roomButton(boolean set) { return ar ? (set ? "تغيير اتجاه الغرفة" : "حدّد اتجاه الغرفة") : (set ? "Change room direction" : "Set room direction"); }
    String roomTitle() { return ar ? "اتجاه الغرفة" : "Room direction"; }
    String roomTip() {
        return ar ? "قف مواجهًا للتلفاز، وافتح تطبيق البوصلة في هاتفك وأمسكه مستويًا أمامك، ثم اضبط الرقم هنا على ما تقرؤه. يكفي ذلك مرة واحدة ما دام التلفاز في مكانه."
                  : "Stand facing the TV, open the compass app on your phone and hold it flat in front of you, then set the number here to what it reads. Once is enough while the TV stays where it is.";
    }
    String roomKeys() { return ar ? d("\u2066◀ ▶\u2069  \u20665°\u2069     ▲ ▼  \u206645°\u2069     OK  حفظ     رجوع  إلغاء") : "◀ ▶  5°     ▲ ▼  45°     OK  Save     Back  Cancel"; }
    String hintQibla() { return ar ? "◀  القبلة" : "▶  Qibla"; }
    String hintTimes() { return ar ? "▶  المواقيت" : "◀  Times"; }

    private static int sector(double degrees) {
        return (int) Math.round(((degrees % 360) + 360) % 360 / 45) % 8;
    }

    /** Fajr, Sunrise, Dhuhr, Asr, Maghrib, Isha. */
    String[] prayerNames() {
        return ar ? new String[] {"الفجر", "الشروق", "الظهر", "العصر", "المغرب", "العشاء"}
                  : new String[] {"Fajr", "Sunrise", "Dhuhr", "Asr", "Maghrib", "Isha"};
    }

    String[] hijriMonths() {
        return ar ? new String[] {"محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
                                  "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"}
                  : new String[] {"Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani", "Jumada al-Ula",
                                  "Jumada al-Akhirah", "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qadah",
                                  "Dhu al-Hijjah"};
    }

    String hijriSuffix() { return ar ? " هـ" : " AH"; }

    // ---------------------------------------------------------------- The day in detail (DayTimesActivity)

    /** Arabic and English for the day-in-detail screen, by key. */
    private static final java.util.Map<String, String[]> DAY = new java.util.HashMap<>();
    static {
        String[][] rows = {
            {"title", "تفاصيل اليوم", "The day in detail"},
            {"open", "تفاصيل اليوم", "Day in detail"},
            // Windows: name, then why
            {"fajr", "وقت الفجر", "Fajr time"},
            {"fajr.why", "من طلوع الفجر الصادق حتى الشروق", "From true dawn until sunrise"},
            {"afterFajr", "نهي بعد صلاة الفجر", "Forbidden after Fajr prayer"},
            {"afterFajr.why", "لا نافلة بعد أن تصلّي الفجر حتى تطلع الشمس", "No voluntary prayer after Fajr until sunrise"},
            {"sunrise", "نهي عند الشروق", "Forbidden at sunrise"},
            {"sunrise.why", "حين تطلع الشمس حتى ترتفع قيد رمح · ≈ ربع ساعة، تقدير ابن عثيمين", "From sunrise until the sun is a spear's length up · ≈ 15 min, Ibn Uthaymeen's estimate"},
            {"duha", "الضحى", "Duha"},
            {"duha.why", "لا فريضة، والنافلة جائزة", "No obligatory prayer; voluntary prayer is allowed"},
            {"zenith", "نهي عند الزوال", "Forbidden at the zenith"},
            {"zenith.why", "حين يقوم قائم الظهيرة حتى تميل الشمس · ≈ عشر دقائق، تقدير ابن عثيمين", "While the sun stands at its height, until it turns · ≈ 10 min, Ibn Uthaymeen's estimate"},
            {"dhuhr", "وقت الظهر", "Dhuhr time"},
            {"dhuhr.why", "من الزوال حتى دخول العصر", "From noon until Asr begins"},
            {"asr", "العصر · وقت الاختيار", "Asr · chosen time"},
            {"asr.why", "صلِّها قبل أن تصفرّ الشمس", "Pray it before the sun turns yellow"},
            {"afterAsr", "نهي بعد صلاة العصر", "Forbidden after Asr prayer"},
            {"afterAsr.why", "لا نافلة بعد أن تصلّي العصر حتى تغرب الشمس", "No voluntary prayer after Asr until sunset"},
            {"yellow", "العصر · وقت الاضطرار", "Asr · necessity time"},
            {"yellow.why", "وقت نهي، ولا تؤخَّر العصر إليه إلا لعذر · يبدأ حين يبقى قدر رمح، ≈ ربع ساعة", "A forbidden time: delay Asr to it only with an excuse · it starts a spear's length before sunset, ≈ 15 min"},
            {"maghrib", "وقت المغرب", "Maghrib time"},
            {"maghrib.why", "من الغروب حتى مغيب الشفق", "From sunset until the twilight is gone"},
            {"isha", "العشاء · وقت الاختيار", "Isha · chosen time"},
            {"isha.why", "حتى نصف الليل", "Until the middle of the night"},
            {"ishaNeed", "العشاء · وقت الاضطرار", "Isha · necessity time"},
            {"ishaNeed.why", "من نصف الليل حتى الفجر، لا تؤخَّر إليه إلا لعذر", "Midnight to Fajr: only with an excuse"},
            // Evidence: the hadith behind each window, word for word (checked in Shamela), and its source
            {"q.fajr", "وَوَقْتُ صَلَاةِ الصُّبْحِ مِنْ طُلُوعِ الْفَجْرِ. مَا لَمْ تَطْلُعِ الشَّمْسُ", "وَوَقْتُ صَلَاةِ الصُّبْحِ مِنْ طُلُوعِ الْفَجْرِ. مَا لَمْ تَطْلُعِ الشَّمْسُ"},
            {"src.fajr", "مسلم 612", "Muslim 612"},
            {"q.afterFajr", "لَا صَلَاةَ بَعْدَ الصُّبْحِ حَتَّى تَرْتَفِعَ الشَّمْسُ", "لَا صَلَاةَ بَعْدَ الصُّبْحِ حَتَّى تَرْتَفِعَ الشَّمْسُ"},
            {"src.afterFajr", "البخاري 586", "al-Bukhari 586"},
            {"q.sunrise", "حِينَ تَطْلُعُ الشَّمْسُ بَازِغَةً حَتَّى تَرْتَفِعَ", "حِينَ تَطْلُعُ الشَّمْسُ بَازِغَةً حَتَّى تَرْتَفِعَ"},
            {"src.sunrise", "مسلم 831", "Muslim 831"},
            {"q.duha", "ثُمَّ صَلِّ. فَإِنَّ الصَّلَاةَ مَشْهُودَةٌ مَحْضُورَةٌ. حَتَّى يَسْتَقِلَّ الظِّلُّ بِالرُّمْحِ", "ثُمَّ صَلِّ. فَإِنَّ الصَّلَاةَ مَشْهُودَةٌ مَحْضُورَةٌ. حَتَّى يَسْتَقِلَّ الظِّلُّ بِالرُّمْحِ"},
            {"src.duha", "مسلم 832", "Muslim 832"},
            {"q.zenith", "وَحِينَ يَقُومُ قَائِمُ الظَّهِيرَةِ حَتَّى تَمِيلَ الشَّمْسُ", "وَحِينَ يَقُومُ قَائِمُ الظَّهِيرَةِ حَتَّى تَمِيلَ الشَّمْسُ"},
            {"src.zenith", "مسلم 831", "Muslim 831"},
            {"q.dhuhr", "وَقْتُ الظُّهْرِ إِذَا زَالَتِ الشَّمْسُ", "وَقْتُ الظُّهْرِ إِذَا زَالَتِ الشَّمْسُ"},
            {"src.dhuhr", "مسلم 612", "Muslim 612"},
            {"q.asr", "وَوَقْتُ الْعَصْرِ مَا لَمْ تَصْفَرَّ الشَّمْسُ", "وَوَقْتُ الْعَصْرِ مَا لَمْ تَصْفَرَّ الشَّمْسُ"},
            {"src.asr", "مسلم 612", "Muslim 612"},
            {"q.afterAsr", "وَلَا صَلَاةَ بَعْدَ الْعَصْرِ حَتَّى تَغِيبَ الشَّمْسُ", "وَلَا صَلَاةَ بَعْدَ الْعَصْرِ حَتَّى تَغِيبَ الشَّمْسُ"},
            {"src.afterAsr", "البخاري 586", "al-Bukhari 586"},
            {"q.yellow", "وَحِينَ تَضَيَّفُ الشَّمْسُ للغروب حتى تغرب", "وَحِينَ تَضَيَّفُ الشَّمْسُ للغروب حتى تغرب"},
            {"src.yellow", "مسلم 831", "Muslim 831"},
            {"q.maghrib", "وَوَقْتُ صَلَاةِ الْمَغْرِبِ مَا لَمْ يَغِبْ الشَّفَقُ", "وَوَقْتُ صَلَاةِ الْمَغْرِبِ مَا لَمْ يَغِبْ الشَّفَقُ"},
            {"src.maghrib", "مسلم 612", "Muslim 612"},
            {"q.isha", "وَوَقْتُ صَلَاةِ الْعِشَاءِ إِلَى نِصْفِ اللَّيْلِ الأَوْسَطِ", "وَوَقْتُ صَلَاةِ الْعِشَاءِ إِلَى نِصْفِ اللَّيْلِ الأَوْسَطِ"},
            {"src.isha", "مسلم 612", "Muslim 612"},
            {"q.ishaNeed", "إِنَّمَا التَّفْرِيطُ عَلَى مَنْ لَمْ يُصَلِّ الصَّلَاةَ حَتَّى يَجِيءَ وَقْتُ الصَّلَاةِ الأُخْرَى", "إِنَّمَا التَّفْرِيطُ عَلَى مَنْ لَمْ يُصَلِّ الصَّلَاةَ حَتَّى يَجِيءَ وَقْتُ الصَّلَاةِ الأُخْرَى"},
            {"src.ishaNeed", "مسلم 681", "Muslim 681"},
            {"q.lastThird", "حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الْآخِرُ، يَقُولُ: مَنْ يَدْعُونِي فَأَسْتَجِيبَ لَهُ", "حِينَ يَبْقَى ثُلُثُ اللَّيْلِ الْآخِرُ، يَقُولُ: مَنْ يَدْعُونِي فَأَسْتَجِيبَ لَهُ"},
            {"src.lastThird", "البخاري 1145", "al-Bukhari 1145"},
            // Short names inside the band
            {"s.duha", "الضحى · نافلة", "Duha"},
            {"s.dhuhr", "الظهر", "Dhuhr"},
            {"s.asr", "اختيار", "Chosen"},
            {"s.maghrib", "المغرب", "Maghrib"},
            {"s.isha", "العشاء · اختيار", "Isha · chosen"},
            {"s.ishaNeed", "اضطرار", "Necessity"},
            {"s.fajr", "الفجر", "Fajr"},
            // Marks and callouts
            {"half", "نصف الليل", "Midnight"},
            {"lastThird", "الثلث الآخر", "Last third"},
            {"lastThird.row", "الثلث الآخر من الليل", "Last third of the night"},
            {"lastThird.why", "وقت قيام الليل", "The time for night prayer"},
            {"c.sunrise", "نهي · الشروق", "Sunrise"},
            {"c.zenith", "نهي · الزوال", "Zenith"},
            {"c.yellow", "نهي · الاصفرار", "Yellowing"},
            {"sunUp", "ارتفاع الشمس", "Sun up"},
            {"yellowing", "الاصفرار", "Yellowing"},
            {"zenithMark", "الزوال", "Zenith"},
            {"pageDuha", "الشروق والضحى", "Sunrise & Duha"},
            {"chosen", "وقت الاختيار", "Chosen time"},
            {"need", "وقت الاضطرار", "Necessity time"},
            {"needForbidden", "وقت الاضطرار · نهي", "Necessity · forbidden"},
            // Status
            {"left", "باقٍ %s", "%s left"},
            {"until", "حتى %s", "until %s"},
            {"from", "من %s", "from %s"},
            {"passed", "مضى اليوم", "Passed today"},
            {"nowAt", "الآن %s", "Now %s"},
            {"leftUntil", "باقٍ، حتى %s", "left, until %s"},
            // The forbidden time now or next, in one line
            {"r.now", "نهي الآن %s، حتى %s", "Forbidden now, %s, until %s"},
            {"r.next", "لا نهي الآن · التالي %s، %s", "Not forbidden now · next %s, %s"},
            {"r.afterFajr", "بعد صلاة الفجر", "after Fajr prayer"},
            {"r.sunrise", "عند الشروق", "at sunrise"},
            {"r.zenith", "عند الزوال", "at the zenith"},
            {"r.afterAsr", "بعد صلاة العصر", "after Asr prayer"},
            {"r.yellow", "عند اصفرار الشمس", "as the sun yellows"},
            // Looks
            {"look0", "نصف دائرة", "Half circle"},
            {"look1", "صلاة بصلاة", "One prayer at a time"},
            {"look2", "شريط اليوم", "Day band"},
            {"hintLook", "OK  الشكل التالي: %s", "OK  Next look: %s"},
            {"hintMoveLR", "\u2066◀ ▶\u2069  التنقّل", "◀ ▶  Move"},
            {"hintPrayer", "\u2066◀ ▶\u2069  الصلاة السابقة والتالية", "◀ ▶  Previous and next prayer"},
            {"hintBack", "رجوع  مواقيت اليوم", "Back  Today's prayers"},
            {"hintNow", "رجوع  الآن", "Back  Now"},
            {"hintDetails", "تفاصيل اليوم: أوقات النهي والاختيار", "Day in detail: forbidden and chosen times"},
        };
        for (String[] r : rows) DAY.put(r[0], new String[] {r[1], r[2]});
    }

    /** A day-in-detail string; %s is filled with {@code arg}, in this screen's digits. */
    String day(String key, String... arg) {
        String[] v = DAY.get(key);
        String s = v == null ? key : v[ar ? 0 : 1];
        return d(arg.length > 0 ? String.format(java.util.Locale.US, s, (Object[]) arg) : s);
    }
}
