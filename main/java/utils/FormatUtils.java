package com.instabusiness.app.utils;

import java.text.NumberFormat;
import java.util.Locale;

public class FormatUtils {

    public static String formatFollowers(long n) {
        if (n >= 1_000_000) return String.format(Locale.US, "%.1fM", n / 1_000_000.0);
        if (n >= 1_000)     return String.format(Locale.US, "%dK",   n / 1_000);
        return String.valueOf(n);
    }

    public static String formatPrice(int price) {
        return "₹" + NumberFormat.getNumberInstance(Locale.US).format(price);
    }

    public static String formatEngagement(double e) {
        return String.format(Locale.US, "%.1f%%", e);
    }

    public static String currentTime() {
        java.util.Calendar c = java.util.Calendar.getInstance();
        int h = c.get(java.util.Calendar.HOUR_OF_DAY);
        int m = c.get(java.util.Calendar.MINUTE);
        String ampm = h >= 12 ? "PM" : "AM";
        int h12 = h % 12;
        if (h12 == 0) h12 = 12;
        return String.format(Locale.US, "%d:%02d %s", h12, m, ampm);
    }
}
