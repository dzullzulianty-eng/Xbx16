# Root preparation and safety

NovaRoot v0.1.0 is a firmware compatibility checker. It does not unlock the bootloader, exploit a device, patch boot images, or flash partitions.

## Required workflow before a device-specific root guide is published

1. Confirm the exact hardware model and codename.
2. Confirm the region and full installed software/build identifier.
3. Obtain the matching stock firmware from the manufacturer or a source whose origin can be verified.
4. Confirm which image is appropriate: boot.img, init_boot.img, vendor_boot.img, or recovery.img.
5. Record and verify the package SHA-256.
6. Explain the manufacturer's bootloader-unlock procedure and its data-wipe implications.
7. Patch the image on the target phone with the official Magisk app.
8. Provide device-specific recovery guidance before any flashing steps.

## Non-negotiable safeguards

- Never recommend firmware based only on a marketing name.
- Never mix Global, EEA, India, Indonesia, China, or other regional packages.
- Never use an image from a different build just because the model number looks similar.
- Never recommend another person's patched image.
- Warn that bootloader unlocking commonly wipes user data and can affect warranty, security, or payment applications.
- Do not claim that root is risk-free or guaranteed.
- If any required field is unknown, stop and explain what must be verified.
