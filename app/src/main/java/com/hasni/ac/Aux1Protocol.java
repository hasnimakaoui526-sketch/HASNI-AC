package com.hasni.ac;

import android.util.Base64;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.zip.GZIPInputStream;

/**
 * AUX 1 signal tables extracted from Code Cooker Remote for AUX AC 2.0.1.
 * Package: com.lazycoder.aux_ac_remote (arm64-v8a).
 * The timing arrays are direct ConsumerIrManager mark/space durations (microseconds).
 * Verified source XAPK SHA-256: 1ffbace5e372cb973e2ba1133822e57d864be9c152b36ad3db11a8f94ee5036f
 */
public final class Aux1Protocol {
    public static final int CARRIER_HZ = 38000;
    public static final int MIN_TEMPERATURE = 16;
    public static final int MAX_TEMPERATURE = 30;
    public static final int MODE_COOL = 1;
    public static final int MODE_HEAT = 2;
    public static final int FAN_AUTO = 0;
    public static final int FAN_LOW = 1;
    public static final int FAN_MEDIUM = 2;
    public static final int FAN_HIGH = 3;

    private static final int VALUES_PER_PATTERN = 212;
    private static final String DATA_GZIP_BASE64 =
            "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";

    private static final int[][] TEMPERATURE_PATTERNS = new int[MAX_TEMPERATURE - MIN_TEMPERATURE + 1][];
    private static final int[] HEAT_MODE;
    private static final int[] COOL_MODE;
    private static final int[] FAN_AUTO_PATTERN;
    private static final int[] FAN_LOW_PATTERN;
    private static final int[] FAN_MEDIUM_PATTERN;
    private static final int[] FAN_HIGH_PATTERN;
    private static final int[] POWER_OFF_PATTERN;
    private static final int[] POWER_ON_PATTERN;

    static {
        byte[] compressed = Base64.decode(DATA_GZIP_BASE64, Base64.NO_WRAP);
        byte[] raw;
        try {
            raw = gunzip(compressed);
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
        ByteBuffer input = ByteBuffer.wrap(raw).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < TEMPERATURE_PATTERNS.length; i++) {
            TEMPERATURE_PATTERNS[i] = readPattern(input);
        }
        HEAT_MODE = readPattern(input);
        COOL_MODE = readPattern(input);
        FAN_AUTO_PATTERN = readPattern(input);
        FAN_LOW_PATTERN = readPattern(input);
        FAN_MEDIUM_PATTERN = readPattern(input);
        FAN_HIGH_PATTERN = readPattern(input);
        POWER_OFF_PATTERN = readPattern(input);
        POWER_ON_PATTERN = readPattern(input);
        if (input.hasRemaining()) {
            throw new IllegalStateException("Unexpected AUX 1 pattern data remaining");
        }
    }

    private Aux1Protocol() { }

    private static byte[] gunzip(byte[] input) throws IOException {
        try (GZIPInputStream gzip = new GZIPInputStream(new ByteArrayInputStream(input));
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int read;
            while ((read = gzip.read(buffer)) != -1) output.write(buffer, 0, read);
            return output.toByteArray();
        }
    }

    private static int[] readPattern(ByteBuffer input) {
        if (input.remaining() < VALUES_PER_PATTERN * 4) {
            throw new IllegalStateException("Truncated AUX 1 timing data");
        }
        int[] pattern = new int[VALUES_PER_PATTERN];
        long total = 0;
        for (int i = 0; i < pattern.length; i++) {
            pattern[i] = input.getInt();
            if (pattern[i] <= 0 || pattern[i] > 100000) {
                throw new IllegalStateException("Invalid AUX 1 timing value");
            }
            total += pattern[i];
        }
        if ((pattern.length & 1) != 0 || total < 100000 || total > 500000) {
            throw new IllegalStateException("Invalid AUX 1 timing frame");
        }
        return pattern;
    }

    public static boolean supportsTemperature(int value) {
        return value >= MIN_TEMPERATURE && value <= MAX_TEMPERATURE;
    }

    public static int[] power(boolean on) {
        return (on ? POWER_ON_PATTERN : POWER_OFF_PATTERN).clone();
    }

    public static int[] temperature(int value) {
        int safe = Math.max(MIN_TEMPERATURE, Math.min(MAX_TEMPERATURE, value));
        return TEMPERATURE_PATTERNS[safe - MIN_TEMPERATURE].clone();
    }

    public static int[] mode(int mode) {
        if (mode == MODE_COOL) return COOL_MODE.clone();
        if (mode == MODE_HEAT) return HEAT_MODE.clone();
        throw new IllegalArgumentException("AUX 1 contains only COOL and HEAT mode frames");
    }

    public static int[] fan(int speed) {
        switch (speed) {
            case FAN_LOW: return FAN_LOW_PATTERN.clone();
            case FAN_MEDIUM: return FAN_MEDIUM_PATTERN.clone();
            case FAN_HIGH: return FAN_HIGH_PATTERN.clone();
            default: return FAN_AUTO_PATTERN.clone();
        }
    }
}
