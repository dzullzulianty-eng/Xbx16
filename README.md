# NovaRoot

NovaRoot is an Android application for checking device-specific firmware compatibility before preparing a Magisk-based root workflow.

**Current version:** 0.1.0  
**Platform:** Android 8.0+ (API 26+)  
**Project status:** Initial online compatibility checker

## Current features

- Native Android dashboard.
- Reads basic device hints from Android build properties.
- Lets the user correct the exact model, codename, region, and full build identifier.
- Fetches the device catalog from GitHub over HTTPS.
- Requires an exact device/build/region match before showing a firmware candidate.
- Rejects unverified records, non-HTTPS links, unsupported partition names, and missing SHA-256 values.
- Links to the official Magisk installation documentation.

## Important limitation

The initial catalog includes a reference-only identity record for Redmi 10 2022 (21121119SG, codename selene). It intentionally contains no firmware build entries, so NovaRoot will not recommend a download for this device yet. This prevents the app from guessing a firmware package from an incomplete match.

NovaRoot v0.1.0 does not download firmware, unlock bootloaders, patch images, flash partitions, or calculate a downloaded file's SHA-256. A maintainer must verify the package checksum independently before publishing an entry as verified. The current catalog is only a small starting dataset, not yet a complete database for all Android devices.

## Online catalog

The application reads:

https://raw.githubusercontent.com/dzullzulianty-eng/Xbx16/main/catalog/devices.json

See docs/CATALOG_SCHEMA.md before adding a device or firmware build.

## Build APK

Requirements:

- JDK 17
- Android SDK Platform 35
- Gradle 8.9

Build a debug APK:

    gradle :app:assembleDebug

Output:

    app/build/outputs/apk/debug/app-debug.apk

A GitHub Actions workflow builds the debug APK and uploads it as an artifact on pushes, pull requests, and manual workflow dispatch.

## Safety

Read docs/ROOT_SAFETY.md before adding root or flashing functionality. Firmware compatibility must be exact; similar model names are not sufficient.
