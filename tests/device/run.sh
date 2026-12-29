#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
sdk="${ANDROID_HOME:?Set ANDROID_HOME}";bt="$sdk/build-tools/34.0.0";jar="$sdk/platforms/android-34/android.jar"
app_id="${TEST_APPLICATION_ID:-com.tvappos.launcher}"
out=build/device-tests
mkdir -p "$out/classes" "$out/dex"
cat > "$out/AndroidManifest.xml" <<XML
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$app_id.tests">
<uses-sdk android:minSdkVersion="24" android:targetSdkVersion="34"/>
<application android:label="tvappOS device regression"/>
<instrumentation android:name="com.tvappos.launcher.LauncherRegression" android:targetPackage="$app_id"/>
<instrumentation android:name="com.tvappos.launcher.LauncherCapture" android:targetPackage="$app_id"/>
</manifest>
XML
"$bt/aapt2" link -o "$out/base.apk" -I "$jar" --manifest "$out/AndroidManifest.xml"
javac --release 11 -classpath "$jar:build/classes" -d "$out/classes" tests/device/*.java
"$bt/d8" --min-api 24 --lib "$jar" --classpath build/classes --output "$out/dex" $(find "$out/classes" -name "*.class")
(cd "$out/dex" && zip -q ../base.apk classes.dex)
"$bt/zipalign" -f 4 "$out/base.apk" "$out/aligned.apk"
if [ -n "${RELEASE_KEYSTORE:-}" ]; then
    "$bt/apksigner" sign --ks "$RELEASE_KEYSTORE" --ks-pass env:RELEASE_KEYSTORE_PASS --ks-key-alias "${RELEASE_KEY_ALIAS:-tvappos-preview}" --out "$out/tests.apk" "$out/aligned.apk"
else
    "$bt/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out "$out/tests.apk" "$out/aligned.apk"
fi
"$sdk/platform-tools/adb" install -r --no-streaming "$out/tests.apk"
"$sdk/platform-tools/adb" shell am start -a android.settings.SETTINGS
"$sdk/platform-tools/adb" shell am force-stop "$app_id"
"$sdk/platform-tools/adb" shell am instrument -w "$app_id.tests/com.tvappos.launcher.${TEST_RUNNER:-LauncherRegression}"
