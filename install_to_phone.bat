@echo off
chcp 65001 >nul
title REMIX HOLY - Handy Installation

echo ===================================================
echo     🍹 REMIX HOLY - 1-CLICK HANDY INSTALLATION 📱
echo ===================================================
echo.

:: 1. Check if APK exists
if not exist "app-debug.apk" (
    if exist "app\build\outputs\apk\debug\app-debug.apk" (
        copy /y "app\build\outputs\apk\debug\app-debug.apk" "app-debug.apk" >nul
    ) else (
        echo [!] app-debug.apk wurde nicht gefunden.
        echo Baue APK frisch...
        call ./gradlew assembleDebug
        if exist "app\build\outputs\apk\debug\app-debug.apk" (
            copy /y "app\build\outputs\apk\debug\app-debug.apk" "app-debug.apk" >nul
        )
    )
)

if not exist "app-debug.apk" (
    echo [FEHLER] app-debug.apk konnte nicht gefunden oder gebaut werden.
    pause
    exit /b 1
)

:: 2. Check if ADB is available in PATH or Android SDK
where adb >nul 2>nul
if %errorlevel% neq 0 (
    if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
        set "PATH=%PATH%;%LOCALAPPDATA%\Android\Sdk\platform-tools"
    )
)

where adb >nul 2>nul
if %errorlevel% neq 0 (
    echo.
    echo [INFO] ADB (Android Debug Bridge) ist noch nicht installiert.
    echo Lade minimale Android Platform-Tools fuer die Installation herunter...
    powershell -Command "Invoke-WebRequest -Uri 'https://dl.google.com/android/repository/platform-tools-latest-windows.zip' -OutFile 'platform-tools.zip'"
    powershell -Command "Expand-Archive -Path 'platform-tools.zip' -DestinationPath '.' -Force"
    del platform-tools.zip >nul 2>nul
    set "PATH=%PATH%;%CD%\platform-tools"
)

echo.
echo ===================================================
echo 1. Verbinde dein Android-Smartphone per USB-Kabel.
echo 2. Aktiviere auf dem Handy: 
echo    - 'Entwickleroptionen' -> 'USB-Debugging'
echo 3. Bestaetige die Sicherheitsabfrage auf dem Handy-Display ("USB-Debugging immer zulassen").
echo ===================================================
echo.
echo Suche nach verbundenem Smartphone...
adb devices
echo.

adb wait-for-device
echo [OK] Smartphone erkannt!
echo.
echo Installiere REMIX HOLY App auf deinem Smartphone...
adb install -r -d -g app-debug.apk

if %errorlevel% equ 0 (
    echo.
    echo ===================================================
    echo ✅ ERFOLGREICH INSTALLIERT!
    echo Starte die App auf deinem Smartphone...
    echo ===================================================
    adb shell monkey -p com.aistudio.remixholy.tasting -c android.intent.category.LAUNCHER 1 >nul 2>nul
) else (
    echo.
    echo [!] Falls die Installation fehlschlug:
    echo 1. Schalte auf dem Handy 'Play Protect' in Google Play temporaer stumm.
    echo 2. Deinstalliere ggf. eine aeltere Version der App.
    echo 3. Stelle sicher, dass 'USB-Debugging (Sicherheitseinstellungen)' aktiv ist (bei Xiaomi/POCO/Huawei).
)

echo.
pause
