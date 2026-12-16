package id.bagas.custombattery;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

/**
 * Latar mesh pastel lembut ala referensi toko stiker: dasar krem hangat
 * dengan blob radial besar sangat halus (kuning pucat kiri atas, pink
 * pucat kanan atas, mint pucat bawah). Kontras teks tetap aman.
 */
public class MeshBackground extends Drawable {
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        float w = b.width(), h = b.height();
        p.setShader(null);
        p.setColor(Color.parseColor("#FFFBF3"));
        canvas.drawRect(b, p);
        blob(canvas, w * 0.08f, h * 0.02f, w * 0.85f, 0x66FFE9B8);
        blob(canvas, w * 0.98f, h * 0.10f, w * 0.80f, 0x59FFD3E0);
        blob(canvas, w * 0.50f, h * 0.42f, w * 0.70f, 0x40FFF3CF);
        blob(canvas, w * 0.10f, h * 0.96f, w * 0.85f, 0x4DCDEBD7);
        blob(canvas, w * 0.95f, h * 0.88f, w * 0.65f, 0x33D9EAF7);
        p.setShader(null);
        speckles(canvas, w, h);
    }

    /** Bintik paw/bintang sangat samar seperti referensi. */
    private void speckles(Canvas canvas, float w, float h) {
        float[][] paws = {{0.86f, 0.05f}, {0.06f, 0.30f}, {0.94f, 0.55f},
                {0.12f, 0.78f}, {0.70f, 0.97f}};
        p.setColor(0x14E8B48C);
        for (float[] paw : paws) {
            float cx = w * paw[0], cy = h * paw[1], r = w * 0.016f;
            canvas.drawOval(new android.graphics.RectF(cx - r, cy - r * 0.8f,
                    cx + r, cy + r * 0.9f), p);
            canvas.drawCircle(cx - r * 1.3f, cy - r * 0.9f, r * 0.45f, p);
            canvas.drawCircle(cx - r * 0.45f, cy - r * 1.3f, r * 0.45f, p);
            canvas.drawCircle(cx + r * 0.45f, cy - r * 1.3f, r * 0.45f, p);
            canvas.drawCircle(cx + r * 1.3f, cy - r * 0.9f, r * 0.45f, p);
        }
        p.setColor(0x1AF5B921);
        float[][] stars = {{0.93f, 0.16f}, {0.04f, 0.62f}, {0.88f, 0.82f}};
        for (float[] st : stars) {
            float cx = w * st[0], cy = h * st[1], r = w * 0.014f;
            android.graphics.Path star = new android.graphics.Path();
            for (int i = 0; i < 10; i++) {
                double a = -Math.PI / 2 + i * Math.PI / 5;
                float rr = (i % 2 == 0 ? r : r * 0.45f);
                float x = cx + (float) Math.cos(a) * rr;
                float y = cy + (float) Math.sin(a) * rr;
                if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
            }
            star.close();
            canvas.drawPath(star, p);
        }
    }

    private void blob(Canvas canvas, float cx, float cy, float r, int color) {
        p.setShader(new RadialGradient(cx, cy, r,
                color, Color.TRANSPARENT, Shader.TileMode.CLAMP));
        canvas.drawCircle(cx, cy, r, p);
    }

    @Override public void setAlpha(int alpha) { p.setAlpha(alpha); }
    @Override public void setColorFilter(ColorFilter cf) { p.setColorFilter(cf); }
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
