# Wireless Debug Toggle

Android APK that gives the device owner a one-tap UI for enabling or disabling Android wireless debugging after the app has been installed and granted `android.permission.WRITE_SECURE_SETTINGS` through ADB.

## Important Security Boundary

Android does not allow an ordinary sideloaded APK to enable wireless debugging by itself. This project uses the strongest no-root route: install the APK over ADB once, grant `WRITE_SECURE_SETTINGS` once, then the app can toggle the real `adb_wifi_enabled` global setting from its buttons.

## Package

- Application ID: `com.michaelovsky.wirelessdebugtoggle`
- Main activity: `com.michaelovsky.wirelessdebugtoggle/.MainActivity`
- Self-test receiver: `com.michaelovsky.wirelessdebugtoggle/.SelfTestReceiver`
- Self-test action: `com.michaelovsky.wirelessdebugtoggle.SELF_TEST`

## Build

```powershell
.\scripts\Build-Apk.ps1
```

The debug APK is created at:

```text
app\build\outputs\apk\debug\app-debug.apk
```

## Install And Grant

```powershell
.\scripts\Install-And-Grant.ps1
```

This installs the APK on the connected Android device and grants:

```text
android.permission.WRITE_SECURE_SETTINGS
```

## Verify

```powershell
.\scripts\Run-SelfTest.ps1
```

The self-test runs inside the app process. It writes `adb_wifi_enabled=0`, records proof, then writes `adb_wifi_enabled=1` again so ADB is restored after the test.

## Manual Use

Open **Wireless Debug Toggle** on the Android device:

- Tap **Enable Wireless Debugging** to set `adb_enabled=1` and `adb_wifi_enabled=1`.
- Tap **Disable Wireless Debugging** to set `adb_wifi_enabled=0`.
- Tap **Open Developer Options** if you want to inspect Android's built-in debugging screen.
