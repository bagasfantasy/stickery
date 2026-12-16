# Custom Battery

App Android: status bar bertema yang digambar ulang penuh — jam, Wi-Fi, sinyal,
dan **ikon terpadu karakter+baterai** (karakter vektor cute memeluk badan pill
baterai, isi baterai + persen asli di dalam pill, ekspresi berubah per level).

Versi sekarang: **v2.0 (versionCode 4)**. Ini redesign besar dari v1 setelah
benchmark app sejenis: v1 memakai overlay biasa yang secara sistem berada
*di bawah* status bar, jadi ikon baterai lama tidak akan pernah tertutup
bersih. V2 memakai **Accessibility Service overlay di atas status bar** dan
menggambar ulang seluruh bar dengan latar tema opak.

## Dua versi (bisa terpasang barengan)

| Versi | File | Package | Isi |
|---|---|---|---|
| Komersial | `release/custom-battery-commercial-v4.apk` | `id.bagas.custombattery` | 18 karakter vektor original, 8 tema bar, impor stiker lokal. Sebagian karakter/tema bertanda Premium (struktur kunci saja, lihat di bawah). **Tanpa aset berhak cipta.** |
| Personal | `release/custom-battery-personal-v4.apk` | `id.bagas.custombattery.personal` | Fitur sama, semua Premium terbuka, tanpa kunci. Buat Bagas sendiri. |

Karakter franchise (Pokemon dll) **tidak dibundel di APK mana pun**. Di kedua
versi pengguna bisa mengimpor gambar sendiri dari HP; file tersimpan lokal di
internal storage app dan tidak pernah masuk ke file APK.

## Fitur v2

- **Bar-penuh bertema** (8 tema): jam kiri, Wi-Fi + sinyal, ikon terpadu kanan
  (lebar unit ≤ ~76dp supaya tidak menutupi ikon lain). Bar tembus sentuhan
  (`FLAG_NOT_TOUCHABLE`), tidak menghalangi tap.
- **Ikon terpadu**: karakter menimpa tepi kiri pill, fill level + persen di
  dalam pill, bolt saat ngecas, ekspresi senang (≥70%) / biasa / lemas (<30%,
  keringat) / tidur saat ngecas. Persen = baterai asli HP dari
  `BatteryManager`, update tiap `ACTION_BATTERY_CHANGED`.
- **18 karakter vektor original** digambar programatis pakai Canvas
  (kucing, panda, kodok, kelinci, beruang, rubah, anak ayam, anjing, babi,
  kura-kura, robot, dino, unicorn, penguin, burung hantu, koala, hamster,
  axolotl) — tanpa aset gambar sama sekali.
- **Impor stiker menyatu**: gambar di-crop, diberi mask squircle + outline
  putih + shadow, ditempatkan di anchor yang sama dengan karakter bawaan.
  Satu grid untuk semua (Semua / Favorit / Milikku / Hewan / Fantasi), ketuk
  langsung terpasang, ada tombol Urungkan dan "Kembali ke bawaan", tahan
  stiker milikmu untuk menghapus, fallback otomatis ke bawaan kalau file
  stiker hilang. Tidak ada lagi keadaan terjebak di stiker custom.
- **Kalibrasi**: tinggi bar, ukuran ikon, geser X/Y, margin kiri/kanan,
  preview live, tombol reset.
- **Auto-hide**: bar sembunyi saat fullscreen/game dan lock screen (bisa
  dimatikan). Saat panel notifikasi dibuka, bar dicoba ditampilkan lagi
  (sakelar "Tampilkan bar saat panel notifikasi dibuka", bawaan nyala);
  di sebagian HP panel sistem tetap menampilkan bar bawaan — terkonfirmasi
  di iQOO 15R pemilik, itu batas lapisan jendela sistem, bukan pengaturan
  yang salah. Sakelar master tampil/sembunyi di app.
- **Premium (struktur saja)**: karakter/tema Premium di versi komersial
  menampilkan dialog jujur "tonton iklan sukarela atau beli sekali — segera".
  Belum ada SDK iklan/IAP asli di build manual ini; tidak ada iklan atau
  pembelian palsu. Versi personal semua terbuka.

Di luar cakupan v2 (keputusan owner): screen pet, dynamic island, mode troll.

## Cara mengaktifkan

1. Pasang APK (izinkan "install dari sumber tidak dikenal" kalau diminta).
   Kalau v1/v1.1 masih terpasang, v2 menimpa di atasnya (package sama).
2. Buka app, baca penjelasan izin aksesibilitas, centang persetujuan, ketuk
   **Buka Pengaturan**.
3. Di Pengaturan > Aksesibilitas, cari **Custom Battery — status bar
   bertema**, aktifkan layanannya.
4. Kalau muncul **"Restricted setting"** (Android 13+, APK sideload):
   Pengaturan > Aplikasi > Custom Battery > titik tiga kanan atas >
   **Izinkan setelan terbatas**, verifikasi PIN/sidik jari, lalu ulangi
   langkah 3.
5. Di iQOO/vivo supaya bar tidak dimatikan sistem: aktifkan **Autostart**
   (iManager > App manager), izinkan **konsumsi daya background** tinggi /
   Unrestricted, dan **kunci app di Recents**.
