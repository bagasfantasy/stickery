package id.bagas.custombattery;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

/**
 * Notifikasi tes milik Stickery sendiri untuk membuktikan ikon
 * notifikasi muncul di bar. Di Android 13+ memposting notifikasi
 * butuh izin runtime POST_NOTIFICATIONS; izin itu hanya diminta
 * saat pengguna menekan tombol tes, dan hanya dipakai untuk
 * notifikasi tes ini.
 */
public class TestNotif {
    public static final int ID = 4242;
    private static final String CHANNEL = "stickery_test";

    public static boolean needsPermission(Context c) {
        return Build.VERSION.SDK_INT >= 33
                && c.checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                        != android.content.pm.PackageManager.PERMISSION_GRANTED;
    }

    public static boolean isPosted(Context c) {
        try {
            NotificationManager nm = (NotificationManager)
                    c.getSystemService(Context.NOTIFICATION_SERVICE);
            android.service.notification.StatusBarNotification[] active =
                    nm.getActiveNotifications();
            if (active != null)
                for (android.service.notification.StatusBarNotification s : active)
                    if (s.getId() == ID) return true;
        } catch (Throwable ignored) { }
        return false;
    }

    /** Posting (atau cabut bila sudah terpasang) notifikasi tes.
     *  Mengembalikan true bila sekarang terpasang. */
    public static boolean toggle(Context c) {
        NotificationManager nm = (NotificationManager)
                c.getSystemService(Context.NOTIFICATION_SERVICE);
        if (nm == null) return false;
        if (isPosted(c)) {
            nm.cancel(ID);
            return false;
        }
        if (Build.VERSION.SDK_INT >= 26) {
            NotificationChannel ch = new NotificationChannel(CHANNEL,
                    I18n.t(c, "Tes ikon Stickery"), NotificationManager.IMPORTANCE_LOW);
            ch.setDescription(I18n.t(c, "Notifikasi tes untuk ikon di bar Stickery"));
            nm.createNotificationChannel(ch);
        }
        int iconId = c.getResources().getIdentifier("ic_stat_test",
                "drawable", c.getPackageName());
        Intent open = new Intent(c, MainActivity.class);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT
                        | PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(c, CHANNEL)
                : new Notification.Builder(c);
        b.setSmallIcon(iconId != 0 ? iconId
                        : android.R.drawable.stat_notify_chat)
                .setContentTitle(I18n.t(c, "Tes ikon Stickery"))
                .setContentText(I18n.t(c, "Ikon ini harus muncul di bar Stickery"))
                .setContentIntent(pi)
                .setOngoing(true)
                .setAutoCancel(false);
        nm.notify(ID, b.build());
        return true;
    }
}
