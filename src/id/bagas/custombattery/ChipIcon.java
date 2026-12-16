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
            // Flat: lapisan bentuk datar bertumpuk, tanpa gradasi/3D.
            p.setColor(active ? 0x99FFFFFF : Color.parseColor("#F2A0B5"));
            canvas.drawRoundRect(new RectF(w * 0.34f, h * 0.08f, w * 0.92f, h * 0.66f),
                    w * 0.14f, w * 0.14f, p);
            p.setColor(active ? Color.WHITE : Color.parseColor("#4AA3DF"));
            canvas.drawRoundRect(new RectF(w * 0.08f, h * 0.34f, w * 0.66f, h * 0.92f),
                    w * 0.14f, w * 0.14f, p);
            p.setColor(active ? primary : Color.WHITE);
            canvas.drawCircle(w * 0.37f, h * 0.63f, w * 0.13f, p);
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
        } else if (cat.hashCode() == 2144097904) {
            // Kategori robot personal: kepala mecha generik + antena V-fin.
            // Hanya hash yang ada di kode bersama; namanya tidak masuk komersial.
            int helmet = active ? Color.WHITE : Color.parseColor("#E8EDF2");
            int fin = Color.parseColor("#F5B921");
            int eye = active ? primary : Color.parseColor("#17A398");
            // V-fin: dua bilah tegas dari tengah dahi.
            p.setColor(fin);
            Path finL = new Path();
            finL.moveTo(w * 0.50f, h * 0.34f); finL.lineTo(w * 0.06f, h * 0.04f);
            finL.lineTo(w * 0.20f, h * 0.05f); finL.lineTo(w * 0.50f, h * 0.22f);
            finL.close();
            Path finR = new Path();
            finR.moveTo(w * 0.50f, h * 0.34f); finR.lineTo(w * 0.94f, h * 0.04f);
            finR.lineTo(w * 0.80f, h * 0.05f); finR.lineTo(w * 0.50f, h * 0.22f);
            finR.close();
            canvas.drawPath(finL, p);
            canvas.drawPath(finR, p);
            // Helm bersudut + sirip samping.
            p.setColor(helmet);
            Path head = new Path();
            head.moveTo(w * 0.24f, h * 0.28f); head.lineTo(w * 0.76f, h * 0.28f);
            head.lineTo(w * 0.84f, h * 0.52f); head.lineTo(w * 0.72f, h * 0.86f);
            head.lineTo(w * 0.58f, h * 0.96f); head.lineTo(w * 0.42f, h * 0.96f);
            head.lineTo(w * 0.28f, h * 0.86f); head.lineTo(w * 0.16f, h * 0.52f);
            head.close();
            canvas.drawPath(head, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.055f);
            p.setColor(active ? 0x66FFFFFF : ink);
            canvas.drawPath(head, p);
            p.setStyle(Paint.Style.FILL);
            // Mata menyala + ventilasi dagu merah.
            p.setColor(eye);
            Path eyeL = new Path();
            eyeL.moveTo(w * 0.27f, h * 0.52f); eyeL.lineTo(w * 0.45f, h * 0.47f);
            eyeL.lineTo(w * 0.45f, h * 0.58f); eyeL.lineTo(w * 0.29f, h * 0.61f);
            eyeL.close();
            Path eyeR = new Path();
            eyeR.moveTo(w * 0.73f, h * 0.52f); eyeR.lineTo(w * 0.55f, h * 0.47f);
            eyeR.lineTo(w * 0.55f, h * 0.58f); eyeR.lineTo(w * 0.71f, h * 0.61f);
            eyeR.close();
            canvas.drawPath(eyeL, p);
            canvas.drawPath(eyeR, p);
            p.setColor(Color.parseColor("#D94F26"));
            canvas.drawRoundRect(new RectF(w * 0.42f, h * 0.78f, w * 0.58f, h * 0.92f),
                    w * 0.04f, w * 0.04f, p);
        } else if (cat.hashCode() == 2131941591) {
            // Kategori roh hutan personal: siluet roh berpayung daun.
            int body = active ? Color.WHITE : Color.parseColor("#7A8B7F");
            int leafCol = active ? Color.WHITE : Color.parseColor("#35C759");
            int detail = active ? primary : ink;
            // Telinga runcing + badan oval.
            p.setColor(body);
            Path earL = new Path();
            earL.moveTo(w * 0.30f, h * 0.42f); earL.lineTo(w * 0.24f, h * 0.20f);
            earL.lineTo(w * 0.44f, h * 0.34f); earL.close();
            Path earR = new Path();
            earR.moveTo(w * 0.70f, h * 0.42f); earR.lineTo(w * 0.76f, h * 0.20f);
            earR.lineTo(w * 0.56f, h * 0.34f); earR.close();
            canvas.drawPath(earL, p);
            canvas.drawPath(earR, p);
            canvas.drawOval(new RectF(w * 0.20f, h * 0.32f, w * 0.80f, h * 0.96f), p);
            // Perut krem + mata.
            p.setColor(active ? 0xCCFFFFFF : Color.parseColor("#FFF3D6"));
            canvas.drawOval(new RectF(w * 0.34f, h * 0.62f, w * 0.66f, h * 0.94f), p);
            p.setColor(detail);
            canvas.drawCircle(w * 0.40f, h * 0.52f, w * 0.045f, p);
            canvas.drawCircle(w * 0.60f, h * 0.52f, w * 0.045f, p);
            // Payung daun di atas kepala + tangkai.
            p.setColor(leafCol);
            Path canopy = new Path();
            canopy.moveTo(w * 0.06f, h * 0.30f);
            canopy.quadTo(w * 0.50f, h * -0.06f, w * 0.94f, h * 0.30f);
            canopy.quadTo(w * 0.72f, h * 0.20f, w * 0.50f, h * 0.30f);
            canopy.quadTo(w * 0.28f, h * 0.20f, w * 0.06f, h * 0.30f);
            canopy.close();
            canvas.drawPath(canopy, p);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(w * 0.055f);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setColor(active ? Color.WHITE : Color.parseColor("#2E7D4F"));
            canvas.drawLine(w * 0.50f, h * 0.12f, w * 0.50f, h * 0.34f, p);
            p.setStyle(Paint.Style.FILL);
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
        } else if (cat.hashCode() == -1567625156) {
            // Milikku: folder stiker milik pengguna.
            p.setColor(active ? 0x99FFFFFF : Color.parseColor("#E8A33D"));
            Path tab = new Path();
            tab.moveTo(w * 0.08f, h * 0.24f); tab.lineTo(w * 0.42f, h * 0.24f);
            tab.lineTo(w * 0.52f, h * 0.38f); tab.lineTo(w * 0.92f, h * 0.38f);
            tab.lineTo(w * 0.92f, h * 0.86f); tab.lineTo(w * 0.08f, h * 0.86f);
            tab.close();
            canvas.drawPath(tab, p);
            p.setColor(active ? Color.WHITE : Color.parseColor("#F5B921"));
            canvas.drawRoundRect(new RectF(w * 0.08f, h * 0.40f, w * 0.92f, h * 0.88f),
                    w * 0.08f, w * 0.08f, p);
            p.setColor(active ? primary : Color.WHITE);
            canvas.drawCircle(w * 0.50f, h * 0.64f, w * 0.14f, p);
            p.setColor(active ? Color.WHITE : Color.parseColor("#D94F26"));
            canvas.drawCircle(w * 0.50f, h * 0.64f, w * 0.065f, p);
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
