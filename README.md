# VISUDO

Android-first standalone Luau editor (0.1.0). The APK has not been built or device-tested yet. It edits code; it does not run it and does not interact with the Roblox client.

## Install on an Android phone (Android 8+)
1. Sign in to GitHub, open this repository's **Actions** tab and open the newest successful **Android** run.
2. Under **Artifacts**, download `visudo-debug-apk` (a ZIP).
3. In the Files app, extract the ZIP and tap `app-debug.apk`.
4. If asked, allow that app to install unknown apps, go back and tap **Install**. Turn the permission off afterwards.
5. If Samsung Auto Blocker stops the install, turn it off under Settings > Security and privacy, install, then turn it on again.

Each CI run may sign with a different debug key. If an update fails with a package conflict, export your scripts, uninstall VISUDO and install again (uninstalling deletes its scripts).

## Build
JDK 17, Android SDK 35, Gradle 8.9: `gradle testDebugUnitTest assembleDebug`
