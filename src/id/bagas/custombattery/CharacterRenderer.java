package id.bagas.custombattery;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Path;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.Rect;
import android.graphics.RectF;
import java.util.WeakHashMap;

/**
 * IKON TERPADU karakter+baterai v2.3: karakter raster asli (chibi/3D/flat
 * atau stiker) menimpa tepi kiri pill baterai; fill + persen + bolt di
 * dalam pill. Ekspresi level disederhanakan untuk bitmap: tetes keringat
 * saat baterai rendah, "z" saat ngecas.
 */
public class CharacterRenderer {

    public enum Mood { HAPPY, NORMAL, TIRED, SLEEPING }

    public static Mood moodFor(int percent, boolean charging) {
        if (charging) return Mood.SLEEPING;
        if (percent >= 70) return Mood.HAPPY;
        if (percent >= 30) return Mood.NORMAL;
        return Mood.TIRED;
    }

    static final int INK = 0xFF2A2320;
    static final int BOLT = 0xFFFFC61A;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    /** Baloo 2 semibold untuk persen pill, diisi BarView/UnitView. */
    public static Typeface pillTypeface;
    /** Gaya pill dari preset/pengaturan: radius relatif + mode gradien. */
    public static float pillRadiusFactor = 0.38f;
    public static int gradientMode = 1; // 0 datar, 1 halus, 2 kuat
    /** Mode gaya bar (v3.3): 0 klasik (bawaan lama), 1 pill bersih,
     *  2 material pastel. Tiga preset, tiga struktur gambar berbeda. */
    public static int styleMode = 0;

    /** Samakan gaya pill global dengan pengaturan pengguna saat ini. */
    public static void syncStyle(android.content.Context c) {
        pillRadiusFactor = Prefs.pillRadius(c) / 100f;
        gradientMode = Prefs.pillGradient(c);
        styleMode = Prefs.styleMode(c);
    }
    /**
     * Lebar unit yang dibutuhkan gaya aktif pada tinggi h, dihitung dari
     * segmen terukur: karakter + persen "100%" (kasus terlebar) + petir
     * charging + pill + nub. Pemanggil (BarView/widget) memakai ini untuk
     * memesan ruang SEBELUM menggambar Wi-Fi/sinyal, jadi persen tidak
     * pernah keluar bar atau tertutup ikon.
     */
    public float measureUnitWidth(float h, int percent, boolean charging) {
        textPaint.setTypeface(pillTypeface != null ? pillTypeface
                : Typeface.DEFAULT_BOLD);
        if (styleMode == 1) {
            // Pill Bersih menyatu: karakter menimpa tepi kiri pill
            // ramping (overlap 42%), persen di dalam pill.
            float pillH = h * 0.48f;
            textPaint.setTextSize(pillH * 0.50f);
            float textW = textPaint.measureText("100%");
            float charD = h * 0.82f;
            float pillW = textW + (charging ? pillH * 0.62f : pillH * 0.20f)
                    + pillH * 1.05f;
            return charD * 0.58f + pillW + h * 0.09f + h * 0.04f;
        }
        // Klasik/Material: karakter | overlap 42% | pill(petir+"100%"+pad)
        float pillH = h * (styleMode == 2 ? 0.62f : 0.56f);
        textPaint.setTextSize(pillH * 0.50f);
        float textW = textPaint.measureText("100%");
        float charD = h * (styleMode == 2 ? 0.88f : 0.86f);
        float pillW = textW + (charging ? pillH * 0.58f : pillH * 0.24f)
                + pillH * 0.92f;
        return charD * 0.58f + pillW + h * 0.06f;
    }

    private void fitText(String label, float maxW) {
        float tw = textPaint.measureText(label);
        if (tw > maxW && tw > 0)
            textPaint.setTextSize(textPaint.getTextSize() * maxW / tw);
    }

    private final Paint bmpPaint = new Paint(Paint.ANTI_ALIAS_FLAG
            | Paint.FILTER_BITMAP_FLAG);

