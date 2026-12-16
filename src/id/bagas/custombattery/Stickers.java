package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import java.util.ArrayDeque;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Stiker impor lokal pengguna. File hanya di HP ini, tidak pernah dibundel. */
public class Stickers {

    public static File dir(Context c) {
        File d = new File(c.getFilesDir(), "stickers");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static List<File> list(Context c) {
        File[] files = dir(c).listFiles();
        List<File> out = new ArrayList<File>();
        if (files != null) {
            Arrays.sort(files, new Comparator<File>() {
                @Override public int compare(File a, File b) {
                    return Long.compare(b.lastModified(), a.lastModified());
                }
            });
            for (File f : files) if (f.getName().endsWith(".png")) out.add(f);
        }
        return out;
    }

    public static String idOf(File f) {
        String n = f.getName();
        return n.endsWith(".png") ? n.substring(0, n.length() - 4) : n;
    }

    public static File fileFor(Context c, String id) {
        return new File(dir(c), id + ".png");
    }

    /** Bitmap stiker terpilih; null bila bukan custom / file hilang (fallback bawaan). */
    public static Bitmap selectedBitmap(Context c) {
        if (!Prefs.isCustom(c)) return null;
        File f = fileFor(c, Prefs.customId(c));
        if (!f.exists()) return null;
        return loadProcessed(f);
    }

    /** Muat stiker; file lama berlatar putih dibersihkan sekali lalu
     *  ditulis ulang sebagai PNG transparan (migrasi v5.0). */
    public static Bitmap loadProcessed(File f) {
        Bitmap bmp = BitmapFactory.decodeFile(f.getAbsolutePath());
        if (bmp == null) return null;
        if (!hasWhiteBackground(bmp)) return bmp;
        Bitmap cleaned = process(bmp);
        try {
            FileOutputStream out = new FileOutputStream(f);
            cleaned.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
        } catch (Exception ignored) { }
        return cleaned;
    }

    /** True bila hampir semua piksel opak dan tepi gambar putih:
     *  latar putih yang harus dibuang. PNG transparan asli false. */
    static boolean hasWhiteBackground(Bitmap bmp) {
        int w = bmp.getWidth(), h = bmp.getHeight();
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        int transparent = 0, edgeWhite = 0, edge = 0;
        for (int i = 0; i < px.length; i++)
            if ((px[i] >>> 24) < 16) transparent++;
        if (transparent > px.length / 50) return false; // sudah transparan
        for (int x = 0; x < w; x += 4) {
            edge += 2;
            if (isNearWhite(px[x])) edgeWhite++;
            if (isNearWhite(px[(h - 1) * w + x])) edgeWhite++;
        }
        for (int y = 0; y < h; y += 4) {
            edge += 2;
            if (isNearWhite(px[y * w])) edgeWhite++;
            if (isNearWhite(px[y * w + w - 1])) edgeWhite++;
        }
        return edge > 0 && edgeWhite > edge * 3 / 5;
    }

    private static boolean isNearWhite(int px) {
        int r = Color.red(px), g = Color.green(px), b = Color.blue(px);
        int mn = Math.min(r, Math.min(g, b));
        int mx = Math.max(r, Math.max(g, b));
        return mn >= 232 && mx - mn <= 18;
    }

    /** Proses impor: alpha dipertahankan; gambar opak berlatar putih
     *  dibuang latarnya (flood-fill dari tepi), lalu trim + pasang di
     *  kanvas transparan 384px tanpa crop persegi/gepeng. */
    static Bitmap process(Bitmap src) {
        Bitmap work = src;
        int maxSide = Math.max(src.getWidth(), src.getHeight());
        if (maxSide > 640) {
            float k = 640f / maxSide;
            work = Bitmap.createScaledBitmap(src,
                    Math.max(1, Math.round(src.getWidth() * k)),
                    Math.max(1, Math.round(src.getHeight() * k)), true);
        }
        if (work.getConfig() != Bitmap.Config.ARGB_8888)
            work = work.copy(Bitmap.Config.ARGB_8888, true);
        if (hasWhiteBackground(work)) work = removeWhiteBackground(work);
        // trim bbox alpha
        int w = work.getWidth(), h = work.getHeight();
        int[] px = new int[w * h];
        work.getPixels(px, 0, w, 0, 0, w, h);
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if ((px[y * w + x] >>> 24) > 10) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
        if (maxX >= 0 && (minX > 0 || minY > 0 || maxX < w - 1 || maxY < h - 1))
            work = Bitmap.createBitmap(work, minX, minY,
                    maxX - minX + 1, maxY - minY + 1);
        Bitmap canvasBmp = Bitmap.createBitmap(384, 384, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(canvasBmp);
        float k = Math.min(352f / work.getWidth(), 352f / work.getHeight());
        Bitmap scaled = Bitmap.createScaledBitmap(work,
                Math.max(1, Math.round(work.getWidth() * k)),
                Math.max(1, Math.round(work.getHeight() * k)), true);
        canvas.drawBitmap(scaled, (384 - scaled.getWidth()) / 2f,
                (384 - scaled.getHeight()) / 2f, null);
        return canvasBmp;
    }

    /** Proses pet dari gambar sendiri: alpha dipertahankan; latar
     *  putih/terang dibuang flood-fill dari tepi; trim; kanvas
     *  transparan 512px, subjek menempel alas (anchor bawah). */
    static Bitmap processPet(Bitmap src) {
        Bitmap work = src;
        int maxSide = Math.max(src.getWidth(), src.getHeight());
        if (maxSide > 1024) {
            float k = 1024f / maxSide;
            work = Bitmap.createScaledBitmap(src,
                    Math.max(1, Math.round(src.getWidth() * k)),
                    Math.max(1, Math.round(src.getHeight() * k)), true);
        }
        if (work.getConfig() != Bitmap.Config.ARGB_8888)
            work = work.copy(Bitmap.Config.ARGB_8888, true);
        if (hasLightBackground(work)) work = removeLightBackground(work);
        int w = work.getWidth(), h = work.getHeight();
        int[] px = new int[w * h];
        work.getPixels(px, 0, w, 0, 0, w, h);
        int minX = w, minY = h, maxX = -1, maxY = -1;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if ((px[y * w + x] >>> 24) > 10) {
                    if (x < minX) minX = x;
                    if (x > maxX) maxX = x;
                    if (y < minY) minY = y;
                    if (y > maxY) maxY = y;
                }
        if (maxX >= 0 && (minX > 0 || minY > 0 || maxX < w - 1 || maxY < h - 1))
            work = Bitmap.createBitmap(work, minX, minY,
                    maxX - minX + 1, maxY - minY + 1);
        Bitmap canvasBmp = Bitmap.createBitmap(512, 512,
                Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(canvasBmp);
        float k = Math.min(472f / work.getWidth(), 472f / work.getHeight());
        Bitmap scaled = Bitmap.createScaledBitmap(work,
                Math.max(1, Math.round(work.getWidth() * k)),
                Math.max(1, Math.round(work.getHeight() * k)), true);
        canvas.drawBitmap(scaled, (512 - scaled.getWidth()) / 2f,
                512 - 16 - scaled.getHeight(), null);
        return canvasBmp;
    }

    private static boolean isLight(int px) {
        int r = Color.red(px), g = Color.green(px), b = Color.blue(px);
        int mn = Math.min(r, Math.min(g, b));
        int mx = Math.max(r, Math.max(g, b));
        return mn >= 205 && mx - mn <= 35;
    }

    private static boolean hasLightBackground(Bitmap bmp) {
        int w = bmp.getWidth(), h = bmp.getHeight();
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        int transparent = 0, edgeLight = 0, edge = 0;
        for (int i = 0; i < px.length; i++)
            if ((px[i] >>> 24) < 16) transparent++;
        if (transparent > px.length / 50) return false;
        for (int x = 0; x < w; x += 4) {
            edge += 2;
            if (isLight(px[x])) edgeLight++;
            if (isLight(px[(h - 1) * w + x])) edgeLight++;
        }
        for (int y = 0; y < h; y += 4) {
            edge += 2;
            if (isLight(px[y * w])) edgeLight++;
            if (isLight(px[y * w + w - 1])) edgeLight++;
        }
        return edge > 0 && edgeLight > edge * 3 / 5;
    }

    private static Bitmap removeLightBackground(Bitmap bmp) {
        int w = bmp.getWidth(), h = bmp.getHeight();
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        boolean[] bg = new boolean[w * h];
        ArrayDeque<Integer> queue = new ArrayDeque<Integer>();
        for (int x = 0; x < w; x++) {
            seedLight(px, bg, queue, x);
            seedLight(px, bg, queue, (h - 1) * w + x);
        }
        for (int y = 0; y < h; y++) {
            seedLight(px, bg, queue, y * w);
            seedLight(px, bg, queue, y * w + w - 1);
        }
        int[] dirs = {1, -1, w, -w};
        while (!queue.isEmpty()) {
            int i = queue.poll();
            int x = i % w;
            for (int d : dirs) {
                int j = i + d;
                if (j < 0 || j >= px.length) continue;
                if ((d == 1 && x == w - 1) || (d == -1 && x == 0)) continue;
                seedLight(px, bg, queue, j);
            }
        }
        for (int i = 0; i < px.length; i++) {
            if (bg[i]) { px[i] = 0; continue; }
            int x = i % w;
            boolean nearBg = (x > 0 && bg[i - 1]) || (x < w - 1 && bg[i + 1])
                    || (i >= w && bg[i - w]) || (i < px.length - w && bg[i + w]);
            if (nearBg && isLight(px[i])) {
                int mn = Math.min(Color.red(px[i]),
                        Math.min(Color.green(px[i]), Color.blue(px[i])));
                int a = Math.max(0, Math.min(255, (235 - mn) * 6));
                px[i] = Color.argb(a, Color.red(px[i]),
                        Color.green(px[i]), Color.blue(px[i]));
            }
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    private static void seedLight(int[] px, boolean[] bg,
                                  ArrayDeque<Integer> queue, int i) {
        if (!bg[i] && isLight(px[i])) { bg[i] = true; queue.add(i); }
    }

    /** Flood-fill putih dari semua tepi; piksel putih di dalam subjek
     *  (mata, perut) tidak ikut terhapus. Tepi di-feather. */
    private static Bitmap removeWhiteBackground(Bitmap bmp) {
        int w = bmp.getWidth(), h = bmp.getHeight();
        int[] px = new int[w * h];
        bmp.getPixels(px, 0, w, 0, 0, w, h);
        boolean[] bg = new boolean[w * h];
        ArrayDeque<Integer> queue = new ArrayDeque<Integer>();
        for (int x = 0; x < w; x++) { seed(px, bg, queue, x); seed(px, bg, queue, (h - 1) * w + x); }
        for (int y = 0; y < h; y++) { seed(px, bg, queue, y * w); seed(px, bg, queue, y * w + w - 1); }
        int[] dirs = {1, -1, w, -w};
        while (!queue.isEmpty()) {
            int i = queue.poll();
            int x = i % w;
            for (int d : dirs) {
                int j = i + d;
                if (j < 0 || j >= px.length) continue;
                if ((d == 1 && x == w - 1) || (d == -1 && x == 0)) continue;
                seed(px, bg, queue, j);
            }
        }
        for (int i = 0; i < px.length; i++) {
            if (bg[i]) { px[i] = 0; continue; }
            // feather: piksel nyaris putih yang nempel latar -> alpha turun
            int x = i % w;
            boolean nearBg = (x > 0 && bg[i - 1]) || (x < w - 1 && bg[i + 1])
                    || (i >= w && bg[i - w]) || (i < px.length - w && bg[i + w]);
            if (nearBg && isNearWhite(px[i])) {
                int mn = Math.min(Color.red(px[i]),
                        Math.min(Color.green(px[i]), Color.blue(px[i])));
                int a = Math.max(0, Math.min(255, (255 - mn) * 8));
                px[i] = Color.argb(a, Color.red(px[i]),
                        Color.green(px[i]), Color.blue(px[i]));
            }
        }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        out.setPixels(px, 0, w, 0, 0, w, h);
        return out;
    }

    private static void seed(int[] px, boolean[] bg,
                             ArrayDeque<Integer> queue, int i) {
        if (!bg[i] && isNearWhite(px[i])) { bg[i] = true; queue.add(i); }
    }

    /** Simpan PNG transparan hasil proses. Return id stiker. */
    public static String saveProcessed(Context c, Bitmap src) throws Exception {
        Bitmap processed = process(src);
        String id = "sticker_" + System.currentTimeMillis();
        File dest = fileFor(c, id);
        FileOutputStream out = new FileOutputStream(dest);
        processed.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        return id;
    }
}
