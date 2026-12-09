# DLS KEMZY

Android companion app for opening Exclave and launching Dream League Soccer.

## Current behavior
- Opens the installed Exclave app so you can select/connect your VPN profile there.
- Launches Dream League Soccer if Android can find its installed package.
- Does not start its own VPN service; Android generally allows only one active VPN at a time.
- Does not automatically detect Exclave's connection state. Check connection status inside Exclave.
- Does not inject into, modify, or control DLS gameplay. Any game-stat sliders would only store local preset values and have no in-game effect.

## Use
1. Install Exclave and import a compatible profile into it.
2. Open DLS KEMZY and tap **OPEN EXCLAVE VPN**.
3. Connect inside Exclave.
4. Return to DLS KEMZY and tap **LAUNCH DREAM LEAGUE SOCCER**.

GitHub Actions builds a debug APK; download it from the workflow run's Artifacts after a successful build.