6. Pilih karakter + tema di app; bar langsung berubah. Atur posisi di
   "Sesuaikan posisi" kalau perlu.

Mematikan: sakelar "Tampilkan bar custom" di app, atau matikan layanannya di
Pengaturan > Aksesibilitas.

## Izin & privasi

Satu-satunya permission manifest: `ACCESS_NETWORK_STATE` (untuk tahu Wi-Fi
tersambung atau tidak, digambar di bar). Layanan aksesibilitas hanya memakai
event perubahan jendela untuk auto-hide; **tidak membaca isi layar**, tidak
mengirim data ke internet. `isAccessibilityTool` sengaja tidak dipakai karena
ini bukan alat bantu disabilitas — untuk rilis Play Store komersial wajib
deklarasi Accessibility Service di Play Console + disclosure in-app (sudah ada)
+ dokumentasi listing dan video demo.

## Build

Manual tanpa Gradle/AndroidX: `./build.sh` (aapt2 + javac + d8 + zipalign +
apksigner, toolchain lokal di `tools/`, JDK 17 + SDK 34). Output
`release/custom-battery-{commercial,personal}-v4.apk`, minSdk 26, targetSdk 34.
Signing masih debug keystore; rilis Play Store butuh release key sendiri.

Preview mockup UI v2 (bukan screenshot HP): `preview/ui-preview-v2.png`.
Detail build & verifikasi: `BUILD_REPORT.md`.

## v2.1 (2026-12-16, dari feedback perangkat asli iQOO 15R)

- **Opasitas latar bar** bisa diatur 55–100% (default 92%) di "Sesuaikan
  posisi". Hanya latar yang tembus; ikon/teks/karakter tetap penuh.
  Trade-off jujur: makin rendah opasitas, makin mirip status bar bawaan
  yang tembus wallpaper, tapi ikon sistem di bawah bar bisa mengintip.
- **Wi-Fi akurat**: level dari RSSI asli (`WifiManager.calculateSignalLevel`,
  permission normal `ACCESS_WIFI_STATE`), busur menyala bertingkat,
  redup bila tidak tersambung.
- **Sinyal seluler akurat**: `NetworkCapabilities.getSignalStrength()`
  (API 31+, dBm) dipetakan ke 0–4 bar, tanpa `READ_PHONE_STATE`/lokasi.
  Pemetaan dBm→bar adalah pendekatan (ambang tiap OEM beda, bisa selisih
  1 bar dari ikon sistem). API < 31 / jaringan seluler tak terlihat:
  bar digambar redup (tidak diketahui), bukan pura-pura penuh.
- Bar digambar ulang lewat `NetworkCallback` saat kemampuan jaringan
  berubah (tanpa polling).

## v2.2 (2026-12-16, redesain profesional)

- **Ikon "sticker ink"**: 18 karakter digambar ulang dengan outline tinta
  konsisten, siluet spesies tegas (telinga, gill, cangkang, tanduk, sirip),
  flat color maks 3 warna + tinta, mata seragam, ekspresi per level.
  Wi-Fi/sinyal/jam diselaraskan ke ikonografi status bar bawaan.
- **UI app dari pola benchmark**: preview live persen asli di atas, switch
  master selalu terlihat, status satu baris + satu aksi, grid berkategori
  dengan status terpilih jelas, tema sebagai mini-bar, kalibrasi
  dikelompokkan (ukuran & posisi / margin, jarak & opasitas).
- **Copy dipangkas**: label sekali, keterangan hanya yang menambah info.
  Disclosure aksesibilitas tetap lengkap tapi ringkas.
- Preview: `preview/icon-redesign-v22.png` + `preview/ui-preview-v22.png`
  (dirender dari `CharacterRenderer` asli lewat harness AWT, bukan mockup
  gambar terpisah; UI mockup meniru layout MainActivity).

## v2.3 (versionCode 8) — karakter raster asli

Karakter vektor gambar-kode v2.2 diganti aset raster asli: **48 karakter
original** dalam tiga gaya — Chibi (18), 3D (18), Flat (12) — kategori
Semua/Chibi/3D/Flat/Favorit/Milikku. Sebagian (dino, unicorn, burung hantu,
koala, hamster, axolotl) Premium di komersial; personal semua terbuka.
Ekspresi bitmap: tetes keringat saat baterai <30%, "z" saat ngecas.
Pilihan lama v2.2 otomatis dimigrasi ke padanan Chibi.

Flavor **personal saja** juga memuat katalog bernama kiriman owner:
kategori Pokemon (14) dan Gundam (5), dari `src-personal/` +
`assets-personal/`. APK komersial dibangun dari `src-commercial/` (stub
kosong) tanpa folder aset itu — terverifikasi tidak memuat file maupun
nama-nama tersebut. Layout UI v2.3 masih provisional (menunggu pilihan
arah UI owner); perubahan UI hanya kategori/grid fungsional.

## v2.4 — UI toko stiker (opsi 1)
Navigasi bawah = menu utama (Beranda, Karakter, Tema, Atur). Beranda: pratinjau live, chip kategori (sub-menu), grid 9 stiker, tombol Terapkan Stiker tetap terlihat. Karakter: pencarian nama, katalog penuh, impor stiker. Tema: daftar tema mini-bar + opasitas. Atur: Layanan, Kalibrasi, Perilaku, Bantuan, Premium (komersial), Tentang. Preview mockup: preview/ui-v24-beranda.png, preview/ui-v24-atur.png.

