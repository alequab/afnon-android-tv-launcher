package tv.afnon.home;

import com.batoulapps.adhan.CalculationParameters;
import com.batoulapps.adhan.Madhab;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Bahasa Indonesia. Every interface string of {@link Text}, overridden; layout, fonts and letter-spacing are
 * English's (left to right, Latin script). Prayer and Hijri month names follow Kemenag/KBBI spelling (Subuh, Zuhur,
 * Asar, Magrib, Isya; Muharam … Zulhijah). Settings → What's new stays in English ({@link Text#news()}), and so do
 * radio stations, reciters and adhan voices, which carry their own names, the screensaver's verse translation, and the
 * hadiths and the scholar's words on fasting ({@link Text#fastVirtue}, {@link Text#fastBothSource}).
 */
final class TextId extends Text {

    TextId(boolean eastern) {
        super(false, eastern, false, "id");
    }

    @Override
    Locale locale() {
        return new Locale("in", "ID");
    }

    /** Countries by their English name; the rest keep it. */
    private static final Map<String, String> COUNTRIES = new HashMap<>();
    /** Cities whose Indonesian name differs from the English one. */
    private static final Map<String, String> CITIES = new HashMap<>();

    /** Surah names as the Kemenag mushaf spells them, in {@link Mushaf#SURAH_EN} order. */
    private static final String[] SURAH = {
        "Al-Fatihah", "Al-Baqarah", "Ali 'Imran", "An-Nisa'", "Al-Ma'idah", "Al-An'am", "Al-A'raf",
        "Al-Anfal", "At-Taubah", "Yunus", "Hud", "Yusuf", "Ar-Ra'd", "Ibrahim", "Al-Hijr", "An-Nahl",
        "Al-Isra'", "Al-Kahf", "Maryam", "Taha", "Al-Anbiya'", "Al-Hajj", "Al-Mu'minun", "An-Nur",
        "Al-Furqan", "Asy-Syu'ara'", "An-Naml", "Al-Qasas", "Al-'Ankabut", "Ar-Rum", "Luqman",
        "As-Sajdah", "Al-Ahzab", "Saba'", "Fatir", "Yasin", "As-Saffat", "Sad", "Az-Zumar", "Gafir",
        "Fussilat", "Asy-Syura", "Az-Zukhruf", "Ad-Dukhan", "Al-Jasiyah", "Al-Ahqaf", "Muhammad",
        "Al-Fath", "Al-Hujurat", "Qaf", "Az-Zariyat", "At-Tur", "An-Najm", "Al-Qamar", "Ar-Rahman",
        "Al-Waqi'ah", "Al-Hadid", "Al-Mujadalah", "Al-Hasyr", "Al-Mumtahanah", "As-Saff", "Al-Jumu'ah",
        "Al-Munafiqun", "At-Tagabun", "At-Talaq", "At-Tahrim", "Al-Mulk", "Al-Qalam", "Al-Haqqah",
        "Al-Ma'arij", "Nuh", "Al-Jinn", "Al-Muzzammil", "Al-Muddassir", "Al-Qiyamah", "Al-Insan",
        "Al-Mursalat", "An-Naba'", "An-Nazi'at", "'Abasa", "At-Takwir", "Al-Infitar", "Al-Mutaffifin",
        "Al-Insyiqaq", "Al-Buruj", "At-Tariq", "Al-A'la", "Al-Gasyiyah", "Al-Fajr", "Al-Balad",
        "Asy-Syams", "Al-Lail", "Ad-Duha", "Asy-Syarh", "At-Tin", "Al-'Alaq", "Al-Qadr", "Al-Bayyinah",
        "Az-Zalzalah", "Al-'Adiyat", "Al-Qari'ah", "At-Takasur", "Al-'Asr", "Al-Humazah", "Al-Fil",
        "Quraisy", "Al-Ma'un", "Al-Kausar", "Al-Kafirun", "An-Nasr", "Al-Lahab", "Al-Ikhlas",
        "Al-Falaq", "An-Nas"};

    static {
        String[][] countries = {
            {"Egypt", "Mesir"}, {"Saudi Arabia", "Arab Saudi"}, {"UAE", "Uni Emirat Arab"}, {"Jordan", "Yordania"},
            {"Palestine", "Palestina"}, {"Syria", "Suriah"}, {"Iraq", "Irak"}, {"Yemen", "Yaman"},
            {"Morocco", "Maroko"}, {"Canada", "Kanada"}, {"United States", "Amerika Serikat"},
            {"United Kingdom", "Inggris"}, {"Turkey", "Turki"}, {"Germany", "Jerman"}, {"Switzerland", "Swiss"},
            {"Spain", "Spanyol"}, {"South Korea", "Korea Selatan"}, {"South Africa", "Afrika Selatan"},
            {"Singapore", "Singapura"}, {"New Zealand", "Selandia Baru"}, {"Netherlands", "Belanda"},
            {"Maldives", "Maladewa"}, {"Japan", "Jepang"}, {"Italy", "Italia"}, {"France", "Prancis"},
            {"Bosnia and Herzegovina", "Bosnia dan Herzegovina"}, {"Belgium", "Belgia"},
        };
        for (String[] c : countries) COUNTRIES.put(c[0], c[1]);
        String[][] cities = {
            {"Cairo", "Kairo"}, {"Alexandria", "Iskandariah"}, {"Jerusalem", "Yerusalem"}, {"Damascus", "Damaskus"},
            {"Baghdad", "Bagdad"}, {"Kuwait City", "Kota Kuwait"}, {"Singapore", "Singapura"},
        };
        for (String[] c : cities) CITIES.put(c[0], c[1]);
    }

