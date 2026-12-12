package com.example.moreeasiertacz.item;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.nbt.AmmoBoxItemDataAccessor;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Base class for More Easier TACZ ammo boxes. TACZ's own IAmmoBox implementation
 * reads and writes the same CustomData component, so its normal gun reload code
 * can consume these boxes without a custom reload hook.
 */
public abstract class AbstractTaczAmmoBoxItem extends Item implements AmmoBoxItemDataAccessor {
    protected AbstractTaczAmmoBoxItem() {
        super(new Item.Properties().stacksTo(1));
    }

    protected static boolean isEmptyAmmoId(ResourceLocation id) {
        return id == null || DefaultAssets.EMPTY_AMMO_ID.equals(id);
    }

    protected static void playInsert(Player player) {
        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F,
                0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }

    protected static void playRemove(Player player) {
        player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F,
                0.8F + player.level().getRandom().nextFloat() * 0.4F);
    }

    protected static Component ammoTypeLine(ResourceLocation id) {
        return isEmptyAmmoId(id)
                ? Component.translatable("tooltip.more_easier_tacz.ammo_box.unbound")
                : Component.translatable("tooltip.more_easier_tacz.ammo_box.type", id.toString());
    }

    protected static String formattedCount(int count) {
        return NumberFormat.getIntegerInstance(Locale.ROOT).format(Math.max(0, count));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(ammoTypeLine(getAmmoId(stack)));
    }

    protected boolean extractOneStack(ItemStack box, Slot targetSlot, Player player) {
        ResourceLocation ammoId = getAmmoId(box);
        int stored = getAmmoCount(box);
        if (isEmptyAmmoId(ammoId) || stored <= 0) return false;

        return TimelessAPI.getCommonAmmoIndex(ammoId).map(index -> {
            int amount = Math.min(Math.max(1, index.getStackSize()), stored);
            ItemStack ammo = AmmoItemBuilder.create().setId(ammoId).setCount(amount).build();
            if (ammo.isEmpty()) return false;

            ItemStack remaining = targetSlot.safeInsert(ammo);
            int inserted = amount - remaining.getCount();
            if (inserted <= 0) return false;

            int next = stored - inserted;
            setAmmoCount(box, next);
            if (next <= 0) setAmmoId(box, DefaultAssets.EMPTY_AMMO_ID);
            playRemove(player);
            return true;
        }).orElse(false);
    }
}
