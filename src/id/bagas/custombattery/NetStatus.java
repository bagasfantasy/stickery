package id.bagas.custombattery;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Build;

/**
 * Level Wi-Fi & sinyal seluler ASLI tanpa permission berbahaya.
 *
 * Wi-Fi: RSSI dari WifiManager (ACCESS_WIFI_STATE, permission normal)
 * dipetakan WifiManager.calculateSignalLevel -> 0..4.
 * Seluler: NetworkCapabilities.getSignalStrength() (API 31+, dBm) dari
 * jaringan bertransport CELLULAR, dipetakan ke 0..4 bar. Tanpa
 * READ_PHONE_STATE / lokasi. Di API < 31 atau bila jaringan seluler
 * tidak terlihat sistem, level = -1 (tidak diketahui) dan bar digambar
 * redup — tidak pura-pura presisi.
 *
 * Catatan jujur: pemetaan dBm->bar adalah pendekatan; tiap OEM memakai
 * ambang sendiri, jadi bisa beda 1 bar dari ikon sistem.
 */
public class NetStatus {
    public int wifiLevel = -1; // -1 tidak tersambung, 0..4
    public int cellLevel = -1; // -1 tidak diketahui, 0..4

    public static NetStatus current(Context c) {
        NetStatus s = new NetStatus();
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    c.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return s;

            boolean wifiTransport = false;
            Integer wifiDbm = null;
            Integer cellDbm = null;
            for (Network net : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                if (caps == null) continue;
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    wifiTransport = true;
                    if (Build.VERSION.SDK_INT >= 31) {
                        int dbm = caps.getSignalStrength();
                        if (dbm != Integer.MIN_VALUE) wifiDbm = dbm;
                    }
                }
                if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
                        && Build.VERSION.SDK_INT >= 31) {
                    int dbm = caps.getSignalStrength();
                    if (dbm != Integer.MIN_VALUE) cellDbm = dbm;
                }
            }

            if (wifiTransport) {
                int rssi = Integer.MIN_VALUE;
                try {
                    WifiManager wm = (WifiManager) c.getApplicationContext()
                            .getSystemService(Context.WIFI_SERVICE);
                    if (wm != null) {
                        WifiInfo info = wm.getConnectionInfo();
                        if (info != null) rssi = info.getRssi();
                    }
                } catch (Exception ignored) { }
                if (rssi == Integer.MIN_VALUE && wifiDbm != null) rssi = wifiDbm;
                s.wifiLevel = (rssi == Integer.MIN_VALUE)
                        ? 2 // tersambung tapi RSSI tak terbaca: tengah, bukan penuh
                        : WifiManager.calculateSignalLevel(rssi, 5);
            }

            if (cellDbm != null) s.cellLevel = dbmToBars(cellDbm);
        } catch (Exception ignored) { }
        return s;
    }

    /** Ambang umum RSRP/RSSI seluler -> 0..4 bar (pendekatan, beda per OEM). */
    static int dbmToBars(int dbm) {
        if (dbm >= -85) return 4;
        if (dbm >= -95) return 3;
        if (dbm >= -105) return 2;
        if (dbm >= -115) return 1;
        return 0;
    }
}
