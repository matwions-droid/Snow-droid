# Snow-droid ❄️

Android app that displays animated winter effects above other apps.

## Features
- Transparent overlay that does not intercept touches: keep scrolling and using other apps.
- Separate Snow and Cold tabs with independent controls.
- Snow: adjustable flake count, falling speed, flake size, and wind.
- Cold: adjustable floating emoji count (0–12), flight speed, emoji size, and wind direction/strength.
- Snowfall and Cold mode can be enabled or disabled independently.
- Foreground notification while an overlay effect is active.

## Build
Open the repository in Android Studio, or run **Build Android APK** in the Actions tab. Download the generated APK from the workflow run's **Artifacts** section.

On first use, allow **Display over other apps** for Snow-droid, then enable either effect from the app.

## Publish a GitHub Release
1. Open **Actions** → **Build Android APK**.
2. Select **Run workflow**.
3. Enter a version such as `1.0.0`.
4. Run the workflow. It builds `SnowScreen.apk` and publishes it under **Releases** with tag `v1.0.0`.

Pushes to `main` build an Actions artifact; manually running the workflow publishes a versioned Release.
