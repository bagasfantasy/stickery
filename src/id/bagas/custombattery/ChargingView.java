package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;

/**
 * Animasi charging layar-penuh sesaat: karakter besar melompat, persen
 * besar Baloo 2, partikel petir/bintang. Muncul saat charger dicolok dan
 * saat baterai penuh, hilang sendiri ~4 detik atau diketuk.
 */
public class ChargingView extends View {

    public interface OnDismiss { void onDismiss(); }

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final CharacterRenderer renderer = new CharacterRenderer();
    private Battery battery = new Battery();
    private boolean full = false;
    private long startMs = 0;
    private OnDismiss dismissListener;
    private boolean running = false;
    private final Runnable frame = new Runnable() {
        @Override public void run() {
            if (!running) return;
            invalidate();
            postDelayed(this, 33);
        }
    };

    public ChargingView(Context c) {
        super(c);
        CharacterRenderer.pillTypeface = Fonts.semibold(c);
    }

    public void show(Battery b, boolean isFull, OnDismiss listener) {
        battery = b;
        full = isFull;
        dismissListener = listener;
        startMs = SystemClock.uptimeMillis();
        running = true;
        removeCallbacks(frame);
        post(frame);
        invalidate();
    }

    public void stop() {
        running = false;
        removeCallbacks(frame);
    }

    @Override public boolean onTouchEvent(MotionEvent e) {
        if (e.getAction() == MotionEvent.ACTION_DOWN && dismissListener != null)
            dismissListener.onDismiss();
        return true;
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        CharacterRenderer.syncStyle(getContext());
        Context c = getContext();
        float w = getWidth(), h = getHeight();
        long elapsed = SystemClock.uptimeMillis() - startMs;
        // fade in/out halus
        float alpha = Math.min(1f, elapsed / 250f);
        if (elapsed > 3600) alpha = Math.max(0f, 1f - (elapsed - 3600) / 400f);

        // latar gelap tembus + semburat hijau dari bawah
        p.setStyle(Paint.Style.FILL);
        p.setShader(new LinearGradient(0, 0, 0, h,
                Color.argb(Math.round(150 * alpha), 10, 18, 14),
                Color.argb(Math.round(205 * alpha), 6, 30, 18),
                Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, p);
        p.setShader(null);

        float cx = w / 2f;
        float cardW = Math.min(w * 0.82f, dp(340));
        float cardH = dp(360);
        float cardX = cx - cardW / 2f;
        float cardY = h / 2f - cardH / 2f;
        // masuk membal (scale 0.85 -> 1)
        float in = Math.min(1f, elapsed / 380f);
        float scale = 0.85f + 0.15f * (float) (1 - Math.pow(1 - in, 3));
        canvas.save();
        canvas.scale(scale, scale, cx, h / 2f);
        p.setAlpha(Math.round(255 * alpha));
        p.setShader(new LinearGradient(0, cardY, 0, cardY + cardH,
                0xFFFFFFFF, 0xFFFFF6E8, Shader.TileMode.CLAMP));
        p.setShadowLayer(dp(18), 0, dp(8), Color.argb(90, 0, 0, 0));
        canvas.drawRoundRect(new RectF(cardX, cardY, cardX + cardW, cardY + cardH),
                dp(32), dp(32), p);
        p.clearShadowLayer();
        p.setShader(null);
        p.setAlpha(255);

        // karakter besar melompat + unit baterai
        boolean custom = Prefs.isCustom(c);
        Bitmap bmp = custom ? Stickers.selectedBitmap(c)
                : CharAssets.load(c, Characters.byId(c, Prefs.builtinId(c)).asset);
        Characters.Theme theme = Characters.theme(Prefs.effectiveTheme(c));
        float unitH = dp(150);
        int savedStyle = CharacterRenderer.styleMode;
        CharacterRenderer.styleMode = 0; // animasi charging gaya klasik
        float unitW = Math.max(unitH * 2.05f, renderer.measureUnitWidth(
                unitH, battery.percent, true));
        CharacterRenderer.styleMode = savedStyle;
        if (unitW > cardW - dp(32)) {
            unitH *= (cardW - dp(32)) / unitW;
            unitW = cardW - dp(32);
        }
        double phase = elapsed / 1000.0;
        float dy = full ? (float) Math.sin(phase * Math.PI * 2) * dp(5)
                : (float) -Math.abs(Math.sin(phase * Math.PI * 1.6)) * dp(12);
        renderer.drawUnit(canvas, cx - unitW / 2f, cardY + dp(28), unitW, unitH,
                bmp, custom && bmp != null, battery.percent, true, theme,
                0xFF35C759, dy, 1f, full);

        // persen besar
        p.setColor(Color.parseColor("#23201B"));
        p.setTypeface(Fonts.extrabold(c));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(dp(64));
        String pct = (battery.percent >= 0 ? battery.percent : 0) + "%";
        canvas.drawText(pct, cx, cardY + dp(258), p);
        p.setTypeface(Fonts.bold(c));
        p.setTextSize(dp(19));
        p.setColor(Color.parseColor("#0B7A43"));
        canvas.drawText(I18n.t(c, full ? "Baterai penuh!" : "Mengisi daya"),
                cx, cardY + dp(292), p);
        p.setTypeface(Fonts.medium(c));
        p.setTextSize(dp(13));
        p.setColor(Color.parseColor("#6F6A5E"));
        canvas.drawText(I18n.t(c, "Ketuk untuk menutup"), cx, cardY + dp(322), p);
        canvas.restore();

        // partikel petir/bintang melayang naik
        for (int i = 0; i < 14; i++) {
            double seed = i * 137.5;
            float px = (float) ((seed * 53) % 100) / 100f * w;
            float speed = 0.05f + (i % 5) * 0.012f;
            float py = h - ((elapsed * speed + i * 97) % (h * 0.75f)) - h * 0.08f;
            float tw = 0.5f + 0.5f * (float) Math.sin(phase * 4 + i);
            p.setColor(Color.argb(Math.round(200 * alpha * tw), 255, 214, 10));
            renderer.drawSparkle(canvas, px, py, dp(6) + (i % 3) * dp(3));
        }
    }
}
