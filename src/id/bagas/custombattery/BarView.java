package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.LinearGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.format.DateFormat;
import android.view.View;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Bar-penuh yang digambar ulang oleh kita: latar tema opak, jam kiri,
 * Wi-Fi + sinyal, dan ikon terpadu karakter+baterai di kanan.
 * Dipakai di jendela Accessibility overlay dan preview di dalam app.
 */
public class BarView extends View {

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final CharacterRenderer renderer = new CharacterRenderer();
    private Battery battery = new Battery();
    private Bitmap customBitmap;
    private String customKey = "";
    private boolean bigPreview = false;
    /** Kartu preset: gambar bar dengan nilai preset tanpa menerapkannya. */
    private Presets.Preset presetPreview = null;

    public void setPresetPreview(Presets.Preset preset) {
        presetPreview = preset;
        battery = Battery.current(getContext());
        String key = Prefs.selection(getContext());
        if (!key.equals(customKey)) {
            customKey = key;
            customBitmap = Stickers.selectedBitmap(getContext());
        }
        invalidate();
    }

    static Typeface clockTypeface(Context c, int style) {
        switch (style) {
            case 0: return Fonts.medium(c);
            case 2: return Fonts.bold(c);
            case 3: return Fonts.extrabold(c);
            default: return Fonts.semibold(c);
        }
    }
    private boolean animRunning = false;
    private final Runnable animFrame = new Runnable() {
        @Override public void run() {
            if (!animRunning) return;
            invalidate();
            postDelayed(this, 50);
        }
    };

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnim();
    }
    @Override protected void onDetachedFromWindow() {
        animRunning = false;
        removeCallbacks(animFrame);
        super.onDetachedFromWindow();
    }
    @Override protected void onVisibilityChanged(View changed, int visibility) {
        super.onVisibilityChanged(changed, visibility);
        if (visibility == VISIBLE) startAnim();
        else { animRunning = false; removeCallbacks(animFrame); }
    }
    private void startAnim() {
        // Karakter bergerak mati = diam total: hentikan loop frame juga.
        if (!Prefs.livingChar(getContext())) {
            animRunning = false; removeCallbacks(animFrame); return;
        }
        if (animRunning || presetPreview != null) return;
        animRunning = true;
        postDelayed(animFrame, 50);
    }
    /** Offset karakter hidup saat ini: [dy px, squash, sparkle?1:0]. */
    private float[] living(float h) {
        if (!Prefs.livingChar(getContext())) return new float[]{0f, 1f, 0f};
        long t = android.os.SystemClock.uptimeMillis();
        double phase = t / 1000.0;
        float dy;
        if (battery.charging && battery.percent < 100) {
            // lompat gembira cepat
            dy = (float) -Math.abs(Math.sin(phase * Math.PI * 1.6)) * h * 0.07f;
        } else if (battery.percent >= 0 && battery.percent < 20
                && !battery.charging) {
            // terkulai pelan
            dy = h * 0.035f + (float) Math.sin(phase * Math.PI * 0.5) * h * 0.012f;
        } else {
            dy = (float) Math.sin(phase * Math.PI) * h * 0.028f;
        }
        // kedip halus tiap ~4 detik, 120ms, squash sangat tipis
        long cyc = t % 4000;
        float squash = (cyc < 120) ? 0.94f : 1f;
        float sparkle = (battery.percent >= 100) ? 1f : 0f;
        return new float[]{dy, squash, sparkle};
    }

    /** Panel pratinjau besar ala referensi toko stiker (Beranda). */
    public void setBigPreview(boolean b) { bigPreview = b; invalidate(); }

    public BarView(Context context) {
        super(context);
        battery = Battery.current(context);
        CharacterRenderer.pillTypeface = Fonts.semibold(context);
    }

    public void setBattery(Battery b) {
        battery = b;
        invalidate();
    }

    public void refresh() {
        battery = Battery.current(getContext());
        // muat ulang bitmap custom hanya bila pilihan berubah
        String key = Prefs.selection(getContext());
        if (!key.equals(customKey)) {
            customKey = key;
            customBitmap = Stickers.selectedBitmap(getContext());
        }
        invalidate();
        if (isAttachedToWindow()) startAnim();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
      try {
        Context c = getContext();
        Presets.Preset pp = presetPreview;
        Characters.Theme theme = Characters.theme(pp != null
                ? pp.previewTheme(c) : Prefs.effectiveTheme(c));
        float w = getWidth();
        float h = getHeight();
        CharacterRenderer.syncStyle(c);
        if (bigPreview) { drawBigPreview(canvas, c, theme, w, h); return; }

        int style = pp != null ? pp.styleMode : Prefs.styleMode(c);
        // latar per gaya preset: material = gradien pastel tonal,
        // pill bersih/klasik = warna tema polos.
        p.setStyle(Paint.Style.FILL);
        if (style == 2) {
            boolean dark = luminance(theme.bg) < 0.35f;
            p.setShader(new LinearGradient(0, 0, w, 0,
                    dark ? new int[]{0xFF5A3448, 0xFF6B4A2F, 0xFF2E5240}
                            : new int[]{0xFFFFD9E8, 0xFFFFF3CF, 0xFFCDEEDB},
                    null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
            p.setShader(null);
        } else {
            p.setColor(theme.bg);
            // opasitas hanya latar; ikon/teks/karakter tetap penuh
            p.setAlpha(Math.round((pp != null ? pp.opacity
                    : Prefs.barOpacity(c)) * 255f / 100f));
            canvas.drawRect(0, 0, w, h, p);
            p.setAlpha(255);
        }
        int fg = style == 2 && luminance(theme.bg) >= 0.35f ? 0xFF3A2A20
                : theme.fg;

        float marginLeft = dp(Prefs.marginLeft(c));
        float marginRight = dp(Prefs.marginRight(c));
        float offsetX = dp(Prefs.offsetX(c));
        float offsetY = dp(Prefs.offsetY(c));
        float scale = (pp != null ? pp.iconScale : Prefs.iconScale(c)) / 100f;

        // --- jam kiri ---
        boolean is24 = DateFormat.is24HourFormat(c);
        String clock = new SimpleDateFormat(is24 ? "HH:mm" : "h:mm", Locale.getDefault())
                .format(new Date());
        float clockW;
            p.setColor(fg);
            p.setTypeface(clockTypeface(c,
                    pp != null ? pp.clockStyle : Prefs.clockStyle(c)));
            p.setTextAlign(Paint.Align.LEFT);
            p.setLetterSpacing(0f);
            // Ukuran jam efektif pilihan pengguna (dp @bar 28dp,
            // default 12 v4.7); proporsional terhadap tinggi bar.
            p.setTextSize(h * Prefs.clockSize(c) / 28f);
            float baseline = h / 2f - (p.descent() + p.ascent()) / 2f;
            canvas.drawText(clock, marginLeft, baseline, p);
            clockW = p.measureText(clock);
            p.setTypeface(Typeface.DEFAULT);
        float leftEnd = marginLeft + clockW;
        // Lebar ikon notifikasi DIPESAN dulu (unit/wifi/sinyal tidak
        // boleh menimpanya); ikonnya sendiri digambar TERAKHIR di atas.
        float notifSize = h * Prefs.notifIconSize(c) / 28f; // default 10dp (v4.7)
        float notifX = leftEnd + dp(10);
        if (Prefs.showNotifIcons(c))
            leftEnd = notifX + notifIconsWidth(notifSize);

        // --- ikon terpadu kanan: lebar diukur dari segmennya ---
        // Ruang Wi-Fi + sinyal + jarak dipesan dulu dari lebar bar,
        // jadi unit (termasuk persen Pill Bersih) tidak pernah keluar
        // bar atau tertutup ikon; tepi kanan di-clamp di dalam bar
        // walau offset kalibrasi digeser ke kanan.
        float gap = dp(pp != null ? pp.iconGap : Prefs.iconGap(c));
        float iconH = h * Prefs.wifiIconSize(c) / 28f; // default 10dp (v4.7)
        float signalW = CharacterRenderer.signalIconWidth(iconH);
        float wifiW = CharacterRenderer.wifiIconWidth(iconH);
        float unitH = h * scale; // default 84% semua preset, tidak menjulang
        if (pp != null) {
            CharacterRenderer.pillRadiusFactor = pp.pillRadius / 100f;
            CharacterRenderer.gradientMode = pp.pillGradient;
            CharacterRenderer.styleMode = pp.styleMode;
        }
        float desiredW = renderer.measureUnitWidth(unitH,
                battery.percent, battery.charging);
        float maxUnitW = w - marginRight - leftEnd - dp(8)
                - gap * 2f - signalW - wifiW;
        float unitW = Math.min(desiredW, Math.max(dp(48), maxUnitW));
        float unitX = w - marginRight - unitW + offsetX;
        unitX = Math.min(unitX, w - dp(2) - unitW);
        unitX = Math.max(unitX, 0f);
        float unitY = (h - unitH) / 2f + offsetY;
        boolean custom = Prefs.isCustom(c) && customBitmap != null;
        Bitmap bmp = custom ? customBitmap
                : CharAssets.load(c, Characters.byId(c, Prefs.builtinId(c)).asset);
        float[] lv = pp != null ? new float[]{0f, 1f, 0f} : living(unitH);
        renderer.drawUnit(canvas, unitX, unitY, unitW, unitH, bmp, custom,
                battery.percent, battery.charging, theme, 0,
                lv[0], lv[1], lv[2] > 0);
        if (pp != null) CharacterRenderer.syncStyle(c);

        // --- Wi-Fi + sinyal di kiri unit (ruangnya sudah dipesan) ---
        float iconCy = h / 2f;
        float signalRight = unitX - gap;
        NetStatus net = NetStatus.current(c);
        drawSignal(canvas, signalRight, iconCy, iconH, fg, net.cellLevel);
        drawWifi(canvas, signalRight - signalW - gap, iconCy, iconH, fg,
                net.wifiLevel);
        // Ikon notifikasi digambar paling akhir, di atas segalanya,
        // di ruang yang sudah dipesan sesudah jam.
        if (Prefs.showNotifIcons(c) && pp == null)
            drawNotifIcons(canvas, notifX, h / 2f, notifSize, fg, true);
      } catch (Throwable ignored) { }
    }


    private static float luminance(int color) {
        return (0.299f * Color.red(color) + 0.587f * Color.green(color)
                + 0.114f * Color.blue(color)) / 255f;
    }

    /** Panel hitam besar: jam/wifi/sinyal kiri atas, karakter BESAR meluk
     *  pill hijau kanan, footer nama+Aktif / persen+tema di dalam panel. */
    private void drawBigPreview(Canvas canvas, Context c, Characters.Theme theme,
                                float w, float h) {
        float r = dp(18);
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, w, h,
                0xFF1D2026, 0xFF0D0E11, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
        p.setShader(new LinearGradient(0, 0, 0, h * 0.55f,
                0x2EFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        canvas.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1));
        p.setColor(0x33FFFFFF);
        canvas.drawRoundRect(new RectF(dp(0.5f), dp(0.5f), w - dp(0.5f), h - dp(0.5f)),
                r, r, p);
        p.setStyle(Paint.Style.FILL);

        float pad = dp(18);
        boolean is24 = DateFormat.is24HourFormat(c);
        String clock = new SimpleDateFormat(is24 ? "HH:mm" : "h:mm", Locale.getDefault())
                .format(new Date());
        p.setColor(Color.WHITE);
        p.setTypeface(Fonts.semibold(c));
        p.setTextAlign(Paint.Align.LEFT);
        p.setTextSize(dp(14f * Prefs.clockSize(c) / 12f));
        canvas.drawText(clock, pad, pad + dp(15), p);
        float clockW = p.measureText(clock);
        p.setTypeface(Typeface.DEFAULT);
        NetStatus net = NetStatus.current(c);
        float iconH = dp(20);
        float iconCy = pad + dp(8);
        float wifiRight = pad + clockW + dp(12)
                + CharacterRenderer.wifiIconWidth(iconH);
        drawWifi(canvas, wifiRight, iconCy, iconH, Color.WHITE, net.wifiLevel);
        float signalRight = wifiRight + dp(9)
                + CharacterRenderer.signalIconWidth(iconH);
        drawSignal(canvas, signalRight, iconCy, iconH,
                Color.WHITE, net.cellLevel);
        if (Prefs.showNotifIcons(c))
            drawNotifIcons(canvas, signalRight + dp(12), iconCy, dp(20),
                    Color.WHITE, false);

        // unit besar kanan
        boolean custom = Prefs.isCustom(c) && customBitmap != null;
        Characters.CharDef def = Characters.byId(c, Prefs.builtinId(c));
        Bitmap bmp = custom ? customBitmap : CharAssets.load(c, def.asset);
        float unitH = h * 0.62f;
        float unitW = Math.min(w * 0.58f, unitH * 2.05f);
        float unitX = w - pad - unitW;
        float unitY = h * 0.03f;
        float[] lv = living(unitH);
        renderer.drawUnit(canvas, unitX, unitY, unitW, unitH, bmp, custom,
                battery.percent, battery.charging, theme, 0xFF35C759,
                lv[0], lv[1], lv[2] > 0);

        // baris tengah + footer di dalam panel, seperti referensi
        p.setColor(0xFFD8D8D8);
        p.setTypeface(Fonts.medium(c));
        p.setTextSize(dp(12));
        p.setTextAlign(Paint.Align.CENTER);
        canvas.drawText("Tampilan langsung di status bar perangkatmu",
                w / 2f, h - dp(38), p);
        p.setTextAlign(Paint.Align.LEFT);
        String name = custom ? "Stikerku" : def.name;
        boolean active = BarAccessibilityService.isEnabled(c) && Prefs.barEnabled(c);
        float fy = h - dp(16);
        p.setColor(Color.WHITE);
        p.setTypeface(Fonts.bold(c));
        p.setTextSize(dp(14));
        p.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(name, pad, fy, p);
        float nameW = p.measureText(name);
        p.setTypeface(Typeface.DEFAULT);
        p.setColor(active ? 0xFF35C759 : 0xFF9A9A9A);
        canvas.drawCircle(pad + nameW + dp(12), fy - dp(5), dp(4), p);
        p.setColor(0xFFD8D8D8);
        canvas.drawText(active ? "Aktif" : "Belum aktif", pad + nameW + dp(22), fy, p);
        String right = (battery.percent >= 0 ? battery.percent : 0) + "% \u2022 " + theme.name;
        p.setTextAlign(Paint.Align.RIGHT);
        canvas.drawText(right, w - pad, fy, p);
        p.setTextAlign(Paint.Align.LEFT);
    }

    private float notifIconsWidth(float size) {
        int n = NotifIcons.entries().size();
        if (n == 0) return 0f;
        float gap = size * 0.25f;
        float w = n * size + (n - 1) * gap;
        if (NotifIcons.total() > n) w += gap + size * 0.5f;
        return w;
    }

    /** Ikon notifikasi aktif sesudah jam, seperti status bar bawaan:
     *  maks 5 ikon, sisanya titik overflow. Hanya ikon, tanpa teks.
     *  Paint khusus: paint bersama bisa membawa alpha/shader/filter
     *  sisa dari gambar sebelumnya dan membuat ikon tak terlihat. */
    private float drawNotifIcons(Canvas canvas, float x, float cy, float size,
                                 int color, boolean recordDrawn) {
        java.util.List<NotifIcons.Entry> list = NotifIcons.entries();
        if (list.isEmpty()) {
            if (recordDrawn) NotifIcons.setDrawn(0);
            return x;
        }
        Paint np = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        np.setAlpha(255);
        float gap = size * 0.25f;
        int drawnCount = 0;
        for (NotifIcons.Entry e : list) {
            // Isi alpha ikon dipaskan ke kotak seragam, aspek utuh:
            // ikon ber-padding besar tidak tampak kecil, ikon
            // non-persegi tidak gepeng.
            Rect src = CharacterRenderer.contentRect(e.bitmap);
            float scale = Math.min(size / src.width(), size / src.height());
            float dw = src.width() * scale, dh = src.height() * scale;
            RectF dst = new RectF(x + (size - dw) / 2f, cy - dh / 2f,
                    x + (size + dw) / 2f, cy + dh / 2f);
            if (e.tint) {
                np.setColorFilter(new PorterDuffColorFilter(color,
                        PorterDuff.Mode.SRC_IN));
                canvas.drawBitmap(e.bitmap, src, dst, np);
                np.setColorFilter(null);
            } else {
                int save = canvas.save();
                Path clip = new Path();
                clip.addRoundRect(dst, size * 0.24f, size * 0.24f,
                        Path.Direction.CW);
                canvas.clipPath(clip);
                canvas.drawBitmap(e.bitmap, src, dst, np);
                canvas.restoreToCount(save);
            }
            drawnCount++;
            x += size + gap;
        }
        if (NotifIcons.total() > list.size()) {
            np.setStyle(Paint.Style.FILL);
            np.setColor(color);
            canvas.drawCircle(x - gap + size * 0.28f, cy, size * 0.14f, np);
            x += size * 0.5f;
        }
        if (recordDrawn) NotifIcons.setDrawn(drawnCount);
        return x;
    }

    /** level 0..4 bar terisi; -1 = tidak diketahui, semua bar redup. */
    private void drawSignal(Canvas canvas, float right, float cy, float h, int color,
                            int level) {
        renderer.drawSignalIcon(canvas, right, cy, h, color, level);
    }

    /** level -1 tidak tersambung (semua redup), 0..4 busur terisi bertingkat. */
    private void drawWifi(Canvas canvas, float right, float cy, float h, int color,
                          int level) {
        renderer.drawWifiIcon(canvas, right, cy, h, color, level);
    }

    /** Unit mini untuk sel grid / preview besar. */
    public static class UnitView extends View {
        private final CharacterRenderer renderer = new CharacterRenderer();
        private Characters.CharDef def;
        private Bitmap bitmap;
        private int percent = 70;
        private boolean charging = false;
        private int pillColor = 0;

        public UnitView(Context c) {
            super(c);
            CharacterRenderer.pillTypeface = Fonts.semibold(c);
        }

        public void setContent(Characters.CharDef def, Bitmap bitmap,
                               int percent, boolean charging) {
            this.def = def; this.bitmap = bitmap;
            this.percent = percent; this.charging = charging;
            invalidate();
        }

        public void setPillColor(int color) { pillColor = color; invalidate(); }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            Characters.Theme theme = Characters.theme(Prefs.effectiveTheme(getContext()));
            CharacterRenderer.syncStyle(getContext());
            float w = getWidth(), h = getHeight();
            float unitH = h * 0.96f;
            int savedStyle = CharacterRenderer.styleMode;
            CharacterRenderer.styleMode = 0; // tile selalu klasik
            float unitW = Math.min(w * 0.98f,
                    Math.max(unitH * 2.05f, renderer.measureUnitWidth(
                            unitH, percent, charging)));
            CharacterRenderer.styleMode = savedStyle;
            Bitmap bmp = bitmap != null ? bitmap
                    : (def != null ? CharAssets.load(getContext(), def.asset) : null);
            float ux = (w - unitW) / 2f, uy = (h - unitH) / 2f;
            renderer.drawUnit(canvas, ux, uy, unitW, unitH, bmp, bitmap != null,
                    percent, charging, theme, pillColor);
            // chip jam hitam kecil kiri bawah, seperti referensi
            boolean is24 = DateFormat.is24HourFormat(getContext());
            String clock = new SimpleDateFormat(is24 ? "HH:mm" : "h:mm",
                    Locale.getDefault()).format(new Date());
            Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
            tp.setTextSize(h * 0.20f);
            tp.setTypeface(Fonts.semibold(getContext()));
            float tw = tp.measureText(clock);
            float chipH = h * 0.30f;
            RectF chip = new RectF(ux + unitW * 0.02f, uy + unitH - chipH,
                    ux + unitW * 0.02f + tw + h * 0.22f, uy + unitH);
            tp.setShader(new LinearGradient(0, chip.top, 0, chip.bottom,
                    0xFF2A2E35, 0xFF14161A, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(chip, chipH / 2f, chipH / 2f, tp);
            tp.setShader(null);
            tp.setColor(Color.WHITE);
            tp.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(clock, chip.centerX(),
                    chip.centerY() - (tp.descent() + tp.ascent()) / 2f, tp);
        }
    }
}
