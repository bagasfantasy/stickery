package id.bagas.custombattery;

import android.accessibilityservice.AccessibilityService;
import android.app.KeyguardManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import java.util.HashMap;
import java.util.Map;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.Gravity;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityWindowInfo;
import java.util.List;

/**
 * Menggambar bar-penuh di ATAS status bar sistem memakai
 * TYPE_ACCESSIBILITY_OVERLAY. Ini fondasi yang benar: overlay biasa
 * (TYPE_APPLICATION_OVERLAY, v1) berada di bawah status bar sehingga
 * tidak akan pernah menutupi ikon baterai sistem dengan bersih.
 *
 * Service ini TIDAK membaca isi layar pengguna. Ia hanya memakai event
 * perubahan jendela untuk auto-hide saat fullscreen / shade / lock screen.
 */
public class BarAccessibilityService extends AccessibilityService {

    private WindowManager wm;
    private BarView barView;
    private WindowManager.LayoutParams params;
    private boolean attached = false;
    // Dynamic island + animasi charging (v2.8)
    private IslandView islandView;
    private WindowManager.LayoutParams islandParams;
    private boolean islandAttached = false;
    private ChargingView chargingView;
    private WindowManager.LayoutParams chargingParams;
    private boolean chargingAttached = false;
    private boolean wasCharging = false;
    private boolean fullShown = false;
    private int lastPercent = -1;
    private boolean hiddenByContext = false;
    // Screen Pet standalone (v3.7)
    private PetView petView;
    private WindowManager.LayoutParams petParams;
    private boolean petAttached = false;
    private boolean keyboardOpenNow = false;
    private boolean fullscreenNow = false;
    private boolean gameNow = false;
    private boolean shadeOpenNow = false;
    private boolean shadeWasOpen = false;
    private boolean landscapeNow = false;
    private long islandExpandFirstAt = 0;
    private String lastPackage = "";
    /** Paket aplikasi terdepan terakhir yang diketahui (event jendela). */
    private String foregroundPackage = "";
    private final Map<String, Boolean> gameCache = new HashMap<String, Boolean>();
    private String gameBasis = "";
    private static BarAccessibilityService instance;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private ConnectivityManager.NetworkCallback netCallback;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
          try {
            if (barView == null || intent == null) return;
            String a = intent.getAction();
            if (Intent.ACTION_BATTERY_CHANGED.equals(a)) {
                Battery b = Battery.fromIntent(intent);
                barView.setBattery(b);
                if (islandView != null) islandView.setBattery(b);
                if (petView != null) petView.setBattery(b);
                onBatteryState(b, false);
            } else if (Intent.ACTION_POWER_CONNECTED.equals(a)) {
                Battery b = Battery.current(BarAccessibilityService.this);
                onBatteryState(b, true);
                expandIsland(null, "Mengisi daya");
            } else if (Intent.ACTION_POWER_DISCONNECTED.equals(a)) {
                wasCharging = false;
                fullShown = false;
                hideCharging();
        if (petView != null) petView.stop();
        if (petAttached && wm != null && petView != null) {
            try { wm.removeView(petView); } catch (Exception ignored) { }
            petAttached = false;
        }
            } else if (Intent.ACTION_TIME_TICK.equals(a)
                    || Intent.ACTION_TIME_CHANGED.equals(a)
                    || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
                barView.refresh();
            } else if (Intent.ACTION_SCREEN_OFF.equals(a)
                    || Intent.ACTION_USER_PRESENT.equals(a)
                    || Intent.ACTION_SCREEN_ON.equals(a)) {
                updateVisibility();
                handler.removeCallbacks(contextCheck);
                handler.postDelayed(contextCheck, 300);
            }
          } catch (Throwable ignored) { }
        }
    };

    private final SharedPreferences.OnSharedPreferenceChangeListener prefListener =
            new SharedPreferences.OnSharedPreferenceChangeListener() {
                @Override public void onSharedPreferenceChanged(
                        SharedPreferences sp, String key) {
                    // Kunci diagnostik ditulis service sendiri tiap cek;
                    // jangan picu apply/widget/cek ulang (loop churn).
                    if ("diagPackage".equals(key) || "diagReason".equals(key)
                            || "lastForeground".equals(key)
                            || "diagIsland".equals(key)
                            || "diagPet".equals(key)
                            || "lastCrash".equals(key)) return;
                    handler.post(new Runnable() {
                        @Override public void run() {
                          try {
                            applyWindowSize();
                            applyIslandLayout();
                            applyPetLayout();
                            if (barView != null) barView.refresh();
                            if (islandView != null) islandView.invalidate();
                            BatteryWidgetProvider.updateAll(
                                    BarAccessibilityService.this);
                            handler.removeCallbacks(contextCheck);
                            handler.postDelayed(contextCheck, 100);
                            updateVisibility();
                          } catch (Throwable ignored) { }
                        }
                    });
                }
            };

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        CrashLog.install(this);
        instance = this;
        wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        barView = new BarView(this);

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                barHeightPx(),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 0;
        if (Build.VERSION.SDK_INT >= 28) {
            params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }

        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_BATTERY_CHANGED);
        filter.addAction(Intent.ACTION_POWER_CONNECTED);
        filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
        filter.addAction(Intent.ACTION_TIME_TICK);
        filter.addAction(Intent.ACTION_TIME_CHANGED);
        filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);
        filter.addAction(Intent.ACTION_SCREEN_OFF);
        filter.addAction(Intent.ACTION_SCREEN_ON);
        filter.addAction(Intent.ACTION_USER_PRESENT);
        registerReceiver(receiver, filter);
        // Wi-Fi/sinyal berubah -> gambar ulang bar (callback, bukan polling)
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(Context.CONNECTIVITY_SERVICE);
            netCallback = new ConnectivityManager.NetworkCallback() {
                @Override public void onCapabilitiesChanged(
                        Network network, NetworkCapabilities caps) {
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (barView != null) barView.refresh();
                        }
                    });
                }
                @Override public void onLost(Network network) {
                    handler.post(new Runnable() {
                        @Override public void run() {
                            if (barView != null) barView.refresh();
                        }
                    });
                }
            };
            NetworkRequest req = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                    .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                    .build();
            if (cm != null) cm.registerNetworkCallback(req, netCallback);
        } catch (Exception ignored) { }
        Prefs.sp(this).registerOnSharedPreferenceChangeListener(prefListener);

        islandView = new IslandView(this);
        islandParams = new WindowManager.LayoutParams(
                islandWidthPx(false), islandHeightPx(),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        islandParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        if (Build.VERSION.SDK_INT >= 28) {
            islandParams.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
        }
        chargingView = new ChargingView(this);
        chargingParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        chargingParams.gravity = Gravity.TOP | Gravity.START;
        petView = new PetView(this);
        petParams = new WindowManager.LayoutParams(
                petView.petSizePx(), petView.petSizePx(),
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        petParams.gravity = Gravity.TOP | Gravity.START;
        petView.setMover(new PetView.Mover() {
            @Override public void moveTo(int x, int y) {
                if (petParams == null || wm == null || petView == null) return;
                if (petParams.x == x && petParams.y == y) return;
                petParams.x = x; petParams.y = y;
                if (petAttached) {
                    try { wm.updateViewLayout(petView, petParams); }
                    catch (Exception ignored) { }
                }
            }
        });
        Battery now = Battery.current(this);
        wasCharging = now.charging;
        lastPercent = now.percent;
        islandView.setBattery(now);
        if (petView != null) petView.setBattery(now);

        barView.refresh();
        updateVisibility();
        handler.removeCallbacks(pollCheck);
        handler.postDelayed(pollCheck, 1000);
        handler.removeCallbacks(contextCheck);
        handler.postDelayed(contextCheck, 300);
    }

    /** Cek berkala 1 detik: jaring pengaman kalau event jendela
     *  terlewat/ditelan OEM. Murah: hanya bounds/tipe jendela. */
    private int notifTick = 0;
    private final Runnable pollCheck = new Runnable() {
        @Override public void run() {
            try {
                // Jaring pengaman: island mengembang tidak boleh macet.
                if (islandView != null && islandView.isExpanded()
                        && islandExpandFirstAt > 0
                        && android.os.SystemClock.uptimeMillis()
                                - islandExpandFirstAt > 7000)
                    collapseIslandLater.run();
                contextCheck.run();
                // Jaring pengaman ikon notifikasi tiap 5 detik: listener
                // terputus sesudah update APK/OEM membunuh layanan ->
                // minta sambung ulang; tersambung -> segarkan ikon kalau
                // ada update yang terlewat. Tanpa ini ikon bisa kosong
                // selamanya walau akses notifikasi aktif di Pengaturan.
                if (++notifTick >= 5) {
                    notifTick = 0;
                    if (BarNotificationListener.isEnabled(
                            BarAccessibilityService.this)) {
                        if (BarNotificationListener.isConnected())
                            BarNotificationListener.refreshNow();
                        else
                            BarNotificationListener.requestRebindIfNeeded(
                                    BarAccessibilityService.this);
                    }
                }
            } catch (Throwable ignored) { }
            handler.postDelayed(this, 1000);
        }
    };

    private float density() {
        return getResources().getDisplayMetrics().density;
    }
    private int islandHeightPx() { return Math.round(36 * density()); }
    private int islandWidthPx(boolean expanded) {
        int base = Prefs.islandWidth(this);
        return Math.round((expanded ? base + 130 : base) * density());
    }

    /** Transisi baterai: animasi charging saat mulai ngecas / penuh. */
    private void onBatteryState(Battery b, boolean powerJustConnected) {
        if (b.percent != lastPercent) {
            lastPercent = b.percent;
            BatteryWidgetProvider.updateAll(this);
        }
        boolean started = b.charging && !wasCharging;
        wasCharging = b.charging;
        if (!b.charging) fullShown = false;
        if (!Prefs.chargingAnim(this)) return;
        if ((started || powerJustConnected) && b.percent < 100) {
            showCharging(b, false);
        } else if (b.charging && b.percent >= 100 && !fullShown) {
            fullShown = true;
            showCharging(b, true);
        }
    }

    private final Runnable hideChargingLater = new Runnable() {
        @Override public void run() { hideCharging(); }
    };

    private void showCharging(Battery b, boolean full) {
        if (wm == null || chargingView == null || isLocked()) return;
        android.os.PowerManager pm = (android.os.PowerManager)
                getSystemService(Context.POWER_SERVICE);
        if (pm != null && !pm.isInteractive()) return;
        chargingView.show(b, full, new ChargingView.OnDismiss() {
            @Override public void onDismiss() { hideCharging(); }
        });
        if (!chargingAttached) {
            try {
                wm.addView(chargingView, chargingParams);
                chargingAttached = true;
            } catch (Exception ignored) { }
        }
        handler.removeCallbacks(hideChargingLater);
        handler.postDelayed(hideChargingLater, 4000);
    }

    private void hideCharging() {
        handler.removeCallbacks(hideChargingLater);
        if (chargingView != null) chargingView.stop();
        if (chargingAttached && wm != null && chargingView != null) {
            try { wm.removeView(chargingView); } catch (Exception ignored) { }
            chargingAttached = false;
        }
    }

    private final Runnable collapseIslandLater = new Runnable() {
        @Override public void run() {
            islandExpandFirstAt = 0;
            if (islandView != null) islandView.collapse();
            applyIslandLayout();
        }
    };

    private void expandIsland(android.graphics.Bitmap icon, String text) {
        if (!Prefs.islandEnabled(this) || islandView == null) return;
        long now = android.os.SystemClock.uptimeMillis();
        if (!islandView.isExpanded()) islandExpandFirstAt = now;
        islandView.expand(icon, text == null || text.length() == 0
                ? "Notifikasi" : text);
        updateVisibility();
        applyIslandLayout();
        handler.removeCallbacks(collapseIslandLater);
        // Menyusut 3,5 dtk setelah notifikasi terakhir, tapi tidak
        // pernah lebih dari 7 dtk total walau notifikasi beruntun.
        long delay = Math.min(3500,
                Math.max(300, islandExpandFirstAt + 7000 - now));
        handler.postDelayed(collapseIslandLater, delay);
    }

    private void applyIslandLayout() {
        if (islandParams == null || wm == null || islandView == null) return;
        islandParams.width = islandWidthPx(islandView.isExpanded());
        islandParams.height = islandHeightPx();
        islandParams.x = Math.round(Prefs.islandX(this) * density());
        islandParams.y = Math.round(Prefs.islandY(this) * density());
        if (islandAttached) {
            try { wm.updateViewLayout(islandView, islandParams); }
            catch (Exception ignored) { }
        }
    }

    /** Notifikasi masuk: island mengembang (ikon + nama aplikasi saja). */
    public static void onNotificationPosted(
            final android.graphics.Bitmap icon, final String appLabel) {
        final BarAccessibilityService svc = instance;
        if (svc == null) return;
        svc.handler.post(new Runnable() {
            @Override public void run() { svc.expandIsland(icon, appLabel); }
        });
    }

    private int statusBarHeightPx() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        if (id > 0) {
            int px = getResources().getDimensionPixelSize(id);
            if (px > 0) return px;
        }
        DisplayMetrics dm = getResources().getDisplayMetrics();
        return Math.round(28 * dm.density);
    }

    private int barHeightPx() {
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int delta = Math.round(Prefs.barHeightDelta(this) * dm.density);
        return Math.max(Math.round(20 * dm.density), statusBarHeightPx() + delta);
    }

    private void applyWindowSize() {
        if (params == null || wm == null || barView == null) return;
        int h = barHeightPx();
        if (params.height != h) {
            params.height = h;
            if (attached) {
                try { wm.updateViewLayout(barView, params); } catch (Exception ignored) { }
            }
        }
    }

    private void updateVisibility() {
      try {
        if (wm == null || barView == null) return;
        boolean shouldShow = Prefs.barEnabled(this) && !hiddenByContext && !isLocked();
        // Panel notifikasi baru terbuka: angkat ulang bar (lepas +
        // pasang lagi) supaya jendelanya paling atas di lapisannya,
        // sesudah jendela panel sistem muncul. Catatan jujur: panel
        // notifikasi sistem berada di lapisan jendela di ATAS overlay
        // aksesibilitas di sebagian HP, jadi di HP seperti itu bar
        // bawaan tetap bisa menutupi bar Stickery walau sudah
        // diangkat ulang; tidak ada API resmi untuk menembusnya.
        if (shadeOpenNow && !shadeWasOpen && attached && shouldShow) {
            try { wm.removeView(barView); } catch (Exception ignored) { }
            attached = false;
        }
        shadeWasOpen = shadeOpenNow;
        if (shouldShow && !attached) {
            try {
                params.height = barHeightPx();
                wm.addView(barView, params);
                attached = true;
                barView.refresh();
                // Island harus di ATAS bar; bar yang baru ditambah
                // ulang bisa menutupinya, jadi island diangkat lagi.
                if (islandAttached && islandView != null) {
                    try {
                        wm.removeView(islandView);
                        islandAttached = false;
                    } catch (Exception ignored) { }
                }
            } catch (Exception ignored) { }
        } else if (!shouldShow && attached) {
            try { wm.removeView(barView); } catch (Exception ignored) { }
            attached = false;
        }
        // Dynamic island: opt-in. TIDAK ikut sembunyi bar (game/
        // fullscreen/daftar pilihan) — island kecil, justru untuk
        // notifikasi. Hanya sembunyi saat lock screen, panel
        // notifikasi terbuka, atau landscape.
        boolean islandOn = Prefs.islandEnabled(this);
        String islandDiag;
        boolean islandShow = islandOn && !isLocked() && !shadeOpenNow
                && !landscapeNow;
        if (!islandOn) islandDiag = "mati (sakelar Dynamic island mati)";
        else if (isLocked()) islandDiag = "tersembunyi (layar terkunci)";
        else if (shadeOpenNow)
            islandDiag = "tersembunyi (panel notifikasi terbuka)";
        else if (landscapeNow) islandDiag = "tersembunyi (mode mendatar)";
        else islandDiag = "aktif (karakter + persen di kamera depan)";
        try { Prefs.saveDiagIsland(this, islandDiag); }
        catch (Throwable ignored) { }
        if (islandView != null) {
            if (islandShow && !islandAttached) {
                try {
                    applyIslandLayout();
                    islandView.setBattery(Battery.current(this));
                    wm.addView(islandView, islandParams);
                    islandAttached = true;
                } catch (Exception ignored) { }
            } else if (!islandShow && islandAttached) {
                try { wm.removeView(islandView); } catch (Exception ignored) { }
                islandAttached = false;
                if (islandView.isExpanded()) collapseIslandLater.run();
            } else if (islandAttached) {
                applyIslandLayout();
            }
        }
        updatePetVisibility();
      } catch (Throwable ignored) { }
    }

    private void applyPetLayout() {
        if (petView == null || petParams == null || wm == null) return;
        DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = dm.widthPixels, h = dm.heightPixels;
        if (Build.VERSION.SDK_INT >= 30) {
            try {
                Rect mb = wm.getCurrentWindowMetrics().getBounds();
                w = mb.width(); h = mb.height();
            } catch (Exception ignored) { }
        }
        petView.setBounds(w, h, statusBarHeightPx());
        petParams.width = petView.petSizePx();
        petParams.height = petView.petSizePx();
        int flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        if (Prefs.petGhost(this))
            flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE;
        petParams.flags = flags;
        petView.reload();
        if (petAttached) {
            try { wm.updateViewLayout(petView, petParams); }
            catch (Exception ignored) { }
        }
    }

    /** Pet standalone: toggle sendiri, jalan walau bar mati. Sembunyi
     *  hanya lock screen + konteks pilihan pengguna (ketik/game/
     *  fullscreen). */
    private void updatePetVisibility() {
        if (petView == null || wm == null) return;
        boolean on = Prefs.petEnabled(this);
        String diag;
        int mode = Prefs.petMode(this);
        String fg = foregroundPackage;
        boolean ownApp = fg.length() == 0 || fg.equals(getPackageName());
        boolean modeOk = mode == 0 || ownApp
                || (mode == 1 && isHomePackage(fg))
                || (mode == 2 && Prefs.petApps(this).contains(fg));
        boolean show = on && modeOk && !isLocked()
                && !(Prefs.petHideTyping(this) && keyboardOpenNow)
                && !(Prefs.petHideGame(this) && gameNow)
                && !(Prefs.petHideFullscreen(this) && fullscreenNow);
        if (!on) diag = "mati (sakelar Screen Pet mati)";
        else if (!modeOk) diag = mode == 1
                ? "tersembunyi (bukan layar utama)"
                : "tersembunyi (aplikasi tidak dipilih)";
        else if (isLocked()) diag = "tersembunyi (layar terkunci)";
        else if (Prefs.petHideTyping(this) && keyboardOpenNow)
            diag = "tersembunyi (lagi ngetik)";
        else if (Prefs.petHideGame(this) && gameNow)
            diag = "tersembunyi (game)";
        else if (Prefs.petHideFullscreen(this) && fullscreenNow)
            diag = "tersembunyi (layar penuh)";
        else diag = "aktif (" + (petView != null ? petView.stateLabel() : "jalan") + ")";
        try { Prefs.saveDiagPet(this, diag); } catch (Throwable ignored) { }
        if (show && !petAttached) {
            try {
                applyPetLayout();
                petView.setBattery(Battery.current(this));
                wm.addView(petView, petParams);
                petAttached = true;
                petView.start();
            } catch (Exception ignored) { }
        } else if (!show && petAttached) {
            petView.stop();
            try { wm.removeView(petView); } catch (Exception ignored) { }
            petAttached = false;
        } else if (petAttached) {
            // pastikan loop hidup walau pernah berhenti; layout hanya
            // bila ukuran/batas berubah (applyPetLayout tiap poll 1 detik
            // membuat updateViewLayout churn tanpa perlu)
            if (!petView.isRunning()) petView.start();
        }
    }

    private java.util.Set<String> homePackages;
    private boolean isHomePackage(String pkg) {
        if (pkg == null || pkg.length() == 0) return false;
        if (pkg.contains("launcher")) return true;
        if (homePackages == null) {
            homePackages = new java.util.HashSet<String>();
            try {
                Intent home = new Intent(Intent.ACTION_MAIN);
                home.addCategory(Intent.CATEGORY_HOME);
                for (android.content.pm.ResolveInfo ri : getPackageManager()
                        .queryIntentActivities(home, 0))
                    homePackages.add(ri.activityInfo.packageName);
            } catch (Exception ignored) { }
        }
        return homePackages.contains(pkg);
    }

    private boolean isLocked() {
        KeyguardManager km = (KeyguardManager) getSystemService(Context.KEYGUARD_SERVICE);
        return km != null && km.isKeyguardLocked();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
      try {
        if (event == null) return;
        int type = event.getEventType();
        CharSequence pkgCs = event.getPackageName();
        if (pkgCs != null) {
            String pkg = pkgCs.toString();
            lastPackage = pkg;
            // Paket terdepan dari beberapa sinyal event. PENTING: abaikan
            // paket SENDIRI — jendela overlay bar/island kita sendiri
            // memicu TYPE_WINDOW_STATE_CHANGED dan dulu menimpa paket
            // game, sehingga auto-hide tidak pernah menyala. SystemUI
            // (shade) dan keyboard juga tidak boleh menimpa aplikasi.
            boolean noise = pkg.equals(getPackageName())
                    || pkg.contains("systemui")
                    || pkg.contains("inputmethod")
                    || pkg.contains("keyboard");
            if (!noise && (type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                    || type == AccessibilityEvent.TYPE_WINDOWS_CHANGED
                    || type == AccessibilityEvent.TYPE_VIEW_FOCUSED
                    || type == AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
                    || type == AccessibilityEvent.TYPE_VIEW_CLICKED
                    || type == AccessibilityEvent.TYPE_VIEW_SELECTED
                    || type == AccessibilityEvent.TYPE_VIEW_SCROLLED)) {
                foregroundPackage = pkg;
            }
        }
        if (type == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                || type == AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            // Cek langsung supaya bar muncul secepat panel notifikasi
            // ditarik, lalu cek ulang 250ms kemudian saat animasi
            // panel selesai (bar diangkat ulang di atasnya).
            handler.removeCallbacks(contextCheck);
            handler.post(contextCheck);
            handler.postDelayed(contextCheck, 250);
        }
      } catch (Throwable ignored) { }
    }

    @Override
    public void onConfigurationChanged(android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        handler.removeCallbacks(contextCheck);
        handler.postDelayed(contextCheck, 300);
    }

    /**
     * Auto-hide: sembunyi saat fullscreen (jendela status bar sistem hilang),
     * saat notification shade terbuka (jendela SystemUI membesar), dan di
     * lock screen (dicek terpisah). Hanya membaca bounds/tipe jendela,
     * bukan isi layar.
     */
    private final Runnable contextCheck = new Runnable() {
        @Override public void run() {
            boolean hide = false;
            String reason = "tampil";
            String fg = foregroundPackage;
            boolean shadeOpen = false;
            boolean landscape = false;
            boolean keyboardOpen = false;
            boolean fsNow = false;
            boolean gmNow = false;
            try {
                DisplayMetrics dm = getResources().getDisplayMetrics();
                int screenW = dm.widthPixels;
                int screenH = dm.heightPixels;
                if (Build.VERSION.SDK_INT >= 30 && wm != null) {
                    Rect mb = wm.getCurrentWindowMetrics().getBounds();
                    screenW = mb.width();
                    screenH = mb.height();
                }
                // Landscape dari tiga sinyal: metrik jendela, konfigurasi,
                // dan rotasi display (metrik service kadang tidak ikut
                // berputar di sebagian OEM).
                landscape = screenW > screenH
                        || getResources().getConfiguration().orientation
                                == android.content.res.Configuration
                                        .ORIENTATION_LANDSCAPE;
                try {
                    int rot = wm.getDefaultDisplay().getRotation();
                    if (rot == android.view.Surface.ROTATION_90
                            || rot == android.view.Surface.ROTATION_270)
                        landscape = true;
                } catch (Exception ignored) { }
                if (landscape && screenW < screenH) {
                    int t = screenW; screenW = screenH; screenH = t;
                }
                boolean ownOrLauncher = fg.length() == 0
                        || fg.equals(getPackageName())
                        || fg.contains("launcher")
                        || fg.contains("systemui");

                List<AccessibilityWindowInfo> windows = getWindows();
                if (windows == null) windows = java.util.Collections.emptyList();
                Rect bounds = new Rect();
                Rect appBounds = null;
                int appLayer = Integer.MIN_VALUE;
                boolean statusBarPresent = false;
                for (AccessibilityWindowInfo win : windows) {
                    if (win == null) continue;
                    win.getBoundsInScreen(bounds);
                    if (win.getType()
                            == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
                        keyboardOpen = true;
                    }
                    if (win.getType() == AccessibilityWindowInfo.TYPE_SYSTEM) {
                        if (bounds.top <= 2
                                && bounds.height() >= statusBarHeightPx() * 0.6f
                                && bounds.height() <= barHeightPx() * 2) {
                            statusBarPresent = true;
                        }
                        CharSequence wt = win.getTitle();
                        String title = wt == null ? ""
                                : wt.toString().toLowerCase(java.util.Locale.US);
                        boolean shadeTitle = title.contains("notification")
                                || title.contains("shade")
                                || title.contains("panel");
                        if (bounds.top <= 2 && (bounds.height() > screenH * 0.4f
                                || (shadeTitle
                                    && bounds.height() > barHeightPx() * 1.5f)))
                            shadeOpen = true;
                    } else if (win.getType()
                            == AccessibilityWindowInfo.TYPE_APPLICATION) {
                        if (win.getLayer() >= appLayer) {
                            appLayer = win.getLayer();
                            appBounds = new Rect(bounds);
                        }
                    }
                }
                // Fullscreen dilonggarkan: aplikasi video sering menyisakan
                // area navigation bar sehingga tinggi < 98% layar.
                boolean appFullscreen = appBounds != null
                        && appBounds.top <= statusBarHeightPx() * 0.5f
                        && appBounds.height() >= screenH * 0.90f
                        && appBounds.width() >= screenW * 0.95f;

                if (!ownOrLauncher && Prefs.autoHideLandscape(
                        BarAccessibilityService.this) && landscape) {
                    hide = true; reason = "sembunyi (mode mendatar)";
                }
                if (!ownOrLauncher && Prefs.autoHideFullscreen(
                        BarAccessibilityService.this)
                        && appFullscreen && !statusBarPresent) {
                    hide = true; reason = "sembunyi (layar penuh)";
                }
                if (!ownOrLauncher && Prefs.autoHideGame(
                        BarAccessibilityService.this) && isGame(fg)) {
                    hide = true; reason = "sembunyi (game" + (gameBasis.length()>0 ? ": "+gameBasis : "") + ")";
                }
                fsNow = appFullscreen && !statusBarPresent;
                gmNow = !ownOrLauncher && isGame(fg);
                if (!ownOrLauncher && Prefs.hideApps(
                        BarAccessibilityService.this).contains(fg)) {
                    hide = true; reason = "sembunyi (daftar pilihan)";
                }
                // Panel notifikasi terbuka: bar Stickery HARUS tampil
                // menggantikan bar bawaan, di aplikasi apa pun termasuk
                // game/layar penuh/daftar pilihan. Ini mengalahkan semua
                // aturan sembunyi di atas (lock screen tetap sembunyi,
                // dicek terpisah di updateVisibility).
                if (shadeOpen && Prefs.showInShade(
                        BarAccessibilityService.this)) {
                    hide = false;
                    reason = "tampil (panel notifikasi)";
                } else if (shadeOpen) {
                    hide = true;
                    reason = "sembunyi (panel notifikasi)";
                }
                if (!hide && ownOrLauncher)
                    reason = "tampil (launcher/aplikasi sendiri)";
                else if (!hide && fg.length() > 0)
                    reason = "tampil (bukan game terdeteksi)";
            } catch (Exception ignored) {
                hide = false;
                reason = "tampil (cek gagal)";
            }
            shadeOpenNow = shadeOpen;
            landscapeNow = landscape;
            keyboardOpenNow = keyboardOpen;
            fullscreenNow = fsNow;
            gameNow = gmNow;
            // Diagnostik untuk menu Atur + paket terakhir untuk tombol
            // cepat "Sembunyikan di aplikasi terakhir".
            String lastFg = Prefs.lastForeground(BarAccessibilityService.this);
            if (fg.length() > 0 && !fg.equals(getPackageName())
                    && !fg.contains("launcher") && !fg.contains("systemui"))
                lastFg = fg;
            try {
                Prefs.saveDiag(BarAccessibilityService.this, fg, reason, lastFg);
            } catch (Throwable ignored) { }
            try {
                if (hide != hiddenByContext) hiddenByContext = hide;
                updateVisibility();
            } catch (Throwable ignored) { }
        }
    };

    @Override
    public void onInterrupt() { }

    @Override
    public void onDestroy() {
        if (instance == this) instance = null;
        handler.removeCallbacks(contextCheck);
        handler.removeCallbacks(pollCheck);
        try { unregisterReceiver(receiver); } catch (Exception ignored) { }
        try {
            ConnectivityManager cm = (ConnectivityManager)
                    getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null && netCallback != null) cm.unregisterNetworkCallback(netCallback);
        } catch (Exception ignored) { }
        try {
            Prefs.sp(this).unregisterOnSharedPreferenceChangeListener(prefListener);
        } catch (Exception ignored) { }
        if (attached && wm != null && barView != null) {
            try { wm.removeView(barView); } catch (Exception ignored) { }
            attached = false;
        }
        hideCharging();
        if (islandAttached && wm != null && islandView != null) {
            try { wm.removeView(islandView); } catch (Exception ignored) { }
            islandAttached = false;
        }
        super.onDestroy();
    }

    /** Deteksi game berlapis. CATEGORY_GAME saja TIDAK cukup: banyak
     *  game (termasuk game portrait) tidak mengisi android:appCategory
     *  di manifest-nya, kategori Play Store tidak sama dengan itu.
     *  Lapisan: kategori/FLAG_IS_GAME, metadata engine, library native
     *  engine game (Unity/Unreal/Cocos/Godot) di folder native/APK,
     *  lalu heuristik nama paket. Tanpa nama game tertentu di kode. */
    private boolean isGame(String pkg) {
        Boolean cached = gameCache.get(pkg);
        if (cached != null) return cached.booleanValue();
        boolean game = false;
        String basis = "";
        try {
            ApplicationInfo info = getPackageManager()
                    .getApplicationInfo(pkg,
                            android.content.pm.PackageManager.GET_META_DATA);
            if (info.category == ApplicationInfo.CATEGORY_GAME
                    || (info.flags & ApplicationInfo.FLAG_IS_GAME) != 0) {
                game = true; basis = "kategori game";
            }
            if (!game && info.metaData != null) {
                for (String k : info.metaData.keySet()) {
                    String lk = k.toLowerCase(java.util.Locale.US);
                    if (lk.contains("unity") || lk.contains("gms.games")
                            || lk.contains("games")) {
                        game = true; basis = "metadata engine"; break;
                    }
                }
            }
            if (!game) {
                String lib = nativeGameLib(info);
                if (lib.length() > 0) { game = true; basis = lib; }
            }
        } catch (Exception e) {
            // Paket tidak terlihat (visibilitas Android 11+) / error:
            // JANGAN cache false selamanya, coba lagi cek berikutnya.
            // Heuristik nama paket tetap jalan di bawah.
            if (packageLooksGame(pkg)) { gameBasis = "nama aplikasi"; return true; }
            return false;
        }
        if (!game && packageLooksGame(pkg)) {
            game = true; basis = "nama aplikasi";
        }
        gameBasis = basis;
        gameCache.put(pkg, Boolean.valueOf(game));
        return game;
    }

    private boolean packageLooksGame(String pkg) {
        String p = pkg.toLowerCase(java.util.Locale.US);
        return p.contains(".game") || p.contains("games.")
                || p.contains("tcg") || p.contains(".rpg")
                || p.contains("moba") || p.contains(".unity");
    }

    /** Library native khas engine game, dari folder native terpasang
     *  atau daftar isi APK (split APK: sourceDir + splitSourceDirs). */
    private String nativeGameLib(ApplicationInfo info) {
        String[] markers = {"libunity", "libil2cpp", "libue4",
                "libcocos", "libgodot", "libgame"};
        try {
            if (info.nativeLibraryDir != null) {
                java.io.File[] files =
                        new java.io.File(info.nativeLibraryDir).listFiles();
                if (files != null) for (java.io.File f : files) {
                    String n = f.getName().toLowerCase(java.util.Locale.US);
                    for (String m : markers)
                        if (n.startsWith(m)) return "mesin game";
                }
            }
        } catch (Exception ignored) { }
        java.util.List<String> apks = new java.util.ArrayList<String>();
        if (info.sourceDir != null) apks.add(info.sourceDir);
        if (info.splitSourceDirs != null)
            for (String d : info.splitSourceDirs) apks.add(d);
        for (String apk : apks) {
            java.util.zip.ZipFile zf = null;
            try {
                zf = new java.util.zip.ZipFile(apk);
                java.util.Enumeration<? extends java.util.zip.ZipEntry> en =
                        zf.entries();
                int scanned = 0;
                while (en.hasMoreElements() && scanned++ < 4000) {
                    String n = en.nextElement().getName()
                            .toLowerCase(java.util.Locale.US);
                    if (!n.startsWith("lib/")) continue;
                    for (String m : markers)
                        if (n.contains("/" + m))
                            return "mesin game";
                }
            } catch (Exception ignored) {
            } finally {
                if (zf != null) try { zf.close(); } catch (Exception ignored) { }
            }
        }
        return "";
    }

    /** Gambar ulang bar (dipanggil listener notifikasi saat ikon berubah). */
    public static void refreshBar() {
        final BarAccessibilityService svc = instance;
        if (svc == null) return;
        svc.handler.post(new Runnable() {
            @Override public void run() {
                if (svc.barView != null) svc.barView.refresh();
            }
        });
    }

    /** Apakah service ini sudah diaktifkan pengguna di Pengaturan Aksesibilitas. */
    public static boolean isEnabled(Context c) {
        try {
            String enabled = android.provider.Settings.Secure.getString(
                    c.getContentResolver(),
                    android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if (enabled == null) return false;
            String flat = c.getPackageName() + "/" + BarAccessibilityService.class.getName();
            String flatShort = c.getPackageName() + "/.BarAccessibilityService";
            return enabled.contains(flat) || enabled.contains(flatShort);
        } catch (Exception e) {
            return false;
        }
    }
}
