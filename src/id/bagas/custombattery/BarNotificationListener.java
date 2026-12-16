package id.bagas.custombattery;

import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Mengambil IKON notifikasi aktif untuk digambar di bar custom, seperti
 * status bar bawaan. Hanya ikon dan nama paket yang dipakai; judul/isi
 * notifikasi tidak dibaca, tidak disimpan, tidak dikirim ke mana pun.
 */
public class BarNotificationListener extends NotificationListenerService {

    private static final int MAX_ICONS = 5;
    private static volatile boolean connected = false;
    private static volatile BarNotificationListener instance;
    public static boolean isConnected() { return connected; }

    /** Segarkan ikon sekarang (jaring pengaman berkala dari layanan
     *  aksesibilitas + tombol tes). Aman dipanggil kapan pun. */
    public static void refreshNow() {
        BarNotificationListener l = instance;
        if (l != null && connected) l.refreshIcons();
    }

    /** Minta sistem menyambung ulang listener (mis. sesudah update APK
     *  listener terputus tapi akses masih aktif di Pengaturan). */
    public static void requestRebindIfNeeded(Context c) {
        try {
            if (isEnabled(c) && !connected)
                requestRebind(new ComponentName(c,
                        BarNotificationListener.class));
        } catch (Exception ignored) { }
    }

