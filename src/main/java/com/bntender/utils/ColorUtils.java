package com.bntender.utils;

/**
 * Provides curated accent colors for seller cards.
 */
public class ColorUtils {

    private static final String[] ACCENT_COLORS = {
        "#E53935",  // Red
        "#1E88E5",  // Blue
        "#43A047",  // Green
        "#FB8C00",  // Orange
        "#8E24AA",  // Purple
        "#00ACC1",  // Cyan
        "#F4511E",  // Deep Orange
        "#3949AB",  // Indigo
        "#00897B",  // Teal
        "#C0CA33",  // Lime
    };

    public static String[] getAccentColors() {
        return ACCENT_COLORS.clone();
    }

    public static String getColor(int index) {
        return ACCENT_COLORS[Math.abs(index) % ACCENT_COLORS.length];
    }

    /** Returns a lighter tint hex for card backgrounds */
    public static String tint(String hex, int alpha) {
        return hex;  // Simplified—used for accent dots only
    }
}