    @Override String cityOf(Prefs.City c) { String n = CITIES.get(c.en); return n != null ? n : c.en; }
    @Override String countryOf(Prefs.City c) { String n = COUNTRIES.get(c.countryEn); return n != null ? n : c.countryEn; }

    @Override String ref() { return d("QS An-Nisa 4:103"); }
    @Override String nextPrayer() { return "SALAT BERIKUTNYA"; }
    @Override String today() { return "Hari ini & Kiblat"; }
    @Override String settings() { return "Pengaturan"; }
    @Override String fav() { return "FAVORIT"; }
    @Override String more() { return "LAINNYA"; }
    /** Home's tile is narrow: "Semua aplikasi" took three lines with the count. */
    @Override String adhanAt() { return "Azan pukul"; }
    /** The prayer cells' tags fit about seven letter-spaced capitals ("SEKARANG" broke onto two lines). */
    @Override String nowTag() { return "KINI"; }
    @Override String nextTag() { return "BERIKUT"; }
    @Override String jumuahLabel() { return "SALAT JUMAT"; }
    @Override String jumuah() { return "Jumat"; }
    @Override String kahf() { return "Surah Al-Kahfi hari ini"; }
    @Override String kahfShort() { return "Al-Kahfi hari ini"; }
    @Override String ramadanIn(int days) { return days == 1 ? "Ramadan besok" : d("Ramadan " + days + " hari lagi"); }
    @Override String iftarIn() { return "BERBUKA DALAM"; }
    @Override String iftar() { return "Berbuka"; }
    @Override String iftarTag() { return "BERBUKA"; }
    @Override String suhoorTag() { return "IMSAK"; }
    @Override String suhoorTomorrow(String time) { return d("Sahur besok hingga " + time); }
    @Override String suhoorEnds(String time) { return d("Sahur hingga " + time); }
    @Override String comingSoon() { return "Layar ini hadir di pembaruan berikutnya"; }

    @Override String hintApps() { return "▶  Aplikasi"; }
    @Override String hintMore() { return "▼  Lainnya"; }
    @Override String hintFavs() { return "▲  Favorit"; }
    @Override String open(String app) { return "Buka " + app; }
    @Override String network() { return "Pengaturan jaringan"; }

    // Inputs panel
    @Override String inputs() { return "Sumber input"; }
    @Override String inputSwitch() { return "Ganti"; }
    @Override String inputChannels() { return "Saluran TV"; }
    @Override String inputOn() { return "Tersambung"; }
    @Override String inputOff() { return "Tidak tersambung"; }

    // Screensaver
    @Override String inMinutes(long minutes, String hoursAndMinutes) {
        if (minutes >= 60) return in(hoursAndMinutes);
        return d("dalam " + minutes + " mnt");
    }

    // Reminder and call to prayer
    @Override String apLabel() { return "SALAT SEGERA TIBA"; }
    @Override String apTitle(String prayer, long minutes, String hoursAndMinutes) {
        if (minutes < 60) return d(prayer + " dalam " + minutes + " menit");
        return prayer + " " + inMinutes(minutes, hoursAndMinutes);
    }
    @Override String apSub(CharSequence time) { return d("Azan " + time + " · Kembali untuk menutup"); }
    @Override String apOk() { return "Oke"; }
    @Override String bannerSub(CharSequence time, int seconds) { return d("Azan " + time + " · hilang dalam " + seconds + " dtk"); }
    @Override String nowLabel() { return "TELAH MASUK WAKTU"; }
    @Override String play() { return "Putar azan"; }
    @Override String stop() { return "Hentikan azan"; }
    @Override String dismiss() { return "Tutup"; }

