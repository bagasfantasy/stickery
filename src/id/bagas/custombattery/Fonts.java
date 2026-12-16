package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Typeface;
import java.util.HashMap;
import java.util.Map;

/**
 * Baloo 2 (SIL Open Font License 1.1), bobot statis hasil instansiasi
 * variable font lalu di-subset Latin+simbol UI. Dipakai di seluruh UI.
 */
public final class Fonts {
    private static final Map<String, Typeface> CACHE = new HashMap<String, Typeface>();

    private Fonts() { }

    private static Typeface load(Context c, String name) {
        Typeface t = CACHE.get(name);
        if (t == null) {
            try {
                t = Typeface.createFromAsset(c.getAssets(), "fonts/baloo2_" + name + ".ttf");
            } catch (Exception e) {
                t = Typeface.DEFAULT;
            }
            CACHE.put(name, t);
        }
        return t;
    }

    public static Typeface medium(Context c) { return load(c, "medium"); }
    public static Typeface semibold(Context c) { return load(c, "semibold"); }
    public static Typeface bold(Context c) { return load(c, "bold"); }
    public static Typeface extrabold(Context c) { return load(c, "extrabold"); }
}
