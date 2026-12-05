# Cadence — Focus & Breath Studio

**Cadence** is a native Android app built with Kotlin, Jetpack Compose, and Material 3 for focused deep work and guided breathwork.

## Features

- **Focus Timer:** Custom Canvas 60-tick dial, Pomodoro round tracking, quick presets (`Sprint 15m`, `Classic`, `Flow 45m`), session intentions, and `±1m` fine-tuning.
- **Guided Breathwork:** `Box 4·4·4·4`, `4·7·8 Calm`, and `Resonant 5·5` breathing patterns with an animated petal orb and haptic phase cues.
- **Studio Preferences:** Persisted with Jetpack DataStore (`Nocturne Dark`, `Daylight Light`, or `System` theme, custom phase durations, auto-advance, haptics, and keep-screen-awake).

## Publishing on GitHub & GitHub Pages

1. Push this repository to GitHub (or upload the exported ZIP from AI Studio).
2. Note that **GitHub Pages** serves static HTML websites rather than running native Android `.apk` files directly.
3. To publish the included showcase page on GitHub Pages:
   - Open your GitHub repository **Settings → Pages**.
   - Under **Build and deployment**, set **Source** to **Deploy from a branch**, select your branch (`main`), and choose the **`/docs`** folder.
4. Upload your exported APK (from AI Studio's APK/AAB generator) to **GitHub Releases** so the download button on the GitHub Pages site works for Android users.

## Building Locally

```bash
./gradlew assembleDebug
```