    // Radio
    @Override String radio() { return "Radio"; }
    @Override String stationWhere(Radio.Station s) {
        if (s.reciter) return d("Tilawah 24 jam");
        switch (s.id) {
            case "cairo": return d("Kairo · 98.2 FM");
            case "jordan": return "Yordania";
            case "ksa_quran":
            case "ksa_nida": return "Arab Saudi";
            default: return super.stationWhere(s);
        }
    }
    @Override String stationRow() { return "Stasiun"; }
    @Override String[] stationGroups() { return new String[] {"Radio Al-Qur'an", "Qari"}; }
    @Override String radioStatus(int s) {
        switch (s) {
            case Radio.PLAYING: return "Mengudara";
            case Radio.CONNECTING: return "Menghubungkan…";
            case Radio.RETRYING: return "Siaran terputus · mencoba lagi";
            case Radio.PAUSED: return "Dijeda untuk azan";
            default: return "Mati";
        }
    }
    @Override String radioPlay() { return "Putar"; }
    @Override String radioStop() { return "Hentikan"; }
    @Override String screenOff() { return "Matikan layar"; }
    @Override String radioNote() { return d("Tetap diputar di Beranda dan screensaver · berhenti saat aplikasi lain memutar suara"); }
    @Override String screenOffNote() { return d("Layar mati, radio tetap diputar · tekan tombol apa saja untuk kembali"); }
    @Override String hintClose() { return "Kembali  Tutup"; }
    @Override String sectionRadio() { return "Radio"; }
    @Override String radioRowHelp(Radio.Station s) { return stationWhere(s) + " · perlu internet"; }
    @Override String afterAdhanRow() { return "Setelah azan"; }
    @Override String afterAdhanHelp() { return "Radio dan siaran langsung dijeda selama azan, lalu…"; }
    // Live from Makkah and Madinah (tcl-live only).
    @Override String live() { return "Langsung"; }
    @Override String liveStatus(int s, boolean retrying) {
        if (s == Live.CONNECTING && retrying) return "Terputus, menghubungkan lagi…";
        switch (s) {
            case Live.PLAYING: return "Mengudara";
            case Live.FAILED: return "Gagal diputar · OK untuk coba lagi";
            case Live.PAUSED: return "Dijeda untuk azan";
            default: return "Menghubungkan…";
        }
    }
    @Override String hintLive() { return "▶  Langsung"; }
    @Override String hintLiveButtons() { return "▼  Tombol"; }
    @Override String hintAppsDown() { return "▼  Aplikasi"; }
    @Override String liveRetry() { return "Coba lagi"; }
    @Override String fullScreen() { return "Layar penuh"; }
    @Override String fullScreenHint() { return "Kembali untuk keluar dari layar penuh     ▲  Kualitas"; }
    @Override String quality() { return "Kualitas"; }
    @Override String perHour(long bitsPerSecond) { return super.perHour(bitsPerSecond).replace('.', ',').replace("/h", "/jam"); }
    @Override String[] afterAdhanChoices() { return new String[] {"Lanjut", "Tetap mati"}; }
    @Override String radioDarkRow() { return "Matikan layar saat mendengarkan"; }
    @Override String radioDarkHelp() {
        return d("Radio tetap diputar");
    }
    @Override String[] radioDarkChoices() { return new String[] {"Screensaver", "+15 mnt", "Tidak"}; }

    @Override String nowHint(int minutes) {
        if (minutes == 0) return d("Kembali untuk menutup · tertutup sendiri setelah azan");
        return d("Kembali untuk menutup · tertutup sendiri setelah " + minutes + " mnt");
    }
    @Override String callCloseRow() { return "Tutup layar azan"; }
    @Override String callCloseHelp() { return "Lalu kembali ke tontonan Anda"; }
    @Override String[] callCloseChoices() { return new String[] {"Setelah azan", "1 mnt", "5 mnt", "10 mnt"}; }
    @Override String voiceRow() { return "Suara azan"; }
    @Override String voiceHelp() { return "Semua salat kecuali Subuh · diputar saat Anda bergerak di daftar"; }
    @Override String fajrVoiceRow() { return "Azan Subuh"; }
    @Override String fajrVoiceHelp() { return "Sebaiknya yang memuat “salat lebih baik daripada tidur”"; }

    // All apps
    @Override String allShort() { return "Aplikasi"; }
    @Override String allTitle() { return "Semua aplikasi"; }
    @Override String back() { return "Kembali"; }
    @Override String chip(String prayer) { return prayer + " dalam"; }
    @Override String favNote(int position) { return d("Di favorit · posisi " + position); }
    @Override String notFav() { return "Tahan OK untuk menjadikannya favorit"; }
    @Override String hintOpen() { return "OK  Buka"; }
    @Override String hintHold() { return "Tahan OK  Atur atau copot"; }
    @Override String moveEarlier() { return "Majukan di favorit"; }
    @Override String moveLater() { return "Mundurkan di favorit"; }
    @Override String putInPlaceOf(String app) { return "Jadikan favorit menggantikan " + app; }
    @Override String addFav() { return "Tambahkan ke favorit"; }
    @Override String removeFav() { return "Hapus dari favorit"; }
    @Override String uninstall() { return "Copot pemasangan"; }
    @Override String cancel() { return "Batal"; }
    @Override String favourite() { return "Favorit"; }

    // Prayer day
    @Override String dayTitle() { return "Jadwal salat hari ini"; }
    @Override String home() { return "Beranda"; }
    @Override String school(Madhab m) { return m == Madhab.HANAFI ? "Asar: Hanafi" : "Asar: jumhur (Syafi'i)"; }

