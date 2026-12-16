package id.bagas.custombattery;

import android.content.Context;
import android.graphics.Color;
import java.util.ArrayList;
import java.util.List;

/**
 * Katalog karakter raster ORIGINAL (aset PNG transparan di assets/chars),
 * tiga gaya: Chibi, 3D, Flat. Tidak ada karakter berhak cipta di katalog
 * bersama; katalog khusus flavor personal ada di PersonalCatalog
 * (sumber terpisah per flavor, tidak ikut ter-compile ke komersial).
 */
public class Characters {

    public static class CharDef {
        public final String id, name, category, asset;
        public final boolean premium;
        public CharDef(String id, String name, String category, String asset, boolean premium) {
            this.id = id; this.name = name; this.category = category;
            this.asset = asset; this.premium = premium;
        }
    }

    private static final String[][] SPECIES = {
        {"cat","Kucing Oren"},{"panda","Panda"},{"frog","Kodok"},{"rabbit","Kelinci"},
        {"fox","Rubah"},{"chick","Anak Ayam"},{"bear","Beruang"},{"shiba","Shiba"},
        {"pig","Babi Pink"},{"turtle","Kura-kura"},{"robot","Robot"},{"penguin","Penguin"},
        {"dino","Dino"},{"unicorn","Unicorn"},{"owl","Burung Hantu"},{"koala","Koala"},
        {"hamster","Hamster"},{"axolotl","Axolotl"},
    };
    private static final String[] FLAT = {"cat","panda","frog","rabbit","fox","chick",
        "bear","shiba","pig","turtle","dino","axolotl"};

    private static boolean isPremiumSpecies(String sp) {
        return sp.equals("dino") || sp.equals("unicorn") || sp.equals("owl")
                || sp.equals("koala") || sp.equals("hamster") || sp.equals("axolotl");
    }
    private static String speciesName(String sp) {
        for (String[] s : SPECIES) if (s[0].equals(sp)) return s[1];
        return sp;
    }

    public static final List<CharDef> ALL = buildAll();
    private static List<CharDef> buildAll() {
        List<CharDef> out = new ArrayList<CharDef>();
        for (String[] s : SPECIES)
            out.add(new CharDef("chibi_" + s[0], s[1], "Chibi",
                    "chars/chibi_" + s[0] + ".png", isPremiumSpecies(s[0])));
        for (String[] s : SPECIES)
            out.add(new CharDef("d3_" + s[0], s[1], "3D",
                    "chars/d3_" + s[0] + ".png", isPremiumSpecies(s[0])));
        for (String sp : FLAT)
            out.add(new CharDef("flat_" + sp, speciesName(sp), "Flat",
                    "chars/flat_" + sp + ".png", isPremiumSpecies(sp)));
        return out;
    }

    /** Semua karakter yang tersedia di flavor ini (personal: + katalog personal). */
    public static List<CharDef> all(Context c) {
        List<CharDef> out = new ArrayList<CharDef>(ALL);
        out.addAll(PersonalCatalog.list());
        return out;
    }

    public static CharDef byId(Context c, String id) {
        for (CharDef d : all(c)) if (d.id.equals(id)) return d;
        return ALL.get(0);
    }

    /** Tema bar-penuh: latar opak, teks/ikon, badan pill, isi baterai. */
    public static class Theme {
        public final String name;
        public final int bg, fg, pill, fill, fillText;
        public final boolean premium;
        Theme(String name, String bg, String fg, String pill, String fill,
              String fillText, boolean premium) {
            this.name = name;
            this.bg = Color.parseColor(bg);
            this.fg = Color.parseColor(fg);
            this.pill = Color.parseColor(pill);
            this.fill = Color.parseColor(fill);
            this.fillText = Color.parseColor(fillText);
            this.premium = premium;
        }
    }

    public static final Theme[] THEMES = {
        new Theme("Susu",        "#FFFBF3", "#23201B", "#E9E2D2", "#0B7A43", "#FFFFFF", false),
        new Theme("Arang",       "#17191D", "#FFFFFF", "#2C3038", "#35C759", "#FFFFFF", false),
        new Theme("Matcha",      "#1E3A2A", "#EAF7EE", "#2C5240", "#7BD88F", "#12301E", false),
        new Theme("Coral",       "#3A2226", "#FFF0EA", "#553239", "#FF8A66", "#3A1A12", false),
        new Theme("Mentega",     "#FFF3CF", "#4A3A10", "#F0DEA4", "#F0A81F", "#FFFFFF", false),
        new Theme("Langit",      "#DCEFF7", "#173A4A", "#BCDCEC", "#2E8FC9", "#FFFFFF", true),
        new Theme("Cokelat Susu","#4A3428", "#FFF3E6", "#63483A", "#E8B07D", "#3A2415", true),
        new Theme("Hitam Pekat", "#000000", "#FFFFFF", "#1C1C1E", "#FFD60A", "#1C1C1E", true),
    };

    public static Theme theme(int i) {
        if (i < 0 || i >= THEMES.length) i = 1;
        return THEMES[i];
    }
}
