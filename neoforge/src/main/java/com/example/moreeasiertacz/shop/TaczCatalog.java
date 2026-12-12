package com.example.moreeasiertacz.shop;

import com.example.moreeasiertacz.common.PriceRules;
import com.example.moreeasiertacz.config.ShopConfig;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import com.tacz.guns.api.item.builder.GunItemBuilder;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.resource.index.CommonAmmoIndex;
import com.tacz.guns.resource.index.CommonGunIndex;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Dynamic TACZ index adapter; only CommonGunIndex and CommonAmmoIndex are enumerated. */
public final class TaczCatalog {
    public static List<ShopEntry> createShopEntries(HolderLookup.Provider registries) {
        List<ShopEntry> entries = new ArrayList<>();
        double multiplier = ShopConfig.priceMultiplier();

        for (Map.Entry<ResourceLocation, CommonGunIndex> pair : TimelessAPI.getAllCommonGunIndex()) {
            ResourceLocation id = pair.getKey();
            CommonGunIndex index = pair.getValue();
            if (createGunStack(id, index, registries).isEmpty()) continue;
            int base = PriceRules.gunBasePrice(index.getType(), ShopConfig.unknownGunPrice());
            int price = PriceRules.price(id.toString(), base, multiplier, ShopConfig.get().gunPriceOverrides);
            entries.add(new ShopEntry(id, ShopEntry.Type.GUN, classifyGunCategory(index.getType()), price, 1));
        }

        for (Map.Entry<ResourceLocation, CommonAmmoIndex> pair : TimelessAPI.getAllCommonAmmoIndex()) {
            ResourceLocation id = pair.getKey();
            CommonAmmoIndex index = pair.getValue();
            int bundleCount = Math.max(1, Math.min(16, ShopConfig.ammoBundleStacks())) * index.getStackSize();
            ItemStack test = AmmoItemBuilder.create().setId(id).setCount(Math.min(index.getStackSize(), bundleCount)).build();
            if (test.isEmpty()) continue;
            int base = PriceRules.ammoBasePrice(index.getStackSize(), ShopConfig.fallbackAmmoPrice());
            int price = PriceRules.price(id.toString(), base, multiplier, ShopConfig.get().ammoPriceOverrides);
            entries.add(new ShopEntry(id, ShopEntry.Type.AMMO, "ammo", price, bundleCount));
        }

        entries.sort(Comparator.comparing((ShopEntry e) -> e.type().ordinal()).thenComparing(e -> e.id().toString()));
        return List.copyOf(entries);
    }

    public static Optional<ShopEntry> find(ShopEntry.Type type, ResourceLocation id, HolderLookup.Provider registries) {
        return createShopEntries(registries).stream().filter(entry -> entry.type() == type && entry.id().equals(id)).findFirst();
    }

    public static ItemStack createPreviewStack(ShopEntry entry, HolderLookup.Provider registries) {
        if (entry.type() == ShopEntry.Type.GUN) {
            return TimelessAPI.getCommonGunIndex(entry.id())
                    .map(index -> createGunStack(entry.id(), index, registries)).orElse(ItemStack.EMPTY);
        }
        return TimelessAPI.getCommonAmmoIndex(entry.id()).map(index ->
                AmmoItemBuilder.create().setId(entry.id()).setCount(Math.min(index.getStackSize(), entry.outputCount())).build()
        ).orElse(ItemStack.EMPTY);
    }

    public static List<ItemStack> createPurchaseStacks(ShopEntry entry, HolderLookup.Provider registries) {
        if (entry.type() == ShopEntry.Type.GUN) {
            ItemStack gun = TimelessAPI.getCommonGunIndex(entry.id())
                    .map(index -> createGunStack(entry.id(), index, registries)).orElse(ItemStack.EMPTY);
            return gun.isEmpty() ? List.of() : List.of(gun);
        }
        Optional<CommonAmmoIndex> optional = TimelessAPI.getCommonAmmoIndex(entry.id());
        if (optional.isEmpty()) return List.of();
        int stackSize = Math.max(1, optional.get().getStackSize());
        int remaining = Math.max(1, Math.min(16, ShopConfig.ammoBundleStacks())) * stackSize;
        List<ItemStack> stacks = new ArrayList<>();
        while (remaining > 0) {
            int amount = Math.min(remaining, stackSize);
            stacks.add(AmmoItemBuilder.create().setId(entry.id()).setCount(amount).build());
            remaining -= amount;
        }
        return stacks;
    }

    public static List<ShopEntry> getVillagerPool(int villagerLevel, HolderLookup.Provider registries) {
        List<ShopEntry> all = createShopEntries(registries);
        List<ShopEntry> filtered = new ArrayList<>();
        int maxPrice = switch (villagerLevel) {
            case 1 -> 5;
            case 2 -> 6;
            case 3 -> 8;
            case 4 -> 10;
            default -> 64;
        };
        for (ShopEntry entry : all) {
            if (entry.type() == ShopEntry.Type.AMMO || entry.price() <= maxPrice) filtered.add(entry);
        }
        return filtered;
    }

    /** Maps TACZ pack type names to stable player-facing catalogue filters. */
    private static String classifyGunCategory(String rawType) {
        String type = rawType == null ? "" : rawType.toLowerCase(java.util.Locale.ROOT)
                .replaceAll("[^a-z0-9]", "");
        if (type.contains("shotgun")) return "shotgun";
        if (type.contains("sniper") || type.contains("marksman") || type.equals("dmr")) return "sniper";
        if (type.contains("lightmachinegun") || type.equals("lmg") || type.equals("mg")
                || type.contains("machinegun")) return "lmg";
        if (type.contains("submachine") || type.equals("smg") || type.contains("subgun")
                || type.contains("machinepistol")) return "smg";
        if (type.contains("pistol") || type.contains("handgun") || type.contains("revolver")) return "pistol";
        if (type.contains("launcher") || type.contains("rocket") || type.equals("rpg")
                || type.contains("grenadelauncher")) return "launcher";
        if (type.contains("rifle") || type.contains("assault") || type.contains("carbine")
                || type.equals("ar")) return "ar";
        return "other";
    }

    private static ItemStack createGunStack(ResourceLocation id, CommonGunIndex index, HolderLookup.Provider registries) {
        var gunData = index.getGunData();
        FireMode fireMode = gunData.getFireModeSet().stream().filter(mode -> mode != FireMode.UNKNOWN).findFirst().orElse(FireMode.SEMI);
        return GunItemBuilder.create()
                .setId(id)
                .setFireMode(fireMode)
                .setAmmoCount(gunData.getAmmoAmount())
                .setAmmoInBarrel(true)
                .build(registries);
    }

    private TaczCatalog() {}
}
