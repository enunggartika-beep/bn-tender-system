package com.bntender.utils;

/**
 * Formats long amounts as Indonesian Rupiah.
 * Example: 100000 → "Rp100.000"
 */
public class CurrencyFormatter {

    public static String format(long amount) {
        // Indonesian uses period as thousands separator
        String raw = String.valueOf(Math.abs(amount));
        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = raw.length() - 1; i >= 0; i--) {
            if (count > 0 && count % 3 == 0) sb.insert(0, '.');
            sb.insert(0, raw.charAt(i));
            count++;
        }
        return "Rp" + sb;
    }

    public static String formatShort(long amount) {
        if (amount >= 1_000_000) {
            return String.format("Rp%.1fjt", amount / 1_000_000.0);
        } else if (amount >= 1000) {
            return "Rp" + (amount / 1000) + "rb";
        }
        return format(amount);
    }
}
