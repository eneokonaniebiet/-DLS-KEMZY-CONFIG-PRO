# DLS KEMZY CONFIG PRO

Android companion app starter project.

## Features
- Connect/disconnect status UI (VPN service is a placeholder until a real, user-provided tunnel profile is integrated)
- Floating-style control panel screen
- Demo sliders for Speed, Acceleration, Stamina, Strength, Tackling, Passing, Ball Control, and Goalkeeping
- Launches Dream League Soccer through Android's package launch intent when installed
- GitHub Actions builds a debug APK

## Important
This app does not modify DLS game memory, internal player attributes, or match outcomes. The sliders are UI/demo settings only. A VPN changes network routing and cannot boost player stats. Do not commit VPN configuration files, private keys, passwords, or tokens.

## Build
Open the project in Android Studio or use the **Build APK** GitHub Actions workflow. Download the generated `app-debug.apk` from the workflow's Artifacts section.


## WireGuard profile setup (kept on your phone)
1. Install the official WireGuard Android app from Google Play.
2. Save your VPN provider's WireGuard `.conf` file on your device. Keep it private; it contains a secret private key.
3. Open WireGuard and tap **+** then **Import from file or archive**.
4. Select the profile and enable its tunnel inside WireGuard.
5. Return to this companion app and open DLS if you want.

This app launches WireGuard but does not directly control its tunnel or read the private profile. The companion's Connect button is only a demo indicator, not proof of VPN connectivity. Use WireGuard's own tunnel status to confirm connection.
