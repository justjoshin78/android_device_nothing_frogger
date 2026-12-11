/*
 * Copyright (C) 2024 The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.nothing;

import android.os.Build;
import android.os.SystemProperties;

import java.math.BigInteger;
import java.util.BitSet;

public class NtFeaturesUtils extends NtFeatures {

    private static final String DEVICE_DIFF_PREFIX = "ro.vendor.nothing.feature.diff.device.";

    private static final BitSet sFeatures;

    static {
        final String fullProp = SystemProperties.get("ro.vendor.nothing.feature.base", "0");
        final String productDiffProp = SystemProperties.get("ro.vendor.nothing.feature.diff.product." + Build.PRODUCT, "0");
        final String deviceDiffProp = getDeviceDiffProp();

        int bitsetSize = maxLength(replace(fullProp),replace(productDiffProp),replace(deviceDiffProp)) * 4;

        sFeatures = new BitSet(bitsetSize);

        base(new BigInteger(replace(fullProp), 16));
        change(new BigInteger(replace(productDiffProp), 16));
        change(new BigInteger(replace(deviceDiffProp), 16));
    }

    public static boolean isSupport(int... features) {
        for (int feature : features) {
            if (feature < 0 || feature >= sFeatures.length()) {
                return false;
            }
            if (!sFeatures.get(feature)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Stock keys the device diff on Build.DEVICE ("Frogger"), but LineageOS
     * uses the lowercase codename ("frogger"). Fall back to the capitalized
     * name so the per-device feature bits (e.g. NTF_QCOM) still apply.
     */
    private static String getDeviceDiffProp() {
        final String device = Build.DEVICE;
        String prop = SystemProperties.get(DEVICE_DIFF_PREFIX + device, "");
        if (prop.isEmpty() && device != null && !device.isEmpty()) {
            final String capitalized =
                    Character.toUpperCase(device.charAt(0)) + device.substring(1);
            prop = SystemProperties.get(DEVICE_DIFF_PREFIX + capitalized, "");
        }
        return prop.isEmpty() ? "0" : prop;
    }

    private static void base(BigInteger bi) {
        int index = 0;
        while (!bi.equals(BigInteger.ZERO)) {
            if (bi.testBit(0)) {
                sFeatures.set(index);
            }
            index++;
            bi = bi.shiftRight(1);
        }
    }

    private static void change(BigInteger bi) {
        int index = 0;
        while (!bi.equals(BigInteger.ZERO)) {
            if (bi.testBit(0)) {
                sFeatures.flip(index);
            }
            index++;
            bi = bi.shiftRight(1);
        }
    }

    private static String replace(String str) {
        if (str == null) {
            return "";
        }
        return str.replace("0x", "").replace("L", "");
    }

    private static int maxLength(String... strs) {
        int max = 0;
        for (String s : strs) {
            if (s.length() > max) {
                max = s.length();
            }
        }
        return max;
    }
}