## v2.5 (versionCode 10)

- Kategori personal baru **Ghibli**: Ponyo, Calcifer, Kiki, Kaonashi, Totoro
  (stiker kiriman Bagas, bernama, bisa dipilih/favorit/dicari). Hanya di
  flavor personal (`src-personal` + `assets-personal`); APK komersial
  terverifikasi nol aset dan nol string dex Ghibli/Pokemon/Gundam.
- Beranda dirombak mengikuti mockup referensi pilihan Bagas: header logo
  hijau + judul "Stiker Baterai" dua warna + subtitle + tombol cari/lonceng
  lingkaran (berfungsi), kartu pratinjau panel hitam besar (karakter besar
  meluk pill hijau, footer nama/Aktif/persen/tema), chip kategori berikon,
  tile pastel 3 kolom dengan pill berwarna + chip jam + nama/gaya/persen/hati,
  tombol hijau besar "Terapkan Stiker →", navigasi bawah Beranda/Karakter/
  Tema/Atur. Preview: `preview/ui-v25-beranda.png` (mockup dari aset asli).
- APK: `release/custom-battery-commercial-v10.apk` (1.339.354 B),
  `release/custom-battery-personal-v10.apk` (1.812.299 B).

## v2.6 (versionCode 11)
- UI 1:1 mengikuti referensi toko stiker pilihan Bagas: header logo/judul,
  panel pratinjau hitam besar + baris "Tampilan langsung...", chip kategori
  berikon gambar (paw/kucing/kubus/berlian/bola/daun/koin/hati/bintang),
  tile pastel, tombol Terapkan inset, navigasi bawah pill di belakang ikon.
- Latar mesh pastel lembut (krem + blob pink/kuning/mint + bintik paw/bintang
  samar), gradien + bayangan di tombol/kartu/chip/tile/pill baterai/logo,
  tombol utama gradien hijau #12A150→#0B7A43 + state tekan + skala.
- Font Baloo 2 (SIL Open Font License 1.1) di seluruh UI dan jam/persen
  status bar: bobot statis 500/600/700/800 hasil instansiasi variable font,
  di-subset Latin+simbol, di `assets/fonts/`.
- Haptik: ketuk tile/chip/navigasi/hati/tema, konfirmasi Terapkan, sakelar,
  tick slider (throttle 70ms). Ikut setelan sistem, tanpa izin VIBRATE.
- Ikon status bar digambar ulang geometri stok: Wi-Fi 3 busur konsentris +
  titik, sinyal 4 bar naik alas sejajar, ukuran lebih kecil dari jam,
  pill baterai gradien + highlight.
- Auto-hide: toggle Atur > Perilaku "Sembunyi saat video/game fullscreen"
  (deteksi bounds jendela aplikasi + status bar sistem hilang, debounce
  300ms), "Sembunyi saat landscape" (fallback paling andal), dan panel
  notifikasi/lock screen. Tidak sembunyi di aplikasi sendiri/launcher.
  Deteksi fullscreen bersifat heuristik bounds jendela; sebagian aplikasi
  bisa lolos, landscape adalah cadangan andalnya.
- Personal: kategori Crypto (Bitcoin, Ethereum, Solana) dari zip kiriman
  Bagas, 384px terkuantisasi. Komersial tetap bersih dari semua nama/aset
  personal termasuk crypto.

## v2.7 (versionCode 12)
- Auto-hide game non-immersive: screenshot Bagas (Pokemon TCG Pocket
  portrait, jendela di bawah status bar) membuktikan deteksi fullscreen
  tidak pernah terpicu. Sekarang paket aplikasi terdepan dilacak dari
  event jendela aksesibilitas (SystemUI diabaikan, paket terakhir
  dipertahankan bila event tanpa paket) dan bar sembunyi bila
  `ApplicationInfo.category == CATEGORY_GAME` — toggle Atur > Perilaku
  "Sembunyi di aplikasi game", default nyala.
- "Sembunyi di aplikasi tertentu": pemilih daftar aplikasi launcher
  (ikon + nama + centang, tersimpan), untuk video/game yang kategorinya
  kosong. Tanpa QUERY_ALL_PACKAGES (cukup `<queries>` MAIN/LAUNCHER).
  Toggle fullscreen + landscape tetap ada; tidak sembunyi di aplikasi
  sendiri/launcher/SystemUI; debounce 300ms.
- Ikon notifikasi di bar: `BarNotificationListener`
  (NotificationListenerService) menggambar ikon kecil notifikasi aktif
  sesudah jam, maks 5 + titik overflow, satu per aplikasi, ringkasan
  grup & layanan foreground dilewati, ikon monokrom diwarnai warna bar.
  Hanya ikon + paket yang dipakai; isi notifikasi tidak dibaca/disimpan.
  Perlu diaktifkan pengguna di Pengaturan > Akses notifikasi (baris
  penjelasan + tombol di Atur > Perilaku, status terdeteksi jujur).
  Toggle "Tampilkan ikon notifikasi" default nyala.