    @Override String methodName(Method m) {
        switch (m.id) {
            case "UMM_AL_QURA": return "Umm al-Qura, Makkah";
            case "MUSLIM_WORLD_LEAGUE": return "Liga Muslim Dunia";
            case "KARACHI": return "Universitas Ilmu-Ilmu Islam, Karachi";
            case "DUBAI": return "Dubai";
            case "KUWAIT": return "Kuwait";
            case "QATAR": return "Qatar";
            case "NORTH_AMERICA": return "ISNA, Amerika Utara";
            case "MOON_SIGHTING_COMMITTEE": return "Moonsighting Committee";
            case "SINGAPORE": return "Singapura (MUIS)";
            case "OMAN_AWQAF": return "Kementerian Wakaf dan Urusan Agama, Oman";
            case "MOROCCO_HABOUS": return "Kementerian Habous dan Urusan Islam, Maroko";
            default: return "Otoritas Survei Umum Mesir";
        }
    }

    @Override String methodAngles(Method m) {
        CalculationParameters p = m.parameters();
        String fajr = "Subuh " + trim(p.fajrAngle) + "°";
        String isha = p.ishaInterval > 0
            ? "Isya " + p.ishaInterval + " mnt setelah Magrib" + (m == Method.UMM_AL_QURA ? " (120 saat Ramadan)" : "")
            : "Isya " + trim(p.ishaAngle) + "°";
        int[] add = m.dayAdjustments();
        String extra = "";
        if (add[0] != 0 && add[0] == add[1] && add[0] == add[2]) extra = " · Zuhur, Asar, Magrib +" + add[0] + " mnt";
        else for (int i = 0; i < 3; i++) if (add[i] != 0) extra += " · " + prayerNames()[PrayerDay.DHUHR + i] + " +" + add[i] + " mnt";
        return d(fajr + " · " + isha + extra);
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((int) v) : String.valueOf(v);
    }

