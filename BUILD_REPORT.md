# Build Report — Custom Battery v1

Tanggal build: 2026-12-16

## Yang dibangun

Dua APK Android asli dari satu codebase Java murni (tanpa Gradle/AndroidX),
dibangun manual dengan aapt2 + javac + d8 + zipalign + apksigner.
Toolchain dipasang lokal di `tools/` (Temurin JDK 17.0.21, Android platform 34,
build-tools 34.0.0) karena VM awalnya tidak punya Java/Android SDK.
Catatan: sdkmanager tidak bisa lewat proxy VM (butuh auth), jadi paket SDK
diunduh langsung via curl dari dl.google.com — hasil akhirnya sama.

| Flavor | File | Package | Label | Ukuran |
|---|---|---|---|---|
| Komersial | `release/custom-battery-commercial-v1.apk` | `id.bagas.custombattery` | Custom Battery | 29.165 byte |
| Personal | `release/custom-battery-personal-v1.apk` | `id.bagas.custombattery.personal` | Custom Battery Personal | 29.165 byte |

Keduanya bisa terpasang berdampingan di HP yang sama.

## Fitur v1

- Grid karakter kategori Trending / Cute / Football / Space / Favorit / Punyaku,
  karakter original memakai emoji sistem (kucing, panda, kelinci, kodok, robot,
  rubah, bola, trofi, roket, planet, dll). Favorit dengan hati.
- Preview mockup status bar dengan stiker terpilih + **persen baterai asli HP**
  (`BatteryManager` EXTRA_LEVEL/EXTRA_SCALE), diperbarui langsung tiap
  `ACTION_BATTERY_CHANGED`, ikon ⚡ saat charging.
- Slider ukuran stiker, geser dari kanan, geser dari atas; 8 pilihan warna pill baterai;
  toggle animasi charging. Perubahan langsung diterapkan ke overlay yang sedang jalan.
- Impor stiker dari HP (PNG/JPG/GIF/WebP) ke internal storage, tampil di kategori
  Punyaku. Ini jalur pack personal (Pokemon dll): aset diimpor sendiri oleh Bagas,
  lokal di HP, **tidak pernah dibundel** ke APK mana pun.
- Overlay foreground service `TYPE_APPLICATION_OVERLAY`, `FLAG_NOT_TOUCHABLE`,
  stiker memantul lembut + pill persen baterai asli di kanan atas status bar,
  update tiap perubahan baterai, indikator charging.
- Tombol izin overlay, Apply dengan toast "Set Custom StatusBar Successfully",
  tombol Matikan Overlay, boot receiver menyalakan ulang overlay setelah restart
  kalau sebelumnya aktif.
- Ikon app original digambar sendiri (kucing + baterai, Python PIL).

## Desain UI (skill impeccable-ui-ux + gemini-frontend-design)

Bagas minta UI dibangun pakai skill UI/UX, tanpa AI slop. Aturannya diterjemahkan
ke native Android di `MainActivity`:

- Arah tailored dari subjeknya: toko stiker playful. Latar off-white hangat
  `#FFFBF3`, teks ink `#191D23`, SATU warna utama hijau baterai `#0B7A43`,
  dua aksen (coral `#FF6B5B`, kuning `#FFC53D`). Tanpa gradasi ungu-biru,
  tanpa glassmorphism, tanpa kartu di dalam kartu, tanpa chip/badge dekoratif,
  tanpa statistik palsu.
- App utilitas, tanpa hero marketing: langsung preview status bar besar dengan
  stiker terpilih + persen baterai asli, lalu segmented control kategori,
  grid karakter, kontrol posisi, dan satu aksi utama "Pasang di status bar"
  nempel (pinned) di bawah.
- Tipografi satu keluarga (sans sistem), tiga ukuran teks isi (14/12/11sp),
  label sentence case, copy Indonesia pendek: "Pilih karakter",
  "Geser sampai pas", "Pasang di status bar". Tanpa filler ala AI.
- Tile grid permukaan pastel lembut bergantian, radius dan spacing konsisten,
  state terpilih jelas (ring hijau + tanda centang), hati favorit, target sentuh
  >= 48dp, kontras teks memenuhi WCAG AA.
- Mikro-interaksi: stiker memantul saat dipilih/dipasang, ripple saat ditekan,
  menghormati reduced motion (animasi mati kalau skala animasi sistem 0).
  Emoji hanya sebagai karakternya sendiri, bukan dekorasi UI.
- Gambar pratinjau desain: `preview/ui-preview-mockup.png` — ini **mockup**
  yang digambar setia dengan layout app (PIL), bukan screenshot dari HP asli,
  supaya Bagas bisa menilai desainnya sebelum install.

## Android 16 / iQOO 15R

HP Bagas iQOO 15R, OriginOS 6 / Android 16, 6,59" AMOLED 1260x2750, 459 PPI.
targetSdk 34 berjalan normal di Android 16; foreground service tipe
`specialUse` + subtype property dideklarasikan untuk aturan Android 14/15/16,
izin notifikasi Android 13+ ditangani. Default overlay ditune untuk status bar
punch-hole rapat: stiker 30dp, geser kanan 6dp, geser atas 0dp, tetap bisa
diatur halus pakai slider. README berisi langkah khusus iQOO/vivo: install
dari sumber tidak dikenal, izin tampil di atas app lain, izin notifikasi,
autostart + baterai latar belakang di iManager supaya OriginOS tidak
membunuh overlay.

## Verifikasi (output asli)

```
apksigner verify --verbose (kedua APK):
  Verifies
  Verified using v2 scheme (APK Signature Scheme v2): true
  Verified using v3 scheme (APK Signature Scheme v3): true

aapt2 dump badging commercial:
  package: name='id.bagas.custombattery' versionCode='1' versionName='1.0' compileSdkVersion='34'
  sdkVersion:'26'
  targetSdkVersion:'34'
  application-label:'Custom Battery'
  launchable-activity: name='id.bagas.custombattery.MainActivity'

aapt2 dump badging personal:
  package: name='id.bagas.custombattery.personal' versionCode='1' versionName='1.0' compileSdkVersion='34'
  sdkVersion:'26'
  targetSdkVersion:'34'
  application-label:'Custom Battery Personal'

SHA-256:
  37a216535b0c29382773657ba34b091dec7080a0b3d5be8c603757eb83238768  custom-battery-commercial-v1.apk
  ee3c179e8d851eb2690bc4b51ee68d86b5c5dba4e3d523eb2d0027a02ad9b258  custom-battery-personal-v1.apk
```

Isi APK (`unzip -l`, kedua flavor sama): hanya `AndroidManifest.xml`,
`classes.dex`, `resources.arsc`, satu ikon original
`res/drawable-xxxhdpi-v4/ic_launcher.png`, dan file tanda tangan.
**Tidak ada aset karakter berhak cipta** (Pokemon/Hello Kitty/Minion/Stitch dll)
di dalam APK mana pun.

Permissions (`aapt2 dump permissions`): SYSTEM_ALERT_WINDOW, FOREGROUND_SERVICE,
FOREGROUND_SERVICE_SPECIAL_USE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED.
Tidak ada Accessibility Service.

Belum diuji di HP fisik — verifikasi di atas adalah verifikasi paket/tanda tangan,
bukan uji runtime di perangkat Bagas.

## Kompatibilitas & keterbatasan

- Android saja (bukan iPhone). minSdk 26 (Android 8.0), targetSdk 34 (Android 14).
- Android 13+: izin notifikasi diminta saat Apply (buat notifikasi foreground service).
- Android 14: foreground service tipe `specialUse` dideklarasikan di manifest
  beserta subtype-nya, dan disebut saat `startForeground`.
- Wajib izin "Tampil di atas app lain". Tanpa itu Apply membuka layar izinnya.
- Penghemat baterai OEM (Xiaomi/Oppo/Vivo/Samsung dll) bisa membunuh service;
  user perlu mengizinkan background/autostart / baterai "Tidak dibatasi".
- Posisi notch/status bar beda tiap HP — disediakan slider posisi.
- App fullscreen dapat menutupi overlay (aturan Android).
- GIF impor tampil frame pertama (belum animasi GIF bergerak); emoji bawaan
  tampil mengikuti font emoji HP, jadi gaya gambarnya bisa beda antar merek.
- Signing masih debug key (`debug.keystore`, password `android`) — cukup buat
  install langsung; rilis Play Store nanti perlu release key sendiri, deklarasi
  specialUse FGS + izin overlay di Play Console. Tanpa Accessibility Service,
  risiko penolakan kebijakan jauh lebih kecil.

---

# Build Report — Custom Battery v2.0 (redesign bar-penuh)

Tanggal build: 2026-12-16. versionCode 4, versionName 2.0 (v1.2/versionCode 3
sempat dibangun lokal tapi tidak pernah dikirim; nomornya dilewati).

## Kenapa redesign

