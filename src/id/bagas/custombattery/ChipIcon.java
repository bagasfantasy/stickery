package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Ikon chip kategori digambar programatis, ala referensi toko stiker. */
public class ChipIcon extends View {
    private final String cat;
    private final boolean active;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

    public ChipIcon(Context c, String cat, boolean active) {
        super(c);
        this.cat = cat;
        this.active = active;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        int primary = Color.parseColor("#0B7A43");
        int ink = Color.parseColor("#23201B");
        p.setStyle(Paint.Style.FILL);
        p.setAlpha(255);
        if (cat.hashCode() == 79769607) {
            p.setColor(active ? Color.WHITE : primary);
            canvas.drawOval(new RectF(w * 0.24f, h * 0.46f, w * 0.76f, h * 0.90f), p);
            float[][] toes = {{0.14f, 0.36f}, {0.38f, 0.18f}, {0.62f, 0.18f}, {0.86f, 0.36f}};
            for (float[] t : toes) canvas.drawCircle(w * t[0], h * t[1], w * 0.12f, p);
        } else if (cat.hashCode() == 65078219) {
            p.setColor(active ? Color.WHITE : Color.parseColor("#F6C6A5"));
            Path earL = new Path();
            earL.moveTo(w * 0.18f, h * 0.36f); earL.lineTo(w * 0.24f, h * 0.10f);
            earL.lineTo(w * 0.44f, h * 0.26f); earL.close();
            Path earR = new Path();
            earR.moveTo(w * 0.82f, h * 0.36f); earR.lineTo(w * 0.76f, h * 0.10f);
            earR.lineTo(w * 0.56f, h * 0.26f); earR.close();
            canvas.drawPath(earL, p);
            canvas.drawPath(earR, p);
            canvas.drawOval(new RectF(w * 0.14f, h * 0.24f, w * 0.86f, h * 0.92f), p);
            p.setColor(ink);
            canvas.drawCircle(w * 0.38f, h * 0.56f, w * 0.055f, p);
            canvas.drawCircle(w * 0.62f, h * 0.56f, w * 0.055f, p);
            p.setColor(Color.parseColor("#F2A0B5"));
            canvas.drawCircle(w * 0.28f, h * 0.68f, w * 0.08f, p);
            canvas.drawCircle(w * 0.72f, h * 0.68f, w * 0.08f, p);
        } else if (cat.hashCode() == 1649) {
            p.setColor(active ? Color.WHITE : Color.parseColor("#9B6DD6"));
            Path top = new Path();
            top.moveTo(w * 0.5f, h * 0.08f); top.lineTo(w * 0.88f, h * 0.28f);
            top.lineTo(w * 0.5f, h * 0.48f); top.lineTo(w * 0.12f, h * 0.28f); top.close();
            canvas.drawPath(top, p);
            p.setAlpha(200);
            Path left = new Path();
            left.moveTo(w * 0.12f, h * 0.28f); left.lineTo(w * 0.5f, h * 0.48f);
            left.lineTo(w * 0.5f, h * 0.92f); left.lineTo(w * 0.12f, h * 0.72f); left.close();
            canvas.drawPath(left, p);
            p.setAlpha(140);
            Path right = new Path();
            right.moveTo(w * 0.88f, h * 0.28f); right.lineTo(w * 0.5f, h * 0.48f);
            right.lineTo(w * 0.5f, h * 0.92f); right.lineTo(w * 0.88f, h * 0.72f); right.close();
            canvas.drawPath(right, p);
            p.setAlpha(255);
        } else if (cat.hashCode() == 2192281) {
            p.setColor(active ? Color.WHITE : Color.parseColor("#4AA3DF"));
            Path dia = new Path();
            dia.moveTo(w * 0.5f, h * 0.92f); dia.lineTo(w * 0.08f, h * 0.36f);
            dia.lineTo(w * 0.30f, h * 0.12f); dia.lineTo(w * 0.70f, h * 0.12f);
            dia.lineTo(w * 0.92f, h * 0.36f); dia.close();
            canvas.drawPath(dia, p);
            p.setColor(0x66FFFFFF);
            Path facet = new Path();
            facet.moveTo(w * 0.5f, h * 0.92f); facet.lineTo(w * 0.30f, h * 0.36f);
            facet.lineTo(w * 0.70f, h * 0.36f); facet.close();
            canvas.drawPath(facet, p);
        } else if (cat.hashCode() == 1265620147) {
            p.setColor(Color.WHITE);
            canvas.drawCircle(w / 2f, h / 2f, w * 0.44f, p);
            p.setColor(active ? Color.WHITE : Color.parseColor("#E5484D"));
            canvas.drawArc(new RectF(w * 0.06f, h * 0.06f, w * 0.94f, h * 0.94f),
                    180, 180, true, p);
            p.setColor(ink);
            canvas.drawRect(w * 0.06f, h * 0.47f, w * 0.94f, h * 0.53f, p);
            p.setColor(Color.WHITE);
            canvas.drawCircle(w / 2f, h / 2f, w * 0.15f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.06f);
            p.setColor(ink);
            canvas.drawCircle(w / 2f, h / 2f, w * 0.15f, p);
            canvas.drawCircle(w / 2f, h / 2f, w * 0.44f, p);
            p.setStyle(Paint.Style.FILL);
        } else if (cat.hashCode() == 2131941591) {
            p.setColor(active ? Color.WHITE : Color.parseColor("#35C759"));
            Path leaf = new Path();
            leaf.moveTo(w * 0.85f, h * 0.12f);
            leaf.quadTo(w * 0.20f, h * 0.18f, w * 0.16f, h * 0.84f);
            leaf.quadTo(w * 0.82f, h * 0.80f, w * 0.85f, h * 0.12f);
            canvas.drawPath(leaf, p);
        } else if (cat.hashCode() == 2027150561) {
            p.setColor(active ? Color.WHITE : Color.parseColor("#F5B921"));
            canvas.drawCircle(w / 2f, h / 2f, w * 0.44f, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.07f);
            p.setColor(active ? primary : Color.parseColor("#B97E10"));
            canvas.drawCircle(w / 2f, h / 2f, w * 0.32f, p);
            p.setStyle(Paint.Style.FILL);
            p.setTypeface(Fonts.extrabold(getContext()));
            p.setTextSize(h * 0.52f);
            p.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("B", w / 2f, h * 0.70f, p);
        } else if (cat.hashCode() == 590171081) {
            p.setColor(active ? Color.WHITE : Color.parseColor("#D94F26"));
            Path heart = new Path();
            heart.moveTo(w * 0.5f, h * 0.88f);
            heart.cubicTo(w * 0.05f, h * 0.55f, w * 0.12f, h * 0.12f, w * 0.36f, h * 0.14f);
            heart.cubicTo(w * 0.46f, h * 0.15f, w * 0.5f, h * 0.24f, w * 0.5f, h * 0.30f);
            heart.cubicTo(w * 0.5f, h * 0.24f, w * 0.54f, h * 0.15f, w * 0.64f, h * 0.14f);
            heart.cubicTo(w * 0.88f, h * 0.12f, w * 0.95f, h * 0.55f, w * 0.5f, h * 0.88f);
            canvas.drawPath(heart, p);
        } else {
            p.setColor(active ? Color.WHITE : Color.parseColor("#5B7DB1"));
            Path star = new Path();
            for (int i = 0; i < 10; i++) {
                double a = -Math.PI / 2 + i * Math.PI / 5;
                float r = (i % 2 == 0 ? w * 0.46f : w * 0.20f);
                float x = w / 2f + (float) Math.cos(a) * r;
                float y = h / 2f + (float) Math.sin(a) * r;
                if (i == 0) star.moveTo(x, y); else star.lineTo(x, y);
            }
            star.close();
            canvas.drawPath(star, p);
        }
    }
}
