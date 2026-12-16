package id.bagas.custombattery;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

/** Pengaturan bersama MainActivity dan BarAccessibilityService (v2 bar-penuh). */
public class Prefs {
    private static final String NAME = "custom_battery";

    public static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(NAME, Context.MODE_PRIVATE);
    }

    /** Bahasa antarmuka: "id" (bawaan) atau "en". */
    public static String language(Context c) {
        String v = sp(c).getString("language", "id");
        return "en".equals(v) ? "en" : "id";
    }
    public static void saveLanguage(Context c, String v) {
        sp(c).edit().putString("language", "en".equals(v) ? "en" : "id").apply();
    }

    /** Flavor personal: semua premium terbuka, tanpa kunci. */
    public static boolean isPersonal(Context c) {
        return c.getPackageName().endsWith(".personal");
    }

    // --- Pilihan karakter: satu model, BuiltIn(id) | Custom(id) ---
    public static String selection(Context c) {
        return migrate(sp(c).getString("selection", "builtin:chibi_cat"));
    }
    public static void saveSelection(Context c, String sel) {
        sp(c).edit().putString("selection", sel).apply();
    }
    public static boolean isCustom(Context c) {
        return selection(c).startsWith("custom:");
    }
    public static String customId(Context c) {
        String s = selection(c);
        return s.startsWith("custom:") ? s.substring(7) : "";
    }
    public static String builtinId(Context c) {
        String s = selection(c);
        return s.startsWith("builtin:") ? s.substring(8) : "chibi_cat";
    }

    // --- Tema & kalibrasi ---
    public static int theme(Context c) { return sp(c).getInt("theme", 1); } // arang
    public static void saveTheme(Context c, int t) { sp(c).edit().putInt("theme", t).apply(); }

    // --- Fitur v2.8 ---
    /** Animasi layar saat charger dicolok / baterai penuh. */
    public static boolean chargingAnim(Context c) {
        return sp(c).getBoolean("chargingAnim", true);
    }
    public static void saveChargingAnim(Context c, boolean v) {
        sp(c).edit().putBoolean("chargingAnim", v).apply();
    }
    /** Karakter hidup: goyang halus, lompat saat ngecas, terkulai saat low. */
    public static boolean livingChar(Context c) {
        return sp(c).getBoolean("livingChar", true);
    }
    public static void saveLivingChar(Context c, boolean v) {
        sp(c).edit().putBoolean("livingChar", v).apply();
    }
    /** Tema otomatis siang/malam (mode gelap sistem atau jam 18.00-06.00). */
    public static boolean autoTheme(Context c) {
        return sp(c).getBoolean("autoTheme", true);
    }
    public static void saveAutoTheme(Context c, boolean v) {
        sp(c).edit().putBoolean("autoTheme", v).apply();
    }
    public static int lightTheme(Context c) { return sp(c).getInt("lightTheme", 0); }
    public static int darkTheme(Context c) { return sp(c).getInt("darkTheme", 1); }
    public static void saveLightTheme(Context c, int t) {
        sp(c).edit().putInt("lightTheme", t).apply();
    }
    public static void saveDarkTheme(Context c, int t) {
        sp(c).edit().putInt("darkTheme", t).apply();
    }
    /** Malam bila mode gelap sistem aktif ATAU jam 18.00-06.00. */
    public static boolean isNight(Context c) {
        int ui = c.getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
        if (ui == android.content.res.Configuration.UI_MODE_NIGHT_YES) return true;
        int hour = java.util.Calendar.getInstance()
                .get(java.util.Calendar.HOUR_OF_DAY);
        return hour >= 18 || hour < 6;
    }
    /** Tema yang benar-benar dipakai bar/preview/widget saat ini. */
    public static int effectiveTheme(Context c) {
        if (!autoTheme(c)) return theme(c);
        return isNight(c) ? darkTheme(c) : lightTheme(c);
    }
    /** Dynamic island di sekitar kamera depan (opt-in, default mati
     *  supaya tidak dobel dengan bar). */
    public static boolean islandEnabled(Context c) {
        return sp(c).getBoolean("islandEnabled", false);
    }
    public static void saveIslandEnabled(Context c, boolean v) {
        sp(c).edit().putBoolean("islandEnabled", v).apply();
    }
    public static int islandWidth(Context c) { return sp(c).getInt("islandWidth", 118); }
    public static int islandX(Context c) { return sp(c).getInt("islandX", 0); }
    public static int islandY(Context c) { return sp(c).getInt("islandY", 6); }

    /** Screen Pet standalone: toggle sendiri, tidak tergantung bar. */
    public static boolean petEnabled(Context c) {
        return sp(c).getBoolean("petEnabled", true);
    }
    public static void savePetEnabled(Context c, boolean v) {
        sp(c).edit().putBoolean("petEnabled", v).apply();
    }
    public static String petId(Context c) {
        String v = sp(c).getString("petId", "realcat");
        // v4.4: Panda Chibi dihapus dari Screen Pet (karakter baterai
        // panda tetap ada); pilihan lama dimigrasi ke kucing realistis.
        if (v == null || "panda".equals(v)) {
            savePetId(c, "realcat");
            return "realcat";
        }
        return v;
    }
    public static void savePetId(Context c, String v) {
        sp(c).edit().putString("petId", v).apply();
    }
    public static int petSize(Context c) { return sp(c).getInt("petSize", 84); }
    public static int petSpeed(Context c) { return sp(c).getInt("petSpeed", 100); }
    /** Jalan diagonal 8 arah ala karakter game (default nyala). */
    public static boolean petDiagonal(Context c) {
        return sp(c).getBoolean("petDiagonal", true);
    }
    public static void savePetDiagonal(Context c, boolean v) {
        sp(c).edit().putBoolean("petDiagonal", v).apply();
    }
    public static boolean petGhost(Context c) {
        return sp(c).getBoolean("petGhost", false);
    }
    public static void savePetGhost(Context c, boolean v) {
        sp(c).edit().putBoolean("petGhost", v).apply();
    }
    public static boolean petHideTyping(Context c) {
        return sp(c).getBoolean("petHideTyping", true);
    }
    public static void savePetHideTyping(Context c, boolean v) {
        sp(c).edit().putBoolean("petHideTyping", v).apply();
    }
    public static boolean petHideGame(Context c) {
        return sp(c).getBoolean("petHideGame", true);
    }
    public static void savePetHideGame(Context c, boolean v) {
        sp(c).edit().putBoolean("petHideGame", v).apply();
    }
    public static boolean petHideFullscreen(Context c) {
        return sp(c).getBoolean("petHideFullscreen", true);
    }
    public static void savePetHideFullscreen(Context c, boolean v) {
        sp(c).edit().putBoolean("petHideFullscreen", v).apply();
    }
    /** Mode tampil pet: 0 semua aplikasi, 1 layar utama saja,
     *  2 aplikasi pilihan saja. */
    public static int petMode(Context c) { return sp(c).getInt("petMode", 0); }
    public static void savePetMode(Context c, int v) {
        sp(c).edit().putInt("petMode", v).apply();
    }
    public static java.util.Set<String> petApps(Context c) {
        return new java.util.HashSet<String>(
                sp(c).getStringSet("petApps", new java.util.HashSet<String>()));
    }
    public static void savePetApps(Context c, java.util.Set<String> pkgs) {
        sp(c).edit().putStringSet("petApps",
                new java.util.HashSet<String>(pkgs)).apply();
    }
    public static String diagPet(Context c) {
        String v = sp(c).getString("diagPet", "");
        return v == null ? "" : v;
    }
    public static void saveDiagPet(Context c, String v) {
        if (!v.equals(diagPet(c))) sp(c).edit().putString("diagPet", v).apply();
    }

    public static int barHeightDelta(Context c) { return sp(c).getInt("barHeightDelta", 0); }

    /** v4.7: default = ukuran pilihan pemilik di perangkatnya
     *  (jam 12, notif 10, wifi/sinyal 10, karakter/baterai 76, gap 6).
     *  Migrasi SEKALI ke nilai ini menimpa nilai lama apa pun;
     *  sesudah flag ini, slider bebas diubah lagi dan tidak ditimpa. */
    static void ensureSizesV47(Context c) {
        android.content.SharedPreferences s = sp(c);
        if (s.getBoolean("sizesV47", false)) return;
        s.edit()
                .putInt("notifIconSize", 10)
                .putInt("wifiIconSize", 10)
                .putInt("clockSize", 12)
                .putInt("iconScale", 76)
                .putInt("iconGap", 6)
                .putBoolean("scaleV35", true)
                .putBoolean("scaleV43", true)
                .putBoolean("scaleV46", true)
                .putBoolean("gapV43", true)
                .putBoolean("gapV46", true)
                .putBoolean("sizesV47", true)
                .apply();
    }

    public static int iconScale(Context c) {
        ensureSizesV47(c);
        // v3.5: unit default diperkecil ke proporsi stok (82). Migrasi
        // sekali untuk nilai default/preset lama; nilai manual lain utuh.
        android.content.SharedPreferences s = sp(c);
        if (!s.getBoolean("scaleV35", false)) {
            int old = s.getInt("iconScale", 100);
            int pid = s.getInt("presetId", -1);
            int v = old;
            if (old == 100) v = 82;
            else if (pid == 2 && old == 120) v = 88;
            else if (pid == 1 && old == 86) v = 78;
            s.edit().putInt("iconScale", v).putBoolean("scaleV35", true).apply();
            return v;
        }
        if (!s.getBoolean("scaleV43", false)) {
            // v4.3: skala unit seragam 84 semua preset; nilai preset
            // lama (82/78/88) dimigrasi, nilai manual lain utuh.
            int old = s.getInt("iconScale", 84);
            int v = (old == 82 || old == 78 || old == 88) ? 84 : old;
            s.edit().putInt("iconScale", v).putBoolean("scaleV43", true).apply();
            return v;
        }
        if (!s.getBoolean("scaleV46", false)) {
            // v4.6: default seragam kecil; nilai default lama -> 76,
            // nilai manual lain utuh.
            int old = s.getInt("iconScale", 76);
            int v = (old == 84 || old == 82 || old == 78 || old == 88
                    || old == 100) ? 76 : old;
            s.edit().putInt("iconScale", v).putBoolean("scaleV46", true).apply();
            return v;
        }
        return s.getInt("iconScale", 76);
    } // persen
    public static int offsetX(Context c) { return sp(c).getInt("offsetX2", 0); }
    public static int offsetY(Context c) { return sp(c).getInt("offsetY2", 0); }
    public static int marginLeft(Context c) {
        return Math.max(0, Math.min(32, sp(c).getInt("marginLeft", 14)));
    }
    public static int marginRight(Context c) {
        return Math.max(0, Math.min(32, sp(c).getInt("marginRight", 10)));
    }
    /** Opasitas latar bar 55..100 persen. Default 100 (v4.5, permintaan
     *  pemilik): latar solid, ikon sistem di bawahnya tidak mengintip.
     *  Slider tetap bisa diturunkan; makin rendah makin tembus wallpaper
     *  tapi ikon lama makin mungkin kelihatan. Pengguna lama dimigrasi
     *  sekali ke 100; sesudah itu pilihan slider dihormati. */
    public static int barOpacity(Context c) {
        android.content.SharedPreferences s = sp(c);
        if (!s.getBoolean("opacityV45", false)) {
            s.edit().putInt("barOpacity", 100)
                    .putBoolean("opacityV45", true).apply();
            return 100;
        }
        return s.getInt("barOpacity", 100);
    }
    /** Jarak antar ikon (Wi-Fi / sinyal / unit baterai) dalam dp. */
    public static int iconGap(Context c) {
        ensureSizesV47(c);
        android.content.SharedPreferences s = sp(c);
        if (!s.getBoolean("gapV43", false)) {
            int old = s.getInt("iconGap", 7);
            int v = (old == 8 || old == 12) ? 7 : old;
            s.edit().putInt("iconGap", v).putBoolean("gapV43", true).apply();
            return v;
        }
        if (!s.getBoolean("gapV46", false)) {
            int old = s.getInt("iconGap", 6);
            int v = (old == 7 || old == 8 || old == 12) ? 6 : old;
            s.edit().putInt("iconGap", v).putBoolean("gapV46", true).apply();
            return v;
        }
        return s.getInt("iconGap", 6);
    }

    // --- Gaya pill & jam (diisi preset, bisa diubah manual) ---
    /** Radius sudut pill, persen dari tinggi pill (8 kotak .. 50 kapsul). */
    public static int pillRadius(Context c) { return sp(c).getInt("pillRadius", 38); }
    /** Gradien pill: 0 datar, 1 halus, 2 kuat. */
    public static int pillGradient(Context c) { return sp(c).getInt("pillGradient", 1); }
    /** Gaya jam: 0 medium, 1 semibold, 2 bold, 3 extrabold. */
    public static int clockStyle(Context c) { return sp(c).getInt("clockStyle", 1); }
    /** Ukuran jam dalam dp pada bar 28dp (10..20, default 14 = proporsi
     *  stok v4.3). Pilihan pengguna: preset TIDAK menimpanya. */
    /** Kotak ikon notifikasi dp @bar28 (7..18, default 10 v4.7). */
    public static int notifIconSize(Context c) {
        ensureSizesV47(c);
        int v = sp(c).getInt("notifIconSize", 10);
        return Math.max(7, Math.min(18, v));
    }
    /** Kotak ikon Wi-Fi/sinyal dp @bar28 (7..18, default 10 v4.7). */
    public static int wifiIconSize(Context c) {
        ensureSizesV47(c);
        int v = sp(c).getInt("wifiIconSize", 10);
        return Math.max(7, Math.min(18, v));
    }
    /** Ukuran jam efektif dp @bar28 (8..18, default 12 v4.7).
     *  Nilai ini langsung dipakai BarView tanpa faktor pengecil. */
    public static int clockSize(Context c) {
        ensureSizesV47(c);
        int v = sp(c).getInt("clockSize", 12);
        return Math.max(8, Math.min(18, v));
    }
    /** Preset terakhir yang diterapkan; -1 = belum pernah / manual. */
    public static int presetId(Context c) { return sp(c).getInt("presetId", -1); }
    /** Mode gaya bar dari preset: 0 klasik, 1 pill bersih, 2 material
     *  pastel. Diisi preset; slider manual tetap bekerja di atasnya
     *  sampai preset lain dipilih. Nilai 3 (Dot Matrix v3.0-v3.2,
     *  dihapus di v3.3) dimigrasi ke Klasik. */
    public static int styleMode(Context c) {
        int v = sp(c).getInt("styleMode", 0);
        if (v == 3) {
            sp(c).edit().putInt("styleMode", 0).putInt("presetId", 0).apply();
            return 0;
        }
        return v;
    }

    public static void saveCalibration(Context c, String key, int v) {
        android.content.SharedPreferences.Editor e =
                sp(c).edit().putInt(key, v);
        // Pilihan manual opasitas = migrasi v4.5 selesai, jangan ditimpa.
        if ("barOpacity".equals(key)) e.putBoolean("opacityV45", true);
        e.apply();
    }
    public static void resetCalibration(Context c) {
        sp(c).edit()
                .putInt("barHeightDelta", 0).putInt("iconScale", 76)
                .putInt("offsetX2", 0).putInt("offsetY2", 0)
                .putInt("marginLeft", 14).putInt("marginRight", 10)
                .putInt("barOpacity", 100).putBoolean("opacityV45", true)
                .putInt("clockSize", 12).putInt("iconGap", 6)
                .putInt("notifIconSize", 10).putInt("wifiIconSize", 10)
                .putBoolean("sizesV47", true).apply();
    }

    // --- Status bar & izin ---
    public static boolean barEnabled(Context c) { return sp(c).getBoolean("barEnabled", true); }
    public static void saveBarEnabled(Context c, boolean v) {
        sp(c).edit().putBoolean("barEnabled", v).apply();
    }
    public static boolean disclosureConsent(Context c) {
        return sp(c).getBoolean("disclosureConsent", false);
    }
    public static void saveDisclosureConsent(Context c, boolean v) {
        sp(c).edit().putBoolean("disclosureConsent", v).apply();
    }
    public static boolean autoHide(Context c) { return sp(c).getBoolean("autoHide", true); }
    /** Bar tampil saat panel notifikasi dibuka (bawaan: ya). */
    public static boolean showInShade(Context c) {
        return sp(c).getBoolean("showInShade", true);
    }
    public static void saveShowInShade(Context c, boolean v) {
        sp(c).edit().putBoolean("showInShade", v).apply();
    }
    public static void saveAutoHide(Context c, boolean v) {
        sp(c).edit().putBoolean("autoHide", v).apply();
    }
    /** Sembunyi saat video/game fullscreen (deteksi bounds jendela). */
    public static boolean autoHideFullscreen(Context c) {
        return sp(c).getBoolean("autoHideFullscreen", true);
    }
    public static void saveAutoHideFullscreen(Context c, boolean v) {
        sp(c).edit().putBoolean("autoHideFullscreen", v).apply();
    }
    /** Sembunyi saat landscape: fallback paling andal untuk video/game. */
    public static boolean autoHideLandscape(Context c) {
        return sp(c).getBoolean("autoHideLandscape", true);
    }
    public static void saveAutoHideLandscape(Context c, boolean v) {
        sp(c).edit().putBoolean("autoHideLandscape", v).apply();
    }
    /** Sembunyi di aplikasi game (kategori CATEGORY_GAME), walau game-nya
     *  tidak fullscreen immersive (mis. game portrait di bawah status bar). */
    public static boolean autoHideGame(Context c) {
        SharedPreferences sp = sp(c);
        // Migrasi v5.3 sekali: pastikan sembunyi di game NYALA
        // (deteksi game portrait diperkuat, toggle lama bisa saja mati).
        if (!sp.getBoolean("autoHideGameV53", false)) {
            sp.edit().putBoolean("autoHideGameV53", true)
                    .putBoolean("autoHideGame", true).apply();
            return true;
        }
        return sp.getBoolean("autoHideGame", true);
    }
    public static void saveAutoHideGame(Context c, boolean v) {
        sp(c).edit().putBoolean("autoHideGame", v).apply();
    }
    /** Daftar aplikasi pilihan pengguna yang bar-nya disembunyikan. */
    public static Set<String> hideApps(Context c) {
        return new HashSet<String>(
                sp(c).getStringSet("hideApps", new HashSet<String>()));
    }
    public static void saveHideApps(Context c, Set<String> pkgs) {
        sp(c).edit().putStringSet("hideApps", new HashSet<String>(pkgs)).apply();
    }
    /** Diagnostik auto-hide (ditulis service, dibaca menu Atur). */
    public static String diagPackage(Context c) {
        return sp(c).getString("diagPackage", "");
    }
    public static String diagReason(Context c) {
        return sp(c).getString("diagReason", "");
    }
    public static String diagIsland(Context c) {
        return sp(c).getString("diagIsland", "");
    }
    public static void saveDiagIsland(Context c, String v) {
        if (v.equals(sp(c).getString("diagIsland", ""))) return;
        sp(c).edit().putString("diagIsland", v).apply();
    }
    public static String lastForeground(Context c) {
        return sp(c).getString("lastForeground", "");
    }
    public static void saveDiag(Context c, String pkg, String reason,
            String lastFg) {
        SharedPreferences sp = sp(c);
        if (pkg.equals(sp.getString("diagPackage", ""))
                && reason.equals(sp.getString("diagReason", ""))
                && lastFg.equals(sp.getString("lastForeground", ""))) return;
        sp.edit().putString("diagPackage", pkg)
                .putString("diagReason", reason)
                .putString("lastForeground", lastFg).apply();
    }
    /** Ikon notifikasi di bar (butuh akses notifikasi dari pengguna). */
    public static boolean showNotifIcons(Context c) {
        return sp(c).getBoolean("showNotifIcons", true);
    }
    public static void saveShowNotifIcons(Context c, boolean v) {
        sp(c).edit().putBoolean("showNotifIcons", v).apply();
    }
    /** Diagnostik ikon notifikasi: hanya JUMLAH (ikon terdeteksi dari
     *  total notifikasi aktif), tidak pernah isi/teks notifikasi. */
    public static void saveNotifDiag(Context c, int icons, int raw) {
        saveNotifDiag(c, icons, raw, icons, "");
    }
    /** Diagnostik lengkap: mentah -> sesudah saring -> ikon siap gambar
     *  + error teknis terakhir. Tanpa isi notifikasi. */
    public static void saveNotifDiag(Context c, int icons, int raw,
                                     int filtered, String error) {
        sp(c).edit().putInt("notifIconCount", icons)
                .putInt("notifRawCount", raw)
                .putInt("notifFilteredCount", filtered)
                .putString("notifLastError", error != null ? error : "")
                .putLong("notifDiagAt", System.currentTimeMillis())
                .apply();
    }
    public static int notifIconCount(Context c) {
        return sp(c).getInt("notifIconCount", 0);
    }
    public static int notifRawCount(Context c) {
        return sp(c).getInt("notifRawCount", 0);
    }
    public static int notifFilteredCount(Context c) {
        return sp(c).getInt("notifFilteredCount", 0);
    }
    public static String notifLastError(Context c) {
        return sp(c).getString("notifLastError", "");
    }

    /** Migrasi id karakter v2.2 (vektor) ke id aset v2.3. */
    static String migrate(String sel) {
        if (sel == null || !sel.startsWith("builtin:")) return sel;
        String id = sel.substring(8);
        if (id.hashCode() == -1126120167) return "builtin:chibi_cat"; // v3.5 Oyen dihapus
        if (id.contains("_")) return sel;
        if (id.equals("dog")) id = "shiba";
        return "builtin:chibi_" + id;
    }

    public static Set<String> favorites(Context c) {
        Set<String> out = new HashSet<String>();
        for (String k : sp(c).getStringSet("favorites", new HashSet<String>()))
            out.add(migrate(k));
        return out;
    }
    public static void toggleFavorite(Context c, String key) {
        Set<String> f = favorites(c);
        if (f.contains(key)) f.remove(key); else f.add(key);
        sp(c).edit().putStringSet("favorites", f).apply();
    }
}
