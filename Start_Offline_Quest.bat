@echo off
title Offline Quest - PC Emulator Launcher
echo Starting Medium_Phone_API_37.0 Android Emulator...
start "" "%LOCALAPPDATA%\Android\Sdk\emulator\emulator.exe" -avd Medium_Phone_API_37.0 -no-snapshot-load

echo Waiting for Android Emulator to boot (this takes ~20-40 seconds)...
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" wait-for-device

:waitboot
for /f "delims=" %%i in ('"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" shell getprop sys.boot_completed 2^>nul') do set boot=%%i
if not "%boot%"=="1" (
    timeout /t 2 /nobreak >nul
    goto waitboot
)

echo Installing and launching Offline Quest...
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" install -r "f:\TG\My projects\Quest App New\app\build\outputs\apk\debug\app-debug.apk"
"%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" shell am start -n "com.offlinequest.app/.MainActivity"
echo Done! You can minimize this window.
pause
