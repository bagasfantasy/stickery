package id.bagas.custombattery;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.BatteryManager;

/**
 * Membaca persen baterai ASLI dari HP (level / scale dari BatteryManager),
 * bukan angka contoh. Dipakai preview di app dan overlay di status bar.
 */
public class Battery {
    public int percent = -1;
    public boolean charging = false;

    public static Battery fromIntent(Intent intent) {
        Battery b = new Battery();
        if (intent == null) return b;
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        if (level >= 0 && scale > 0) {
            b.percent = Math.round(level * 100f / scale);
        }
        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        b.charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;
        return b;
    }

    /** Sticky broadcast: langsung dapat kondisi baterai saat ini tanpa menunggu perubahan. */
    public static Battery current(Context c) {
        Intent intent = c.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        return fromIntent(intent);
    }

    public String label() {
        String pct = percent >= 0 ? percent + "%" : "--%";
        return charging ? "\u26A1" + pct : pct;
    }
}
