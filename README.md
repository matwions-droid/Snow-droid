# Snow-droid ❄️

Android app that displays animated falling snow above other apps.

## Features
- Transparent overlay that does not intercept touches: keep scrolling and using other apps.
- Adjustable snowflake count, falling speed, flake size, and wind.
- Foreground notification while the overlay is active.
- GitHub Actions builds a debug APK automatically.

## Build
Open the repository in Android Studio, or run **Build Android APK** in the Actions tab. Download the generated APK from the workflow run's **Artifacts** section.

On first use, allow **Display over other apps** for Snow Screen, then tap **Увімкнути снігопад**.


## Publish a GitHub Release

1. Open **Actions** → **Build Android APK**.
2. Select **Run workflow**.
3. Enter a version such as `1.0.0`.
4. Run the workflow. It builds `SnowScreen.apk` and publishes it under **Releases** with tag `v1.0.0`.

Pushes to `main` build an Actions artifact; manually running the workflow publishes a versioned Release.
