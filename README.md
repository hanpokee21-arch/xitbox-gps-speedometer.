# XITBOX GPS SPEEDOMETER

Native Android starter project. GPS-only speed display with current speed, max, average, trip distance, and reported GPS accuracy.

## Build APK
This repository includes a GitHub Actions workflow. Upload the project to a GitHub repository, then:
1. Open the repository's **Actions** tab.
2. Select **Build Android APK**.
3. Tap **Run workflow** (or push to `main`).
4. When complete, open the workflow run and download the `XITBOX-GPS-SPEEDOMETER-APK` artifact.
5. Extract the artifact ZIP; it contains `app-debug.apk`.

The debug APK is for testing and is not Play Store signed.

## Notes
- Requires Android 6.0+ (minSdk 23).
- Grant location permission and enable device GPS.
- For better reception, test outdoors with a clear view of the sky.
- GPS readings can lag or vary; this is not a certified measuring instrument.
- This first version stops location updates while the app is backgrounded to avoid continuous background tracking.
