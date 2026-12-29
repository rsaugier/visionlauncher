@echo off
rem Installs the APK on the phone connected over USB. Result is also saved in install-log.txt.
setlocal
cd /d "%~dp0"
set "APK=VisionLauncher-0.8.apk"
set "LOG=install-log.txt"

set "ADB=%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe"
if not exist "%ADB%" if defined ANDROID_HOME set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"
if not exist "%ADB%" for %%I in (adb.exe) do set "ADB=%%~$PATH:I"
if not defined ADB goto no_adb
if not exist "%ADB%" goto no_adb

echo Unlock the phone, and accept the USB debugging prompt if it appears.
"%ADB%" start-server
"%ADB%" -d wait-for-device

> "%LOG%" 2>&1 "%ADB%" devices -l
>> "%LOG%" 2>&1 "%ADB%" -d install -r "%APK%"
set "RESULT=%ERRORLEVEL%"
>> "%LOG%" echo Install exit code: %RESULT%
>> "%LOG%" echo Android version:
>> "%LOG%" 2>&1 "%ADB%" -d shell getprop ro.build.version.release
>> "%LOG%" echo Gemini version:
>> "%LOG%" 2>&1 "%ADB%" -d shell "dumpsys package com.google.android.apps.bard | grep versionName"

type "%LOG%"
echo.
if "%RESULT%"=="0" (echo INSTALLED: open "Vision Launcher" on the phone.) else (echo INSTALL FAILED: see the message above.)
pause
exit /b %RESULT%

:no_adb
echo adb.exe not found. In Android Studio: SDK Manager, SDK Tools, Android SDK Platform-Tools.
> "%LOG%" echo adb.exe not found
pause
exit /b 1