    // Settings
    @Override String sectionPrayer() { return "Jadwal salat"; }
    @Override String sectionAdjust() { return "Sesuaikan waktu"; }
    @Override String adjustTimeHelp(String time, boolean tomorrow) {
        return d((tomorrow ? "Besok " : "Hari ini ") + time + " · dalam menit, hingga 30 lebih awal atau lebih lambat");
    }
    @Override String sectionReminders() { return "Pengingat & azan"; }
    @Override String sectionDisplay() { return "Tampilan & bahasa"; }
    @Override String sectionNetwork(String ssid) { return ssid == null ? "Jaringan" : "Jaringan · " + ssid; }
    @Override String sectionDevice() { return "Pengaturan perangkat"; }
    @Override String sectionNews() { return "Yang baru"; }
    @Override String newsVersion(String version) { return "Afnon " + version(version); }
    @Override String preview() { return "Asar hari ini dengan pengaturan ini"; }
    @Override String location() { return "Lokasi"; }
    @Override String country() { return "Negara"; }
    @Override String region() { return "Wilayah"; }
    @Override String[] regions() { return new String[] {"Dunia Arab", "Asia", "Eropa", "Amerika", "Afrika", "Oseania"}; }
    @Override String locationHelp(double lat, double lng) {
        String ns = lat >= 0 ? "LU" : "LS";
        String ew = lng >= 0 ? "BT" : "BB";
        return d(String.format(Locale.US, "%.2f° %s · %.2f° %s", Math.abs(lat), ns, Math.abs(lng), ew)
            + " · dipilih dari daftar");
    }
    @Override String place(String city, String country) { return city + ", " + country; }
    @Override String method() { return "Metode perhitungan"; }
    @Override String asrSchool() { return "Mazhab Asar"; }
    @Override String asrSchoolHelp() { return "Hanya mengubah waktu Asar"; }
    @Override String[] asrSchools() { return new String[] {"Jumhur", "Hanafi"}; }
    @Override String hijriAdjust() { return "Penyesuaian tanggal Hijriah"; }
    @Override String hijriToday(String date) { return "Hari ini: " + date; }
    @Override String days(int n) { return d((n > 0 ? "+" : "") + n + " hari"); }
    @Override String roomHelp() { return "Agar arah Kiblat dihitung dari tempat Anda duduk"; }
    @Override String notSet() { return "Belum diatur"; }
    @Override String remind() { return "Ingatkan sebelum salat"; }
    @Override String remindHelp() { return "Di Beranda dan di atas video"; }
    @Override String[] remindChoices() { return new String[] {"5 mnt", "10 mnt", "15 mnt", "20 mnt", "30 mnt", "Mati"}; }
    @Override String remindVoiceRow() { return "Pengingat suara"; }
    @Override String remindVoiceHelp() { return "Mengucapkan «حان الآن موعد صلاة …» bersama pengingat"; }
    @Override String announceRow() { return "Umumkan masuk waktu"; }
    @Override String announceHelp() { return "Mengucapkan «حان الآن موعد صلاة …» saat azan salat itu dimatikan"; }
    @Override String adhanRow() { return "Azan"; }
    @Override String adhanHelp() { return "Diputar saat masuk waktu · bisa dimatikan per salat"; }
    @Override String language() { return "Bahasa"; }
    @Override String languageHelp() { return "“TV” mengikuti bahasa TV"; }
    @Override String[] languages() { return new String[] {"TV", "العربية", "English", "Indonesia"}; }
    @Override String digits() { return "Angka"; }
    @Override String clockRow() { return "Jam"; }
    @Override String clockHelp() { return "“TV” mengikuti pengaturan waktu TV"; }
    @Override String[] clocks() { return new String[] {"TV", "12 j", "24 j"}; }
    @Override String themeRow() { return "Warna"; }
    @Override String themeHelp() { return "Mode malam punya warnanya sendiri"; }
    @Override String themeLead() { return "Pilih satu per satu untuk melihat warnanya di layar sebelum disimpan"; }
    @Override String themeNight() { return "Mode malam sedang aktif dengan warnanya sendiri. Ini warna untuk siang hari"; }
    @Override String[] themes() {
        return new String[] {"Lazuardi", "Zamrud", "Zamrud tua", "Pirus", "Merah anggur", "Ungu plum", "Hitam kiswah"};
    }
    @Override String nightRow() { return "Mode malam"; }
    @Override String nightHelp() { return "Warna lebih tenang dan redup untuk menonton di malam hari"; }
    @Override String nightOn() { return "Nyalakan mode malam"; }
    @Override String nightOff() { return "Matikan mode malam"; }
    @Override String saverRow() { return "Screensaver"; }
    @Override String[] savers() {
        return new String[] {"Salat berikutnya", "Al-Qur'an, urutan mushaf", "Al-Qur'an, urutan turunnya", "Ayat hari ini"};
    }
    @Override String saverPrayerHelp() { return "Waktu, tanggal, dan salat berikutnya"; }
    @Override String saverVerseHelp(int surah, int ayah) { return "Berlanjut dari " + verseRef(surah, ayah); }
    @Override String saverDayHelp() { return "Satu ayat sepanjang hari, ayat berikutnya besok"; }
    @Override String saverStart() { return "Mulai dari"; }
    @Override String saverResume(int surah, int ayah) { return "Lanjutkan dari " + verseRef(surah, ayah); }
    @Override String surahChoice(int surah) { return d(surah + ". " + SURAH[surah - 1]); }
    @Override String saverTimeRow() { return "Waktu dan salat berikutnya di bawah ayat"; }
    @Override String saverTimeHelp() { return "Jika mati, hanya ayat yang tampil"; }
    @Override String verseRef(int surah, int ayah) { return d(SURAH[surah - 1] + " " + surah + ":" + ayah); }
    @Override String favIconsRow() { return "Favorit hanya ikon"; }
    @Override String favIconsHelp() { return "Nama aplikasi tampil di petunjuk bawah layar"; }
    @Override String networkRow() { return "Pengaturan jaringan TV"; }
    @Override String networkHelp() { return "Wi-Fi dan Ethernet"; }
    @Override String deviceRow() { return "Pengaturan TV"; }
    @Override String deviceHelp() { return "Gambar, suara, aplikasi, dan sistem"; }
    @Override String updateRow() { return "Pembaruan Afnon"; }
    @Override String updateHelp(int state, int failure, String current, String latest) {
        String now = version(current);
        switch (state) {
            case Updates.LATEST: return "Versi " + now + " adalah yang terbaru";
            case Updates.AVAILABLE: return "Versi " + now + sep() + "versi " + version(latest) + " tersedia";
            case Updates.DOWNLOADING:
            case Updates.INSTALLING: return "Afnon kembali sendiri setelah terpasang";
            case Updates.NOT_ALLOWED: return "Jalankan penyiapan Afnon lagi untuk mengizinkan pembaruan";
            case Updates.FAILED:
                if (failure == Updates.OFFLINE) return "Tidak bisa menghubungi GitHub; periksa internet";
                if (failure == Updates.DOWNLOAD) return "Unduhan terhenti";
                return "TV menolak memasang pembaruan";
            default: return "Versi " + now + sep() + "menghubungi GitHub hanya saat Anda menekan OK";
        }
    }
    @Override String updateValue(int state, int percent, String latest) {
        switch (state) {
            case Updates.CHECKING: return "Memeriksa…";
            case Updates.LATEST: return "Terbaru";
            case Updates.AVAILABLE: return "Perbarui ke " + version(latest);
            case Updates.DOWNLOADING: return d("Mengunduh " + percent) + (eastern ? "٪" : "%");
            case Updates.INSTALLING: return "Memasang…";
            case Updates.FAILED:
            case Updates.NOT_ALLOWED: return "Coba lagi";
            default: return "Periksa";
        }
    }
    @Override String hintMove() { return "▲▼  Pindah"; }
    @Override String hintListen() { return "▲▼  Dengarkan"; }
    @Override String hintFaster() { return "◀▶  Pindah lebih cepat"; }
    @Override String hintChange() { return "◀▶  Ubah nilai"; }
    @Override String hintChoose() { return "OK  Pilih"; }
    @Override String hintBackMenu() { return "Kembali  Menu"; }
    @Override String hintEdit() { return "OK  Ubah"; }
    @Override String hintSwitch() { return "OK  Nyala/Mati"; }
    @Override String hintSave() { return "OK  Simpan"; }
    @Override String hintBackCancel() { return "Kembali  Batal"; }
    @Override String saved() { return "✓  Tersimpan"; }
    @Override String qibla() { return "KIBLAT"; }
    @Override String north() { return "▲ Utara"; }
    @Override String qiblaHint() { return "Samakan utara pada kompas dengan utara sejati"; }
    @Override String bellToggle() { return "Azan nyala/mati untuk salat ini"; }
    @Override String hintBackHome() { return "Kembali  Beranda"; }
    @Override String bell(boolean on) { return on ? "Azan nyala" : "Azan mati"; }
    @Override String rowNow() { return "sekarang"; }
    @Override String passed(boolean sunrise) { return "lewat"; }
    @Override String in(String duration) { return d("dalam " + duration); }

