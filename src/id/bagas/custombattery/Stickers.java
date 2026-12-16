package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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
        return BitmapFactory.decodeFile(f.getAbsolutePath());
    }

    /** Center-crop persegi + kecilkan, simpan PNG. Return id stiker. */
    public static String saveProcessed(Context c, Bitmap src) throws Exception {
        int side = Math.min(src.getWidth(), src.getHeight());
        int left = (src.getWidth() - side) / 2;
        int top = (src.getHeight() - side) / 2;
        Bitmap cropped = Bitmap.createBitmap(src, left, top, side, side);
        Bitmap scaled = Bitmap.createScaledBitmap(cropped, 320, 320, true);
        String id = "sticker_" + System.currentTimeMillis();
        File dest = fileFor(c, id);
        FileOutputStream out = new FileOutputStream(dest);
        scaled.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        return id;
    }
}
