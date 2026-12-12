package com.example.moreeasiertacz.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** A token recognized only by the optional Touhou Little Maid TACZ compatibility hook. */
public final class SpatialMaidAmmoItem extends Item {
    public SpatialMaidAmmoItem() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_maid_ammo")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_maid_ammo.requirement")
                .withStyle(ChatFormatting.GRAY));
    }
}
