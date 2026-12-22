# NovaRoot v0.1.0 validation checklist

## Automated build

The Android Build workflow runs Gradle assembleDebug on pushes, pull requests, and manual workflow dispatch. A successful workflow should upload NovaRoot-debug-apk.

## Manual device checks

1. Install the debug APK on Android 8.0 or newer.
2. Launch the app and confirm the dashboard renders.
3. Keep internet enabled and enter a catalogued device identity.
4. For the initial Redmi 10 2022 reference record, expect an identity/reference result and no firmware recommendation because builds is intentionally empty.
5. Change the model number or codename and confirm the app rejects the non-matching device.
6. Turn off internet and confirm the app shows a network/catalog error without crashing.
7. For a future verified firmware record, test both an exact build-and-region match and at least one wrong build and wrong region. Only the exact combination may show download/source links.

## Known limitations

- The device catalog is an initial sample, not an all-Android database.
- The app does not download firmware or calculate the downloaded file's SHA-256.
- The app does not unlock bootloaders, patch images, or flash partitions.
- A device identity marked reference_only is not sufficient to show any firmware package.
