# Kagi Maps for Android

A lightweight Android wrapper for [Kagi Maps](https://kagi.com/maps).

## Features

- Full-screen map experience.
- Android location permission and geolocation support.
- JavaScript and DOM storage enabled.
- Kagi subdomains remain inside the app.
- External links open in the default browser.
- Minimal interface with no unnecessary features.

## Requirements

- Android device with Android System WebView.
- Internet connection.

## Installation

Download the latest APK from the [Releases](../../releases) page and install it on your Android device.

## Building

1. Clone the repository.
2. Open the project in Android Studio (Jellyfish or newer).
3. Allow Gradle to sync.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

Alternatively, push the project to GitHub and run the **Build APK** workflow under Actions. The resulting debug APK will be available as a workflow artifact.

## Notes

This is a WebView wrapper, not a native maps client. It requires an internet connection and a working Android System WebView.
