package id.bagas.custombattery;

import android.content.Context;
import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * Pencatat crash terakhir (v3.2): handler global menulis stack trace ke
 * SharedPreferences (commit sinkron, karena proses akan mati) lalu
 * meneruskan ke handler bawaan. Ditampilkan di Atur > Tentang supaya
 * pengguna bisa screenshot kalau aplikasi force close lagi.
 */
public class CrashLog {
    private static boolean installed = false;

    public static synchronized void install(final Context context) {
        if (installed) return;
        installed = true;
        final Context app = context.getApplicationContext();
        final Thread.UncaughtExceptionHandler previous =
                Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(
                new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread t, Throwable e) {
                try {
                    StringWriter sw = new StringWriter();
                    e.printStackTrace(new PrintWriter(sw));
                    String trace = sw.toString();
                    if (trace.length() > 3000)
                        trace = trace.substring(0, 3000);
                    String when = new java.text.SimpleDateFormat(
                            "dd MMM HH:mm", java.util.Locale.getDefault())
                            .format(new java.util.Date());
                    Prefs.sp(app).edit()
                            .putString("lastCrash", when + " · "
                                    + t.getName() + "\n" + trace)
                            .commit();
                } catch (Throwable ignored) { }
                if (previous != null) previous.uncaughtException(t, e);
            }
        });
    }

    public static String lastCrash(Context c) {
        try {
            return Prefs.sp(c).getString("lastCrash", "");
        } catch (Exception e) {
            return "";
        }
    }

    public static void clear(Context c) {
        try {
            Prefs.sp(c).edit().remove("lastCrash").apply();
        } catch (Exception ignored) { }
    }
}
