# Mazz Island — Android project starter

This is a native Kotlin Android Studio project for an Android 8+ phone.

## Included in this starter
- Dark dashboard
- Local persistent reminder / task list
- Add title + detail and a basic alarm scheduled 1 hour ahead
- Mark done / remind again in 10 minutes / delete
- 5-minute quick timer
- High-priority alarm notification channel
- Optional floating Dynamic Island-style pill overlay (requires “Display over other apps” permission)

## Important limitations of v1 starter
- Alarm editor currently offers a simple 1-hour default; date/time picker and repeat schedules are future upgrades.
- The overlay is a basic floating pill, not a full iOS Live Activity clone and may be hidden by MIUI/HyperOS restrictions.
- Exact alarm permission and notification permission must be granted in Android settings.
- Reboot restoration of scheduled alarms and voice input are not implemented yet.
- Test alarm behavior on your device before relying on it for important commitments.

## Build
Open this folder in Android Studio (Giraffe or newer), allow Gradle sync, then Build > Build APK(s).
The environment that generated this source does not have Android SDK/Gradle installed, so it cannot truthfully supply a compiled APK yet.

Application ID: id.mazzkuzz.mazzisland

## Build APK without a PC (GitHub Actions)
This project includes `.github/workflows/android-apk.yml` for cloud builds.
1. Create a GitHub account and a new repository using the phone browser.
2. Upload the project files/folders into the repository (not the ZIP as a single file).
3. Open the repository's Actions tab and run “Build Mazz Island APK” using Run workflow.
4. When complete, open the workflow run, scroll to Artifacts, and download `MazzIsland-debug-apk`.
5. Extract the downloaded artifact ZIP and install `app-debug.apk` on your phone.

This cloud workflow is a build convenience, not a guarantee the starter app is feature-complete. Test all alarms and permissions before depending on it.