    public void drawUnit(Canvas canvas, float x, float y, float w, float h,
                         Bitmap bitmap, boolean masked,
                         int percent, boolean charging, Characters.Theme theme) {
        drawUnit(canvas, x, y, w, h, bitmap, masked, percent, charging, theme, 0);
    }

    public void drawUnit(Canvas canvas, float x, float y, float w, float h,
                         Bitmap bitmap, boolean masked,
                         int percent, boolean charging, Characters.Theme theme,
                         int pillOverride) {
        drawUnit(canvas, x, y, w, h, bitmap, masked, percent, charging,
                theme, pillOverride, 0f, 1f, false);
    }

    public void drawUnit(Canvas canvas, float x, float y, float w, float h,
                         Bitmap bitmap, boolean masked,
                         int percent, boolean charging, Characters.Theme theme,
                         int pillOverride, float charDy, float charSquash,
                         boolean sparkle) {
        if (styleMode != 0 && pillOverride == 0) {
            drawStyledUnit(canvas, x, y, w, h, bitmap, masked, percent,
                    charging, theme, charDy, charSquash, sparkle);
            return;
        }
        Mood mood = moodFor(percent, charging);
        // Ukuran karakter pra-preset dipulihkan (regresi layout terukur:
        // cap w*0,42 mengecilkan karakter, wajah terpisah dari pill).
        // Overlap 42% lebar karakter di atas tepi kiri pill.
        float charD = h * 0.86f;
        float pillLeft = x + charD * 0.58f;
        float pillRight = x + w - h * 0.06f;
        float pillTop = y + h * 0.22f;
        float pillBottom = y + h * 0.78f;
        float pillH = pillBottom - pillTop;
        float radius = pillH * Math.max(0.04f, Math.min(0.5f, pillRadiusFactor));
        float inkW = Math.max(1.2f, h * 0.032f);
        float pct = Math.max(0, Math.min(100, percent)) / 100f;
        String label = (percent >= 0 ? percent : 0) + "%";

        // nub baterai di kanan
        p.setStyle(Paint.Style.FILL);
        int nubBase = pillOverride != 0 ? pillOverride : theme.pill;
        p.setShader(new LinearGradient(0, y + h * 0.40f, 0, y + h * 0.64f,
                lighten(nubBase, 0.16f), darken(nubBase, 0.10f),
                Shader.TileMode.CLAMP));
        float nubW = h * 0.09f;
        RectF nub = new RectF(pillRight - nubW * 0.5f, y + h * 0.40f,
                pillRight + nubW * 0.7f, y + h * 0.64f);
        canvas.drawRoundRect(nub, nubW * 0.45f, nubW * 0.45f, p);
        p.setShader(null);
        strokeRoundRect(canvas, nub, nubW * 0.45f, inkW);

        float gUp = gradientMode == 0 ? 0f : gradientMode == 2 ? 0.32f : 0.16f;
        float gDown = gradientMode == 0 ? 0f : gradientMode == 2 ? 0.20f : 0.10f;
        RectF pill = new RectF(pillLeft, pillTop, pillRight, pillBottom);
        int pillBase = pillOverride != 0 ? pillOverride : theme.pill;
        p.setShader(new LinearGradient(0, pillTop, 0, pillBottom,
                lighten(pillBase, gUp), darken(pillBase, gDown),
                Shader.TileMode.CLAMP));
        canvas.drawRoundRect(pill, radius, radius, p);
        p.setShader(null);
        if (pct > 0) {
            canvas.save();
            Path clip = new Path();
            clip.addRoundRect(pill, radius, radius, Path.Direction.CW);
            canvas.clipPath(clip);
            int fillBase = pillOverride != 0 ? pillOverride
                    : percent < 20 && !charging ? 0xFFE5484D : theme.fill;
            float fillRight = pillLeft + (pillRight - pillLeft)
                    * Math.max(pct, 0.14f);
            p.setShader(new LinearGradient(0, pillTop, 0, pillBottom,
                    lighten(fillBase, gradientMode == 0 ? 0f
                            : gradientMode == 2 ? 0.38f : 0.22f),
                    darken(fillBase, gradientMode == 0 ? 0f
                            : gradientMode == 2 ? 0.22f : 0.12f),
                    Shader.TileMode.CLAMP));
            canvas.drawRect(pillLeft, pillTop, fillRight, pillBottom, p);
            p.setShader(new LinearGradient(0, pillTop, 0,
                    pillTop + pillH * 0.52f,
                    gradientMode == 0 ? 0x00FFFFFF : 0x59FFFFFF, 0x00FFFFFF,
                    Shader.TileMode.CLAMP));
            canvas.drawRect(pillLeft, pillTop, fillRight,
                    pillTop + pillH * 0.52f, p);
            p.setShader(null);
            canvas.restore();
        }
        strokeRoundRect(canvas, pill, radius, inkW);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(0.8f, inkW * 0.55f));
        p.setColor(0x66FFFFFF);
        RectF inner = new RectF(pill.left + inkW, pill.top + inkW,
                pill.right - inkW, pill.bottom - inkW);
        canvas.drawRoundRect(inner, radius, radius, p);
        p.setStyle(Paint.Style.FILL);

