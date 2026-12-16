package id.bagas.custombattery;

import android.content.Context;

/**
 * Preset gaya bar sekali ketuk (v3.3): TIGA preset —
 *  1. Klasik         — gaya bawaan lama sebelum ada preset: karakter
 *                      nempel menyatu menimpa pill baterai, persen +
 *                      petir di dalam pill, nilai default lama.
 *  2. Pill Bersih    — bar putih/hitam polos, pill baterai membulat
 *                      ramping + nub, persen teks di samping pill,
 *                      karakter kecil, tanpa animasi.
 *  3. Material Pastel— latar bar gradien pastel tonal, karakter BESAR
 *                      menimpa kapsul gemuk bergradien, playful, hidup.
 * (Dot Matrix v3.0-v3.2 dihapus di v3.3; pengguna yang sedang
 * memakainya dimigrasi ke Klasik oleh Prefs.styleMode.)
 * Mengetuk preset mengisi semua nilai sekaligus; penyesuaian manual
 * (slider/tema) sesudahnya tetap jalan di atas gaya itu, dan tema
 * otomatis siang/malam tetap bekerja (kedua slot terisi).
 */
public class Presets {

    public static class Preset {
        public final String name, desc;
        public final int lightTheme, darkTheme;
        public final int opacity;      // 55..100
        public final int iconGap;      // dp
        public final int iconScale;    // persen
        public final int pillRadius;   // persen tinggi pill, 8..50
        public final int pillGradient; // 0 datar, 1 halus, 2 kuat
        public final int clockStyle;   // 0 medium, 1 semibold, 2 bold, 3 extrabold
        public final boolean living;
        public final int styleMode;    // 0 klasik, 1 pill bersih, 2 material

        Preset(String name, String desc, int lightTheme, int darkTheme,
               int opacity, int iconGap, int iconScale, int pillRadius,
               int pillGradient, int clockStyle, boolean living,
               int styleMode) {
            this.name = name; this.desc = desc;
            this.lightTheme = lightTheme; this.darkTheme = darkTheme;
            this.opacity = opacity; this.iconGap = iconGap;
            this.iconScale = iconScale; this.pillRadius = pillRadius;
            this.pillGradient = pillGradient; this.clockStyle = clockStyle;
            this.living = living; this.styleMode = styleMode;
        }

        /** Tema yang ditampilkan kartu preset saat ini (ikut siang/malam). */
        public int previewTheme(Context c) {
            return Prefs.isNight(c) ? darkTheme : lightTheme;
        }
    }

    // Indeks tema: 0 Susu, 1 Arang, 2 Matcha, 3 Coral, 4 Mentega,
    // 5 Langit (premium), 6 Cokelat Susu (premium), 7 Hitam Pekat (premium).
    // Preset hanya memakai tema gratis supaya semua preset terbuka di
    // versi komersial juga.
    public static final Preset[] ALL = {
        // Nilai Klasik = default lama persis (Prefs): tema Susu/Arang,
        // opasitas 100 (v4.5, sama semua preset), jarak ikon 6, skala 76 (v4.7 pilihan pemilik)
        // (v4.3 seragam semua preset), radius pill 38,
        // gradien halus, jam semibold, karakter hidup nyala.
        new Preset("Klasik", "Gaya bawaan lama, karakter nempel menyatu di pill baterai",
                0, 1, 100, 6, 76, 38, 1, 1, true, 0),
        new Preset("Pill Bersih", "Putih/hitam polos, pill ramping, tenang",
                0, 1, 100, 6, 76, 50, 0, 0, false, 1),
        new Preset("Material Pastel", "Gradien pastel, kapsul gemuk, persen di dalam kapsul",
                4, 3, 100, 6, 76, 50, 2, 3, true, 2),
    };

    /**
     * Indeks preset yang ditandai aktif di kartu.
     * - Pengguna lama yang masih gaya klasik (styleMode 0, belum pernah
     *   memilih preset / presetId -1) -> Klasik tercentang.
     * - presetId lama (v3.0-v3.2: 0 Pill, 1 Material, 2 Dot) dipetakan
     *   lewat styleMode karena Klasik kini di indeks 0.
     * - Ubah manual (presetId -1) di gaya non-klasik -> tidak ada centang.
     */
    public static int activeIndex(Context c) {
        int style = Prefs.styleMode(c); // sekalian migrasi Dot -> Klasik
        int id = Prefs.presetId(c);
        if (id >= 0 && id < ALL.length && ALL[id].styleMode == style)
            return id;
        if (id >= 0) {
            for (int i = 0; i < ALL.length; i++)
                if (ALL[i].styleMode == style) return i;
            return 0;
        }
        return style == 0 ? 0 : -1;
    }

    /** Terapkan preset: isi semua nilai sekaligus, catat preset aktif. */
    public static void apply(Context c, int index) {
        if (index < 0 || index >= ALL.length) return;
        Preset p = ALL[index];
        Prefs.sp(c).edit()
                .putInt("lightTheme", p.lightTheme)
                .putInt("darkTheme", p.darkTheme)
                .putInt("theme", Prefs.isNight(c) ? p.darkTheme : p.lightTheme)
                .putInt("barOpacity", p.opacity)
                .putBoolean("opacityV45", true)
                .putInt("iconGap", p.iconGap)
                .putInt("iconScale", p.iconScale)
                .putInt("pillRadius", p.pillRadius)
                .putInt("pillGradient", p.pillGradient)
                .putInt("clockStyle", p.clockStyle)
                // livingChar + clockSize TIDAK disentuh preset:
                // pilihan gerak & ukuran jam pengguna tetap
                .putInt("styleMode", p.styleMode)
                .putInt("presetId", index)
                .apply();
    }
}