Benchmark app sejenis (`workspace/research_notes/custom-battery-benchmark-20261216-0738/report.md`)
membuktikan fondasi v1 salah: `TYPE_APPLICATION_OVERLAY` berada di bawah
status bar, jadi overlay tidak akan pernah menutupi ikon baterai sistem
dengan bersih (gejala di iQOO 15R: stiker terpotong di atas, ikon lama
mengintip di bawah pill). Semua kompetitor memakai Accessibility Service.
Keputusan owner setelah diskusi benchmark: bar-penuh, karakter vektor cute
original, impor stiker masuk komersial juga, monetisasi rewarded opt-in +
beli sekali, fokus bar+ikon (tanpa pet/island/troll).

## Arsitektur v2

- `BarAccessibilityService` — jendela `TYPE_ACCESSIBILITY_OVERLAY` selebar
  layar setinggi status bar (`status_bar_height` dimen + delta kalibrasi),
  flag `NOT_FOCUSABLE|NOT_TOUCHABLE|LAYOUT_IN_SCREEN`, cutout mode ALWAYS
  (API 28+). Auto-hide fullscreen/shade via `TYPE_WINDOW_STATE_CHANGED` +
  `TYPE_WINDOWS_CHANGED` (hanya bounds/tipe jendela, bukan isi layar) dan
  lock screen via KeyguardManager + receiver screen on/off/user-present.
  Battery/time receiver, listener SharedPreferences untuk update live.
- `BarView` — menggambar bar-penuh: latar tema opak, jam, Wi-Fi
  (ConnectivityManager), sinyal, ikon terpadu kanan ≤ ~76dp. Dipakai juga
  sebagai preview di app (`UnitView` untuk sel grid).
- `CharacterRenderer` — ikon terpadu berlapis: badan pill + fill mask +
  persen di dalam + kepala karakter menimpa tepi kiri + bolt charging +
  ekspresi per level. Stiker impor: mask squircle + outline putih + shadow
  di anchor yang sama.
- `Characters` — 18 karakter vektor original + 8 tema bar, semua digambar
  programatis; tidak ada aset gambar karakter di APK.
- `Stickers` — impor lokal: center-crop persegi, skala 320px, PNG di
  internal storage. Pilihan satu model `builtin:id | custom:id`, fallback
  ke bawaan bila file hilang.
- `MainActivity` — preview bar live (persen asli), status layanan jujur
  (deteksi `ENABLED_ACCESSIBILITY_SERVICES`), disclosure + consent sebelum
  membuka Pengaturan Aksesibilitas, panduan restricted-settings + OEM
  iQOO/vivo, satu grid (Semua/Favorit/Milikku/Hewan/Fantasi) ketuk-langsung
  -apply + Urungkan + "Kembali ke bawaan", tema, kalibrasi 6 slider + reset,
  sakelar master + auto-hide, dialog Premium jujur (tanpa SDK iklan/IAP;
  personal semua terbuka via deteksi package `.personal`).
- Dihapus: `OverlayService`, `BootReceiver`, permission
  `SYSTEM_ALERT_WINDOW`/`FOREGROUND_SERVICE*`/`POST_NOTIFICATIONS`/
  `RECEIVE_BOOT_COMPLETED`. Tersisa `ACCESS_NETWORK_STATE`.
  `isAccessibilityTool` tidak diset.

## Hasil build & verifikasi (2026-12-16)

| Flavor | File | Package | Ukuran | SHA-256 |
|---|---|---|---|---|
| Komersial | `release/custom-battery-commercial-v4.apk` | `id.bagas.custombattery` | 41.539 byte | `099d7a66938467d2cde1d3507911107076748b1ac57923d1b2f7c7e185399d7a` |
| Personal | `release/custom-battery-personal-v4.apk` | `id.bagas.custombattery.personal` | 41.540 byte | `421eb94574177b445a0e81a3f4c6978abdbc05a457c04dd26de8756753df635d` |

- `./build.sh` sukses; `apksigner verify` lolos kedua APK (v2+v3 scheme).
- `aapt2 dump badging`: versionCode 4, versionName 2.0, sdkVersion 26,
  targetSdkVersion 34, label & launchable activity benar.
- `aapt2 dump xmltree` manifest: service `BarAccessibilityService` dengan
  `BIND_ACCESSIBILITY_SERVICE`, intent-filter AccessibilityService, meta-data
  `@xml/accessibility_service_config`; satu-satunya uses-permission
  `ACCESS_NETWORK_STATE`.
- `unzip -l`: 8 file (manifest, ikon launcher original, config aksesibilitas,
  resources.arsc, classes.dex, tanda tangan). Tidak ada aset karakter
  berhak cipta di kedua flavor.
- Preview mockup: `preview/ui-preview-v2.png` (gambar PIL, bukan screenshot).

## Batasan jujur / belum terverifikasi

- **Belum diuji di iQOO 15R asli.** Perilaku OriginOS 6 terhadap accessibility
  overlay, tinggi bar/punch-hole persis, dan auto-hide fullscreen/shade
  adalah heuristik yang perlu dibuktikan di perangkat owner.
- Sinyal digambar generik (4 bar); level sinyal asli butuh permission telepon
  yang sengaja tidak diminta. Wi-Fi hanya status tersambung/tidak.
- Iklan rewarded & IAP beli-sekali baru struktur UI + dialog jujur; belum ada
  SDK. Rilis Play Store komersial butuh deklarasi Accessibility Service,
  release keystore, privacy policy, listing + video demo.
- Signing masih debug keystore.

## v2.1 build (versionCode 6)

- Slider opasitas latar bar 55–100% (default 92%), persist di Prefs
  `barOpacity`, preview + service live lewat listener pref yang sama.
- `NetStatus`: Wi-Fi RSSI asli + seluler dBm API 31+ → 0–4 bar;
  permission baru hanya `ACCESS_WIFI_STATE` (normal).
  `canRetrieveWindowContent=false` dipertahankan (Play Protect).
- Output: `release/custom-battery-commercial-v6.apk` +
  `release/custom-battery-personal-v6.apk`, apksigner v2+v3 lolos,
  badging versionCode 6 / 2.1 / sdk 26 / target 34.
- Belum terverifikasi di perangkat: akurasi bar vs ikon sistem OriginOS
  dan ghosting ikon lama pada opasitas rendah perlu screenshot Bagas.

## v2.2 build (versionCode 7) — redesain profesional

- Skill dipakai: impeccable-ui-ux + gemini-frontend-design (satu primary
  hijau, aksen koral/kuning, tanpa gradien ungu-biru/glassmorphism/kartu
  bersarang/chip dekoratif, 3 ukuran teks body, target sentuh 48dp),
  digabung pola benchmark (preview live persen asli, switch master
  terlihat, grid berkategori + favorit, kalibrasi live, anti-jebakan
  stiker custom, tanpa iklan penyela).
- Ikon "sticker ink": CharacterRenderer ditulis ulang — outline tinta
  #2A2320 konsisten, siluet spesies, flat color, mata seragam, ekspresi
  per level; Wi-Fi/sinyal pindah ke renderer bersama, sejajar baseline pill.
- UI MainActivity didesain ulang + copy dipangkas (label sekali,
  disclosure aksesibilitas ringkas tapi lengkap).
- Preview dirender dari CharacterRenderer asli via harness stub Canvas AWT:
  `preview/icon-redesign-v22.png` (18 karakter + strip bar asli +
  ekspresi) dan `preview/ui-preview-v22.png` (mockup layout baru).
  Kritik visual dilakukan: gill axolotl, telinga kelinci, posisi persen
  diperbaiki lalu render ulang.
- Fitur v2.1 dipertahankan: slider opasitas, Wi-Fi/sinyal asli, slider
  jarak ikon, accessibility full-bar, canRetrieveWindowContent=false.
- Belum diuji di iQOO 15R: perlu screenshot Bagas setelah install menimpa
  v2.1 (Play Protect mungkin tetap memblokir sideload aksesibilitas).

## v2.3 (versionCode 8, 2026-12-16)

- 48 aset raster original (Chibi 18, 3D 18, Flat 12), PNG transparan 384px
  terkuantisasi di `assets/chars/` (~1,4MB), dipotong dari 8 sheet generate
  (flood-fill putih + buang komponen sisa tetangga).
- Personal-only: 19 stiker bernama owner (Pokemon 14, Gundam 5) di
  `assets-personal/personal/` + katalog `src-personal/.../PersonalCatalog.java`.
  Komersial memakai stub `src-commercial/`; scan dex komersial untuk
  pokemon/pikachu/eevee/greninja/squirtle/charmander/cinderace/gundam: NONE.
- build.sh: compile per flavor (src + src-<flavor>), aapt2 link -A assets
  (+ -A assets-personal khusus personal).
- Komersial `release/custom-battery-commercial-v8.apk` 1.331.162 byte,
  SHA-256 b1a276d84519b104c8e68ad870d645c5631642a8ec7420f8dee9330aa3930149.
- Personal `release/custom-battery-personal-v8.apk` 1.729.983 byte,
  SHA-256 348cedd52684495fdb9e664b3370337e3edd9ad3114cc35b0c4377e1b706c1aa.
- apksigner v2+v3 verified, sdk 26/target 34, permission hanya
  ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, canRetrieveWindowContent=false.
- Preview: `preview/characters-v23.png`. UI provisional, belum final.

