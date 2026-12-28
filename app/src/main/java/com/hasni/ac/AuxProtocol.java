package com.hasni.ac;

/*
 * AUX air-conditioner IR profile.
 * Frame layout/timings adapted from AUXHeatpumpIR by Toni A
 * (https://github.com/ToniA/arduino-heatpumpir), GPL-2.0.
 * Reference remote families: YKR-N/002E and YKR-P/002E.
 * Android port and state controls changed on 2026-12-28.
 */
public final class AuxProtocol {
    public static final int CARRIER_HZ = 38000;

    private static final int HEADER_MARK = 8800;
    private static final int HEADER_SPACE = 4580;
    private static final int BIT_MARK = 490;
    private static final int ONE_SPACE = 1740;
    private static final int ZERO_SPACE = 620;

    // Operating mode values used in byte 6.
    public static final int MODE_AUTO = 0;
    public static final int MODE_COOL = 1;
    public static final int MODE_HEAT = 2;
    public static final int MODE_DRY = 3;
    public static final int MODE_FAN = 4;

    // Fan values written to byte 4.
    public static final int FAN_AUTO = 0;
    public static final int FAN_LOW = 1;
    public static final int FAN_MEDIUM = 2;
    public static final int FAN_HIGH = 3;

    private AuxProtocol() {}

    /**
     * Creates the complete 13-byte AUX frame as mark/space durations.
     * Bits are sent least-significant-bit first, as required by AUXHeatpumpIR.
     */
    public static int[] encode(boolean power, int temp, int mode, int fan,
                               boolean swingVertical, boolean swingHorizontal) {
        int safeTemp = Math.max(16, Math.min(30, temp));
        int safeMode = Math.max(MODE_AUTO, Math.min(MODE_FAN, mode));
        int safeFan = Math.max(FAN_AUTO, Math.min(FAN_HIGH, fan));

        int[] state = new int[] {
                0xC3, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x08, 0x00
        };

        // Byte 9: power bit.
        state[9] |= power ? 0x20 : 0x00;

        // Byte 6: operating mode.
        // The original AUX profile sends AUTO mode when the power bit is OFF.
        if (power) {
            switch (safeMode) {
                case MODE_HEAT: state[6] |= 0x80; break;
                case MODE_COOL: state[6] |= 0x20; break;
                case MODE_DRY:  state[6] |= 0x40; break;
                case MODE_FAN:  state[6] |= 0xC0; break;
                default:        state[6] |= 0x00; break;
            }
        }

        // Byte 1: temperature (temperature - 8) in bits 3..7.
        state[1] |= ((safeTemp - 8) << 3);

        // Byte 4: fan speed.
        switch (safeFan) {
            case FAN_LOW:    state[4] |= 0x60; break;
            case FAN_MEDIUM: state[4] |= 0x40; break;
            case FAN_HIGH:   state[4] |= 0x20; break;
            default:         state[4] |= 0xA0; break;
        }

        // Byte 1 low bits: vertical swing. Byte 2 high bits: horizontal swing.
        if (swingVertical) state[1] |= 0x07;
        if (swingHorizontal) state[2] |= 0xE0;

        int checksum = 0;
        for (int i = 0; i < 12; i++) checksum = (checksum + state[i]) & 0xFF;
        state[12] = checksum;

        // Header (2 entries) + 13 bytes * (8 mark/space pairs) + final mark.
        int[] timings = new int[2 + state.length * 16 + 1];
        int n = 0;
        timings[n++] = HEADER_MARK;
        timings[n++] = HEADER_SPACE;

        for (int value : state) {
            for (int bit = 0; bit < 8; bit++) {
                timings[n++] = BIT_MARK;
                timings[n++] = ((value & (1 << bit)) != 0) ? ONE_SPACE : ZERO_SPACE;
            }
        }
        timings[n] = BIT_MARK;
        return timings;
    }
}
