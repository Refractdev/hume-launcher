#!/usr/bin/env bash
# Isolated emulator fixtures: verify routing without installing third-party services.
set -euo pipefail
cd "$(dirname "$0")/../.."
sdk="${ANDROID_HOME:?Set ANDROID_HOME}";bt="$sdk/build-tools/34.0.0";jar="$sdk/platforms/android-34/android.jar";out=build/fixtures
mkdir -p "$out/classes" "$out/dex"
cat > "$out/Fixture.java" <<'JAVA'
package com.tvappos.fixture;
public class Fixture extends android.app.Activity {
    public void onCreate(android.os.Bundle b){super.onCreate(b);android.widget.TextView t=new android.widget.TextView(this);t.setText("Routing test fixture");t.setTextColor(-1);t.setTextSize(30);t.setGravity(17);t.setBackgroundColor(0xff142034);setContentView(t);}
}
JAVA
javac --release 11 -classpath "$jar" -d "$out/classes" "$out/Fixture.java"
"$bt/d8" --min-api 24 --lib "$jar" --output "$out/dex" "$out/classes/com/tvappos/fixture/Fixture.class"
for item in 'com.apple.atve.androidtv.appletv|Apple TV' 'com.netflix.ninja|Netflix' 'com.disney.disneyplus|Disney+' 'com.amazon.amazonvideo.livingroom|Prime Video' 'com.tvappos.fixture.game|Review Game'; do
    pkg="${item%%|*}";name="${item#*|}";category=""
    if [[ "$pkg" == com.tvappos.fixture.game ]]; then category='android:appCategory="game" android:isGame="true"'; fi
    cat > "$out/AndroidManifest.xml" <<XML
<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="$pkg">
<uses-sdk android:minSdkVersion="24" android:targetSdkVersion="28"/>
<application android:label="$name" $category><activity android:name="com.tvappos.fixture.Fixture" android:exported="true" android:screenOrientation="landscape">
<intent-filter><action android:name="android.intent.action.MAIN"/><category android:name="android.intent.category.LEANBACK_LAUNCHER"/></intent-filter>
<intent-filter><action android:name="android.intent.action.VIEW"/><category android:name="android.intent.category.DEFAULT"/><category android:name="android.intent.category.BROWSABLE"/><data android:scheme="https"/></intent-filter>
</activity></application></manifest>
XML
    "$bt/aapt2" link -o "$out/$pkg-base.apk" -I "$jar" --manifest "$out/AndroidManifest.xml"
    (cd "$out/dex" && zip -q "../$pkg-base.apk" classes.dex)
    "$bt/zipalign" -f 4 "$out/$pkg-base.apk" "$out/$pkg-aligned.apk"
    "$bt/apksigner" sign --ks debug.keystore --ks-pass pass:android --key-pass pass:android --out "$out/$pkg.apk" "$out/$pkg-aligned.apk"
    "$sdk/platform-tools/adb" install -r --no-streaming "$out/$pkg.apk"
done