    @Override public void onListenerConnected() {
        instance = this;
        connected = true;
        refreshIcons();
    }
    @Override public void onListenerDisconnected() {
        connected = false;
        NotifIcons.clear("listener terputus");
        Prefs.saveNotifDiag(this, 0, 0, 0, "listener terputus");
        BarAccessibilityService.refreshBar();
        // Minta sambung ulang sendiri: sesudah update APK / OEM membunuh
        // layanan, akses di Pengaturan masih aktif tapi listener mati
        // dan ikon tidak pernah datang (kasus iQOO pemilik).
        try {
            requestRebind(new ComponentName(this,
                    BarNotificationListener.class));
        } catch (Exception ignored) { }
    }
    @Override public void onNotificationRankingUpdate(RankingMap rankingMap) {
        refreshIcons();
    }
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        refreshIcons();
        // Dynamic island mengembang: ikon + NAMA APLIKASI saja,
        // judul/isi notifikasi tidak dibaca.
        try {
            String pkg = sbn.getPackageName();
            if (pkg == null || pkg.equals(getPackageName())) return;
            Notification n = sbn.getNotification();
            if (n != null && ((n.flags & Notification.FLAG_GROUP_SUMMARY) != 0
                    || (n.flags & Notification.FLAG_FOREGROUND_SERVICE) != 0))
                return;
            CharSequence label = getPackageManager()
                    .getApplicationLabel(getPackageManager()
                            .getApplicationInfo(pkg, 0));
            Bitmap icon = toBitmap(getPackageManager().getApplicationIcon(pkg));
            BarAccessibilityService.onNotificationPosted(icon,
                    label != null ? label.toString() : pkg);
        } catch (Exception ignored) { }
    }
    @Override public void onNotificationRemoved(StatusBarNotification sbn) {
        refreshIcons();
    }

    private void refreshIcons() {
        String error = "";
        try {
            StatusBarNotification[] active = getActiveNotifications();
            if (active == null) {
                // null = listener belum benar-benar tersambung ke sistem.
                NotifIcons.clear("getActiveNotifications null (belum tersambung)");
                Prefs.saveNotifDiag(this, 0, 0, 0,
                        "getActiveNotifications null (belum tersambung)");
                BarAccessibilityService.refreshBar();
                return;
            }
            int raw = active.length;
            List<NotifIcons.Entry> out = new ArrayList<NotifIcons.Entry>();
            Set<String> seen = new HashSet<String>();
            int total = 0;
            // Dua putaran: putaran 1 lewati ringkasan grup (anak grupnya
            // yang tampil, seperti status bar bawaan); bila hasilnya
            // kosong, putaran 2 terima ringkasan grup juga.
            // TIDAK ada saringan paket: notifikasi aplikasi apa pun
            // (termasuk Muse dan notifikasi tes Stickery sendiri)
            // ikut tampil, sama seperti status bar bawaan. Dedupe
            // hanya satu ikon per aplikasi.
            for (int pass = 0; pass < 2 && out.isEmpty(); pass++) {
                seen.clear();
                total = 0;
                for (StatusBarNotification sbn : active) {
                    if (sbn == null) continue;
                    String pkg = sbn.getPackageName();
                    if (pkg == null || pkg.length() == 0) continue;
                    Notification n = sbn.getNotification();
                    if (n == null) continue;
                    if (pass == 0
                            && (n.flags & Notification.FLAG_GROUP_SUMMARY) != 0)
                        continue;
                    if (!seen.add(pkg)) continue; // satu ikon per aplikasi
                    total++;
                    if (out.size() >= MAX_ICONS) continue;
                    NotifIcons.Entry e = iconEntry(n, pkg);
                    if (e != null) out.add(e);
                    else if (error.length() == 0)
                        error = "ikon gagal diekstrak: " + pkg;
                }
            }
            NotifIcons.set(out, total, raw, error);
            Prefs.saveNotifDiag(this, out.size(), raw, total, error);
        } catch (Throwable t) {
            // JANGAN hapus ikon lama diam-diam: catat errornya supaya
            // diagnostik di Atur menunjukkan penyebab sebenarnya.
            error = t.getClass().getSimpleName()
                    + (t.getMessage() != null ? ": " + t.getMessage() : "");
            NotifIcons.set(NotifIcons.entries(), NotifIcons.total(),
                    NotifIcons.raw(), error);
            Prefs.saveNotifDiag(this, NotifIcons.entries().size(),
                    NotifIcons.raw(), NotifIcons.total(), error);
        }
        BarAccessibilityService.refreshBar();
    }

    private NotifIcons.Entry iconEntry(Notification n, String pkg) {
        // 1) ikon kecil notifikasi (siluet monokrom -> diwarnai bar).
        Bitmap b = iconBitmap(n.getSmallIcon(), pkg);
        if (b != null) return new NotifIcons.Entry(b, true, pkg);
        // 2) ikon besar notifikasi (berwarna)
        try {
            b = iconBitmap(n.getLargeIcon(), pkg);
            if (b != null) return new NotifIcons.Entry(b, false, pkg);
        } catch (Throwable ignored) { }
        // 3) ikon aplikasi (adaptive/monochrome ditangani toBitmap)
        try {
            Drawable d = getPackageManager().getApplicationIcon(pkg);
            boolean mono = d instanceof AdaptiveIconDrawable
                    && android.os.Build.VERSION.SDK_INT >= 33
                    && ((AdaptiveIconDrawable) d).getMonochrome() != null;
            b = toBitmap(d);
            if (b != null && !isBlank(b))
                // siluet monokrom HARUS diwarnai, kalau tidak putih
                // di atas bar krem = tidak terlihat sama sekali
                return new NotifIcons.Entry(b, mono, pkg);
        } catch (Throwable ignored) { }
        // 4) fallback terakhir: lonceng generik. Ikon TIDAK PERNAH
        //    hilang total hanya karena ekstraksi gagal.
        return new NotifIcons.Entry(bellBitmap(), true, pkg);
    }

    /** Bitmap dari Icon apa pun: resource paket lain, bitmap,
     *  adaptive bitmap, atau data bytes. Null bila semua gagal. */
    private Bitmap iconBitmap(Icon icon, String pkg) {
        if (icon == null) return null;
        try {
            int type = icon.getType();
            // TYPE_BITMAP / ADAPTIVE_BITMAP / DATA: loadDrawable di
            // bawah menanganinya (getBitmap bukan API publik).
            Drawable d = null;
            if (type == Icon.TYPE_RESOURCE && icon.getResId() != 0) {
                String resPkg = icon.getResPackage();
                try {
                    Context other = createPackageContext(
                            resPkg != null ? resPkg : pkg, 0);
                    d = other.getResources().getDrawableForDensity(
                            icon.getResId(),
                            getResources().getDisplayMetrics().densityDpi,
                            null);
                } catch (Throwable ignored) { }
            }
            if (d == null) {
                try { d = icon.loadDrawable(createPackageContext(pkg, 0)); }
                catch (Throwable ignored) { }
            }
            if (d == null) {
                try { d = icon.loadDrawable(this); }
                catch (Throwable ignored) { }
            }
            Bitmap b = toBitmap(d);
            if (b != null && !isBlank(b)) return b;
        } catch (Throwable ignored) { }
        return null;
    }

    private Bitmap scaleIcon(Bitmap src) {
        int size = Math.round(48 * getResources().getDisplayMetrics().density);
        if (src.getWidth() <= size && src.getHeight() <= size) return src;
        float scale = Math.min((float) size / src.getWidth(),
                (float) size / src.getHeight());
        return Bitmap.createScaledBitmap(src,
                Math.max(1, Math.round(src.getWidth() * scale)),
                Math.max(1, Math.round(src.getHeight() * scale)), true);
    }

    /** Lonceng generik putih (diwarnai warna bar saat digambar). */
    private Bitmap bellBitmap() {
        int size = Math.round(48 * getResources().getDisplayMetrics().density);
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);
        float u = size / 48f;
        Path path = new Path();
        path.moveTo(24 * u, 6 * u);
        path.cubicTo(31 * u, 6 * u, 36 * u, 11 * u, 36 * u, 19 * u);
        path.lineTo(36 * u, 30 * u);
        path.lineTo(40 * u, 36 * u);
        path.lineTo(8 * u, 36 * u);
        path.lineTo(12 * u, 30 * u);
        path.lineTo(12 * u, 19 * u);
        path.cubicTo(12 * u, 11 * u, 17 * u, 6 * u, 24 * u, 6 * u);
        path.close();
        canvas.drawPath(path, paint);
        canvas.drawCircle(24 * u, 41 * u, 4 * u, paint);
        return b;
    }

    /** Bitmap kosong total (ikon gagal digambar) jangan ditampilkan.
     *  Pindai SEMUA piksel: sampling kasar bisa melewatkan goresan
     *  tipis ikon monokrom dan salah menilai ikon asli sebagai kosong. */
    private boolean isBlank(Bitmap b) {
        int w = b.getWidth(), h = b.getHeight();
        int[] px = new int[w * h];
        try { b.getPixels(px, 0, w, 0, 0, w, h); }
        catch (Throwable t) { return true; }
        for (int i = 0; i < px.length; i++)
            if ((px[i] >>> 24) > 8) return false;
        return true;
    }

    private Bitmap toBitmap(Drawable d) {
        if (d == null) return null;
        int size = Math.round(48 * getResources().getDisplayMetrics().density);
        Bitmap b = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(b);
        if (d instanceof AdaptiveIconDrawable) {
            AdaptiveIconDrawable ad = (AdaptiveIconDrawable) d;
            // Ikon monokrom (themed icon) bila ada: siluet bersih.
            Drawable mono = null;
            if (android.os.Build.VERSION.SDK_INT >= 33) {
                try { mono = ad.getMonochrome(); } catch (Throwable ignored) { }
            }
            if (mono != null) {
                mono.setBounds(0, 0, size, size);
                mono.draw(canvas);
                if (!isBlank(b)) return b;
                b.eraseColor(Color.TRANSPARENT);
            }
            // Adaptive penuh: gambar lebih besar dari kanvas lalu
            // potong tengah, seperti launcher, supaya tidak ada
            // kotak latar penuh yang jelek di bar.
            int over = Math.round(size * 0.25f);
            ad.setBounds(-over, -over, size + over, size + over);
            ad.draw(canvas);
            return b;
        }
        d.setBounds(0, 0, size, size);
        d.draw(canvas);
        return b;
    }

    /** Apakah pengguna sudah memberi akses notifikasi ke app ini.
     *  Cocokkan komponen persis per entri enabled_notification_listeners
     *  (format "paket/kelas" dipisah ':'), termasuk flavor personal
     *  yang paketnya beda dari paket kelas. */
    public static boolean isEnabled(Context c) {
        try {
            String enabled = Settings.Secure.getString(c.getContentResolver(),
                    "enabled_notification_listeners");
            if (enabled == null || enabled.length() == 0) return connected;
            ComponentName mine = new ComponentName(c,
                    BarNotificationListener.class);
            for (String entry : enabled.split(":")) {
                ComponentName cn = ComponentName.unflattenFromString(entry);
                if (cn != null && cn.getPackageName().equals(c.getPackageName())
                        && cn.getClassName().equals(mine.getClassName()))
                    return true;
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }
}
