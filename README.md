# DLS KEMZY

Android companion app for Exclave and Dream League Soccer, with a floating K quick panel.

## Features
- Opens Exclave for VPN profile selection and connection (connection is managed in Exclave).
- Launches Dream League Soccer when Android can identify the installed package.
- Optional movable floating K button and quick panel displayed over other apps after the user grants Android's overlay permission.
- Quick panel provides Exclave/DLS launch buttons and 12 adjustable local preset sliders (Speed, Acceleration, Stamina, Strength, Tackling, Passing, Ball Control, Dribbling, Goalkeeping, GK Reflexes, Finishing, Sprint Speed). Slider values persist on this device only.

## Limitations
- Does not start a second VPN tunnel or automatically read Exclave's VPN status.
- Preset sliders do not change DLS gameplay, player stats, or game memory.
- Android may remove the overlay if the app process is stopped; reopen KEMZY and enable it again if needed.

## Use
1. Install Exclave and import a compatible profile.
2. Open KEMZY and tap **OPEN EXCLAVE VPN**; connect inside Exclave.
3. Return to KEMZY and tap **ENABLE FLOATING K PANEL**. Grant **Display over other apps** permission and return to KEMZY, then tap the enable button again.
4. Tap **OPEN DLS + SHOW FLOATING PANEL** or launch DLS separately. Tap the floating K bubble to show/hide quick controls.

GitHub Actions builds a debug APK. Download it from the workflow run's Artifacts after a successful build.
