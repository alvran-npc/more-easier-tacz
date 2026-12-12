package com.example.moreeasiertacz.villager;

import com.example.moreeasiertacz.registry.ModVillagers;
import com.example.moreeasiertacz.shop.ShopEntry;
import com.example.moreeasiertacz.shop.TaczCatalog;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

import java.util.ArrayList;
import java.util.List;

public final class ArmoryTrades {
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != ModVillagers.ARMORY_DEALER.get()) return;
        if (!com.example.moreeasiertacz.config.ShopConfig.isVillagerProfessionEnabled()) return;
        for (int level = 1; level <= 5; level++) {
            int currentLevel = level;
            List<VillagerTrades.ItemListing> listings = event.getTrades().computeIfAbsent(level, ignored -> new ArrayList<>());
            // Each listing selects from the live index when the villager generates its offers.
            listings.add(new RandomTaczListing(currentLevel, ShopEntry.Type.GUN));
            listings.add(new RandomTaczListing(currentLevel, ShopEntry.Type.GUN));
            listings.add(new RandomTaczListing(currentLevel, ShopEntry.Type.AMMO));
            listings.add(new RandomTaczListing(currentLevel, ShopEntry.Type.AMMO));
        }
    }

    private record RandomTaczListing(int level, ShopEntry.Type wantedType) implements VillagerTrades.ItemListing {
        @Override
        public MerchantOffer getOffer(Entity trader, RandomSource random) {
            var levelContext = trader.level().registryAccess();
            List<ShopEntry> pool = new ArrayList<>();
            for (ShopEntry entry : TaczCatalog.getVillagerPool(level, levelContext)) {
                if (entry.type() == wantedType) pool.add(entry);
            }
            if (pool.isEmpty()) return null;
            ShopEntry selected = pool.get(random.nextInt(pool.size()));
            List<ItemStack> resultStacks = TaczCatalog.createPurchaseStacks(selected, levelContext);
            if (resultStacks.isEmpty()) return null;
            ItemStack result = resultStacks.get(0);
            // One offer output must be one legal stack; shop bundle counts remain configurable independently.
            if (selected.type() == ShopEntry.Type.AMMO) {
                result.setCount(Math.min(result.getMaxStackSize(), result.getCount()));
            }
            ItemCost payment = new ItemCost(selected.type() == ShopEntry.Type.GUN ? Items.DIAMOND : Items.EMERALD, selected.price());
            int villagerXp = 2 + level * 2;
            return new MerchantOffer(payment, result, 8 + level * 2, villagerXp, 0.05F);
        }
    }

    private ArmoryTrades() {}
}
