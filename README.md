# Kagi Maps for Android (WebView wrapper)

A tiny Android app that opens `https://kagi.com/maps` in a full-screen WebView.

## Build
Open this folder in Android Studio (Jellyfish or newer), let Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.

Or push this project to a GitHub repository and run the **Build APK** workflow under Actions. Download the `kagi-maps-debug-apk` artifact.

## Notes
- JavaScript and DOM storage are enabled for the Maps web app.
- Android location permission is requested when Kagi Maps asks for geolocation.
- Links to other websites open in the browser; Kagi subdomains remain in the app.
- This is a WebView wrapper, not a native maps client. It requires internet access and a working Android System WebView.
- The debug APK from the workflow is installable but not a Play Store release.
