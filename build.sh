#!/usr/bin/env bash
# Build manual tanpa Gradle: aapt2 + javac + d8 + zipalign + apksigner.
# Toolchain lokal di tools/ (JDK 17 + Android SDK platform 34 / build-tools 34).
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="$PWD/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
BT="$PWD/tools/sdk/build-tools/34.0.0"
ANDROID_JAR="$PWD/tools/sdk/platforms/android-34/android.jar"
BUILD="$PWD/build"
mkdir -p "$BUILD" release

# --- keystore debug (dibuat sekali, dipakai dua flavor) ---
if [ ! -f "$PWD/debug.keystore" ]; then
  keytool -genkeypair -keystore "$PWD/debug.keystore" -storepass android -keypass android \
    -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Custom Battery Debug,O=Bagas,C=ID" >/dev/null 2>&1
  echo "keystore dibuat"
fi

# --- compile resource ---
"$BT/aapt2" compile --dir res -o "$BUILD/res.zip"

# --- compile Java per flavor (source 8, tanpa AndroidX) ---
# src/ bersama + src-<flavor>/ khusus flavor. Katalog personal hanya ada
# di src-personal + assets-personal, tidak pernah masuk APK komersial.
compile_flavor() {
  local flavor="$1"
  rm -rf "$BUILD/classes-$flavor" "$BUILD/dex-$flavor"
  mkdir -p "$BUILD/classes-$flavor" "$BUILD/dex-$flavor"
  find src "src-$flavor" -name '*.java' > "$BUILD/sources-$flavor.txt"
  # PENTING: error javac HARUS menggagalkan build. v3.1 lolos dengan
  # class hilang (drawBolt belum ada) karena '|| true' menelan error,
  # hasilnya APK force close di perangkat.
  if ! javac -source 8 -target 8 -encoding UTF-8 -bootclasspath "$ANDROID_JAR" \
      -d "$BUILD/classes-$flavor" @"$BUILD/sources-$flavor.txt" \
      > "$BUILD/javac-$flavor.log" 2>&1; then
    echo "JAVAC GAGAL ($flavor):"; cat "$BUILD/javac-$flavor.log"; exit 1
  fi
  grep -v 'bootstrap\|warning' "$BUILD/javac-$flavor.log" || true
  "$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$BUILD/dex-$flavor" \
    $(find "$BUILD/classes-$flavor" -name '*.class')
}
compile_flavor commercial
compile_flavor personal

build_flavor() {
  local flavor="$1" out="$2"
  local asset_args=(-A assets)
  if [ "$flavor" = "personal" ]; then asset_args+=(-A assets-personal); fi
  "$BT/aapt2" link -o "$BUILD/$flavor-unsigned.apk" \
    -I "$ANDROID_JAR" \
    --manifest "flavors/$flavor/AndroidManifest.xml" \
    "${asset_args[@]}" \
    "$BUILD/res.zip"
  # masukkan classes.dex
  (cd "$BUILD/dex-$flavor" && "$JAVA_HOME/bin/jar" uf "$BUILD/$flavor-unsigned.apk" classes.dex)
  "$BT/zipalign" -f -p 4 "$BUILD/$flavor-unsigned.apk" "$BUILD/$flavor-aligned.apk"
  "$BT/apksigner" sign --ks "$PWD/debug.keystore" --ks-pass pass:android \
    --key-pass pass:android --out "$out" "$BUILD/$flavor-aligned.apk"
  echo "OK $out"
}

build_flavor commercial "$PWD/release/custom-battery-commercial-v45.apk"
build_flavor personal   "$PWD/release/custom-battery-personal-v45.apk"

echo "=== verify ==="
for apk in release/custom-battery-commercial-v45.apk release/custom-battery-personal-v45.apk; do
  # verifikasi class inti benar-benar ada di dex (anti class hilang)
  "$BT/dexdump" -f "$apk" > /dev/null 2>&1 || true
  unzip -p "$apk" classes.dex > "$BUILD/check.dex"
  for cls in BarAccessibilityService MainActivity CharacterRenderer Presets CrashLog BatteryWidgetProvider IslandView ChargingView PetView BarNotificationListener NotifIcons TestNotif; do
    if ! grep -a -q "$cls" "$BUILD/check.dex"; then
      echo "CLASS HILANG di $apk: $cls"; exit 1
    fi
  done
  echo "dex class inti lengkap: $apk"
  echo "--- $apk"
  "$BT/apksigner" verify --verbose "$apk" | head -4
  "$BT/aapt2" dump badging "$apk" | grep -E "package:|sdkVersion|targetSdkVersion|application-label:|launchable-activity" || true
  ls -lh "$apk"
done