## v2.4 (versionCode 9)
- UI ditulis ulang: bottom navigation 4 tujuan (ikon programatis rumah/paw/palet/gir), halaman dipertahankan di memori (state/scroll tidak hilang saat pindah menu), chip kategori tersinkron Beranda-Karakter, grid tile pastel + nama + gaya + hati + badge terpilih/premium, pencarian nama di Karakter, tema sebagai baris mini-bar, slider kalibrasi hanya di Atur, opasitas hanya di Tema.
- Persen pill digeser kanan (0.72) dan dikecilkan agar tidak tertutup karakter di tile sempit; nama tile ellipsize.
- APK: commercial-v9 1.335.260 B sha256 062269685c5531356874056be3f74eb61fb9eedd1640bef45d8c9219c0c15a1f; personal-v9 1.738.176 B sha256 ee0d7cba3951d1a7bba3c86e54ee66479494ac0165ed54a199c1259f860a7661. apksigner v2+v3, sdk 26/target 34, izin hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, canRetrieveWindowContent=false.
- Komersial: 48 aset chars, nol aset/nama Pokemon/Gundam (scan aset + dex NONE). Personal: 19 aset personal bernama.
- Preview PIL mockup setia layout (bukan screenshot HP): preview/ui-v24-beranda.png, preview/ui-v24-atur.png. Belum diuji di iQOO 15R.

## v2.5 (versionCode 10) — Ghibli personal + Beranda sesuai referensi

- Aset Ghibli 512px dari `your_files/custom-battery/ghibli-stickers/`
  (pemetaan terverifikasi visual: Ponyo rambut merah, Calcifer api, Kiki
  pita merah, Kaonashi topeng, Totoro abu) di-resize 384px + kuantisasi
  palet ke `assets-personal/personal/ghibli_*.png`; katalog di
  `src-personal/.../PersonalCatalog.java` kategori "Ghibli".
- Beranda: header logo/judul dua warna/subtitle/cari/lonceng, panel
  pratinjau hitam besar (`BarView.setBigPreview`), chip berikon, tile
  pastel pill berwarna + chip jam (`UnitView.setPillColor`, renderer
  `pillOverride`), tombol Terapkan berpanah. Mockup
  `preview/ui-v25-beranda.png` dibandingkan berdampingan dengan referensi.
- Verifikasi: apksigner v2+v3 OK kedua flavor; badging versionCode 10 /
  versionName 2.5, sdk 26/target 34; izin hanya ACCESS_NETWORK_STATE +
  ACCESS_WIFI_STATE. Komersial: 48 aset `assets/chars`, 0 aset personal,
  scan dex ghibli/ponyo/calcifer/kiki/kaonashi/totoro/pokemon/gundam =
  NONE. Personal: 48 + 24 aset personal (Pokemon 14, Gundam 5, Ghibli 5).
- Ukuran/SHA-256: komersial 1.339.354 B
  `b93d1e032261b24ae4e0951eceefdb9e50099df1814ffb87e65d2958003c8fc2`;
  personal 1.812.299 B
  `703100a590e36566e774fb0029b2cd61da011abe6f85becec85f874ce0167321`
  (disalin ke `your_files/custom-battery/CustomBatteryPersonal.apk`).
- Belum teruji di iQOO 15R Bagas; preview adalah mockup, bukan screenshot.

## v2.6 (versionCode 11) — gradien, Baloo 2, mesh, haptik, ikon stok, auto-hide, Crypto
- Gradien/depth: tombol Terapkan #12A150→#0B7A43 diagonal + elevation +
  pressed state + skala sentuh; chip terpilih, kartu pratinjau krem→putih,
  stage tile pastel dua nada, pill baterai gradien vertikal + highlight
  dalam, pill navigasi hijau muda, logo gradien; elevation konsisten.
- Latar mesh pastel (`MeshBackground`): blob radial pink/kuning/mint sangat
  halus + bintik paw/bintang samar di belakang semua halaman.
- Baloo 2: variable font diinstansiasi statis 500/600/700/800 (fonttools),
  subset Latin+simbol (~31KB/bobot) ke `assets/fonts/`; dipakai judul,
  heading, chip, nama tile, tombol, navigasi, pratinjau, jam + persen bar.
  Lisensi SIL OFL 1.1 dicatat di Tentang + README. Glif chip diganti ikon
  gambar karena Baloo 2 tidak punya glif paw/hati/bintang.
- Haptik via performHapticFeedback (CONTEXT_CLICK tile/chip/nav/hati/tema,
  LONG_PRESS Terapkan, sakelar saat ditekan, CLOCK_TICK slider throttle
  70ms); tanpa izin VIBRATE.
- Ikon bar: Wi-Fi 3 busur 90° konsentris + titik stroke seragam, sinyal
  4 bar lebar total 0,435h alas sejajar sudut atas membulat, level redup
  alpha 89; ikon digambar 0,72x tinggi bar, unit karakter diperbesar
  (84dp), jam Baloo 2 semibold. Renderer sama untuk bar/pratinjau/Tema.
- UI disamakan 1:1 referensi: proporsi header/panel/chip/tile/tombol/nav,
  baris "Tampilan langsung di status bar perangkatmu", chip berikon,
  pill navigasi hanya di belakang ikon. Beda yang tak terhindarkan: sakelar
  master + status di bawah panel (fungsi nyata), nama/persen asli (bukan
  Mochi/85% contoh), kategori nyata termasuk Gundam/Ghibli/Crypto/Favorit/
  Milikku yang bisa digeser, karakter aset kita bukan ilustrasi referensi.
- Auto-hide robust: AccessibilityWindowInfo topmost TYPE_APPLICATION
  bounds full-display + status bar sistem tidak hadir = fullscreen;
  landscape terpisah; shade/lock tetap; debounce 300ms; tidak sembunyi di
  aplikasi sendiri/launcher/SystemUI; onConfigurationChanged ikut cek.
  Heuristik bounds: sebagian aplikasi bisa lolos, landscape fallback andal.
- Crypto personal: bitcoin/ethereum/solana.png transparan dari zip Bagas,
  trim + pad + 384px + kuantisasi ke `assets-personal/personal/crypto_*.png`,
  kategori "Crypto" bernama. Ikon chip kategori personal dicocokkan via
  hashCode agar literal namanya tidak masuk dex komersial.
- Verifikasi: apksigner v2+v3 OK; versionCode 11/versionName 2.6, sdk
  26/target 34; izin hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE;
  canRetrieveWindowContent=false. Komersial: 48 chars + 4 font, 0 personal,
  scan dex pokemon/gundam/ghibli/crypto/bitcoin/ethereum/solana dll = NONE.
  Personal: 48 + 27 personal (Pokemon 14, Gundam 5, Ghibli 5, Crypto 3) + 4 font.
- Ukuran/SHA-256: komersial 1.413.389 B
  `55db52c6b5d23beb0bea2b8840ba1ac11d73018f7d6108331afd1632ae621cc9`;
  personal 1.927.534 B
  `74293456061dcf80b0fe52144fa8d54e15417444bcdac99c1c7f217e8cbb4667`
  (disalin ke `your_files/custom-battery/CustomBatteryPersonal.apk`).
- Preview mockup PIL (bukan screenshot): `preview/ui-v26-beranda.png`,
  `preview/bar-icons-v26.png`. Belum teruji di iQOO 15R Bagas.

## v2.7 (versionCode 12) — auto-hide game + ikon notifikasi
- Akar masalah: game portrait non-immersive (screenshot Bagas
  1000110632, Pokemon TCG Pocket 61%) jendelanya di bawah status bar,
  deteksi bounds fullscreen v2.6 tidak terpicu.
- Paket terdepan dari `TYPE_WINDOW_STATE_CHANGED` (SystemUI diabaikan
  agar panel notifikasi tidak menimpa; event tanpa paket = pertahankan
  terakhir). Sembunyi bila toggle "Sembunyi di aplikasi game" nyala dan
  `ApplicationInfo.category == CATEGORY_GAME` (cache per paket; kategori
  kosong/tidak diketahui = bukan game), atau paket ada di daftar manual
  `hideApps`. Pemilih di Atur > Perilaku: query MAIN/LAUNCHER + `<queries>`
  di manifest (tanpa QUERY_ALL_PACKAGES), ikon+label+centang, yang
  terpilih diurutkan di atas, tersimpan di prefs. Fullscreen/landscape/
  shade/lock tetap; tidak sembunyi di sendiri/launcher/SystemUI.
- Notifikasi: `BarNotificationListener` (bind permission
  BIND_NOTIFICATION_LISTENER_SERVICE, bukan izin runtime) +
  `NotifIcons` (hanya bitmap ikon + flag tint di memori).
  onListenerConnected/posted/removed -> hitung ulang dari
  getActiveNotifications: dedupe per paket, lewati paket sendiri,
  FLAG_GROUP_SUMMARY, FLAG_FOREGROUND_SERVICE; maks 5 ikon + total untuk
  titik overflow. Ikon kecil diwarnai warna fg bar (SRC_IN), fallback
  ikon aplikasi apa adanya. BarView menggambar sesudah jam (bar asli
  0,55x tinggi bar; panel pratinjau besar juga, hanya ikon asli).
  Toggle "Tampilkan ikon notifikasi" default nyala; baris status +
  dialog penjelasan privasi membuka ACTION_NOTIFICATION_LISTENER_SETTINGS;
  status dari `enabled_notification_listeners`. Isi notifikasi tidak
  dibaca/disimpan/dicatat. canRetrieveWindowContent tetap false.