    @Override String qiblaDirection(double bearing) { return octant(bearing) + " · dari " + city(); }

    @Override String octant(double bearing) {
        String[] names = {"Utara", "Timur laut", "Timur", "Tenggara", "Selatan", "Barat daya", "Barat", "Barat laut"};
        return names[sector(bearing)];
    }

    @Override String qiblaRelative(double clockwise) {
        String[] where = {"di depan Anda", "di depan, ke kanan", "di sebelah kanan Anda", "di belakang, ke kanan",
                          "di belakang Anda", "di belakang, ke kiri", "di sebelah kiri Anda", "di depan, ke kiri"};
        return "Kiblat " + where[sector(clockwise)];
    }

    @Override String facingLine(int facing) { return "Anda menghadap: " + bearingLabel(facing); }
    @Override String tvMarker() { return "▲ TV"; }
    @Override String roomButton(boolean set) { return set ? "Ubah arah ruangan" : "Atur arah ruangan"; }
    @Override String roomTitle() { return "Arah ruangan"; }
    @Override String roomTip() {
        return "Berdirilah menghadap TV, buka aplikasi kompas di ponsel dan pegang mendatar di depan Anda, lalu atur "
            + "angka di sini sesuai yang terbaca. Cukup sekali selama posisi TV tidak berubah.";
    }
    @Override String roomKeys() { return "◀ ▶  5°     ▲ ▼  45°     OK  Simpan     Kembali  Batal"; }
    @Override String hintQibla() { return "▶  Kiblat"; }
    @Override String hintTimes() { return "◀  Jadwal"; }

    private static int sector(double degrees) {
        return (int) Math.round(((degrees % 360) + 360) % 360 / 45) % 8;
    }

    @Override String[] prayerNames() { return new String[] {"Subuh", "Terbit", "Zuhur", "Asar", "Magrib", "Isya"}; }

    @Override String[] hijriMonths() {
        return new String[] {"Muharam", "Safar", "Rabiulawal", "Rabiulakhir", "Jumadilawal", "Jumadilakhir",
                             "Rajab", "Syakban", "Ramadan", "Syawal", "Zulkaidah", "Zulhijah"};
    }

    @Override String hijriSuffix() { return " H"; }

    // ---------------------------------------------------------------- Only in this fork

    @Override String hintAllApps() { return "▼  Semua aplikasi"; }
    @Override String hintOkClose() { return "OK  Tutup"; }
    @Override String adhanPill(CharSequence time) { return d("Azan " + time); }

    @Override String clockWrongTitle() { return "Jam TV belum diatur"; }
    @Override String clockWrongBody() {
        return "Karena itu jadwal salat dan azan dijeda sampai jam diatur. TV mengaturnya sendiri saat tersambung ke internet, atau atur sendiri di Tanggal & waktu.";
    }
    @Override String clockSet() { return "Atur tanggal & waktu"; }

