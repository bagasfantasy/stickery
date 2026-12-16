package id.bagas.custombattery;

import android.content.Context;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Bahasa antarmuka: Indonesia (bawaan) / English.
 *  String sumber di kode tetap Bahasa Indonesia; saat bahasa English
 *  dipilih, teks UI diterjemahkan lewat kamus ini di titik pembuatan
 *  label/tombol/dialog/toast. Nama aplikasi pengguna dan nama karakter
 *  personal tidak diubah kecuali nama bawaan yang ada di kamus. */
public class I18n {
    public static boolean isEnglish(Context c) {
        return "en".equals(Prefs.language(c));
    }

    public static String t(Context c, String s) {
        if (s == null || s.length() == 0 || !isEnglish(c)) return s;
        String exact = EN.get(s);
        if (exact != null) return exact;
        String out = s;
        for (String key : KEYS_BY_LENGTH) {
            if (key.length() >= 3 && out.contains(key))
                out = out.replace(key, EN.get(key));
        }
        return out;
    }

    private static final Map<String, String> EN = new HashMap<String, String>();
    private static final List<String> KEYS_BY_LENGTH;
    static {
        // Navigasi & umum
        put("Beranda", "Home"); put("Karakter", "Characters");
        put("Tema", "Themes"); put("Atur", "Settings");
        put("Stiker Baterai · status bar lucu, baterai gemas!",
                "Battery Stickers · a cute status bar, cuter battery!");
        put("Stickery: Stiker Baterai", "Stickery: Battery Stickers");
        put("PRATINJAU STATUS BAR", "STATUS BAR PREVIEW");
        put("Pilihan Stiker", "Sticker Picks");
        put("Lihat Semua ›", "See All ›");
        put("Terapkan Stiker  →", "Apply Sticker  →");
        put("Teman kecil jalan di layar, bisa diseret & diketuk",
                "A little friend walking on your screen, drag & tap it");
        put("Cari stiker", "Search stickers");
        put("Bantuan dan pengaturan", "Help and settings");
        put("Tampilkan bar custom", "Show custom bar");
        put("Bahasa", "Language"); put("Pilih bahasa", "Choose language");
        put("Indonesia", "Indonesia"); put("English", "English");
        put("Ganti bahasa", "Change language");
        put("Semua", "All"); put("Favorit", "Favorites");
        put("Milikku", "Mine"); put("Stikerku", "My Sticker");
        put("Petku", "My Pet"); put("Petku ", "My Pet ");
        put("Impor Stiker", "Import Sticker");
        put("＋  Impor Stiker", "＋  Import Sticker");
        put("Dari galeri", "From gallery");
        put("Impor stiker dari galeri", "Import sticker from gallery");
        put("Cari nama stiker", "Search sticker name");
        put("Tips impor stiker terbaik", "Best sticker import tips");
        put("Tips gambar pet terbaik", "Best pet image tips");
        put("PNG transparan hasilnya paling bagus dan bersih.",
                "Transparent PNG gives the best, cleanest result.");
        put("Latar putih atau terang polos dibuang otomatis; latar ramai hasil potongnya terbatas.",
                "Plain white or light backgrounds are removed automatically; busy backgrounds give limited cutouts.");
        put("Pilih gambar subjek utuh supaya menyatu bagus dengan baterai di bar.",
                "Choose a whole subject so it merges nicely with the battery in the bar.");
        put("Latar putih atau terang polos paling mudah dibuang otomatis; latar ramai hasil potongnya terbatas.",
                "Plain white or light backgrounds are easiest to remove automatically; busy backgrounds give limited cutouts.");
        put("Pilih gambar seluruh badan supaya pet terlihat utuh saat jalan dan manjat.",
                "Choose a full-body image so the pet looks whole while walking and climbing.");
        put(", ketuk untuk membuka tips", ", tap to open tips");
        put("Tersimpan lokal di HP ini. Tahan stiker untuk menghapus.",
                "Saved locally on this phone. Long-press a sticker to delete it.");
        put("Tidak ada stiker bernama itu.", "No sticker with that name.");
        put("Belum ada stiker. Ketuk tile Impor Stiker di atas.",
                "No stickers yet. Tap the Import Sticker tile above.");
        put("Belum ada favorit. Ketuk hati untuk menambah.",
                "No favorites yet. Tap a heart to add one.");
        put("Hapus dari favorit", "Remove from favorites");
        put("Tambah ke favorit", "Add to favorites");
        put("Karakter diganti.", "Character changed.");
        put("Urungkan", "Undo"); put("Kembali ke bawaan", "Back to default");
        put("Hapus stiker ini?", "Delete this sticker?");
        put("Kalau sedang dipakai, bar kembali ke karakter bawaan.",
                "If it is in use, the bar returns to the default character.");
        put("Hapus", "Delete"); put("Batal", "Cancel");
        put("Stiker diterapkan", "Sticker applied");
        put("Stiker ditambahkan", "Sticker added");
        put("Stiker tidak ditemukan, kembali ke Kucing Oren",
                "Sticker not found, back to Orange Cat");
        put("Gagal impor gambar: ", "Image import failed: ");
        put("gambar tidak terbaca", "image could not be read");
        put("Bar aktif.", "Bar is active.");
        put("Bar dimatikan dari sakelar.", "Bar is turned off by the switch.");
        put("Bar belum aktif. Ketuk Terapkan untuk mengaktifkan.",
                "Bar is not active yet. Tap Apply to enable it.");
        put(" · ngecas", " · charging");

        // Karakter, tema, gaya
        put("Kucing Oren", "Orange Cat"); put("Kodok", "Frog");
        put("Kelinci", "Rabbit"); put("Rubah", "Fox");
        put("Anak Ayam", "Chick"); put("Beruang", "Bear");
        put("Babi Pink", "Pink Pig"); put("Kura-kura", "Turtle");
        put("Burung Hantu", "Owl");
        put("Susu", "Milk"); put("Arang", "Charcoal");
        put("Mentega", "Butter"); put("Langit", "Sky");
        put("Cokelat Susu", "Milk Chocolate"); put("Hitam Pekat", "Jet Black");
        put("Klasik", "Classic"); put("Pill Bersih", "Clean Pill");
        put("Gaya bawaan lama, karakter nempel menyatu di pill baterai",
                "The classic default, character merged onto the battery pill");
        put("Putih/hitam polos, pill ramping, tenang",
                "Plain white/black, slim pill, calm");
        put("Gradien pastel, kapsul gemuk, persen di dalam kapsul",
                "Pastel gradient, chunky capsule, percent inside the capsule");
        put("Gaya siap pakai", "Ready-made styles");
        put("Sekali ketuk langsung jadi. Sesudahnya tetap bisa diubah manual di bawah dan di Atur.",
                "One tap and it is done. You can still adjust it manually below and in Settings.");
        put("Karakter bergerak", "Moving character");
        put("Mati = ikon di bar diam total, tidak goyang/kedip/lompat. Gaya siap pakai tidak mengubah pilihan ini.",
                "Off = the bar icon stays completely still, no bobbing/blinking/hopping. Ready-made styles do not change this choice.");
        put("Tema bar", "Bar themes");
        put("Tema otomatis aktif: ketuk tema untuk menjadikannya tema ",
                "Auto theme is on: tap a theme to make it the ");
        put("malam", "night"); put("siang", "day");
        put("Tema otomatis mati: tema pilihan dipakai terus.",
                "Auto theme is off: your chosen theme is always used.");
        put("Opasitas", "Opacity"); put("Opasitas latar (%)", "Background opacity (%)");
        put("Bawaan 100% (solid). Makin rendah makin tembus wallpaper, tapi ikon sistem di bawahnya bisa mengintip.",
                "Default 100% (solid). Lower is more see-through to the wallpaper, but system icons underneath may peek through.");
        put("Ukuran", "Sizes"); put("Ukuran jam", "Clock size");
        put("Ukuran ikon notifikasi", "Notification icon size");
        put("Ukuran wifi/sinyal", "Wi-Fi/signal size");
        put("Ukuran karakter/baterai (%)", "Character/battery size (%)");
        put("Bawaan kecil dan seragam semua elemen. Geser untuk mengubah, langsung terlihat di bar dan pratinjau.",
                "Small, uniform defaults for every element. Drag to change, visible instantly in the bar and preview.");
        put("Reset ukuran ke bawaan", "Reset sizes to default");
        put("Ukuran kembali ke bawaan kecil seragam",
                "Sizes are back to the small uniform defaults");
        put("Gaya ", "Style "); put(" diterapkan", " applied");
        put("Tema ", "Theme ");

        // Pet
        put("Kembali ke Beranda", "Back to Home");
        put("Pet jalan, manjat, dan tidur di atas aplikasi lain. Ketuk untuk lompat senang, seret untuk pindah, lempar untuk jatuh. Berdiri sendiri: tetap jalan walau bar baterai mati.",
                "The pet walks, climbs, and sleeps over other apps. Tap for a happy hop, drag to move, toss to drop. It stands alone: it keeps walking even if the battery bar is off.");
        put("Tampilkan Screen Pet", "Show Screen Pet");
        put("Pilih pet", "Choose a pet");
        put("＋  Pet dari gambar sendiri", "＋  Pet from your own image");
        put("Kucing Oren Realistis", "Realistic Orange Cat");
        put("Kucing Chibi", "Chibi Cat"); put("Kodok Chibi", "Chibi Frog");
        put("Dipakai", "In use"); put("Ketuk untuk pakai", "Tap to use");
        put("Hapus pet ini?", "Delete this pet?");
        put("Gambar pet dari galerimu dihapus dari aplikasi. File aslinya di galeri tidak ikut terhapus.",
                "Your pet image is removed from the app. The original file in your gallery is not deleted.");
        put("Pet dihapus", "Pet deleted"); put("Petku ditambahkan", "My Pet added");
        put("Ukuran & kecepatan", "Size & speed");
        put("Ukuran pet", "Pet size"); put("Kecepatan jalan (%)", "Walk speed (%)");
        put("Perilaku", "Behavior"); put("Pet muncul di", "Pet appears in");
        put("Semua aplikasi", "All apps"); put("Layar utama saja", "Home screen only");
        put("Pilih aplikasi", "Choose apps");
        put("Pilih aplikasi tempat pet muncul", "Choose apps where the pet appears");
        put("Jalan diagonal (8 arah)", "Diagonal walking (8 directions)");
        put("Mode hantu (sentuhan tembus)", "Ghost mode (touch pass-through)");
        put("Sembunyi saat ngetik", "Hide while typing");
        put("Sembunyi saat main game", "Hide while gaming");
        put("Sembunyi saat layar penuh", "Hide in fullscreen");
        put("Pet tidur sekitar 45 detik tiap beberapa saat atau baterai sangat rendah, dan lemas di bawah 20%. Mode hantu membuat pet tidak bisa diketuk/diseret, cocok saat main game atau chat.",
                "The pet sleeps for about 45 seconds now and then or when the battery is very low, and gets tired below 20%. Ghost mode makes the pet untappable/undraggable, handy while gaming or chatting.");
        put("Keadaan pet: ", "Pet state: ");
        put("jalan", "walking"); put("manjat", "climbing");
        put("tidur", "sleeping"); put("senang", "happy");
        put("lemas", "tired"); put("jatuh", "falling");
        put("diseret", "dragged"); put("diam", "idle");

        // Atur: layanan & kalibrasi
        put("Layanan", "Service");
        put("Aksesibilitas aktif.", "Accessibility is active.");
        put("Aksesibilitas belum aktif. Bar tidak bisa digambar.",
                "Accessibility is not active yet. The bar cannot be drawn.");
        put("Aktifkan aksesibilitas", "Enable accessibility");
        put("Kalibrasi", "Calibration"); put("Tinggi bar", "Bar height");
        put("Ukuran ikon (%)", "Icon size (%)");
        put("Geser kiri-kanan", "Move left-right");
        put("Geser atas-bawah", "Move up-down");
        put("Margin kiri", "Left margin"); put("Margin kanan", "Right margin");
        put("Jarak antar ikon", "Icon spacing");
        put("Reset ke awal", "Reset to defaults");
        put("Kalibrasi direset", "Calibration reset");

        // Atur: perilaku & notifikasi
        put("Sembunyi saat video/game layar penuh", "Hide in fullscreen video/games");
        put("Sembunyi di aplikasi game", "Hide in game apps");
        put("Sembunyi saat landscape", "Hide in landscape");
        put("Tampilkan bar saat panel notifikasi dibuka",
                "Show the bar when the notification panel opens");
        put("Di sebagian HP, panel sistem tetap menampilkan bar bawaan.",
                "On some phones, the system panel still shows the built-in bar.");
        put("Pilih aplikasi tempat bar sembunyi", "Choose apps where the bar hides");
        put("Aplikasi yang sedang dibuka: ", "App currently open: ");
        put("belum ada", "none yet"); put("belum diperiksa", "not checked yet");
        put("\nKeadaan bar: ", "\nBar state: ");
        put("Sembunyikan di aplikasi terakhir", "Hide in the last app");
        put("Belum ada aplikasi terdeteksi. Buka dulu game/videonya, lalu kembali ke sini.",
                "No app detected yet. Open the game/video first, then come back here.");
        put("Bar akan sembunyi di ", "The bar will hide in ");
        put("Tampilkan ikon notifikasi", "Show notification icons");
        put("Nyalakan akses notifikasi", "Turn on notification access");
        put("Buka akses notifikasi", "Open notification access");
        put("Akses notifikasi: ", "Notification access: ");
        put("aktif", "active"); put("belum aktif", "not active yet");
        put(" • Sambungan: ", " • Connection: ");
        put("tersambung", "connected"); put("belum tersambung", "not connected yet");
        put("\nIkon terdeteksi: ", "\nIcons detected: ");
        put(" dari ", " of "); put(" notifikasi", " notifications");
        put("\nMasalah terakhir: ", "\nLast problem: ");
        put("\nKetuk untuk mengubah akses.", "\nTap to change access.");
        put("Tes ikon notifikasi", "Test notification icon");
        put("Game dikenali dari kategorinya, walau tidak fullscreen. Kalau ada aplikasi yang lolos, pilih manual di \"Sembunyi di aplikasi tertentu\". Ikon notifikasi hanya ikonnya saja, isi notifikasi tidak dibaca.",
                "Games are recognized by category, even when not fullscreen. If an app slips through, pick it manually in \"Hide in specific apps\". Notification icons are icons only; notification content is not read.");
        put("Izin notifikasi hanya untuk notifikasi tes Stickery",
                "Notification permission is only for the Stickery test notification");
        put("Notifikasi tes terpasang, cek ikon lonceng di bar",
                "Test notification posted, check the bell icon in the bar");
        put("Notifikasi tes dicabut", "Test notification removed");
        put("Tanpa izin ini notifikasi tes tidak bisa diposting; ikon aplikasi lain tetap tampil bila akses aktif",
                "Without this permission the test notification cannot be posted; other apps' icons still show if access is active");
        put("Pet muncul di aplikasi ini", "Pet appears in these apps");
        put("Sembunyi di aplikasi tertentu", "Hide in specific apps");
        put("Selesai", "Done");
        put("Ikon notifikasi di bar", "Notification icons in the bar");
        put("Supaya ikon notifikasi muncul di bar seperti status bar bawaan, aktifkan akses notifikasi untuk Stickery di Pengaturan.\n\nYang dipakai hanya ikon aplikasinya. Judul dan isi notifikasi tidak dibaca, tidak disimpan, dan tidak dikirim ke mana pun.",
                "So notification icons appear in the bar like the stock status bar, enable notification access for Stickery in Settings.\n\nOnly the app icons are used. Notification titles and content are not read, stored, or sent anywhere.");
        put("Buka Pengaturan", "Open Settings");
        put("Nanti saja", "Later");
        put("Cari \"Stickery\" dan aktifkan", "Find \"Stickery\" and turn it on");
        put("Tidak bisa membuka Pengaturan", "Could not open Settings");
        put("Tidak bisa membuka Pengaturan Aksesibilitas",
                "Could not open Accessibility Settings");
        put("Tes ikon Stickery", "Stickery icon test");
        put("Notifikasi tes untuk ikon di bar Stickery",
                "Test notification for the Stickery bar icon");
        put("Ikon ini harus muncul di bar Stickery",
                "This icon should appear in the Stickery bar");

        // Keadaan bar/island/pet (diagnostik)
        put("tampil (launcher/aplikasi sendiri)", "shown (launcher/own app)");
        put("tampil (bukan game terdeteksi)", "shown (no game detected)");
        put("tampil (cek gagal)", "shown (check failed)");
        put("tampil", "shown");
        put("tampil (panel notifikasi)", "shown (notification panel)");
        put("sembunyi (panel notifikasi)", "hidden (notification panel)");
        put("sembunyi (mode mendatar)", "hidden (landscape)");
        put("sembunyi (layar penuh)", "hidden (fullscreen)");
        put("sembunyi (daftar pilihan)", "hidden (chosen list)");
        put("sembunyi (game", "hidden (game");
        put("kategori game", "game category");
        put("mesin game", "game engine");
        put("metadata engine", "engine metadata");
        put("nama aplikasi", "app name"); put("paket/kelas", "package/class");
        put("tersembunyi (akses belum dinyalakan)", "hidden (access not turned on)");
        put("tersembunyi (layar terkunci)", "hidden (lock screen)");
        put("tersembunyi (panel notifikasi terbuka)", "hidden (notification panel open)");
        put("tersembunyi (mode mendatar)", "hidden (landscape)");
        put("tersembunyi (bukan layar utama)", "hidden (not home screen)");
        put("tersembunyi (aplikasi tidak dipilih)", "hidden (app not chosen)");
        put("tersembunyi (lagi ngetik)", "hidden (typing)");
        put("tersembunyi (game)", "hidden (game)");
        put("tersembunyi (layar penuh)", "hidden (fullscreen)");
        put("aktif (karakter + persen di kamera depan)",
                "active (character + percent at the front camera)");
        put("mati (sakelar Dynamic island mati)", "off (Dynamic island switch is off)");
        put("mati (sakelar Screen Pet mati)", "off (Screen Pet switch is off)");
        put("sambungan terputus", "connection lost");
        put("ikon tidak terbaca", "icon could not be read");

        // Atur: fitur
        put("Fitur", "Features");
        put("Animasi saat ngecas", "Charging animation");
        put("Tema otomatis siang/malam", "Auto day/night theme");
        put("Lebar island", "Island width");
        put("Geser island kiri-kanan", "Move island left-right");
        put("Geser island atas-bawah", "Move island up-down");
        put("Keadaan island: ", "Island state: ");
        put("Buka Screen Pet", "Open Screen Pet");
        put("Tema otomatis mengikuti mode gelap HP atau jam 18.00-06.00; tema siang/malam dipilih di menu Tema. Island muncul di sekitar kamera depan dan mengembang saat notifikasi masuk; geser posisinya sampai pas di kamera HP-mu. Widget: tekan lama layar utama, pilih Widget, lalu Stickery.",
                "Auto theme follows the phone's dark mode or 18:00-06:00; day/night themes are chosen in the Themes menu. The island sits around the front camera and expands when a notification arrives; slide it until it fits your phone's camera. Widget: long-press the home screen, choose Widgets, then Stickery.");
        put("Notifikasi", "Notification"); put("Mengisi daya", "Charging");
        put("Baterai penuh!", "Battery full!"); put("Penuh", "Full");
        put("Ketuk untuk menutup", "Tap to close");
        put("Tampilan langsung di status bar perangkatmu",
                "Live look on your device status bar");
        put("Aktif", "Active"); put("Belum aktif", "Not active yet");

        // Bantuan per merek
        put("Bantuan", "Help");
        put("Bar sering mati sendiri? Beberapa HP mematikan aplikasi di latar. Pilih merek HP-mu, ikuti langkahnya. Nama menu bisa sedikit berbeda tiap HP.",
                "Does the bar keep turning off? Some phones kill background apps. Pick your phone brand and follow the steps. Menu names may differ slightly per phone.");
        put("Pixel / Android polos", "Pixel / stock Android");
        put("Pengaturan > Aplikasi > Stickery > Baterai: pilih Tidak dibatasi.",
                "Settings > Apps > Stickery > Battery: choose Unrestricted.");
        put("Pengaturan > Perawatan perangkat > Baterai > Batas penggunaan di latar: pastikan Stickery tidak masuk daftar aplikasi tidur.",
                "Settings > Device care > Battery > Background usage limits: make sure Stickery is not in the sleeping apps list.");
        put("Buka Aplikasi Terbaru, ketuk ikon Stickery, pilih Kunci / Tetap terbuka.",
                "Open Recents, tap the Stickery icon, choose Lock / Keep open.");
        put("Aplikasi Keamanan > Perizinan > Mulai otomatis: nyalakan Stickery.",
                "Security app > Permissions > Autostart: turn on Stickery.");
        put("Pengaturan > Aplikasi > Kelola aplikasi > Stickery > Penghemat baterai: pilih Tidak ada batasan.",
                "Settings > Apps > Manage apps > Stickery > Battery saver: choose No restrictions.");
        put("Buka Aplikasi Terbaru, tekan lama Stickery, ketuk ikon gembok.",
                "Open Recents, long-press Stickery, tap the lock icon.");
        put("Pengaturan > Aplikasi > Stickery > Penggunaan baterai: izinkan aktivitas di latar.",
                "Settings > Apps > Stickery > Battery usage: allow background activity.");
        put("Pengaturan > Aplikasi > Manajemen aplikasi > Mulai otomatis: nyalakan Stickery (kalau menunya ada).",
                "Settings > Apps > App management > Autostart: turn on Stickery (if the menu exists).");
        put("Buka Aplikasi Terbaru, geser Stickery ke bawah atau ketuk ikon gembok untuk mengunci.",
                "Open Recents, swipe Stickery down or tap the lock icon to lock it.");
        put("iManager > Pengelola aplikasi > Mulai otomatis: nyalakan Stickery.",
                "iManager > App manager > Autostart: turn on Stickery.");
        put("Buka Aplikasi Terbaru, geser Stickery ke bawah untuk mengunci.",
                "Open Recents, swipe Stickery down to lock it.");
        put("Phone Master > Manajer mulai otomatis: nyalakan Stickery (kalau menunya ada).",
                "Phone Master > Autostart manager: turn on Stickery (if the menu exists).");
        put("Buka Aplikasi Terbaru, ketuk ikon gembok pada Stickery.",
                "Open Recents, tap the lock icon on Stickery.");
        put("Tidak perlu pengaturan mulai otomatis; cukup jangan paksa berhenti Stickery.",
                "No autostart setting needed; just do not force-stop Stickery.");
        put("Muncul “setelan terbatas”?", "Seeing “restricted settings”?");
        put("Pengaturan > Aplikasi > Stickery > titik tiga di kanan atas > Izinkan setelan terbatas.",
                "Settings > Apps > Stickery > three dots at the top right > Allow restricted settings.");
        put("Setelah itu kembali ke Stickery dan nyalakan aksesnya lagi.",
                "Then return to Stickery and turn the access on again.");
        put("Bar sering mati sendiri?", "Does the bar keep turning off?");
        put("Di iQOO/vivo, izinkan app ini jalan di background:\n\n1. iManager > App manager > Autostart: nyalakan.\n2. Pengaturan > Aplikasi > Stickery > Baterai: pilih Tidak dibatasi.\n3. Kunci app di Recents.\n\nMuncul \"Restricted setting\" saat aktivasi? Pengaturan > Aplikasi > Stickery > titik tiga > Izinkan setelan terbatas, lalu aktifkan lagi.",
                "On iQOO/vivo, allow this app to run in the background:\n\n1. iManager > App manager > Autostart: turn it on.\n2. Settings > Apps > Stickery > Battery: choose Unrestricted.\n3. Lock the app in Recents.\n\nSeeing \"Restricted setting\" during activation? Settings > Apps > Stickery > three dots > Allow restricted settings, then enable it again.");
        put("Oke", "OK");

        // Premium & Tentang
        put("Semua karakter & tema, dibuka lewat iklan sukarela atau beli sekali. Tanpa iklan penyela.",
                "All characters & themes, unlocked via optional ads or a one-time purchase. No interruptive ads.");
        put("Lihat Premium", "See Premium");
        put("Segera hadir: iklan sukarela atau beli sekali untuk membuka semua karakter & tema. Di versi ini belum ada pembayaran atau iklan.",
                "Coming soon: optional ads or a one-time purchase to unlock all characters & themes. This version has no payments or ads yet.");
        put("Tentang", "About");
        put("Versi 0.9.15", "Version 0.9.15");
        put("oleh bgsfntsy", "by bgsfntsy");
        put("Status bar bertema dengan karakter stiker yang menyatu dengan baterai.",
                "A themed status bar with a sticker character merged into the battery.");
        put("Karakter, tema, dan gaya status bar siap pakai",
                "Characters, themes, and ready-made status bar styles");
        put("Ikon notifikasi di bar", "Notification icons in the bar");
        put("Dynamic island dan widget layar utama",
                "Dynamic island and home screen widget");
        put("Screen Pet yang hidup di layar", "A living Screen Pet on your screen");
        put("Impor stiker sendiri", "Import your own stickers");
        put("Sembunyi otomatis saat game dan video",
                "Auto-hide during games and videos");
        put("Privasi", "Privacy");
        put("Layanan Aksesibilitas hanya menggambar status bar; isi layar tidak dibaca. Notifikasi hanya diambil ikonnya, isinya tidak dibaca atau disimpan. Stickery tidak mengirim data.",
                "The Accessibility service only draws the status bar; screen content is not read. Only notification icons are taken; their content is not read or stored. Stickery sends no data.");
        put("Catatan masalah terakhir (tangkapan layar ini kalau aplikasi tertutup lagi):\n",
                "Last problem note (screenshot this if the app closes again):\n");
        put("Hapus catatan masalah", "Delete problem note");
        put("Catatan masalah dihapus", "Problem note deleted");

        // Dialog izin aksesibilitas
        put("Aksesibilitas sudah aktif", "Accessibility is already active");
        put("Stickery memakai layanan Aksesibilitas Android untuk menggambar bar bertema (jam, Wi-Fi, sinyal, baterai) di atas status bar sistem, dan menyembunyikannya saat fullscreen dan lock screen, dan mencoba menampilkannya lagi saat panel notifikasi dibuka; di sebagian HP bar bawaan tetap tampil.\n\nLayanan ini tidak membaca isi layar, pesan, atau kata sandi, dan tidak mengirim data ke internet. Ikon notifikasi (bila diaktifkan terpisah) hanya ikonnya, isi notifikasi tidak dibaca.\n\nMatikan kapan pun di Pengaturan > Aksesibilitas, atau lewat sakelar di app ini.",
                "Stickery uses Android's Accessibility service to draw the themed bar (clock, Wi-Fi, signal, battery) over the system status bar, and to hide it during fullscreen and on the lock screen, and try to show it again when the notification panel opens; on some phones the built-in bar will still show.\n\nThis service does not read screen content, messages, or passwords, and sends no data to the internet. Notification icons (if enabled separately) are icons only; notification content is not read.\n\nTurn it off anytime in Settings > Accessibility, or with the switch in this app.");
        put("Saya paham dan setuju", "I understand and agree");
        put("Izin Aksesibilitas", "Accessibility Permission");

        List<String> keys = new ArrayList<String>(EN.keySet());
        Collections.sort(keys, new Comparator<String>() {
            @Override public int compare(String a, String b) {
                return b.length() - a.length();
            }
        });
        KEYS_BY_LENGTH = keys;
    }

    private static void put(String id, String en) { EN.put(id, en); }
}
