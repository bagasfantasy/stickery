package id.bagas.custombattery;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
/** Cache bitmap aset karakter (assets/chars, assets/personal). */
public class CharAssets {
    private static final Map<String, Bitmap> CACHE = new HashMap<String, Bitmap>();
    public static synchronized Bitmap load(Context c, String asset) {
        if (asset == null) return null;
        Bitmap b = CACHE.get(asset);
        if (b != null) return b;
        try {
            InputStream in = c.getAssets().open(asset);
            b = BitmapFactory.decodeStream(in);
            in.close();
        } catch (Exception e) { b = null; }
        if (b != null) CACHE.put(asset, b);
        return b;
    }
}
