package com.example.moreeasiertacz.common;

import java.util.Locale;
import java.util.Map;

/** Pure pricing policy shared by all loader adapters. */
public final class PriceRules {
    private PriceRules() {}

    public static int gunBasePrice(String gunType, int unknownDefault) {
        if (gunType == null) return clamp(unknownDefault);
        return switch (gunType.toLowerCase(Locale.ROOT)) {
            case "pistol" -> 3;
            case "smg" -> 5;
            case "shotgun" -> 6;
            case "rifle", "assault_rifle" -> 7;
            case "sniper" -> 10;
            case "machinegun", "mg" -> 12;
            default -> clamp(unknownDefault);
        };
    }

    public static int ammoBasePrice(int ammoStackSize, int fallback) {
        if (ammoStackSize <= 16) return 1;
        if (ammoStackSize <= 48) return 2;
        if (ammoStackSize <= 64) return 3;
        return clamp(fallback);
    }

    public static int price(String id, int base, double multiplier, Map<String, Integer> overrides) {
        int chosen = overrides == null ? base : overrides.getOrDefault(id, base);
        double safeMultiplier = Double.isFinite(multiplier) ? Math.max(0.05D, Math.min(multiplier, 100D)) : 1D;
        return clamp((int) Math.ceil(Math.max(1, chosen) * safeMultiplier));
    }

    private static int clamp(int value) {
        return Math.max(1, Math.min(value, 64));
    }
}