    // Fasting reminders
    @Override String fastLabel() { return "PENGINGAT PUASA"; }
    private static String fastName(int kind, int hijriDay) {
        switch (kind) {
            case Fasts.WHITE_DAYS: return "Ayyamul Bidh ke-" + (hijriDay - 12);
            case Fasts.DHUL_HIJJAH: return "Puasa " + hijriDay + " Zulhijah";
            case Fasts.ARAFAH: return "Puasa Arafah";
            case Fasts.TASUA: return "Puasa Tasua";
            case Fasts.ASHURA: return "Puasa Asyura";
            case Fasts.SHAWWAL: return "Enam hari Syawal";
            case Fasts.MONDAY: return "Puasa Senin";
            default: return "Puasa Kamis";
        }
    }
    @Override String fastTitle(int kind, int hijriDay) { return d("Besok: " + fastName(kind, hijriDay)); }
    @Override String fastDetail(int kind, int hijriDay) {
        switch (kind) {
            case Fasts.DHUL_HIJJAH: return d("Hari ke-" + hijriDay + " dari 9, berakhir dengan hari Arafah");
            case Fasts.ARAFAH: return "Bagi yang tidak berhaji";
            case Fasts.TASUA: return "Asyura pada hari berikutnya";
            case Fasts.SHAWWAL: return "Enam hari, berurutan atau terpisah, hingga akhir Syawal";
            default: return null;
        }
    }
    @Override String fastSource(int kind) {
        switch (kind) {
            case Fasts.WHITE_DAYS:
            case Fasts.THURSDAY: return "HR. Tirmidzi";
            case Fasts.DHUL_HIJJAH: return "HR. Bukhari";
            default: return "HR. Muslim";
        }
    }
    @Override String fastHome(int kind, int hijriDay, String weekday, boolean tomorrow) {
        boolean weekly = kind == Fasts.MONDAY || kind == Fasts.THURSDAY || weekday.isEmpty();
        String wd = weekday.length() > 3 ? weekday.substring(0, 3) : weekday;
        return d(fastName(kind, hijriDay)) + (tomorrow ? (weekly ? " besok" : " besok, " + wd) : " hari ini");
    }
    @Override String fastBoth(String weekday) { return "Juga hari " + weekday + ": satu puasa, dua niat"; }
    @Override String fastChip() { return "Pengingat puasa"; }
    @Override String fastRow() { return "Pengingat puasa"; }
    @Override String fastHelp() { return "Setelah tiap salat sebelumnya; Senin dan Kamis setelah Magrib"; }
    @Override String[] fastSwitches() {
        return new String[] {"Ayyamul Bidh (13, 14, 15)", "Awal Zulhijah (1 sampai 8)", "Hari Arafah", "Tasua", "Asyura",
                             "Enam hari Syawal", "Senin dan Kamis"};
    }
    @Override String fastValue(int on, int all) {
        if (on == 0) return wakeOff();
        return on == all ? "Semua" : d(on + " dari " + all);
    }

    // Turning the TV on, and what opens then
    @Override String wakeRow() { return "Nyalakan TV untuk azan"; }
    @Override String wakeHelp() { return "TV menyala sendiri dari siaga untuk memutar azan"; }
    @Override String wakeBlocked() { return "Tidak berfungsi: Android memblokir alarm Afnon"; }
    @Override String wakeOff() { return "Mati"; }
    @Override String wakeAll() { return "Semua salat"; }
    @Override String[] wakePrayers() { return new String[] {"Subuh", "Zuhur / Jumat", "Asar", "Magrib", "Isya"}; }
    @Override String homeOnWakeRow() { return "Buka Afnon saat TV dinyalakan"; }
    @Override String homeOnWakeHelp() { return "Salat berikutnya tampil dulu, bukan aplikasi terakhir"; }

    // Screen and text size
    @Override String screenSizeRow() { return "Ukuran layar"; }
    @Override String screenSizeHelp() { return "Diagonalnya dalam inci, seperti di kotak TV"; }
    @Override String screenSizeDetected(int inches) { return d("Menurut TV " + inches + "″; ubah jika keliru"); }
    @Override String distanceRow() { return "Jarak duduk"; }
    @Override String distanceHelp() { return "Dari layar, kira-kira"; }
    @Override String textSizeRow() { return "Ukuran teks"; }
    @Override String sizeRow() { return "Ukuran layar dan teks"; }
    @Override String sizeHelp() { return "Ukuran teks disarankan dari layar dan jarak duduk Anda"; }
    @Override String homePreview() { return "Pratinjau Beranda"; }
    @Override String[] textSizes() { return new String[] {"Normal", "Besar", "Terbesar"}; }
    @Override String textSizeHelp(String suggested) { return "Saran untuk layar dan jarak ini: " + suggested; }

    // Updates
    @Override String channelRow() { return "Saluran pembaruan"; }
    @Override String[] channels() { return new String[] {"Stabil", "Dev"}; }
    @Override String channelHelp(boolean dev, String current) {
        if (dev) return "Termasuk versi uji, sebelum dirilis untuk semua";
        if (current != null && current.contains("-dev.")) return "Ini versi uji; rilis stabil berikutnya menggantikannya";
        return "Hanya rilis yang sudah selesai";
    }
    @Override String updateOffer(String latest) { return "Versi " + version(latest) + " tersedia"; }
    @Override String updateWhere() { return "Dari tombol pembaruan di Beranda, atau Pengaturan"; }
    @Override String updateChip(String latest) { return "Perbarui " + version(latest); }
    @Override String updateNow() { return "Perbarui sekarang"; }
    @Override String updateLater() { return "Nanti"; }
    @Override String updateDownloading(int percent) { return d("Mengunduh " + percent) + (eastern ? "٪" : "%"); }
    @Override String updateInstalling() { return "Memasang…"; }

