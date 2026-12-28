package com.hasni.ac;

/**
 * Experimental generic AUX-like frame.
 * This is NOT verified against the AUX 1 profile used by the user's working remote app.
 * Replace with captured/confirmed AUX 1 state encoding before claiming appliance compatibility.
 */
public final class AuxProtocol {
    private AuxProtocol() {}

    public static int[] encode(boolean power, int temp, int mode, int fan) {
        byte[] state = new byte[13];
        state[0] = (byte)0xA1;
        state[1] = (byte)(power ? 0x01 : 0x00);
        state[2] = (byte)Math.max(16, Math.min(30, temp));
        state[3] = (byte)(mode & 0x07);
        state[4] = (byte)(fan & 0x03);
        int sum = 0;
        for (int i=0;i<12;i++) sum = (sum + (state[i] & 0xff)) & 0xff;
        state[12] = (byte)sum;

        int[] out = new int[2 + 13 * 8 * 2 + 2];
        int n=0;
        out[n++]=9000; out[n++]=4500;
        for (byte value : state) {
            for (int bit=7; bit>=0; bit--) {
                out[n++]=560;
                out[n++]=((value >> bit)&1)==1 ? 1690 : 560;
            }
        }
        out[n++]=560; out[n++]=40000;
        return out;
    }
}
