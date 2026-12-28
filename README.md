# HASNI AC — 1.4.0

Arabic Android IR remote for the RAYLAN RAC-XA-T1 12K air conditioner.

## AUX 1 profile
This release replaces the previous generic AUX byte-frame encoder with the actual AUX 1 timing tables extracted from the Code Cooker **Remote for AUX AC** Android package (2.0.1, arm64-v8a).

- Package: `com.lazycoder.aux_ac_remote`
- Verified source XAPK SHA-256: `1ffbace5e372cb973e2ba1133822e57d864be9c152b36ad3db11a8f94ee5036f`
- Carrier: 38,000 Hz
- 23 extracted signal frames: 15 temperature frames (16–30 °C), power on/off, cooling/heating, and four fan speeds.
- Each frame contains 212 mark/space timing values in microseconds.
- Every supported control sends its own matching AUX 1 frame using Android `ConsumerIrManager.transmit()`.

## Available controls
- Power on and power off.
- Temperature 16–30 °C.
- Cool and heat modes.
- Auto, low, medium, and high fan speeds.
- Sleep timer: sends the extracted power-off frame at the selected time, including while the activity is not open.

Swing and Auto/Dry/Fan operating modes are not advertised as working because the AUX 1 profile extracted from this application did not contain separate frames for those controls. The interface does not show buttons that have no corresponding AUX 1 command.

## Verification status
The signal arrays and their mapping were extracted from the original app's Dart AOT object pool and cross-checked against its getters and IR service:
- temperature map keys 16 through 30;
- heat and cool mode arrays;
- auto/low/medium/high fan arrays;
- power-on and power-off arrays;
- 38 kHz carrier.

The Android build can verify that the phone API accepts the command data, but only a physical test can prove that this exact RAYLAN indoor unit responds to AUX 1. The phone IR transmitter cannot read an acknowledgement from the air conditioner.

## Build
GitHub Actions builds a debug APK on every push to `main`. The workflow restores the same cached signing keystore and reuses it for later APKs, so subsequent builds retain the same signing identity while the repository cache is retained.
