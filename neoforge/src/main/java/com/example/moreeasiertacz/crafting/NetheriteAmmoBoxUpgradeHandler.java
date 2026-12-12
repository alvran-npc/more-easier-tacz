package com.example.moreeasiertacz.crafting;

import com.example.moreeasiertacz.registry.ModItems;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Preserves the loaded ammunition when a TACZ Diamond Ammo Box is crafted into
 * the unofficial Netherite Ammo Box. Only TACZ's ammo ID/count are transferred;
 * creative flags and unrelated custom data are intentionally not copied.
 */
public final class NetheriteAmmoBoxUpgradeHandler {
    private static final ResourceLocation TACZ_AMMO_BOX_ID = ResourceLocation.parse("tacz:ammo_box");
    private static final String AMMO_ID = "AmmoId";
    private static final String AMMO_COUNT = "AmmoCount";
    private static final String LEVEL = "Level";

    public static void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
        ItemStack result = event.getCrafting();
        if (!result.is(ModItems.NETHERITE_AMMO_BOX.get())) {
            return;
        }

        Container matrix = event.getInventory();
        for (int slot = 0; slot < matrix.getContainerSize(); slot++) {
            ItemStack ingredient = matrix.getItem(slot);
            if (ingredient.isEmpty() || !TACZ_AMMO_BOX_ID.equals(BuiltInRegistries.ITEM.getKey(ingredient.getItem()))) {
                continue;
            }

            CompoundTag sourceData = ingredient.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            CompoundTag transferredData = new CompoundTag();

            if (sourceData.contains(AMMO_ID, Tag.TAG_STRING)) {
                transferredData.putString(AMMO_ID, sourceData.getString(AMMO_ID));
            }
            if (sourceData.contains(AMMO_COUNT, Tag.TAG_INT)) {
                transferredData.putInt(AMMO_COUNT, Math.max(0, sourceData.getInt(AMMO_COUNT)));
            }
            // The crafted item is the next tier even though its input carried Level 2.
            transferredData.putInt(LEVEL, 3);
            result.set(DataComponents.CUSTOM_DATA, CustomData.of(transferredData));
            return;
        }
    }

    private NetheriteAmmoBoxUpgradeHandler() {}
}