- APK: `release/custom-battery-commercial-v12.apk` (1.417.485 B),
  `release/custom-battery-personal-v12.apk` (1.931.629 B, juga
  `your_files/custom-battery/CustomBatteryPersonal.apk` + `.zip`).

## v2.8 (versionCode 13) — semua enhance kecuali karakter per aplikasi
- Animasi charging: layar sesaat (karakter besar melompat, persen Baloo 2,
  partikel bintang) saat charger dicolok dan saat baterai penuh
  ("Baterai penuh!"), hilang ~4 detik atau diketuk; tidak muncul saat
  layar mati/terkunci. Toggle Atur > Fitur "Animasi saat ngecas", default nyala.
- Tema otomatis siang/malam: mengikuti mode gelap sistem atau jam
  18.00-06.00. Tema siang default Susu, malam default Arang; ketuk tema
  di menu Tema saat otomatis aktif untuk mengisi slot siang/malam yang
  sedang berjalan. Toggle default nyala.
- Dynamic island: pil hitam di sekitar kamera depan (karakter + persen),
  mengembang 3,5 detik saat notifikasi masuk (ikon + nama aplikasi saja)
  atau charger dicolok. Opt-in (toggle default mati supaya tidak dobel
  dengan bar), slider lebar/geser X/Y di Atur > Fitur untuk kalibrasi
  posisi kamera. Sentuhan tembus.
- Karakter hidup: goyang halus di bar, lompat gembira saat ngecas,
  terkulai + keringat saat baterai <20%, bintang saat penuh, kedip
  squash sangat tipis tiap ~4 detik. Toggle default nyala; animasi
  berhenti saat bar tersembunyi/layar mati.
- Widget layar utama 2x2 (bisa di-resize): karakter + persen asli,
  ketuk membuka app. Update periodik 30 menit, saat charger
  dicolok/dilepas, dan langsung dari service saat persen berubah.
- APK: `release/custom-battery-commercial-v13.apk` (1.507.839 B),
  `release/custom-battery-personal-v13.apk` (2.021.981 B, juga
  `your_files/custom-battery/CustomBatteryPersonal.apk` + `.zip`).
  Preview: `preview/charging-v28.png`, `preview/island-v28.png`,
  `preview/widget-v28.png`.

## v2.9 (versionCode 14) — preset gaya bar + perbaikan preview
- 8 preset sekali ketuk di menu Tema (di atas daftar tema): Minimal
  Bersih, Kawaii Pastel, Neon Gaming, Gelap Pro, Retro, Alam Segar,
  Permen, Monokrom. Kartu preset menampilkan pratinjau bar mini hidup
  (karakter + persen asli) dengan nilai preset; ketuk menerapkan
  seketika + haptik: tema siang+malam, radius & gradien pill
  (datar/halus/kuat), skala karakter, jarak ikon, opasitas, gaya jam
  (medium/semibold/bold/extrabold), karakter hidup on/off. Tema
  otomatis tetap jalan (kedua slot terisi); ubah manual sesudahnya
  tetap bisa dan melepas tanda preset aktif. Preset hanya memakai
  tema gratis, terbuka di kedua flavor.
- Artefak persen dobel di preview island v2.8 hanya ada di gambar
  PIL (kode IslandView menggambar persen sekali); preview island dan
  charging digambar ulang bersih. Preview preset:
  `preview/presets-v29.png`.
- APK: `release/custom-battery-commercial-v14.apk` (1.511.935 B),
  `release/custom-battery-personal-v14.apk` (2.026.078 B, juga
  `your_files/custom-battery/CustomBatteryPersonal.apk` + `.zip`).

## v3.0 (versionCode 15) — 3 preset benchmark, beda struktur
- Preset dipangkas dari 8 menjadi TIGA, masing-masing beda struktur
  gambar (bukan sekadar warna), terinspirasi bahasa desain status bar
  terkenal dengan nama generik di UI:
  1. **Pill Bersih** — bar putih/hitam polos, karakter kecil, persen
     teks bersih di samping pill baterai ramping membulat + nub, fill
     solid tanpa gradien/outline tinta, jam medium kecil, jarak lega,
     tanpa animasi.
  2. **Material Pastel** — latar bar gradien pastel tonal
     (pink-krem-mint; versi malam tonal gelap), karakter BESAR
     menimpa kapsul gemuk bergradien pink + outline putih + bayangan,
     persen extrabold di dalam, jam extrabold besar, karakter hidup.
  3. **Dot Matrix** — bar hitam pekat, jam angka dot-matrix 3x5 +
     titik merah, karakter dikelilingi cincin titik, baterai kotak
     berisi grid titik 10x3 bersegmen (menyala sesuai persen, merah
     saat <20%), persen monospace, aksen titik merah.
- Kartu preset kini satu kolom besar (pratinjau bar 56dp) supaya
  bedanya langsung kelihatan. Gaya juga berlaku di widget; tile grid
  dan panel pratinjau besar tetap gaya klasik. Slider/tema manual
  sesudah preset tetap bekerja di atas gaya itu.