- Verifikasi: apksigner v2+v3 OK kedua flavor; badging versionCode 12 /
  versionName 2.7, sdk 26/target 34; izin runtime hanya
  ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE; manifest memuat kedua
  service + `<queries>` LAUNCHER. Komersial: 48 chars + 4 font, 0
  personal, scan dex+aset pokemon/pikachu/eevee/greninja/squirtle/
  charmander/cinderace/gundam/ghibli/ponyo/calcifer/kiki/kaonashi/
  totoro/crypto/bitcoin/ethereum/solana = NONE. Personal: 48 + 27
  personal + 4 font.
- Ukuran/SHA-256: komersial 1.417.485 B
  `82191f909342e52617e8e39da73b410fd5bd580c64489ef73da3c53932daf7d0`;
  personal 1.931.629 B
  `29dec01dbce4d427213d953217f502bc213945fffab23ef2778f4eb6b63b0f77`
  (disalin ke `your_files/custom-battery/CustomBatteryPersonal.apk`
  dan di-zip ke `CustomBatteryPersonal.zip` 1.901.809 B).
- Belum teruji di iQOO 15R Bagas: kategori game Pokemon TCG Pocket,
  perilaku paket terdepan OriginOS, dan ikon notifikasi perlu cek
  perangkat; akses notifikasi harus diaktifkan manual oleh Bagas.

## v2.8 (versionCode 13)
- Fitur: animasi charging (overlay aksesibilitas, ketuk untuk tutup,
  ~4 detik, tidak saat layar mati/terkunci, toggle default nyala);
  tema otomatis siang/malam (mode gelap sistem ATAU jam 18-06,
  siang=Susu/malam=Arang default, slot diisi lewat ketuk tema,
  default nyala); dynamic island opt-in default mati (pil tengah atas,
  slider lebar/X/Y, mengembang 3,5 dtk saat notifikasi/charging,
  sentuhan tembus); karakter hidup default nyala (bob/lompat/terkulai/
  bintang penuh/kedip squash 0,94, berhenti saat tersembunyi);
  widget 2x2 resizeable (render bitmap Baloo 2, update 30 mnt +
  power connected/disconnected + dari service saat persen berubah).
- Verifikasi: apksigner v2+v3 OK; badging 13/2.8 sdk26/target34;
  izin runtime tetap hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE;
  manifest memuat BatteryWidgetProvider + APPWIDGET_UPDATE +
  ACTION_POWER_CONNECTED/DISCONNECTED; res widget layout/info/preview
  ada di APK. Komersial: 48 chars + 4 font, 0 personal, scan
  dex+aset semua nama personal = NONE. Personal: 48 + 27 + 4 font.
- Ukuran/SHA-256: komersial 1.507.839 B
  `24a5e0fa490744f39126f77f179353b8e6fc9d8a2b8404ff10e0580e89b7e28d`;
  personal 2.021.981 B
  `8604e4d516bdcf87728976574ff5cfed4eb980850675d85b193fde0b35216f6d`
  (zip 1.988.891 B).
- Belum teruji di iQOO 15R: posisi island perlu kalibrasi kamera,
  animasi charging/island/widget perlu cek perangkat.

## v2.9 (versionCode 14)
- Presets.java: 8 preset gaya bar; Prefs baru pillRadius/pillGradient/
  clockStyle/presetId; CharacterRenderer radius+gradien pill mengikuti
  pengaturan (syncStyle, juga di widget/charging/unit); BarView mode
  presetPreview untuk kartu (statis, persen+karakter asli); menu Tema
  grid preset 2 kolom di atas daftar tema.
- Preview island-v28/charging-v28 digambar ulang (artefak persen dobel
  dan kotak hitam sparkle hanya di gambar PIL lama; IslandView bersih,
  persen digambar sekali). Preview baru preview/presets-v29.png.
- commercial 1.511.935 B sha256
  ca0ca84d3496d31b0dba7cdb37dc5b3d6576e9d8b74bdc89ef4117c6a0b62753;
  personal 2.026.078 B sha256
  a35994c43adeab83b1e3b2576d6c584111a8fb40edd2be862471bf306efacef1
  (zip 1.991.506 B). apksigner v2+v3 OK, izin hanya
  ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, canRetrieveWindowContent
  tetap false. Komersial: 48 chars + 4 font, 0 aset personal, scan
  nama Pokemon/Gundam/Ghibli/Crypto NONE. Personal: 48 + 27 personal.
- Belum teruji di iQOO 15R: tampilan kartu preset dan rasa terapkan
  preset perlu cek perangkat.

## v3.0 (versionCode 15)
- Presets.java: 8 -> 3 preset (Pill Bersih / Material Pastel / Dot
  Matrix) + field styleMode; Prefs.styleMode (default 0 klasik untuk
  pengguna lama). CharacterRenderer.drawStyledUnit: tiga struktur
  unit berbeda (pill ramping+persen samping+karakter kecil; kapsul
  gemuk gradien tonal+outline putih+karakter besar; kotak grid titik
  10x3+cincin titik+aksen merah) + drawDotClock font titik 3x5.
  BarView: latar per gaya (gradien pastel/hitam/tema), jam per gaya
  (medium kecil/extrabold besar/dot-matrix), kartu preset 1 kolom
  pratinjau 56dp. Nama merek benchmark tidak dipakai di UI/dex
  (scan dex hanya menemukan nama API PixelFormat/widthPixels).
- Preview preview/presets-v30.png (mockup PIL dari aset asli, dicek
  visual: tiga gaya langsung terbedakan).
- commercial 1.511.934 B sha256
  7ea7af07bfa153a875e5b733cd9f3c9c30fc480d9877728d6d01150500be860e;
  personal 2.026.077 B sha256
  fa3c2c34bdac20491afedf0669be564cbe33d1010d4c1fc87d3dfd7444a79230
  (zip 1.994.538 B). apksigner v2+v3 OK, sdk 26/target 34, izin hanya
  ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, canRetrieveWindowContent
  tetap false. Komersial: 48 chars, 0 aset personal, scan dex nama
  Pokemon/Gundam/Ghibli/Crypto NONE. Personal: 48 + 27 personal.
- Belum teruji di iQOO 15R: keterbacaan jam dot-matrix di tinggi bar
  asli dan rasa tiga preset perlu cek perangkat.

## v3.1 (versionCode 16) — auto-hide diperkuat + bolt di dalam pill
- Root cause: event jendela overlay sendiri menimpa paket terdepan (foreground = paket sendiri → dianggap launcher/sendiri → tidak pernah sembunyi); kategori game banyak yang kosong; deteksi fullscreen terlalu ketat (98%); metrik landscape service tidak selalu ikut berputar.
- Perbaikan: abaikan paket sendiri/SystemUI/keyboard saat melacak paket terdepan; sinyal tambahan TYPE_VIEW_FOCUSED + TYPE_WINDOW_CONTENT_CHANGED (hanya nama paket, isi layar tidak dibaca, canRetrieveWindowContent tetap false); polling cek konteks 1 detik; cek ulang saat layar menyala/service connect/ganti preferensi; landscape dari metrik+konfigurasi+rotasi display; fullscreen dilonggarkan (tinggi ≥90%).
- Diagnostik Atur > Perilaku: "Aplikasi terdepan terdeteksi" + "Alasan bar" live, tombol "Sembunyikan di aplikasi terakhir".
- Bolt charging digambar di DALAM pill, kiri persen, tinggi ~65% pill, kuning + outline (Dot Matrix: merah outline putih), konsisten klasik/3 preset/tile/preview besar/widget/island/animasi charging. Preview: preview/bolt-v31.png.
- APK: commercial-v16 1.491.453 B sha256 375c83be…, personal-v16 2.005.596 B sha256 7daefb47…, apksigner v2+v3, izin hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, komersial 48 karakter original, scan nama personal NONE.

## v3.2 (versionCode 17) — perbaikan force close v3.1
- ROOT CAUSE force close saat membuka aplikasi: CharacterRenderer
  memanggil drawBolt() yang definisinya hilang, javac GAGAL, tetapi
  build.sh menelan error (`| grep ... || true`) sehingga d8 men-dex
  class parsial saja. APK v16 hanya berisi 58 class (v17: 95);
  class yang hilang antara lain BarAccessibilityService,
  CharacterRenderer, Presets, IslandView, ChargingView, Fonts,
  PersonalCatalog -> NoClassDefFoundError saat MainActivity dibuka.
  Bukan prefs lama: tema Mentega (indeks 4, di-clamp), pilihan
  Pikachu (byId fallback), styleMode/presetId default aman.
- Perbaikan: drawBolt() diimplementasikan (di dalam pill, kiri persen);
  build.sh sekarang MENGGAGALKAN build bila javac error dan memverifikasi
  class inti ada di dex sebelum lolos.
- Pengaman: try/catch di onAccessibilityEvent, receiver, prefListener
  (kunci diagnostik diabaikan agar tidak loop churn/widget spam),
  pollCheck, contextCheck, updateVisibility, BarView.onDraw, widget
  update, diagUpdater; windows null-guard.
