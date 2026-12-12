#!/bin/bash
set -euo pipefail
bt="${ANDROID_HOME}/build-tools/35.0.0"
jar="${ANDROID_HOME}/platforms/android-35/android.jar"
mkdir -p build
out=$(mktemp -d "$PWD/build/tmp.XXXXXX")
mkdir "$out/classes"
"$bt/aapt2" compile --dir res -o "$out/res.zip"
"$bt/aapt2" link -I "$jar" --manifest AndroidManifest.xml -o "$out/app.apk" "$out/res.zip"
if [[ -n "${ECJ:-}" ]]; then compiler=(java -jar "$ECJ" -1.8 -proc:none); else compiler=(javac -source 8 -target 8); fi
"${compiler[@]}" -encoding UTF-8 -classpath "$jar" -d "$out/classes" src/*.java tests/*.java
java -cp "$out/classes" fr.jdejaune.yellowenglish.Tests
rm "$out/classes/fr/jdejaune/yellowenglish/Tests.class"
"$bt/d8" --min-api 29 --lib "$jar" --output "$out" "$out"/classes/fr/jdejaune/yellowenglish/*.class
(cd "$out" && zip -q app.apk classes.dex)
"$bt/zipalign" -f -P 16 4 "$out/app.apk" "$out/aligned.apk"
ks="${KEYSTORE:-build/test.jks}"
export KS_PASS="${KS_PASS:-android}"
if [[ ! -f "$ks" ]]; then keytool -genkeypair -keystore "$ks" -storepass:env KS_PASS -keypass:env KS_PASS -alias yellow -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=Yellow English Test"; fi
apk=build/Yellow-English-v0.3.0.apk
"$bt/apksigner" sign --ks "$ks" --ks-pass env:KS_PASS --out "$apk" "$out/aligned.apk"
"$bt/apksigner" verify --verbose "$apk"