- APK: `release/custom-battery-commercial-v15.apk` (1.511.934 B),
  `release/custom-battery-personal-v15.apk` (2.026.077 B, juga
  `your_files/custom-battery/CustomBatteryPersonal.apk` + `.zip`).
  Preview: `preview/presets-v30.png`.

## v3.1
Auto-hide game/video diperkuat (pelacakan paket terdepan tidak lagi tertimpa overlay sendiri, polling 1 detik, landscape/fullscreen lebih andal) + baris diagnostik dan tombol "Sembunyikan di aplikasi terakhir" di Atur > Perilaku. Ikon petir charging sekarang di dalam pill, di kiri persen.

## v3.2
Perbaikan force close v3.1: definisi drawBolt yang hilang dilengkapi,
build.sh kini menggagalkan build bila javac error dan memverifikasi
class inti di dex. Pengaman exception di service/widget/preview,
pencatat crash terakhir tampil di Atur > Tentang.

## v3.3 (versionCode 18) — preset Klasik, Pill Bersih terukur, Dot Matrix dihapus, ikon notifikasi diperbaiki
- Preset final TIGA: **Klasik** (gaya bawaan lama sebelum preset,
  nilai default lama persis, kartu pertama; pengguna lama yang masih
  gaya klasik otomatis tercentang Klasik), **Pill Bersih**,
  **Material Pastel**. Dot Matrix dihapus total (kartu + kode gambar
  jam/baterai dot-matrix); pengguna yang sedang memakainya
  (styleMode 3) dimigrasi ke Klasik.
- Pill Bersih: persen sebelumnya bisa keluar bar/tertutup ikon karena
  posisi persen dihitung dari fraksi lebar unit tetap. Sekarang unit
  diukur dari segmennya (karakter | persen "100%" | pill | nub) lewat
  `CharacterRenderer.measureUnitWidth`, BarView memesan ruang
  Wi-Fi+sinyal+jarak sebelum menggambar unit dan meng-clamp tepi
  kanan unit di dalam bar walau offset kalibrasi digeser. Bila sempit,
  pill/karakter/jarak/teks menyusut berurutan. Klasik & Material:
  teks persen + petir di-fit ke dalam pill (termasuk 100% charging);
  widget/animasi charging/tile memakai lebar terukur yang sama.
- Ikon notifikasi: akses sudah aktif tapi ikon tidak muncul.
  Perbaikan: notifikasi foreground-service/ongoing tidak lagi dibuang
  (status bar bawaan menampilkannya; membuangnya bisa menyaring habis
  semua ikon), ringkasan grup dipakai sebagai fallback bila tidak ada
  anak grup, ikon kecil resource paket lain dimuat dengan resource
  paket pemiliknya (`getDrawableForDensity` via package context),
  bitmap kosong ditolak, `onNotificationRankingUpdate` ikut refresh,
  listener meminta rebind bila akses aktif tapi terputus (mis. sesudah
  update APK; v3.1 yang dex-nya tidak lengkap juga merusak listener).
  Diagnostik di Atur > Perilaku: "Akses notifikasi: aktif/belum.
  Ikon terdeteksi: X dari Y notifikasi aktif." Tetap hanya ikon,
  isi/teks notifikasi tidak dibaca/disimpan.
- Preview: `preview/presets-v33.png` (bar 28dp asli, 100% charging,
  lebar sempit 213dp, ikon notifikasi sesudah jam).
- APK: `release/custom-battery-commercial-v18.apk`,
  `release/custom-battery-personal-v18.apk` (juga
  `your_files/custom-battery/CustomBatteryPersonal.apk` + `.zip`).

## v3.4 (versionCode 19) — branding Stickery final: ikon Flat A + maskot Oyen
- Nama aplikasi: **Stickery** (label launcher komersial "Stickery",
  personal "Stickery Personal"; judul header "Stickery", subtitle
  "Stiker Baterai · status bar lucu, baterai gemas!"). Judul Play
  Store nanti: **"Stickery: Stiker Baterai"**.
- Label layanan: "Stickery — status bar bertema" (aksesibilitas),
  "Stickery — ikon notifikasi di bar" (notifikasi).
- Ikon terpilih pemilik: **Flat A** (wajah kucing oren peluk baterai
  hijau, latar krem; artwork flat pertama ditolak, tidak dipakai).
  Adaptive icon (`res/mipmap-anydpi-v26/ic_launcher.xml` +
  `ic_launcher_round.xml`, latar krem #FEF7DC, foreground cutout
  transparan isi 62% kanvas = zona aman, telinga/paw/baterai tidak
  terpotong mask lingkaran/squircle) + ikon legacy & round PNG semua
  density (mdpi-xxxhdpi). Logo header Beranda memakai ikon yang sama
  (`ic_logo`, klip sudut membulat).
- Maskot **Oyen**: karakter bawaan baru kategori Flat (gratis),
  cutout transparan kepala + dua paw dari artwork ikon (baterai hijau
  artwork dibuang, paw diekstrak dan ditempel di bawah kepala),
  `assets/chars/flat_oyen.png` 384px. Default karakter instalasi
  baru; pilihan tersimpan pengguna lama tidak diubah (fallback
  "kembali ke bawaan" juga Oyen). Total karakter original 49.
