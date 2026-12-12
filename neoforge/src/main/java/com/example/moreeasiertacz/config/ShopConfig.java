package com.example.moreeasiertacz.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.example.moreeasiertacz.MoreEasierTacz;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** JSON-backed server config. Values are loaded once at mod startup. */
public final class ShopConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Data data = new Data();

    public static final class Data {
        public double priceMultiplier = 1.0D;
        /** Number of TACZ ammo stacks sold per shop transaction. Each stack uses TACZ's own stack-size value. */
        public int ammoBundleStacks = 1;
        public int unknownGunPrice = 8;
        public int fallbackAmmoPrice = 2;
        public boolean enableVillagerProfession = true;
        public boolean maidInfiniteAmmo = true;
        public Map<String, Integer> gunPriceOverrides = new LinkedHashMap<>();
        public Map<String, Integer> ammoPriceOverrides = new LinkedHashMap<>();
    }

    public static synchronized void load(Path file) {
        try {
            Files.createDirectories(file.getParent());
            if (Files.notExists(file)) {
                Files.writeString(file, GSON.toJson(new Data()));
            }
            Data loaded = GSON.fromJson(Files.readString(file), Data.class);
            if (loaded != null) data = sanitize(loaded);
        } catch (IOException | RuntimeException exception) {
            MoreEasierTacz.LOGGER.warning("Could not load config; using defaults: " + exception.getMessage());
            data = new Data();
        }
    }

    private static Data sanitize(Data input) {
        input.priceMultiplier = Double.isFinite(input.priceMultiplier) ? Math.max(0.05D, Math.min(100D, input.priceMultiplier)) : 1D;
        input.ammoBundleStacks = Math.max(1, Math.min(16, input.ammoBundleStacks));
        input.unknownGunPrice = Math.max(1, Math.min(64, input.unknownGunPrice));
        input.fallbackAmmoPrice = Math.max(1, Math.min(64, input.fallbackAmmoPrice));
        if (input.gunPriceOverrides == null) input.gunPriceOverrides = new LinkedHashMap<>();
        if (input.ammoPriceOverrides == null) input.ammoPriceOverrides = new LinkedHashMap<>();
        input.gunPriceOverrides.replaceAll((key, value) -> Math.max(1, Math.min(64, value == null ? 1 : value)));
        input.ammoPriceOverrides.replaceAll((key, value) -> Math.max(1, Math.min(64, value == null ? 1 : value)));
        return input;
    }

    public static Data get() { return data; }
    public static double priceMultiplier() { return data.priceMultiplier; }
    public static int ammoBundleStacks() { return data.ammoBundleStacks; }
    public static int unknownGunPrice() { return data.unknownGunPrice; }
    public static int fallbackAmmoPrice() { return data.fallbackAmmoPrice; }
    public static boolean isVillagerProfessionEnabled() { return data.enableVillagerProfession; }
    public static boolean isMaidInfiniteAmmoEnabled() { return data.maidInfiniteAmmo; }

    private ShopConfig() {}
}