    /** The day in detail, by {@link Text#day}'s keys. A key that isn't here is the same in every language: the hadiths, in Arabic. */
    private static final Map<String, String> DAY = new HashMap<>();
    static {
        String[][] rows = {
            {"title", "Rincian hari ini"}, {"open", "Rincian hari"},
            {"fajr", "Waktu Subuh"}, {"fajr.why", "Dari terbit fajar sadik hingga matahari terbit"},
            {"afterFajr", "Terlarang usai salat Subuh"}, {"afterFajr.why", "Tidak ada salat sunah usai salat Subuh hingga terbit"},
            {"sunrise", "Terlarang saat terbit"},
            {"sunrise.why", "Dari terbit hingga matahari setinggi tombak · ≈ 15 mnt, perkiraan Ibnu Utsaimin"},
            {"duha", "Duha"}, {"duha.why", "Tidak ada salat wajib; salat sunah boleh"},
            {"zenith", "Terlarang saat istiwa"},
            {"zenith.why", "Saat matahari tepat di puncak hingga tergelincir · ≈ 10 mnt, perkiraan Ibnu Utsaimin"},
            {"dhuhr", "Waktu Zuhur"}, {"dhuhr.why", "Dari matahari tergelincir hingga masuk Asar"},
            {"asr", "Asar · waktu ikhtiyar"}, {"asr.why", "Kerjakan sebelum matahari menguning"},
            {"afterAsr", "Terlarang usai salat Asar"}, {"afterAsr.why", "Tidak ada salat sunah usai salat Asar hingga terbenam"},
            {"yellow", "Asar · waktu darurat"},
            {"yellow.why", "Waktu terlarang: Asar jangan ditunda ke sini tanpa uzur · mulai saat matahari setinggi tombak, ≈ 15 mnt"},
            {"maghrib", "Waktu Magrib"}, {"maghrib.why", "Dari matahari terbenam hingga hilangnya syafak"},
            {"isha", "Isya · waktu ikhtiyar"}, {"isha.why", "Hingga tengah malam"},
            {"ishaNeed", "Isya · waktu darurat"}, {"ishaNeed.why", "Tengah malam hingga Subuh: hanya jika ada uzur"},
            {"src.afterFajr", "Bukhari 586"}, {"src.afterAsr", "Bukhari 586"}, {"src.lastThird", "Bukhari 1145"},
            {"s.duha", "Duha"}, {"s.dhuhr", "Zuhur"}, {"s.asr", "Ikhtiyar"}, {"s.maghrib", "Magrib"},
            {"s.isha", "Isya · ikhtiyar"}, {"s.ishaNeed", "Darurat"}, {"s.fajr", "Subuh"},
            {"half", "Tengah malam"}, {"lastThird", "Sepertiga akhir"}, {"lastThird.row", "Sepertiga malam terakhir"},
            {"lastThird.why", "Waktu salat malam"},
            {"c.sunrise", "Terbit"}, {"c.zenith", "Istiwa"}, {"c.yellow", "Menguning"},
            {"sunUp", "Matahari naik"}, {"yellowing", "Menguning"}, {"zenithMark", "Istiwa"}, {"pageDuha", "Terbit & Duha"},
            {"chosen", "Waktu ikhtiyar"}, {"need", "Waktu darurat"}, {"needForbidden", "Darurat · terlarang"},
            {"left", "sisa %s"}, {"until", "hingga %s"}, {"from", "dari %s"}, {"passed", "Sudah lewat hari ini"},
            {"nowAt", "Kini %s"}, {"leftUntil", "lagi, hingga %s"},
            {"r.now", "Kini terlarang, %s, hingga %s"}, {"r.next", "Kini tidak terlarang · berikutnya %s, %s"},
            {"r.afterFajr", "usai salat Subuh"}, {"r.sunrise", "saat terbit"}, {"r.zenith", "saat istiwa"},
            {"r.afterAsr", "usai salat Asar"}, {"r.yellow", "saat menguning"},
            {"look0", "Setengah lingkaran"}, {"look1", "Satu per satu"}, {"look2", "Pita hari"},
            {"hintLook", "OK  Tampilan berikutnya: %s"}, {"hintMoveLR", "◀ ▶  Pindah"},
            {"hintPrayer", "◀ ▶  Salat sebelum dan sesudahnya"}, {"hintBack", "Kembali  Jadwal hari ini"},
            {"hintNow", "Kembali  Kini"}, {"hintDetails", "Rincian hari: waktu terlarang dan ikhtiyar"},
        };
        for (String[] r : rows) DAY.put(r[0], r[1]);
    }
    @Override String day(String key, String... arg) {
        String s = DAY.get(key);
        if (s == null) return super.day(key, arg);
        return d(arg.length > 0 ? String.format(Locale.US, s, (Object[]) arg) : s);
    }
}
