package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Dynamic island: pil hitam di sekitar kamera depan berisi karakter +
 * persen baterai. Mengembang sesaat saat notifikasi masuk (ikon + nama
 * aplikasi saja) atau charger dicolok, lalu menyusut lagi. Sentuhan
 * tembus (tidak menghalangi aplikasi di bawahnya).
 */
public class IslandView extends View {

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Battery battery = new Battery();
    private Bitmap expandIcon;
    private String expandText = "";
    private boolean expanded = false;

    public IslandView(Context c) { super(c); }

    public void setBattery(Battery b) { battery = b; invalidate(); }

    public void expand(Bitmap icon, String text) {
        expandIcon = icon;
        expandText = text == null ? "" : text;
        expanded = true;
        invalidate();
    }

    public void collapse() {
        expanded = false;
        expandIcon = null;
        expandText = "";
        invalidate();
    }

    public boolean isExpanded() { return expanded; }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        Context c = getContext();
        float w = getWidth(), h = getHeight();
        float r = h / 2f;
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, h,
                0xFF26282E, 0xFF0B0B0D, Shader.TileMode.CLAMP));
        p.setShadowLayer(dp(6), 0, dp(2), Color.argb(90, 0, 0, 0));
        canvas.drawRoundRect(new RectF(0, 0, w, h), r, r, p);
        p.clearShadowLayer();
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(1));
        p.setColor(0x33FFFFFF);
        canvas.drawRoundRect(new RectF(dp(0.5f), dp(0.5f), w - dp(0.5f), h - dp(0.5f)),
                r, r, p);
        p.setStyle(Paint.Style.FILL);

        // karakter kiri (tidak boleh kosong: fallback lingkaran hijau)
        Bitmap bmp = null;
        try {
            boolean custom = Prefs.isCustom(c);
            bmp = custom ? Stickers.selectedBitmap(c)
                    : CharAssets.load(c,
                            Characters.byId(c, Prefs.builtinId(c)).asset);
            if (bmp == null)
                bmp = CharAssets.load(c, "chars/chibi_cat.png");
        } catch (Throwable ignored) { bmp = null; }
        float charSize = h * 1.18f;
        if (bmp != null) {
            RectF dst = new RectF(dp(2), (h - charSize) / 2f,
                    dp(2) + charSize, (h + charSize) / 2f);
            Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
            canvas.drawBitmap(bmp, null, dst, bp);
        } else {
            p.setColor(0xFF35C759);
            canvas.drawCircle(dp(2) + charSize / 2f, h / 2f,
                    h * 0.30f, p);
        }
        float textX = dp(2) + charSize + dp(2);

        if (expanded) {
            String shownText = expandText.length() > 0
                    ? expandText : "Notifikasi";
            float ix = textX;
            if (expandIcon != null) {
                float is = h * 0.52f;
                Rect dst = new Rect(Math.round(ix), Math.round((h - is) / 2f),
                        Math.round(ix + is), Math.round((h + is) / 2f));
                canvas.drawBitmap(expandIcon, null, dst, p);
                ix += is + dp(6);
            }
            p.setColor(Color.WHITE);
            p.setTypeface(Fonts.bold(c));
            p.setTextSize(dp(13));
            p.setTextAlign(Paint.Align.LEFT);
            String label = I18n.t(c, shownText);
            float maxW = Math.max(dp(24), w - ix - dp(44));
            while (label.length() > 3 && p.measureText(label) > maxW)
                label = label.substring(0, label.length() - 1);
            if (!label.equals(I18n.t(c, shownText))) label = label + "\u2026";
            canvas.drawText(label, ix, h / 2f - (p.descent() + p.ascent()) / 2f, p);
        }

        // persen kanan (+ bolt saat ngecas)
        p.setColor(battery.charging ? 0xFF35C759 : Color.WHITE);
        p.setTypeface(Fonts.extrabold(c));
        p.setTextSize(dp(14));
        p.setTextAlign(Paint.Align.RIGHT);
        String pct = (battery.percent >= 0 ? battery.percent : 0) + "%";
        float pctRight = w - dp(13);
        canvas.drawText(pct, pctRight,
                h / 2f - (p.descent() + p.ascent()) / 2f, p);
        if (battery.charging) {
            // bolt digambar (glif petir tidak ada di subset Baloo 2)
            float bx = pctRight - p.measureText(pct) - dp(13);
            float by = h / 2f, bs = h * 0.34f;
            android.graphics.Path bolt = new android.graphics.Path();
            bolt.moveTo(bx + bs * 0.3f, by - bs);
            bolt.lineTo(bx - bs * 0.5f, by + bs * 0.28f);
            bolt.lineTo(bx - bs * 0.04f, by + bs * 0.28f);
            bolt.lineTo(bx - bs * 0.3f, by + bs);
            bolt.lineTo(bx + bs * 0.5f, by - bs * 0.28f);
            bolt.lineTo(bx + bs * 0.04f, by - bs * 0.28f);
            bolt.close();
            p.setColor(0xFFFFC61A);
            canvas.drawPath(bolt, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(Math.max(1f, bs * 0.16f));
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(0xFF2A2320);
            canvas.drawPath(bolt, p);
            p.setStyle(Paint.Style.FILL);
        }
        p.setTextAlign(Paint.Align.LEFT);
    }
}