- Preview: `preview/stickery-v34.png` (mask lingkaran/squircle/kotak
  membulat + ukuran kecil, header, bar Klasik Oyen memegang pill).
- APK: `release/custom-battery-commercial-v19.apk` (1.611.810 B,
  sha256 8c0d8ef6…), `release/custom-battery-personal-v19.apk`
  (2.125.953 B, sha256 eb233355…, juga
  `your_files/custom-battery/CustomBatteryPersonal.apk` + `.zip`).
  apksigner v2+v3, sdk 26/target 34, izin hanya ACCESS_NETWORK_STATE
  + ACCESS_WIFI_STATE, canRetrieveWindowContent=false, komersial
  49 karakter original + 0 aset personal, scan nama
  Pokemon/Gundam/Ghibli/Crypto NONE; personal 49+27.

## v3.5
Persen Material Pastel/Klasik di dalam kapsul+bar (segmen terukur,
digambar setelah karakter); toggle "Karakter bergerak" di Tema + Atur
(preset tidak mengubahnya, mati = diam total); skala default lebih
kecil (Klasik 82/Pill 78/Material 88, migrasi sekali, slider 70-120);
Oyen dihapus dari katalog/default (48 karakter, default Kucing Oren
chibi), ikon Flat A + nama Stickery tetap; kartu karakter tidak diubah.

## v3.6 (versionCode 21) — dynamic island tidak muncul
- Pil hitam kecil di screenshot pemilik adalah island bawaan OriginOS, bukan Stickery; island Stickery tidak tampil karena ikut sembunyi konteks bar dan bisa tertutup bar yang ditambah ulang.
- Island kini hanya sembunyi saat lock screen, panel notifikasi terbuka, atau landscape; tidak ikut auto-hide game/fullscreen/daftar pilihan. Island selalu diangkat di atas bar.
- Expanded notifikasi menyusut 3,5 dtk setelah terakhir, maks 7 dtk total walau beruntun (jaring pengaman polling 1 dtk). Karakter fallback + label "Notifikasi" memastikan pil tidak pernah kosong; persen selalu digambar.
- Diagnostik baru Atur > Fitur: "Status island: aktif/tersembunyi (alasan)/mati".

## v3.7 (versionCode 22) — Screen Pet standalone
Pet berdiri sendiri (toggle sendiri, jalan walau bar mati): Kucing Oren
Realistis + Chibi Kucing/Kodok/Panda, aset pose khusus di assets/pets
(idle/walk1/walk2/sleep/happy/tired; realistis: happy=stretch,
tired=manjat). Perilaku ala benchmark Shimeji: jalan tepi bawah,
manjat pinggir, duduk, tidur (lama tak disentuh/baterai sangat rendah),
lemas <20%, ketuk=lompat senang, seret, lempar+fisika jatuh, plafon di
bawah status bar. Jendela overlay seukuran pet; mode hantu sentuhan
tembus; sembunyi saat ngetik/game/fullscreen/lock (toggle). Menu Pet
dari kartu Beranda atau Atur > Fitur; nav utama tetap 4.

## v3.8 (versionCode 23) — defringe pet + Pikachu personal
24 pose pet diproses ulang dari sprite sheet: alpha matting jarak-putih,
defringe/erode tepi, despill warna tepi, bayangan lembut/strip putih/
genangan dihapus, serpihan sel tetangga dibuang; bulu putih panda dan
perut krem tetap utuh. Contact sheet latar gelap berlabel:
`preview/pets-contact-v38.png` (+ zoom gelap/terang). Pet Pikachu
(6 pose, border stiker putih dibuang) hanya flavor personal
(`assets-personal/pets`, katalog via PersonalCatalog.petIds/petNames);
komersial 0 aset/nama Pikachu. Perilaku/menu pet tidak berubah.

## v3.9 (versionCode 24) — Pikachu anime + kucing realistis ekor utuh
- Pet Pikachu (personal saja) diganti sheet anime cel-shading: mata simetris semua pose, defringe sama, 6 pose di `assets-personal/pets/`.
- Pet kucing realistis diganti sheet baru ekor utuh semua pose; slice crop longgar (pose stretch diperluas ke atas), skala seragam antarpose, margin lega (fit 336/384, anchor bawah 372) supaya ekor tidak kepotong di aset/jendela pet.
- Preview: `preview/pets-contact-v39.png` (latar gelap). Komersial tetap bersih: scan dex pokemon/pikachu/dll = NONE, 0 aset pikachu.

## v4.0 (versionCode 25) — pet chroma-key transparan bersih
- Kucing realistis + Pikachu (personal) dari sheet chroma-key magenta/hijau:
  key-out warna + despill + defringe, komponen utuh dari sheet penuh,
  aset 512px/pose. Preview `preview/pets-contact-v40.png` +
  `preview/pets-zoom-v40-dark.png`. Komersial scan NONE.

## v4.1 (versionCode 26) — unit menyatu lagi + pet jalan/manjat beneran
- Regresi preset diperbaiki: ukuran karakter pra-preset dipulihkan
  (cap w*0,42 layout terukur membuat wajah terpisah dari pill),
  overlap karakter di atas tepi kiri pill 42% di Klasik, Pill Bersih
  (persen kini di dalam pill), Material Pastel, tile, widget, preview.
  Persen+petir tetap utuh di dalam pill termasuk 100% charging.