        textPaint.setColor(pillOverride != 0 ? Color.WHITE : theme.fillText);
        textPaint.setTypeface(pillTypeface != null ? pillTypeface
                : Typeface.DEFAULT_BOLD);
        textPaint.setTextSize(pillH * 0.50f);
        float textRight = pillRight - pillH * 0.16f;
        float room = textRight - pillLeft - pillH * 0.85f
                - (charging ? pillH * 0.52f : 0f);
        fitText(label, Math.max(room, pillH * 0.45f));
        float baseline = (pillTop + pillBottom) / 2f
                - (textPaint.descent() + textPaint.ascent()) / 2f;

        float headCx = x + charD / 2f;
        float headCy = y + h * 0.50f + charDy;
        float headR = charD / 2f;
        drawCharacter(canvas, bitmap, masked, headCx, headCy, headR, charSquash);
        if (sparkle) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFD60A);
            drawSparkle(canvas, headCx + headR * 1.05f, headCy - headR * 0.95f, h * 0.11f);
            drawSparkle(canvas, headCx - headR * 1.02f, headCy - headR * 0.55f, h * 0.08f);
            drawSparkle(canvas, pillRight - h * 0.02f, pillTop - h * 0.10f, h * 0.09f);
        }
        textPaint.setTextAlign(Paint.Align.RIGHT);
        textPaint.setShadowLayer(h * 0.025f, 0, h * 0.012f, Color.argb(80, 0, 0, 0));
        canvas.drawText(label, textRight, baseline, textPaint);
        textPaint.clearShadowLayer();
        if (charging) {
            float boltCx = textRight - textPaint.measureText(label)
                    - pillH * 0.28f;
            drawBolt(canvas, boltCx, (pillTop + pillBottom) / 2f,
                    pillH * 0.33f, BOLT, INK);
        }
        drawMood(canvas, mood, theme, headCx, headCy, headR, h);
    }

    private void drawCharacter(Canvas canvas, Bitmap bitmap, boolean masked,
                               float headCx, float headCy, float headR,
                               float charSquash) {
        if (bitmap == null) return;
        canvas.save();
        canvas.scale(1f, charSquash, headCx, headCy + headR);
        if (masked) drawCustomSticker(canvas, bitmap, headCx, headCy, headR * 0.92f);
        else {
            // Normalisasi optik: isi alpha bitmap (bukan kanvasnya)
            // diskalakan pas kotak karakter, aspek utuh (tidak gepeng).
            // Aset dengan padding besar tidak lagi tampak lebih kecil
            // dari karakter lain. Bbox di-cache per bitmap.
            Rect src = contentRect(bitmap);
            float scale = Math.min(headR * 2f / src.width(),
                    headR * 2f / src.height());
            float dw = src.width() * scale, dh = src.height() * scale;
            RectF dst = new RectF(headCx - dw / 2f, headCy - dh / 2f,
                    headCx + dw / 2f, headCy + dh / 2f);
            canvas.drawBitmap(bitmap, src, dst, bmpPaint);
        }
        canvas.restore();
    }

    private static final WeakHashMap<Bitmap, Rect> CONTENT_CACHE =
            new WeakHashMap<Bitmap, Rect>();

    /** Kotak isi alpha>10 bitmap, dipindai langkah 4 lalu di-cache. */
    static Rect contentRect(Bitmap b) {
        Rect cached = CONTENT_CACHE.get(b);
        if (cached != null) return cached;
        int w = b.getWidth(), h = b.getHeight();
        int minX = w, minY = h, maxX = -1, maxY = -1;
        try {
            int[] px = new int[w * h];
            b.getPixels(px, 0, w, 0, 0, w, h);
            for (int y = 0; y < h; y += 4)
                for (int x = 0; x < w; x += 4)
                    if ((px[y * w + x] >>> 24) > 10) {
                        if (x < minX) minX = x;
                        if (x > maxX) maxX = x;
                        if (y < minY) minY = y;
                        if (y > maxY) maxY = y;
                    }
        } catch (Throwable ignored) { }
        Rect r = maxX < 0 ? new Rect(0, 0, w, h)
                : new Rect(Math.max(0, minX - 4), Math.max(0, minY - 4),
                        Math.min(w, maxX + 5), Math.min(h, maxY + 5));
        CONTENT_CACHE.put(b, r);
        return r;
    }

    private void drawMood(Canvas canvas, Mood mood, Characters.Theme theme,
                          float headCx, float headCy, float headR, float h) {
        if (mood == Mood.SLEEPING) {
            textPaint.setColor(theme.fg);
            textPaint.setTextSize(h * 0.28f);
            textPaint.setTextAlign(Paint.Align.LEFT);
            textPaint.setTypeface(pillTypeface != null ? pillTypeface
                    : Typeface.DEFAULT_BOLD);
            canvas.drawText("z", headCx + headR * 0.82f,
                    headCy - headR * 0.78f, textPaint);
        } else if (mood == Mood.TIRED) {
            float sx = headCx + headR * 0.88f, sy = headCy - headR * 0.55f;
            float sr = h * 0.09f;
            Path drop = new Path();
            drop.moveTo(sx, sy - sr * 1.5f);
            drop.quadTo(sx + sr, sy - sr * 0.2f, sx + sr * 0.8f, sy + sr * 0.5f);
            drop.quadTo(sx, sy + sr * 1.1f, sx - sr * 0.8f, sy + sr * 0.5f);
            drop.quadTo(sx - sr, sy - sr * 0.2f, sx, sy - sr * 1.5f);
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFF7EC8F2);
            canvas.drawPath(drop, p);
        }
    }

    // ================= gaya preset =================
    private void drawStyledUnit(Canvas canvas, float x, float y, float w, float h,
                                Bitmap bitmap, boolean masked, int percent,
                                boolean charging, Characters.Theme theme,
                                float charDy, float charSquash, boolean sparkle) {
        Mood mood = moodFor(percent, charging);
        float pct = Math.max(0, Math.min(100, percent)) / 100f;
        String label = (percent >= 0 ? percent : 0) + "%";
        float headCx, headCy = y + h * 0.50f + charDy, headR;
        float boltX, boltY, boltHalf;
        String matLabel = null;
        float matTextX = 0, matTextY = 0, matTextSize = 0;

        if (styleMode == 1) {
            // Pill Bersih menyatu: overlap 42%, persen di dalam pill
            float charD = h * 0.82f;
            headR = charD / 2f;
            headCx = x + headR;
            float pillLeft = x + charD * 0.58f;
            float nubW = h * 0.09f;
            float pillRight = x + w - nubW - h * 0.02f;
            float pillTop = y + h * 0.26f, pillBottom = y + h * 0.74f;
            float pillH = pillBottom - pillTop, radius = pillH / 2f;
            p.setStyle(Paint.Style.FILL);
            p.setColor(Color.argb(110, Color.red(theme.fg),
                    Color.green(theme.fg), Color.blue(theme.fg)));
            canvas.drawRoundRect(new RectF(pillRight - nubW * 0.35f,
                    y + h * 0.42f, pillRight + nubW, y + h * 0.58f),
                    nubW * 0.5f, nubW * 0.5f, p);
            RectF pill = new RectF(pillLeft, pillTop, pillRight, pillBottom);
            p.setColor(Color.argb(46, Color.red(theme.fg),
                    Color.green(theme.fg), Color.blue(theme.fg)));
            canvas.drawRoundRect(pill, radius, radius, p);
            if (pct > 0) {
                int fill = percent < 20 && !charging ? 0xFFE5484D
                        : charging ? 0xFF30D158 : theme.fill;
                float fillRight = pillLeft + (pillRight - pillLeft)
                        * Math.max(pct, 0.16f);
                canvas.save();
                Path clip = new Path();
                clip.addRoundRect(pill, radius, radius, Path.Direction.CW);
                canvas.clipPath(clip);
                p.setColor(fill);
                canvas.drawRoundRect(new RectF(pillLeft, pillTop,
                        fillRight, pillBottom), radius, radius, p);
                canvas.restore();
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, h * 0.022f));
            p.setColor(Color.argb(70, Color.red(theme.fg),
                    Color.green(theme.fg), Color.blue(theme.fg)));
            canvas.drawRoundRect(pill, radius, radius, p);
            p.setStyle(Paint.Style.FILL);
            textPaint.setTypeface(pillTypeface != null ? pillTypeface
                    : Typeface.DEFAULT_BOLD);
            textPaint.setTextSize(pillH * 0.50f);
            float textRight = pillRight - pillH * 0.22f;
            float room = textRight - pillLeft - pillH * 0.85f
                    - (charging ? pillH * 0.55f : 0f);
            fitText(label, Math.max(room, pillH * 0.55f));
            matLabel = label; matTextX = textRight;
            matTextY = (pillTop + pillBottom) / 2f
                    - (textPaint.descent() + textPaint.ascent()) / 2f;
            matTextSize = textPaint.getTextSize();
            boltX = textRight - textPaint.measureText(label) - pillH * 0.30f;
            boltY = (pillTop + pillBottom) / 2f; boltHalf = pillH * 0.33f;
        } else {
            // Material Pastel menyatu: overlap 42%, kapsul gemuk
            float charD = h * 0.88f;
            headR = charD / 2f; headCx = x + headR;
            float pillLeft = x + charD * 0.58f, pillRight = x + w - h * 0.04f;
            float pillTop = y + h * 0.19f, pillBottom = y + h * 0.81f;
            float pillH = pillBottom - pillTop, radius = pillH / 2f;
            RectF pill = new RectF(pillLeft, pillTop, pillRight, pillBottom);
            p.setStyle(Paint.Style.FILL);
            p.setShadowLayer(h * 0.06f, 0, h * 0.03f, Color.argb(70, 90, 40, 60));
            p.setShader(new LinearGradient(pillLeft, pillTop, pillRight, pillBottom,
                    0xFFFFC7DD, 0xFFFFE3B3, Shader.TileMode.CLAMP));
            canvas.drawRoundRect(pill, radius, radius, p);
            p.clearShadowLayer();
            p.setShader(null);
            if (pct > 0) {
                float fillRight = pillLeft + (pillRight - pillLeft)
                        * Math.max(pct, 0.20f);
                canvas.save();
                Path clip = new Path();
                clip.addRoundRect(pill, radius, radius, Path.Direction.CW);
                canvas.clipPath(clip);
                int fill = percent < 20 && !charging ? 0xFFFF6B81 : 0xFFFF8FAB;
                p.setShader(new LinearGradient(pillLeft, pillTop, fillRight, pillBottom,
                        lighten(fill, 0.25f), darken(fill, 0.08f),
                        Shader.TileMode.CLAMP));
                canvas.drawRoundRect(new RectF(pillLeft, pillTop,
                        fillRight, pillBottom), radius, radius, p);
                p.setShader(new LinearGradient(0, pillTop, 0,
                        pillTop + pillH * 0.5f, 0x66FFFFFF, 0x00FFFFFF,
                        Shader.TileMode.CLAMP));
                canvas.drawRect(pillLeft, pillTop, fillRight,
                        pillTop + pillH * 0.5f, p);
                p.setShader(null);
                canvas.restore();
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1.6f, h * 0.045f));
            p.setColor(Color.WHITE);
            canvas.drawRoundRect(pill, radius, radius, p);
            p.setStyle(Paint.Style.FILL);
            textPaint.setTypeface(pillTypeface != null ? pillTypeface
                    : Typeface.DEFAULT_BOLD);
            textPaint.setTextSize(pillH * 0.50f);
            float matTextRight = pillRight - pillH * 0.18f;
            float matRoom = matTextRight - pillLeft - pillH * 0.85f
                    - (charging ? pillH * 0.52f : 0f);
            fitText(label, Math.max(matRoom, pillH * 0.45f));
            matLabel = label; matTextX = matTextRight;
            matTextY = (pillTop + pillBottom) / 2f
                    - (textPaint.descent() + textPaint.ascent()) / 2f;
            matTextSize = textPaint.getTextSize();
            boltX = matTextRight - textPaint.measureText(label) - pillH * 0.28f;
            boltY = (pillTop + pillBottom) / 2f; boltHalf = pillH * 0.33f;
        }

        drawCharacter(canvas, bitmap, masked, headCx, headCy, headR, charSquash);
        if (sparkle && styleMode == 2) {
            p.setStyle(Paint.Style.FILL);
            p.setColor(0xFFFFD60A);
            drawSparkle(canvas, headCx + headR * 1.02f, headCy - headR * 0.92f, h * 0.11f);
            drawSparkle(canvas, headCx - headR * 0.98f, headCy - headR * 0.5f, h * 0.08f);
        }
        if (matLabel != null) {
            textPaint.setColor(styleMode == 1 ? Color.WHITE : 0xFF5A2438);
            textPaint.setTextAlign(Paint.Align.RIGHT);
            textPaint.setTextSize(matTextSize);
            canvas.drawText(matLabel, matTextX, matTextY, textPaint);
        }
        if (charging) drawBolt(canvas, boltX, boltY, boltHalf, BOLT, INK);
        if (styleMode != 1) drawMood(canvas, mood, theme, headCx, headCy, headR, h);
    }

    public void drawBolt(Canvas canvas, float cx, float cy, float half,
                         int fill, int outline) {
        Path bolt = new Path();
        bolt.moveTo(cx + half * 0.34f, cy - half);
        bolt.lineTo(cx - half * 0.52f, cy + half * 0.26f);
        bolt.lineTo(cx - half * 0.05f, cy + half * 0.26f);
        bolt.lineTo(cx - half * 0.34f, cy + half);
        bolt.lineTo(cx + half * 0.52f, cy - half * 0.26f);
        bolt.lineTo(cx + half * 0.05f, cy - half * 0.26f);
        bolt.close();
        p.setStyle(Paint.Style.FILL);
        p.setColor(fill);
        canvas.drawPath(bolt, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(0.9f, half * 0.14f));
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setColor(outline);
        canvas.drawPath(bolt, p);
        p.setStyle(Paint.Style.FILL);
    }

    /** Bintang empat sudut kecil (penuh / charging). */
    public void drawSparkle(Canvas canvas, float cx, float cy, float r) {
        Path star = new Path();
        star.moveTo(cx, cy - r);
        star.quadTo(cx, cy, cx + r, cy);
        star.quadTo(cx, cy, cx, cy + r);
        star.quadTo(cx, cy, cx - r, cy);
        star.quadTo(cx, cy, cx, cy - r);
        canvas.drawPath(star, p);
    }

    /** Stiker impor transparan: digambar apa adanya seperti karakter
     *  bawaan (isi alpha dipaskan kotak, aspek utuh). TIDAK ada kotak/
     *  squircle putih di belakangnya (regresi v4.9: alpha tertutup). */
    private void drawCustomSticker(Canvas canvas, Bitmap bmp, float cx, float cy, float r) {
        Rect src = contentRect(bmp);
        float scale = Math.min(r * 2f / src.width(), r * 2f / src.height());
        float dw = src.width() * scale, dh = src.height() * scale;
        RectF dst = new RectF(cx - dw / 2f, cy - dh / 2f,
                cx + dw / 2f, cy + dh / 2f);
        canvas.drawBitmap(bmp, src, dst, bmpPaint);
    }

    private void strokeRoundRect(Canvas canvas, RectF rect, float radius, float inkW) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(inkW);
        p.setColor(INK);
        canvas.drawRoundRect(rect, radius, radius, p);
        p.setStyle(Paint.Style.FILL);
    }

    // ---------- ikon sistem: sinyal & Wi-Fi (geometri ala status bar stok) ----------
    // Kotak optik bersama: kedua ikon tepat dari cy-0,36h sampai
    // cy+0,36h (tinggi visual sama 0,72h, tengah sama di cy,
    // alas sama). Sebelumnya Wi-Fi lebih pendek dan bergeser
    // vertikal dari sinyal sehingga terlihat tidak sejajar.
    private static final float ICON_OPTICAL_HALF = 0.36f;

    /** 4 bar naik: bar tertinggi menyentuh tepi atas kotak optik,
     *  alas semua bar di tepi bawahnya. */
    public void drawSignalIcon(Canvas canvas, float right, float cy, float h,
                               int color, int level) {
        float barW = h * 0.13f;
        float gap = h * 0.087f;
        float base = cy + h * ICON_OPTICAL_HALF;
        float left = right - signalIconWidth(h);
        p.setStyle(Paint.Style.FILL);
        p.setColor(color);
        float[] heights = {0.28f, 0.42f, 0.57f, 0.72f};
        for (int i = 0; i < 4; i++) {
            p.setAlpha(level < 0 ? 90 : (i < level ? 255 : 89));
            float bh = h * heights[i];
            float x = left + i * (barW + gap);
            float r = barW * 0.38f;
            canvas.drawRoundRect(new RectF(x, base - bh, x + barW, base), r, r, p);
            canvas.drawRect(x, base - r, x + barW, base, p);
        }
        p.setAlpha(255);
    }

    public static float signalIconWidth(float h) { return h * 0.78f; }

    /** 3 busur konsentris + titik di kotak optik yang sama dengan
     *  sinyal: tepi luar busur teratas (termasuk ketebalan garis)
     *  menyentuh cy-0,36h dan tepi bawah titik menyentuh alas
     *  cy+0,36h, jadi tinggi, tengah, dan alasnya sejajar sinyal. */
    public void drawWifiIcon(Canvas canvas, float right, float cy, float h,
                             int color, int level) {
        float cx = right - wifiIconWidth(h) / 2f;
        float stroke = h * 0.11f;
        float dotR = h * 0.075f;
        float dotY = cy + h * ICON_OPTICAL_HALF - dotR;
        float outerR = h * (2f * ICON_OPTICAL_HALF) - dotR - stroke / 2f;
        p.setColor(color);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(stroke);
        p.setStrokeCap(Paint.Cap.ROUND);
        float[] radii = {outerR * 0.43f, outerR * 0.715f, outerR};
        for (int i = 0; i < 3; i++) {
            p.setAlpha(level < 0 ? 90 : (level > i ? 255 : 89));
            float r = radii[i];
            canvas.drawArc(new RectF(cx - r, dotY - r, cx + r, dotY + r),
                    225, 90, false, p);
        }
        p.setStyle(Paint.Style.FILL);
        p.setAlpha(level < 0 ? 90 : 255);
        canvas.drawCircle(cx, dotY, dotR, p);
        p.setAlpha(255);
    }

    public static float wifiIconWidth(float h) { return h * 0.92f; }

    static int lighten(int color, float f) {
        return Color.rgb(
                Math.round(Color.red(color) + (255 - Color.red(color)) * f),
                Math.round(Color.green(color) + (255 - Color.green(color)) * f),
                Math.round(Color.blue(color) + (255 - Color.blue(color)) * f));
    }

    static int darken(int color, float f) {
        return Color.rgb(
                Math.round(Color.red(color) * (1f - f)),
                Math.round(Color.green(color) * (1f - f)),
                Math.round(Color.blue(color) * (1f - f)));
    }
}