- CrashLog: handler global menulis crash terakhir ke prefs; tampil di
  Atur > Tentang (bisa di-screenshot/dihapus). Versi di Tentang v3.2.
- APK: commercial-v17 1.516.030 B sha256 37159151…, personal-v17
  2.030.172 B sha256 959ba0e3…, apksigner v2+v3, izin hanya
  ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, komersial 48 karakter
  original, scan nama personal NONE, dex class inti lengkap.

## v3.3 (versionCode 18) — Klasik + Pill Bersih terukur + Dot Matrix dihapus + ikon notifikasi
- Preset = 3: Klasik (styleMode 0, nilai default lama: Susu/Arang,
  opasitas 92, gap 8, skala 100, radius 38, gradien 1, jam semibold,
  living on; kartu pertama; `Presets.activeIndex` mencentang Klasik
  untuk pengguna lama styleMode 0/presetId -1 dan memetakan presetId
  lama v3.0-v3.2 lewat styleMode), Pill Bersih (1), Material Pastel
  (2). Dot Matrix dihapus: kartu, cabang renderer, jam dot-matrix;
  `Prefs.styleMode` memigrasi nilai 3 -> 0 + presetId 0.
- Layout persen: `CharacterRenderer.measureUnitWidth(h, percent,
  charging)` mengukur segmen (Pill: karakter+jarak+teks "100%"+jarak+
  pill+nub; Klasik/Material: pill muat petir+teks+padding). BarView
  memesan ruang jam+ikon notifikasi+Wi-Fi+sinyal+jarak, unit
  rata kanan dan tepi kanan di-clamp <= lebar bar - 2dp. Pill Bersih
  menggambar segmen rata kanan di dalam lebar unit, menyusut
  berurutan (pill -> karakter -> jarak -> teks) bila sempit.
  Klasik/Material `fitText` memastikan 100% + petir muat di pill.
  Widget/ChargingView/UnitView memakai lebar terukur + susut
  proporsional.
- Ikon notifikasi (akses aktif tapi tidak muncul): (1) eksklusi
  FLAG_FOREGROUND_SERVICE dihapus, ringkasan grup jadi fallback
  putaran kedua — sebelumnya bisa menyaring habis semua ikon;
  (2) ikon kecil TYPE_RESOURCE dimuat via package context pemilik +
  getDrawableForDensity, fallback loadDrawable(package context) lalu
  app icon, bitmap blank ditolak; (3) onNotificationRankingUpdate
  refresh; (4) requestRebind bila akses aktif tapi listener putus;
  (5) isEnabled mencocokkan komponen persis per entri (flavor
  personal). Diagnostik Atur > Perilaku: status akses + "Ikon
  terdeteksi: X dari Y notifikasi aktif" (Prefs.notifIconCount/
  notifRawCount, hanya jumlah). Privasi tetap: ikon saja.
- Build: javac error menggagalkan build (terbukti saat pengerjaan
  v3.3), dex class inti lengkap termasuk BarNotificationListener +
  NotifIcons di kedua flavor, apksigner v2+v3 lolos, sdk 26/target
  34, izin hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE.
- APK: commercial-v18 1.516.030 B sha256 ecc3cc00…, personal-v18
  2.030.172 B sha256 a7f98b00… (zip di your_files). Komersial 48
  karakter original, 0 aset personal, scan nama
  Pokemon/Gundam/Ghibli/Crypto/Dot Matrix NONE. Personal 48+27.
- Preview: preview/presets-v33.png (mockup PIL dari aset asli, bar
  28dp, 100% charging ketiga preset + Pill sempit 213dp).
- Belum teruji di iQOO 15R: persen Pill Bersih di bar asli, jumlah
  ikon notifikasi terdeteksi vs yang tampil, migrasi Dot->Klasik.

## v3.4 (versionCode 19) — Stickery final: ikon Flat A + Oyen
- Nama sudah di source dari tahap sebelumnya (label Stickery/Stickery
  Personal, header, label layanan); tahap ini menyelesaikan ikon +
  maskot pilihan pemilik Flat A
  (preview/media-generation-stickery-icon-flat-v2a-*.webp).
- Aset diturunkan dengan PIL: flood-fill latar krem dari tepi ->
  cutout transparan; Oyen = kepala (di atas garis baterai artwork) +
  paw kiri/kanan diekstrak (mask elips, fragmen outline baterai
  dibuang) ditempel di bawah kepala; kanvas persegi 384px isi 94%
  (renderer menggambar bitmap ke kotak persegi), kuantisasi palet.
  `assets/chars/flat_oyen.png`, CharDef flat_oyen/Oyen/Flat gratis,
  urutan pertama katalog. Default fresh install
  `builtin:flat_oyen` (Prefs.selection/builtinId + fallback
  MainActivity); pilihan tersimpan tidak ditimpa. Migrasi id lama
  aman (flat_oyen mengandung "_").