- Pet: kucing realistis 4 frame walk cycle + 4 frame climb cycle
  (chroma-key magenta, anchor tanah seragam), frame terikat jarak
  tanah/vertikal (anti kaki meluncur) + bob badan. Chibi/Pikachu:
  frame bergantian terikat jarak + bob/miring; manjat tegak menghadap
  penonton (rotasi lama membuat Pikachu terbalik di dinding kiri).
- Bug tidur selamanya diperbaiki (cek inaktivitas 90 detik selalu
  benar lagi setelah tidur); loop pet dipastikan hidup saat tampil;
  diagnostik Status pet menampilkan state (jalan/diam/tidur/dll).
- Mode tampil pet di Pet > Perilaku: Semua aplikasi (default) /
  Layar utama saja / Pilih aplikasi (picker launcher). Mode layar
  utama & pilihan tetap tampil di aplikasi Stickery sendiri; sembunyi
  saat ngetik/game/fullscreen tetap berlaku; alasan tampil di
  diagnostik Status pet.

## v4.2 (versionCode 27) — ikon notifikasi diperbaiki + tombol tes
- Semua notifikasi aplikasi tampil di bar (termasuk Muse dan
  notifikasi tes Stickery sendiri), satu ikon per aplikasi.
- Atur > Perilaku: baris diagnostik (akses, listener, mentah ->
  sesudah saring -> ikon siap -> digambar, error terakhir) dan
  tombol **Tes ikon notifikasi**. Android 13+ akan meminta izin
  notifikasi sekali saat tombol ditekan; izin itu hanya untuk
  notifikasi tes. Ketuk tombol lagi untuk mencabut notif tes.
- Listener menyambung ulang otomatis sesudah update APK.

## v4.3 (versionCode 28) — ukuran bar dirapikan
Skala optik seragam ala status bar stok di bar 28dp: jam 14dp semua
preset, kotak ikon notifikasi/Wi-Fi/sinyal 16dp, skala unit 84 dan
jarak ikon 7 di semua preset, karakter/pill/persen/petir proporsi
konsisten antar preset. Isi alpha karakter dan ikon notifikasi
dipaskan ke kotaknya tanpa mengubah aspek (tidak gepeng).
Preview: preview/bar-sizes-v43.png.

## v4.4 (versionCode 29) — panda pet dihapus, jalan 8 arah, tidur kelihatan
- Panda Chibi dihapus dari Screen Pet saja (tile + 6 aset pose);
  pilihan pet panda lama dimigrasi ke Kucing Oren Realistis.
  Karakter baterai panda (chibi/3D/flat) tetap ada.
- Toggle Pet > Perilaku "Jalan diagonal (8 arah)" default nyala:
  pet jalan lurus + diagonal ala karakter game, memantul di tepi,
  ganti arah tiap sesi jalan, badan miring mengikuti lereng,
  hadap kiri/kanan flip, siklus kaki terikat jarak. Toggle mati =
  jalan horizontal tepi bawah seperti semula. Manjat/tidur/hide
  mode tetap jalan.
- Tidur berkala yang kelihatan: sekitar 50 detik setelah pet
  dimuat/terakhir bangun pet tidur 45 detik (pose meringkuk +
  Zzz naik + napas halus), bangun diketuk atau sendiri lalu
  jalan lagi; tidur berikutnya ~75 detik kemudian. Baterai
  <12% juga tidur. Preview preview/pet-sleep-v44.png.

## v4.5 (versionCode 30) — opasitas default 100 + ukuran jam
- Opasitas latar bar default **100%** (sebelumnya 92): instalasi baru
  langsung 100, pengguna lama dimigrasi sekali ke 100 (flag
  `opacityV45`), sesudah itu slider 55–100 di Tema dihormati.
  Preset Klasik kini juga 100 (semua preset 100); reset kalibrasi
  kembali ke 100.
- Slider **Ukuran jam** di Tema > Jam: 10–20, default 14 (proporsi
  stok v4.3 pada bar 28dp). Live di bar asli, pratinjau Tema,
  kartu preset, dan panel besar Beranda; tersimpan; preset tidak
  menimpa ukuran jam pilihan pengguna.

## v4.6 (versionCode 31) — affordance UI + ukuran seragam kecil + slider ukuran
- Tombol jelas "Nyalakan akses notifikasi" / "Buka akses notifikasi" di
  Atur > Perilaku (dialog privasi dulu, lalu Pengaturan akses notifikasi);
  baris diagnostik tetap ada.
