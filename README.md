<p align="center">
  <img src="docs/images/hero.png" alt="Stickery: Stiker Baterai" width="100%">
</p>

<h1 align="center">Stickery: Stiker Baterai</h1>

<p align="center">
  <b>Status bar lucu, baterai gemas!</b><br>
  Karakter menyatu dengan baterai, persen asli, tema pastel, dan screen pet yang hidup di layar Android kamu.
</p>

<p align="center">
  <a href="https://github.com/bagasfantasy/stickery/releases/tag/v0.9.15-beta"><img alt="Download beta" src="https://img.shields.io/badge/Download-Beta%200.9.15-0B7A43?style=for-the-badge"></a>
  <img alt="Android 8+" src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white">
  <img alt="Bahasa" src="https://img.shields.io/badge/Bahasa-Indonesia%20%2F%20English-FFB3C7?style=for-the-badge">
</p>

> **Beta:** Stickery masih dalam tahap beta. Tampilan dan fitur bisa berubah, dan sebagian perilaku status bar bergantung pada merek serta versi Android.

## Unduh

**[⬇️ Download Stickery 0.9.15 beta](https://github.com/bagasfantasy/stickery/releases/tag/v0.9.15-beta)**

Di halaman rilis tersedia APK dan **Tutorial-Stickery.pdf** berisi panduan pasang serta penjelasan izin langkah demi langkah.

## Fitur

- **48 karakter original** dalam gaya Chibi, 3D, dan Flat.
- Karakter **menyatu dengan pill baterai**, lengkap dengan persen baterai asli dan ikon petir saat mengisi daya.
- **3 gaya bar:** Klasik, Pill Bersih, dan Material Pastel.
- Tema siang/malam otomatis, opasitas, ukuran, margin, dan jarak ikon bisa diatur.
- Jam, Wi-Fi, sinyal, dan **ikon notifikasi** dalam satu status bar bertema.
- Bar **sembunyi otomatis** saat game, video layar penuh, mode mendatar, atau aplikasi pilihan.
- **Screen Pet:** pet berjalan 8 arah, memanjat, tidur, bisa diketuk, diseret, dan dilempar.
- **Pet dari gambar sendiri** dan **impor stiker sendiri**, tersimpan lokal di HP.
- Dynamic island, animasi saat mengisi daya, widget layar utama.
- Bahasa **Indonesia / English**.

<p align="center">
  <img src="docs/images/status-bar.png" alt="Pratinjau status bar Stickery" width="92%">
</p>

<p align="center">
  <img src="docs/images/characters.png" alt="Karakter original Stickery" width="72%">
  <img src="docs/images/screen-pet.png" alt="Screen Pet dari gambar sendiri" width="72%">
</p>

## Cara pasang singkat

1. Download APK dari halaman [Releases](https://github.com/bagasfantasy/stickery/releases/tag/v0.9.15-beta), lalu pasang.
2. Buka Stickery dan ikuti penjelasan izin di dalam aplikasi.
3. Aktifkan **Aksesibilitas** untuk Stickery agar status bar bertema bisa digambar.
4. Jika muncul **“Setelan terbatas”**, buka **Pengaturan → Aplikasi → Stickery → ⋮ → Izinkan setelan terbatas**, lalu ulangi langkah 3.
5. Untuk ikon notifikasi, ketuk **“Nyalakan akses notifikasi”** di tab **Atur**.
6. Pilih karakter, lalu ketuk **Terapkan Stiker**.

Panduan lengkap dengan gambar ada di **Tutorial-Stickery.pdf** pada halaman rilis.

## Izin & privasi

- **Aksesibilitas** dipakai untuk menggambar status bar bertema dan mengetahui aplikasi yang sedang dibuka untuk fitur sembunyi otomatis. **Isi layar tidak dibaca.**
- **Akses notifikasi** bersifat opsional dan hanya dipakai untuk menampilkan **ikon** notifikasi di bar. **Isi notifikasi tidak dibaca atau disimpan.**
- Gambar stiker dan pet pilihan pengguna **tersimpan lokal di HP** dan tidak dikirim ke mana pun.
- Stickery tidak mengirim data pengguna ke server.
- Di sebagian HP, panel notifikasi sistem tetap menampilkan bar bawaan. Itu batas lapisan sistem Android, bukan pengaturan yang salah.

## Build

```bash
./build.sh
```

Build manual tanpa Gradle/AndroidX (aapt2 + javac + d8 + zipalign + apksigner), JDK 17 dan Android SDK 34. Min SDK 26, target SDK 34.

## Pembuat

Dibuat oleh **bgsfntsy**.

Font Baloo 2 digunakan dengan lisensi SIL Open Font License 1.1.

---

# English

**Stickery: Stiker Baterai** turns your Android status bar into a cute themed bar: an original character merged with the battery pill, real battery percentage, pastel themes, notification icons, and a living screen pet.

> **Beta:** Stickery is still in beta. Features may change, and some status-bar behavior depends on your phone brand and Android version.

## Download

**[⬇️ Download Stickery 0.9.15 beta](https://github.com/bagasfantasy/stickery/releases/tag/v0.9.15-beta)**

The release page includes the APK and an illustrated Indonesian tutorial PDF.

## Features

- **48 original characters** in Chibi, 3D, and Flat styles.
- Character merged with the battery pill, real percentage, and charging bolt.
- Three bar styles: Classic, Clean Pill, and Material Pastel.
- Automatic day/night themes plus size, opacity, margin, and spacing controls.
- Clock, Wi-Fi, mobile signal, and notification icons in one themed bar.
- Auto-hide in games, fullscreen video, landscape, or selected apps.
- **Screen Pet** that walks in 8 directions, climbs, sleeps, and reacts to taps, drags, and throws.
- Custom pet and sticker import from your own images, stored locally.
- Dynamic island, charging animation, and home-screen widget.
- **Indonesian / English** language option.

## Quick install

1. Download and install the APK from [Releases](https://github.com/bagasfantasy/stickery/releases/tag/v0.9.15-beta).
2. Open Stickery and follow the in-app permission explanation.
3. Enable **Accessibility** for Stickery so the themed status bar can be drawn.
4. If **“Restricted setting”** appears, go to **Settings → Apps → Stickery → ⋮ → Allow restricted settings**, then repeat step 3.
5. For notification icons, tap **“Turn on notification access”** in the **Settings** tab.
6. Pick a character and tap **Apply Sticker**.

## Permissions & privacy

- **Accessibility** draws the themed status bar and detects the foreground app for auto-hide. **Screen content is not read.**
- **Notification access** is optional and only shows notification **icons**. **Notification content is not read or stored.**
- Imported sticker and pet images stay **local on your phone**.
- Stickery does not send user data to a server.
- On some phones, the system notification panel still shows the built-in bar. That is an Android system-layer limit.

Created by **bgsfntsy**.
