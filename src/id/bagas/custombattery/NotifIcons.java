package id.bagas.custombattery;

import android.graphics.Bitmap;
import java.util.ArrayList;
import java.util.List;

/**
 * Ikon notifikasi aktif untuk digambar di bar. Hanya ikon + nama paket
 * yang disimpan di memori; isi/teks notifikasi tidak pernah dibaca,
 * disimpan, atau dicatat. Diagnostik hanya berupa JUMLAH + error teknis.
 */
public class NotifIcons {
    public static class Entry {
        public final Bitmap bitmap;
        /** true bila ikon kecil monokrom (diwarnai warna bar). */
        public final boolean tint;
        /** Paket pemilik ikon (untuk diagnostik, bukan isi notifikasi). */
        public final String pkg;
        Entry(Bitmap b, boolean t, String p) { bitmap = b; tint = t; pkg = p; }
    }

    private static volatile List<Entry> entries = new ArrayList<Entry>();
    private static volatile int total = 0;      // sesudah saring/dedupe
    private static volatile int raw = 0;        // notifikasi aktif mentah
    private static volatile int drawn = 0;      // terakhir digambar BarView
    private static volatile String lastError = "";
    private static volatile long updatedAt = 0;

    public static void set(List<Entry> list, int totalCount, int rawCount,
                           String error) {
        entries = list;
        total = totalCount;
        raw = rawCount;
        lastError = error != null ? error : "";
        updatedAt = System.currentTimeMillis();
    }
    public static List<Entry> entries() { return entries; }
    public static int total() { return total; }
    public static int raw() { return raw; }
    public static int drawn() { return drawn; }
    public static void setDrawn(int n) { drawn = n; }
    public static String lastError() { return lastError; }
    public static long updatedAt() { return updatedAt; }

    public static void clear(String error) {
        entries = new ArrayList<Entry>();
        total = 0; raw = 0; drawn = 0;
        lastError = error != null ? error : "";
        updatedAt = System.currentTimeMillis();
    }
}