- Audit affordance: semua baris ketuk (list/action/switch/radio/picker/
  nav/pet entry) ripple foreground + chevron hijau besar; tombol teks polos
  jadi tombol berbingkai terisi; label kata kerja ("Pilih aplikasi tempat
  bar sembunyi", "Buka Screen Pet", "Buka panduan…", tombol "Pilih
  aplikasi tempat pet muncul"); Lihat Semua/Kembali jadi pill.
- Ukuran default seragam kecil: ikon notifikasi 13dp, wifi/sinyal 13dp,
  jam efektif 12,5, skala karakter/baterai 76, jarak ikon 6. Migrasi
  sekali dari nilai default lama; nilai manual utuh.
- Tema > Ukuran: slider Ukuran jam, Ukuran ikon notifikasi (9–18),
  Ukuran wifi/sinyal (9–18), Ukuran karakter/baterai (70–120), tombol
  "Reset ukuran ke bawaan". Live di bar + pratinjau.
- Preview: `preview/affordance-v46.png` (mockup PIL sebelum/sesudah).

## v4.7 (versionCode 32) — default ukuran pilihan pemilik
- Default bar: **jam 12, ikon notifikasi 10dp, wifi/sinyal 10dp,
  karakter/baterai 76**, jarak ikon 6 — persis ukuran yang dipilih
  pemilik di perangkatnya. Pengguna lama dimigrasi sekali ke nilai
  ini (flag `sizesV47`); sesudah itu slider Tema > Ukuran bebas
  diubah dan tidak ditimpa lagi.
- Preview: `preview/bar-sizes-v47.png`.

## v4.8 (versionCode 33) — Tentang profesional
Halaman Tentang (Atur): logo Flat A, "Stickery: Stiker Baterai",
Versi 4.8, oleh bgsfntsy, deskripsi satu kalimat, daftar fitur ringkas,
catatan privasi (aksesibilitas hanya menggambar bar, notifikasi hanya
ikon, isi tidak dibaca/disimpan, tidak mengirim data), kredit font
Baloo 2 SIL OFL 1.1. Tanpa tautan kontak/GitHub palsu.
Preview: preview/about-v48.png.

## v4.9 (versionCode 34) — ikon chip sesuai + panel pratinjau skala asli + impor mudah
- Chip kategori: Gundam kini kepala mecha generik antena V-fin (sebelumnya
  jatuh ke bintang generik), Ghibli roh hutan berpayung daun (sebelumnya
  daun polos), Milikku folder stiker (sebelumnya bintang), Flat lapisan
  bentuk datar. Semua/A paw, Chibi wajah kucing, 3D kubus, Pokemon bola,
  Crypto koin B, Favorit hati sudah sesuai dan dipertahankan. Kode bersama
  hanya memakai hash kategori, nama personal tidak masuk APK komersial.
- Panel pratinjau besar Beranda: strip status bar asli skala 2x (56dp)
  digambar layout drawBar yang sama dengan bar perangkat/Tema/preset
  (skala seragam dari acuan 28dp), jadi jam/ikon notifikasi/wifi/sinyal/
  unit proporsional dan tidak tumpang tindih. Panel lama (ikon 20dp +
  unit 62% panel) dihapus.
- Impor stiker: tombol "＋ Impor Stiker" di Beranda dekat Pilihan Stiker
  dan di atas halaman Karakter, plus tile Impor Stiker selalu pertama di
  grid semua kategori; semuanya langsung membuka pemilih gambar.
- Preview: preview/chips-v49.png, preview/panel-preview-v49.png.

## v5.0 (versionCode 35) — impor transparan + pratinjau tidak tumpang tindih
- Impor stiker: alpha PNG dipertahankan; gambar opak berlatar putih
  dibersihkan flood-fill dari tepi (putih di dalam subjek aman),
  trim + kanvas transparan 384px, simpan PNG. Stiker lama berlatar
  putih dimigrasi sekali saat dimuat. Kotak/squircle putih di
  belakang stiker impor dihapus dari renderer.
- Bar/pratinjau: sisi kanan (unit terukur + wifi + sinyal) dipesan
  dulu; ikon notifikasi dibatasi sisa ruang + titik overflow;
  margin kalibrasi dibatasi di pratinjau berskala; strip panel
  Beranda 44dp. Unit menyusut proporsional di bar sempit.
- Preview: preview/import-preview-v50.png.

## v5.1 (versionCode 36) — pet dari gambar sendiri
- Halaman Pet: tombol "＋ Pet dari gambar sendiri" (mis. foto idol).
  Alpha dipertahankan; latar putih/terang dibuang flood-fill dari
  tepi; trim + PNG transparan 512px anchor bawah, tersimpan lokal
  files/custompets (tidak dibundel, tidak dikirim).
- Picker: Petku, Petku 2, dst (beberapa pet kustom), tekan lama
  untuk hapus (file galeri asli aman). Satu pose: jalan 8 arah
  bob/miring/squash, manjat tegak, tidur Zzz, ketuk lompat,
  seret/lempar, mode hantu + Pet muncul di. Foto tidak dicerminkan.
- Preview: preview/custom-pet-v51.png.

## v5.2 (versionCode 37) — dropdown tips gambar pet
- Halaman Pet: dropdown "Tips gambar pet terbaik" di bawah tombol
  Pet dari gambar sendiri (chevron buka/tutup, tertutup default):
  PNG transparan terbaik, latar putih/terang polos paling bersih,
  latar ramai potongan terbatas, seluruh badan, foto tidak
  dicerminkan, gambar tersimpan lokal tidak dikirim, hak cipta
  tanggung jawab pengguna, tekan lama Petku untuk hapus.
- Halaman Karakter: dropdown sama "Tips impor stiker terbaik"
  di bawah tombol Impor Stiker.
- Preview: preview/pet-tips-dropdown-v52.png.
