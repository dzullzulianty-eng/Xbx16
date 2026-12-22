# NovaRoot online firmware catalog

The Android app reads catalog/devices.json over HTTPS.

Raw endpoint:
https://raw.githubusercontent.com/dzullzulianty-eng/Xbx16/main/catalog/devices.json

## Device identity

Every device record contains brand, marketingName, modelNumbers, codename, identityStatus, identitySourceUrl, and builds.

## Firmware build entry

A build may be added only after independent verification. Example shape:

    {
      "buildCode": "EXACT_BUILD_ID",
      "region": "Global",
      "androidVersion": "13",
      "packageType": "Fastboot ROM",
      "downloadUrl": "https://manufacturer.example/verified-package",
      "sourceUrl": "https://manufacturer.example/device/build-page",
      "partition": "boot",
      "sha256": "64 hexadecimal characters",
      "reviewedAt": "2026-12-22",
      "verified": false
    }

This is a schema illustration, not a real firmware download. Do not publish it as a usable package. Set verified to true only after checking the exact model, region, full build identifier, package origin, target image partition, and SHA-256 checksum. The parent device record must also have identityStatus set to verified; otherwise the app will not show the firmware candidate. NovaRoot 0.1.0 checks that a checksum is present and correctly formatted, but does not hash downloaded firmware files itself.

## App-side rejection rules

NovaRoot rejects a candidate unless all of these conditions hold:

1. Manufacturer, exact model number, and codename match.
2. The complete build identifier matches.
3. Firmware region matches the user's selection.
4. The record has verified=true.
5. Both package and verification links use HTTPS.
6. The target partition is boot, init_boot, vendor_boot, or recovery.
7. A 64-character hexadecimal SHA-256 value and review date are present.

A missing match means no recommendation, not permission to use a similar model's firmware.

## Maintenance

- Prefer official manufacturer sources for stock firmware.
- Do not mirror firmware binaries in this repository.
- Keep package source URLs and checksum evidence.
- Record region and exact full build ID; do not use only Android version or marketing name.
- Re-check old entries whenever a vendor republishes firmware.
