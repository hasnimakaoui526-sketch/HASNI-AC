# HASNI AC

Arabic Android IR remote for the RAYLAN RAC-XA-T1 12K air conditioner.

## Current implementation (version 1.1.1)
- Native Android app using the phone's Consumer IR transmitter.
- AUX 13-byte air-conditioner frame profile with 38 kHz carrier.
- Power, 16–30 °C, Auto/Cool/Heat/Dry/Fan, four fan settings, vertical swing and horizontal swing.
- Local persistence of the last selected settings.

## Protocol source and compatibility
The AUX frame format and timings are adapted from **AUXHeatpumpIR** in Toni A's
[arduino-heatpumpir project](https://github.com/ToniA/arduino-heatpumpir),
which documents support for AUX remotes YKR-N/002E and YKR-P/002E.
That implementation is licensed under GPL-2.0; see [LICENSE](LICENSE).

The RAYLAN RAC-XA-T1 12K exact factory remote / IR protocol has not been independently
identified in public technical documentation. Selecting AUX 1 in a third-party remote
app has reportedly operated this unit, but that observation does not prove that its
AUX 1 profile is byte-for-byte the same as YKR-N/002E / YKR-P/002E.
The Android app can transmit IR but cannot read the air-conditioner's acknowledgement
or actual state. Verify each control by observing the indoor unit.

## Build
GitHub Actions builds a debug APK on every push to `main`.
