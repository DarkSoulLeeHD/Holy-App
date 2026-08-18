#!/bin/bash

echo "==================================================="
echo "    🍹 REMIX HOLY - 1-CLICK HANDY INSTALLATION 📱"
echo "==================================================="
echo ""

# Find APK
APK_FILE="app-debug.apk"
if [ ! -f "$APK_FILE" ]; then
    if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
        cp "app/build/outputs/apk/debug/app-debug.apk" "app-debug.apk"
    elif [ -f "./gradlew" ]; then
        echo "Baue APK frisch..."
        chmod +x ./gradlew
        ./gradlew assembleDebug
        cp "app/build/outputs/apk/debug/app-debug.apk" "app-debug.apk"
    fi
fi

if [ ! -f "$APK_FILE" ]; then
    echo "❌ Fehler: app-debug.apk wurde nicht gefunden!"
    exit 1
fi

# Check ADB
if ! command -v adb &> /dev/null; then
    if [ -d "$HOME/Library/Android/sdk/platform-tools" ]; then
        export PATH="$PATH:$HOME/Library/Android/sdk/platform-tools"
    elif [ -d "$HOME/Android/Sdk/platform-tools" ]; then
        export PATH="$PATH:$HOME/Android/Sdk/platform-tools"
    fi
fi

if ! command -v adb &> /dev/null; then
    echo "ADB wird benötigt. Bitte installiere 'adb' (z.B. via 'brew install android-platform-tools' auf Mac oder 'sudo apt install adb' auf Linux)."
    exit 1
fi

echo "Verbinde dein Smartphone per USB und aktiviere 'USB-Debugging' in den Entwickleroptionen..."
adb devices

echo "Warte auf Gerät..."
adb wait-for-device

echo "Installiere REMIX HOLY..."
adb install -r -d -g "$APK_FILE"

if [ $? -eq 0 ]; then
    echo "✅ Erfolgreich installiert!"
    adb shell monkey -p com.aistudio.remixholy.tasting -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
else
    echo "❌ Installation fehlgeschlagen. Bitte USB-Debugging und Play Protect Einstellungen prüfen."
fi
