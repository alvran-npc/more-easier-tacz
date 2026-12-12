package com.example.moreeasiertacz.item;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/**
 * A single-ammo-type creative-style ammo box. It does not consume the sample
 * ammo stack used to bind its ammo ID and TACZ never decrements its count.
 */
public final class SpatialAmmoBoxItem extends AbstractTaczAmmoBoxItem {
    @Override
    public boolean isCreative(ItemStack stack) {
        return true;
    }

    @Override
    public boolean isAllTypeCreative(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack box, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) return false;
        ItemStack clicked = slot.getItem();
        if (clicked.isEmpty() || !(clicked.getItem() instanceof IAmmo ammo)) return false;

        ResourceLocation incomingId = ammo.getAmmoId(clicked);
        if (isEmptyAmmoId(incomingId) || TimelessAPI.getCommonAmmoIndex(incomingId).isEmpty()) return false;

        ResourceLocation boundId = getAmmoId(box);
        if (!isEmptyAmmoId(boundId) && !boundId.equals(incomingId)) return false;

        setAmmoId(box, incomingId);
        // AmmoBoxItemDataAccessor returns Integer.MAX_VALUE while isCreative is true.
        playInsert(player);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_ammo_box.infinite")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_ammo_box.bind")
                .withStyle(ChatFormatting.GRAY));
    }
}