- Ikon: adaptive + round (mipmap-anydpi-v26, background krem
  #FEF7DC, foreground cutout 62% kanvas 108dp = zona aman) +
  legacy/round/foreground PNG mdpi-xxxhdpi (48-192px, foreground
  108-432px), semua terkuantisasi. Manifest icon=@mipmap/ic_launcher
  + roundIcon. LogoView header menggambar ic_logo (klip membulat),
  menggantikan logo gambar-kode lama.
- Perbaikan string rusak peninggalan perubahan nama (3 baris dialog
  OEM/disclosure kehilangan tanda kutip) yang menggagalkan javac —
  build.sh menggagalkan build seperti dirancang, ketahuan sebelum
  APK terbit.
- Verifikasi: build kedua flavor OK, dex class inti lengkap,
  apksigner v2+v3, badging versionCode 19/versionName 3.4/sdk
  26/target 34, label Stickery/Stickery Personal, ikon adaptive di
  semua density, izin hanya ACCESS_NETWORK_STATE +
  ACCESS_WIFI_STATE, canRetrieveWindowContent=false (xmltree).
  Komersial: 49 assets/chars (48 + flat_oyen) + 4 font, 0
  assets/personal, scan dex pokemon/pikachu/eevee/greninja/
  squirtle/charmander/cinderace/gundam/ghibli/ponyo/calcifer/kiki/
  kaonashi/totoro/crypto/bitcoin/ethereum/solana NONE. Personal:
  49 + 27 personal.
- APK: commercial-v19 1.611.810 B sha256 8c0d8ef6…, personal-v19
  2.125.953 B sha256 eb233355… (disalin ke
  your_files/custom-battery/CustomBatteryPersonal.apk, zip
  2.085.206 B). Preview: preview/stickery-v34.png (mask launcher +
  header + bar Oyen, mockup PIL dari aset asli).
- Belum teruji di iQOO 15R: ikon launcher hasil mask OriginOS,
  Oyen di bar asli, default fresh install.

## v3.5 (versionCode 20) — persen Material di dalam bar, toggle gerak, unit lebih kecil, Oyen dihapus
- Material Pastel + Klasik: layout segmen terukur karakter|tumpang-tindih|
  kapsul(petir+"100%"+padding); persen rata kanan DI DALAM kapsul,
  digambar setelah karakter (tidak tertutup karakter/wifi/sinyal),
  tepi kanan di-clamp BarView; teks menyusut bila sempit. Pill Bersih
  diverifikasi ulang sama. Preview preview/presets-v35.png (bar 28dp,
  sebelum/sesudah skala, 3 preset 100% charging, Material sempit 213dp).
- Toggle "Karakter bergerak" di Tema (dekat preset) + Atur > Fitur,
  tersinkron; mati = loop frame berhenti, ikon diam total semua preset.
  Preset TIDAK lagi mengubah livingChar.
- Skala default diperkecil proporsi stok: Klasik 82, Pill 78, Material
  88 (dari 100/86/120, unit tidak lagi 115% tinggi bar). Migrasi sekali
  nilai default/preset lama (flag scaleV35), slider manual 70-120 tetap.
- Oyen dihapus dari katalog/default/aset (48 karakter original lagi);
  default/fallback Kucing Oren chibi, pilihan lama Oyen dimigrasi.
  Ikon launcher Flat A + logo header + nama Stickery tetap. Kartu
  karakter TIDAK diubah (tetap seperti v3.4, atas koreksi pemilik).
- APK commercial-v20 1.599.449 B sha256 d745c33d…, personal-v20
  2.113.596 B sha256 a5d694bc… (zip your_files 2.071.939 B).
  apksigner v2+v3, dex inti lengkap, izin hanya ACCESS_NETWORK_STATE +
  ACCESS_WIFI_STATE, canRetrieveWindowContent=false, komersial 48
  original 0 personal scan NONE, personal 48+27.
- Belum teruji di iQOO 15R.

## v3.6 (versionCode 21)
Island fix: decoupled from bar auto-hide context (only lock/shade/landscape), z-order re-raise above bar, expanded auto-collapse capped 7s total + poll safety, character/label fallbacks (never blank pill), Atur > Fitur island status diagnostic. Preview preview/island-v36.png. Commercial 48 chars 0 personal, dex scan clean, permissions network+wifi only, canRetrieveWindowContent=false, apksigner v2+v3.

## v3.7 (versionCode 22)
- Screen Pet standalone (PetView): 4 pet x 6 pose assets/pets (24 PNG,
  ~728KB), perilaku jalan/manjat/tidur/ketuk/seret/lempar, ghost mode,
  hide typing/game/fullscreen/lock, diagnostik Status pet.
- commercial-v22 2.207.400 B sha256 57e1d2a9e1ed01d1b56b24597b7c5c4be003b4269f789ef5a38261319b04ada8
- personal-v22 2.721.546 B sha256 cddc5792a39542643f842d2ddf00e663d3471bab7b083fd46303e03d4e6040da
- apksigner v2+v3, dex inti + PetView lengkap, sdk 26/target 34, izin
  hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE,
  canRetrieveWindowContent=false. Komersial 0 aset personal, scan
  pokemon/pikachu/gundam/ghibli/crypto/bitcoin/flat_oyen NONE.
  Preview preview/pet-v37.png. Belum teruji di iQOO 15R.

## v3.8 (versionCode 23)
- Defringe 24 pose pet dari sprite sheet (alpha matting, erode/despill
  tepi, hapus bayangan/strip/genangan putih + serpihan tetangga);
  terverifikasi contact sheet gelap + zoom gelap/terang
  (preview/pets-contact-v38.png).
- Pet Pikachu 6 pose personal-only (assets-personal/pets +
  PersonalCatalog.petIds/petNames; stub komersial kosong).
- commercial-v23 2.207.399 B sha256 cb5e99ffdc3f04ce856f7f5a0c4a4000c3b18c488f7ab69b0c2d0e96963ec049
- personal-v23 2.832.584 B sha256 48bb79324bcde880368d4567d36d0132fc2b498517fb24e99e83f9df9022be96
  (zip your_files 2.775.781 B)
- apksigner v2+v3, dex inti lengkap, sdk 26/target 34, izin hanya
  ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, canRetrieveWindowContent=false.
  Komersial: 48 karakter + 24 pet original, 0 personal, scan dex
  pokemon/pikachu/.../flat_oyen NONE. Personal: +27 stiker +6 pose Pikachu.
- Belum teruji di iQOO 15R; pemilik cek desain preview dulu sebelum zip.

## v3.9 (versionCode 24)
- Pikachu pet anime cel-shading (personal saja) + realcat sheet baru ekor utuh, margin lega fit 336/384 anchor 372, skala seragam.
- commercial-v24 sha256 245ced0b96b620abc857a195752891e70b84a06e2ab3cc154a27cf13d4874544
- personal-v24 sha256 057bad697f137408b866077d543899304b7a32f507201d1f466cc288a19e6705
- apksigner v2+v3 lolos, dex inti lengkap, izin hanya ACCESS_NETWORK_STATE + ACCESS_WIFI_STATE, scan komersial NONE.

## v4.0 (versionCode 25)
- Realcat + Pikachu pet diganti sheet chroma-key (magenta/hijau), key-out
  + despill + defringe, komponen utuh dari sheet penuh (ekor/paw menyeberang
  sel tidak kepotong), aset 512px/pose fit 448 anchor 496. File "transparent"
  RGB tanpa alpha tidak dipakai. Preview preview/pets-contact-v40.png +
  pets-zoom-v40-dark.png, bersih tanpa fringe putih/hijau/magenta.
- commercial-v25 2.969.255 B sha256 c9a38e0cf82b228614fbacc80d95252152ee5b30bf1cf2fa4fee8277857d8b10
- personal-v25 3.991.752 B sha256 d2ad36d17ec45ad7c6b5ab30673acb963d8f63660c48cd7a36fb834d07906147
  (zip your_files 3.926.681 B, tahan kirim sampai pemilik oke preview)
- apksigner v2+v3, dex inti lengkap, izin hanya ACCESS_NETWORK_STATE +
  ACCESS_WIFI_STATE, scan komersial NONE (24 pet original, 0 pikachu).

## v4.1 (versionCode 26)
- Unit menyatu: overlap 42% semua preset/tile/widget/preview, ukuran
  karakter pra-preset dipulihkan, persen di dalam pill.
- Pet walk/climb 4 frame kucing realistis, frame terikat jarak, bob;
  orientasi manjat chibi tegak; bug tidur selamanya diperbaiki;
  mode tampil Semua/Layar utama/Pilih aplikasi + diagnostik state.
- Preview: preview/merged-v41.png, preview/pet-walk-climb-v41.gif,
  preview/climb-orientation-v41.png.
cc00474fab4db390a3a148a71bf07895c53574f2fe4eb57a28c875d296ac2131  release/custom-battery-commercial-v26.apk
1fdb95923ec4267b68a4c4439aa6cac1e65cbf9f707481a8fe153d2bb94202f7  release/custom-battery-personal-v26.apk

## v4.2 (versionCode 27)
- Ikon notifikasi audit dalam (kasus Muse tidak muncul di bar):
  saringan paket dihapus total (semua aplikasi + notif tes sendiri
  tampil, dedupe 1/aplikasi, ringkasan grup 2 putaran tetap);
  ekstraksi ikon kecil->besar->ikon aplikasi (adaptive crop tengah,
  monochrome API33 diwarnai) -> fallback lonceng generik, tidak
  pernah null; isBlank pindai semua piksel (sampling lama bisa
  melewatkan goresan tipis); error listener dicatat, ikon lama
  tidak dihapus diam-diam; getActiveNotifications null terdeteksi.
- Rebind: onListenerDisconnected minta sambung ulang sendiri;
  layanan aksesibilitas cek tiap 5 dtk (rebind bila terputus,
  refresh bila tersambung) + tombol tes/diag.
- BarView: lebar ikon dipesan sesudah jam, digambar TERAKHIR di
  atas dengan paint khusus alpha penuh, ikon berwarna clip sudut
  membulat, jumlah tergambar dicatat diagnostik.
- Tombol "Tes ikon notifikasi" (Atur > Perilaku): posting notif
  tes ongoing ikon lonceng sendiri, ketuk lagi mencabut.
  POST_NOTIFICATIONS ditambah; Android 13+ izin runtime hanya
  diminta saat tombol ditekan, hanya untuk notif tes.
- Diagnostik Atur: akses aktif/belum, listener tersambung/belum,
  mentah -> sesudah saring -> ikon siap -> digambar, error terakhir.
- Preview preview/notif-v42.png (3 ikon sesudah jam).
- commercial-v27 3.903.675 B sha256 779e40cd…,
  personal-v27 4.926.172 B sha256 e468d1cb… (zip your_files
  4.854.406 B). apksigner v2+v3, dex inti+NotifIcons+TestNotif
  lengkap, sdk 26/target 34, izin network+wifi+POST_NOTIFICATIONS,
  canRetrieveWindowContent=false, komersial scan NONE.
- Belum teruji di iQOO 15R: pasang, Atur > Perilaku cek baris
  diagnostik, tekan Tes ikon notifikasi (izinkan), ikon lonceng
  harus muncul sesudah jam; notif Muse harus ikut tampil.

## v4.3 (versionCode 28)
- Ukuran bar dinormalkan (pemilik: size tidak karuan): jam 14dp
  semua preset (sebelumnya 10,1-12,3), kotak ikon notifikasi/
  Wi-Fi/sinyal seragam 16dp @28dp (visual Wi-Fi ~11dp, sinyal
  ~11,5dp; sebelumnya 9,1/6,3), skala unit 84 + jarak 7 semua
  preset (migrasi sekali dari 82/78/88 + 8/12), karakter
  19,3-20,7dp, pill 11,3-14,6dp, persen 5,6-7,3dp, petir
  0,66 tinggi pill semua preset.
- Isi alpha karakter + ikon notifikasi dipaskan ke kotak
  (bbox cache), aspek utuh tidak gepeng; scaleIcon listener
  tidak lagi memaksa persegi.
- Preview preview/bar-sizes-v43.png (sebelum/sesudah 3 preset
  + ikon notifikasi, zoom 3x + ukuran asli 28dp).
- commercial-v28 3.903.674 B sha256 12495b6b..., personal-v28
  4.926.171 B sha256 fa4e5c04... (zip your_files 4.855.018 B).
  apksigner v2+v3, dex inti lengkap, sdk 26/target 34, izin
  network+wifi+POST_NOTIFICATIONS, komersial scan NONE.
- Belum teruji di iQOO 15R.

## v4.4 (versionCode 29)
- Panda Chibi pet dihapus (BASE_IDS/BASE_NAMES + 6 aset
  assets/pets/panda_*.png); Prefs.petId migrasi "panda" ->
  "realcat" (tersimpan). Karakter baterai panda tetap
  (chibi/d3/flat_panda.png terverifikasi di kedua APK).
- Jalan 8 arah: Prefs.petDiagonal default true, toggle
  "Jalan diagonal (8 arah)" di Pet > Perilaku. startWalk pilih
  1/8 arah ternormalisasi, bounce tepi (samping 25% manjat),
  tilt moveDY*9 derajat, flip hadap, walkDist sinkron jarak.
  Diagonal mati: horizontal + kembali ke lantai.
- Tidur: audit aset realcat_sleep.png benar meringkuk (bbox
  alpha 66,261-447,496, bukan kosong/salah indeks); penyebab
  tak pernah terlihat: pemicu lama 90 detik tak disentuh.
  Sekarang nextNapAt 50 dtk dari muat/bangun, tidur 45 dtk,
  Zzz animasi + skala napas 2%, ketuk membangunkan, jadwal
  berikut +75 dtk. Simulasi wander 3600 tick tidak macet.
- commercial-v29 3.788.547 B sha256 ee980360..., personal-v29
  4.811.047 B sha256 1a8e75fe... (zip your_files diperbarui).
  apksigner v2+v3, dex inti lengkap, sdk 26/target 34,
  komersial scan dex+aset pokemon/pikachu/gundam/ghibli/crypto
  NONE, 0 aset panda pet di kedua APK.
- Belum teruji di iQOO 15R.

## v4.5 (versionCode 30)
- Opasitas default 100: Prefs.barOpacity default 100 + migrasi sekali
  flag opacityV45 (pengguna lama -> 100, pilihan slider sesudahnya
  utuh; saveCalibration barOpacity + Presets.apply menandai flag).
  Preset Klasik 92 -> 100 (semua preset 100), resetCalibration -> 100,
  catatan slider Tema diperbarui.
- Ukuran jam: Prefs.clockSize 10..20 default 14 (clamp), slider
  "Ukuran jam" Tema > Jam, BarView textSize h*clockSize/28 (default
  = h*0,5 persis seperti v4.3), panel besar 18*clockSize/14,
  refreshPreviews ikut meng-invalidate kartu preset, bar live lewat
  prefListener service. Presets.apply tidak menyentuh clockSize;
  mengubah slider jam tidak melepas tanda preset aktif.
- commercial-v30 3.788.550 B sha256 0817b105..., personal-v30
  4.815.142 B sha256 30a7eca7... (zip your_files 4.744.269 B).
  apksigner v2+v3, badging 30/4.5/sdk 26/target 34, izin
  network+wifi+POST_NOTIFICATIONS, dex inti lengkap, komersial
  scan dex+aset pokemon/pikachu/gundam/ghibli/crypto NONE.
- Belum teruji di iQOO 15R.

## v4.6 (versionCode 31)
- Affordance audit + tombol akses notifikasi eksplisit + ukuran default
  seragam kecil (notif/wifi 13dp, jam efektif 12,5, skala 76, gap 6,
  migrasi sekali) + Tema > Ukuran 4 slider + reset ukuran.
- commercial-v31 3.792.646 B, personal-v31 4.815.141 B, apksigner v2+v3,
  dex inti lengkap, komersial scan pokemon/pikachu/gundam/ghibli/crypto
  NONE. Zip personal diperbarui.

## v4.7 (versionCode 32)
- Default ukuran = pilihan pemilik di perangkat ("Segini"): jam 12,
  ikon notifikasi 10dp, wifi/sinyal 10dp, karakter/baterai 76,
  jarak ikon 6. Migrasi sekali flag sizesV47 menimpa nilai lama apa
  pun (termasuk hasil geser slider); sesudah itu slider Tema > Ukuran
  bebas diubah. Jam kini nilai efektif langsung (faktor 0,89 v4.6
  dihapus), slider jam 8-18, notif/wifi 7-18, karakter 55-120.
  Preset semua gap 6 skala 76; reset ukuran/kalibrasi ke nilai ini.
- Preview preview/bar-sizes-v47.png (strip 28dp zoom 3x, mockup PIL).
- commercial-v32 3.792.646 B sha256 e5ac27be..., personal-v32
  4.815.142 B sha256 33761d43..., zip your_files 4.745.910 B.
  apksigner v2+v3, dex inti lengkap, sdk 26/target 34, komersial
  scan aset+dex pokemon/pikachu/gundam/ghibli/crypto/bitcoin NONE.
- Belum teruji di iQOO 15R.

## v4.8 (versionCode 33)
Tentang profesional: logo Flat A 64dp, nama, Versi 4.8 (+edisi
personal), oleh bgsfntsy, deskripsi singkat, 6 fitur, privasi,
kredit Baloo 2 OFL. Crash log tetap di bawahnya bila ada.
APK apksigner v2+v3, dex inti lengkap, sdk 26/target 34:
- commercial-v33 3.792.646 B sha256 9f7e5e9d...
- personal-v33 4.815.141 B sha256 5099d580..., zip 4.746.652 B.
Komersial scan pokemon/pikachu/gundam/ghibli/crypto/bitcoin NONE,
0 aset personal. Preview preview/about-v48.png (mockup PIL).
Belum teruji di iQOO 15R.

## v4.9 (versionCode 34)
Chip Gundam mecha V-fin + Ghibli roh payung daun + Milikku folder +
Flat lapisan datar (hash matching, nama personal tidak di komersial);
panel Beranda strip bar asli skala 2x via drawBar bersama (skala
seragam acuan 28dp, reservasi ruang sama, tanpa overlap); tombol
Impor Stiker Beranda + atas Karakter + tile impor pertama semua
kategori grid.
APK apksigner v2+v3, dex inti lengkap, sdk 26/target 34:
- commercial-v34 3.792.646 B sha256 dc7be8b8...
- personal-v34 4.815.140 B sha256 cc35eff8..., zip 4.747.929 B.
Komersial scan dex+aset pokemon/pikachu/eevee/greninja/squirtle/
charmander/cinderace/gundam/ghibli/ponyo/calcifer/kiki/kaonashi/
totoro/crypto/bitcoin/ethereum/solana NONE, 0 aset personal.
Preview preview/chips-v49.png + preview/panel-preview-v49.png
(mockup PIL). Belum teruji di iQOO 15R.

## v5.0 (versionCode 35)
Impor transparan (flood-fill putih, migrasi file lama, tanpa kotak
putih renderer) + reservasi drawBar (kanan dulu, notif dibatasi +
overflow, wifi/sinyal selalu dipesan, unit menyusut proporsional).
APK v35 kedua flavor apksigner v2+v3 OK, komersial scan NONE.
Preview preview/import-preview-v50.png (mockup PIL + simulasi
flood-fill, alpha 0..255 terverifikasi). Belum teruji di iQOO 15R.

## v5.1 (versionCode 36)
Custom pet dari gambar pengguna: CustomPets + Stickers.processPet
(flood-fill latar terang, PNG transparan 512 anchor bawah), picker
Petku multi + hapus tekan lama, perilaku satu pose bob/tilt/squash.
APK v36 apksigner v2+v3 OK, komersial scan NONE, 0 aset personal.
Preview preview/custom-pet-v51.png (mockup PIL). Belum teruji iQOO.

## v5.2 (versionCode 37)
Dropdown info infoDropdown() (chevron › diputar, ripple, tertutup
default): Pet "Tips gambar pet terbaik" 8 poin + Karakter "Tips
impor stiker terbaik" 5 poin.
APK v37 apksigner v2+v3 OK, dex inti lengkap, komersial scan NONE.
Preview preview/pet-tips-dropdown-v52.png (mockup PIL).
Belum teruji iQOO.

## v0.9.8 (versionCode 38)
- Auto-hide game portrait diperkuat: deteksi game berlapis (kategori/FLAG_IS_GAME, metadata engine, library native Unity/Unreal/Cocos/Godot di folder native/APK termasuk split, heuristik nama aplikasi). CATEGORY_GAME saja tidak cukup karena banyak game tidak mengisi appCategory. Kegagalan cek paket tidak lagi di-cache. Event klik/pilih/gulir ikut memperbarui aplikasi terdepan. Sakelar sembunyi di game dinyalakan sekali. Keadaan bar menunjukkan dasar deteksi (mis. "sembunyi (game: mesin game)").
- Bantuan: panduan per merek (Samsung, Xiaomi/Redmi/Poco, Oppo/Realme, Vivo/iQOO, Infinix/Tecno, Pixel/Android polos, setelan terbatas) dalam dropdown.
- Bahasa pengguna dibersihkan dari istilah internal; Tentang menampilkan "Versi 0.9.8" tanpa label edisi.

## v0.9.9 (versionCode 39)
- Dropdown tips dipangkas jadi 3 poin (impor stiker + pet), ikon
  info "i" di kiri judul dropdown. Tentang "Versi 0.9.9".
- APK v39 apksigner v2+v3 OK, dex inti lengkap, komersial scan NONE.
- ZIP pengiriman DITAHAN atas permintaan pemilik (masih tes 0.9.8).

## v0.9.10 (versionCode 40)
- Wifi + sinyal sejajar: kotak optik bersama di CharacterRenderer
  (ICON_OPTICAL_HALF 0,36) — tinggi visual sama 0,72h, tengah sama
  di cy bar, tepi atas busur wifi (termasuk stroke) = puncak bar
  sinyal tertinggi, tepi bawah titik wifi = alas bar sinyal.
  Lebar wifi dipesan 0,92h. Renderer sama untuk bar asli + semua
  pratinjau (drawBar bersama), jadi pratinjau ikut sejajar.
- Tentang "Versi 0.9.10". Preview
  preview/wifi-signal-alignment-v0910.png (mockup PIL geometri kode).
- APK apksigner v2+v3 OK, dex inti lengkap, sdk 26/target 34:
  commercial-v40 3.800.837 B sha256 f7e15dae...,
  personal-v40 4.823.332 B sha256 a3ecff29...
  Komersial scan aset+dex pokemon/pikachu/gundam/ghibli/crypto/
  bitcoin/ethereum/solana/totoro NONE, 0 aset personal.
- ZIP pengiriman tetap DITAHAN (your_files zip masih 0.9.8,
  tidak ditimpa) sampai pemilik bilang lanjut. Belum teruji iQOO.

## v0.9.11 (versionCode 41)
- Slider Margin kiri terasa mentok sebelum separuh: penyebabnya
  pratinjau berskala (>1,15x) membatasi margin di 14dp (nilai
  bawaan) padahal rentang slider 0..32, jadi geser 14 -> 32 jam
  tidak bergerak di pratinjau. Batas itu dihapus; margin kiri/kanan
  memakai seluruh rentang 0..32 di bar asli + semua pratinjau,
  reservasi ruang kanan/batas notifikasi tetap menjaga tidak tumpuk.
- Semua slider: sentuhan geser tidak direbut ScrollView induk
  (requestDisallowInterceptTouchEvent saat down/move), progres awal
  di-clamp ke rentang; Prefs marginLeft/marginRight di-clamp 0..32.
- Tentang "Versi 0.9.11". APK apksigner v2+v3 OK, dex inti lengkap,
  sdk 26/target 34: commercial-v41 3.800.838 B sha256 e2be3863...,
  personal-v41 4.823.332 B sha256 13772c36...
  Komersial scan aset+dex pokemon/pikachu/eevee/greninja/squirtle/
  charmander/cinderace/gundam/ghibli/ponyo/calcifer/kiki/kaonashi/
  totoro/crypto/bitcoin/ethereum/solana NONE, 0 aset personal.
- ZIP pengiriman tetap DITAHAN (your_files zip masih 0.9.8,
  tidak ditimpa) sampai pemilik bilang lanjut. Belum teruji iQOO.

## v0.9.12 (versionCode 42)
- Pilihan bahasa Indonesia/English: bagian "Bahasa" di Atur
  (radio Indonesia/English) + ikon globe ID/EN di header Beranda
  di samping ikon cari (ketuk = dialog Pilih bahasa). Ikon cari &
  lonceng dikecilkan 50 -> 44dp supaya muat. Pilihan tersimpan
  (Prefs language, bawaan "id" untuk Bagas, bukan ikut sistem),
  ganti bahasa me-recreate activity dengan halaman aktif dipertahankan.
- Terjemahan menyeluruh lewat I18n.java (~290 entri): navigasi,
  Beranda/Karakter/Tema/Atur/Pet, chip kategori, nama karakter/
  tema/gaya bawaan, slider, switch, dropdown tips & bantuan per
  merek, dialog izin/premium/picker, toast, status diagnostik
  bar/island/pet/notifikasi, footer pratinjau, animasi cas, widget,
  notifikasi tes, island. Nama aplikasi pengguna tidak diterjemahkan
  (labelRaw); pencarian stiker menerima nama Indonesia + English.
- Termasuk perbaikan 0.9.11 (margin kiri full range). Tentang
  "Versi 0.9.12". APK apksigner v2+v3 OK, dex inti lengkap,
  sdk 26/target 34: commercial-v42 3.809.030 B sha256 f9c72f59...,
  personal-v42 4.831.527 B sha256 4d27af15...
  Komersial scan aset+dex pokemon/pikachu/gundam/ghibli/crypto/
  bitcoin/totoro NONE, 0 aset personal.
- ZIP pengiriman tetap DITAHAN (your_files zip masih 0.9.8,
  tidak ditimpa) sampai pemilik bilang lanjut. Belum teruji iQOO.

## v0.9.13 (versionCode 43)
- Navigasi bawah 5 tab: Beranda, Karakter, Tema, Atur, Bantuan
  (Bantuan paling kanan, ikon lingkaran tanda tanya, semua ikon
  nav sama besar 26dp; padding pill aktif dipersempit 18 -> 13dp
  supaya 5 tab muat). Halaman Pet tetap bukan tab (indeks 5).
- Tab Bantuan berisi panduan multi-merek (Samsung, Xiaomi/Redmi/
  Poco, Oppo/Realme, Vivo/iQOO, Infinix/Tecno, Pixel/Android
  polos, setelan terbatas) + Tentang (logo, Versi 0.9.13,
  bgsfntsy, fitur, privasi, kredit font, catatan masalah),
  dipindah dari Atur. Premium tetap di Atur. Label tab ikut
  bahasa (Bantuan/Help, sudah ada di I18n).
- APK apksigner v2+v3 OK, dex inti lengkap, sdk 26/target 34:
  commercial-v43 3.809.030 B sha256 0a9b43f7...,
  personal-v43 4.831.527 B sha256 0e6cb219...
  Komersial scan aset+dex pokemon/pikachu/gundam/ghibli/crypto/
  bitcoin/totoro NONE, 0 aset personal.
- ZIP pengiriman tetap DITAHAN (your_files zip masih 0.9.8,
  tidak ditimpa) sampai pemilik bilang lanjut. Belum teruji iQOO.

## v0.9.14 (versionCode 44)
- Panel notifikasi dibuka: bar Stickery tampil lagi menggantikan
  bar bawaan di aplikasi apa pun (mengalahkan sembunyi game/layar
  penuh/mendatar/daftar pilihan; lock screen tetap sembunyi).
  Sakelar baru Atur > Perilaku "Tampilkan bar saat panel
  notifikasi dibuka" bawaan ON (Prefs showInShade).
- Deteksi panel: jendela sistem tinggi >40% layar, atau judul
  jendela notification/shade/panel + tinggi >1,5x bar. Cek
  langsung saat event jendela + ulang 250ms; saat panel baru
  terbuka bar dilepas+dipasang lagi (diangkat ulang) supaya
  jendelanya paling atas di lapisan overlay aksesibilitas.
- Batasan jujur: panel notifikasi sistem berada di lapisan
  jendela di atas TYPE_ACCESSIBILITY_OVERLAY di sebagian HP;
  di HP seperti itu bar bawaan tetap bisa menutupi bar Stickery
  dan tidak ada API resmi untuk menembusnya. Perlu tes iQOO 15R:
  buka game, tarik panel, lihat bar atas.
- APK apksigner v2+v3 OK, dex inti lengkap, sdk 26/target 34:
  commercial-v44 3.809.027 B sha256 09f08130...,
  personal-v44 4.831.527 B sha256 4126c019...
  Komersial scan aset+dex NONE, 0 aset personal.

## v0.9.15 (versionCode 45)
- Copy panel notifikasi diluruskan (audit
  proactivity/stickery-panel-copy): keterangan kecil di bawah
  sakelar "Tampilkan bar saat panel notifikasi dibuka" —
  "Di sebagian HP, panel sistem tetap menampilkan bar bawaan."
  (+ EN). Dialog Aksesibilitas ID/EN dilunakkan: "mencoba
  menampilkannya lagi saat panel notifikasi dibuka; di sebagian
  HP bar bawaan tetap tampil" / "try to show it again ...; on
  some phones the built-in bar will still show". README auto-hide
  disamakan dengan perilaku 0.9.14 + hasil tes iQOO 15R (panel
  tetap bar bawaan, batas lapisan sistem). Perilaku tidak
  berubah: sakelar tetap bawaan ON, bar tetap sembunyi di game.
- APK apksigner v2+v3 OK, dex inti lengkap, sdk 26/target 34:
  commercial-v45 3.809.029 B sha256 d19b81ee...,
  personal-v45 4.831.524 B sha256 473598b5...
  Komersial scan aset+dex pokemon/pikachu/gundam/ghibli/crypto/
  bitcoin/totoro NONE, 0 aset personal. ZIP dikirim.

## v0.9.16 (versionCode 46)
- Slider anti-geser tak sengaja saat scroll (tab Atur dll): drag
  hanya aktif bila sentuhan mulai di dekat thumb (radius 32dp,
  tap rel kosong tidak lagi melompatkan nilai) DAN gerakan jelas
  mendatar melewati touch slop (dx > slop dan > 1,2x dy). Gerakan
  tegak/dominan tegak tidak mengubah nilai dan dibiarkan direbut
  ScrollView induk untuk scroll; induk baru dilarang merebut
  sesudah niat mendatar terbukti. Nilai dihitung dari delta posisi
  awal (tanpa lompatan), haptik tick + simpan + lepas tanda preset
  + refresh pratinjau sama seperti sebelumnya; aksesibilitas/
  keyboard tetap lewat OnSeekBarChangeListener.
- APK apksigner v2+v3 OK, dex inti lengkap, sdk 26/target 34:
  commercial-v46 3.809.029 B sha256 84a5c317...,
  personal-v46 4.831.524 B sha256 2099df70...
  Komersial scan aset+dex pokemon/pikachu/gundam/ghibli/crypto/
  bitcoin/totoro NONE, 0 aset personal. ZIP dikirim.
  Belum teruji di iQOO 15R.
