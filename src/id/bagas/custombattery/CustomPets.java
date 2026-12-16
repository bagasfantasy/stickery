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

/**
 * Pet dari gambar sendiri (mis. foto idol pilihan pengguna).
 * File hanya di HP ini (files/custompets), tidak pernah dibundel,
 * tidak dikirim ke mana pun. Satu pose: perilaku jalan/manjat/tidur
 * memakai goyangan badan di PetView.
 */
public class CustomPets {
    public static final String PREFIX = "custompet:";

    public static File dir(Context c) {
        File d = new File(c.getFilesDir(), "custompets");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    public static boolean isCustom(String petId) {
        return petId != null && petId.startsWith(PREFIX);
    }

    public static List<File> list(Context c) {
        File[] files = dir(c).listFiles();
        List<File> out = new ArrayList<File>();
        if (files != null) {
            Arrays.sort(files, new Comparator<File>() {
                @Override public int compare(File a, File b) {
                    return Long.compare(a.lastModified(), b.lastModified());
                }
            });
            for (File f : files) if (f.getName().endsWith(".png")) out.add(f);
        }
        return out;
    }

    public static String idOf(File f) {
        String n = f.getName();
        return PREFIX + (n.endsWith(".png")
                ? n.substring(0, n.length() - 4) : n);
    }

    public static File fileFor(Context c, String petId) {
        String name = isCustom(petId)
                ? petId.substring(PREFIX.length()) : petId;
        return new File(dir(c), name + ".png");
    }

    public static Bitmap load(Context c, String petId) {
        File f = fileFor(c, petId);
        if (!f.exists()) return null;
        return BitmapFactory.decodeFile(f.getAbsolutePath());
    }

    /** Proses + simpan PNG transparan 512px. Return petId. */
    public static String saveProcessed(Context c, Bitmap src) throws Exception {
        Bitmap processed = Stickers.processPet(src);
        String name = "pet_" + System.currentTimeMillis();
        File dest = new File(dir(c), name + ".png");
        FileOutputStream out = new FileOutputStream(dest);
        processed.compress(Bitmap.CompressFormat.PNG, 100, out);
        out.close();
        return PREFIX + name;
    }

    public static boolean delete(Context c, String petId) {
        File f = fileFor(c, petId);
        return f.exists() && f.delete();
    }
}
