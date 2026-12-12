package com.example.moreeasiertacz.item;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * Regular TACZ-compatible ammo box with an effectively unbounded signed-int
 * storage limit. It stores one ammo type at a time, just like the official box.
 */
public final class NetheriteAmmoBoxItem extends AbstractTaczAmmoBoxItem {
    public static final int MAX_STORED_AMMO = Integer.MAX_VALUE;

    @Override
    public boolean isCreative(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isAllTypeCreative(ItemStack stack) {
        return false;
    }

    /** Level 3 represents the Netherite tier after TACZ's Iron/Gold/Diamond tiers. */
    @Override
    public int getAmmoLevel(ItemStack stack) {
        return 3;
    }

    @Override
    public ItemStack setAmmoLevel(ItemStack stack, int level) {
        return stack;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return !isEmptyAmmoId(getAmmoId(stack)) && getAmmoCount(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        if (!isBarVisible(stack)) return 0;
        // The box has no practical fill limit; indicate that it contains ammo.
        return 13;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return Mth.hsvToRgb(0.115F, 0.82F, 1.0F);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack box, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;

        ItemStack clicked = slot.getItem();
        if (clicked.isEmpty()) {
            return extractOneStack(box, slot, player);
        }
        if (!(clicked.getItem() instanceof IAmmo ammo)) return false;

        ResourceLocation incomingId = ammo.getAmmoId(clicked);
        if (isEmptyAmmoId(incomingId) || TimelessAPI.getCommonAmmoIndex(incomingId).isEmpty()) return false;

        ResourceLocation currentId = getAmmoId(box);
        if (!isEmptyAmmoId(currentId) && !currentId.equals(incomingId)) return false;

        int currentCount = Math.max(0, getAmmoCount(box));
        int room = MAX_STORED_AMMO - currentCount;
        if (room <= 0) return false;

        ItemStack taken = slot.safeTake(clicked.getCount(), room, player);
        if (taken.isEmpty()) return false;

        if (isEmptyAmmoId(currentId)) setAmmoId(box, incomingId);
        setAmmoCount(box, currentCount + taken.getCount());
        playInsert(player);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.netherite_ammo_box.capacity")
                .withStyle(ChatFormatting.GOLD));
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.ammo_box.stored", formattedCount(getAmmoCount(stack)))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.ammo_box.deposit_remove")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
