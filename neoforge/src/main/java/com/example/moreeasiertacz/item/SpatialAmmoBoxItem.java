package com.example.moreeasiertacz.item;

import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.SlotAccess;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

import java.util.ArrayList;
import java.util.List;

/**
 * Multi-caliber spatial ammo box.
 *
 * Each inserted ammo ID is recorded in minecraft:custom_data. The box is infinite
 * only for gun ammo IDs that have been registered in this list. This deliberately
 * does not use TACZ's AllTypeCreative flag, which would allow every caliber without
 * the player adding it first.
 */
public final class SpatialAmmoBoxItem extends Item implements IAmmoBox {
    private static final String AMMO_TYPES_TAG = "SpatialAmmoTypes";
    private static final String CREATIVE_TAG = "Creative";
    private static final String ALL_TYPE_CREATIVE_TAG = "AllTypeCreative";
    private static final String LEVEL_TAG = "Level";

    public SpatialAmmoBoxItem() {
        super(new Item.Properties().stacksTo(1));
    }

    private static CompoundTag readTag(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).getUnsafe();
    }

    /** Returns all distinct, validly-parsed ammo IDs stored by this box. */
    public static List<ResourceLocation> getStoredAmmoIds(ItemStack stack) {
        List<ResourceLocation> result = new ArrayList<>();
        ListTag stored = readTag(stack).getList(AMMO_TYPES_TAG, Tag.TAG_STRING);
        for (int i = 0; i < stored.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(stored.getString(i));
            if (id != null && !result.contains(id)) {
                result.add(id);
            }
        }
        return List.copyOf(result);
    }

    private static boolean containsAmmoId(ItemStack stack, ResourceLocation ammoId) {
        return getStoredAmmoIds(stack).contains(ammoId);
    }

    private static boolean addAmmoType(ItemStack box, ResourceLocation ammoId) {
        if (ammoId == null || DefaultAssets.EMPTY_AMMO_ID.equals(ammoId)) {
            return false;
        }
        if (containsAmmoId(box, ammoId)) {
            return false;
        }

        box.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
            ListTag stored = tag.getList(AMMO_TYPES_TAG, Tag.TAG_STRING);
            boolean alreadyPresent = false;
            for (int i = 0; i < stored.size(); i++) {
                if (ammoId.toString().equals(stored.getString(i))) {
                    alreadyPresent = true;
                    break;
                }
            }
            if (!alreadyPresent) {
                stored.add(StringTag.valueOf(ammoId.toString()));
            }
            tag.put(AMMO_TYPES_TAG, stored);
        }));
        return true;
    }

    private boolean tryInsertAmmo(ItemStack box, ItemStack candidate, Player player) {
        if (candidate.isEmpty() || !(candidate.getItem() instanceof IAmmo ammo)) {
            return false;
        }

        ResourceLocation ammoId = ammo.getAmmoId(candidate);
        if (ammoId == null || DefaultAssets.EMPTY_AMMO_ID.equals(ammoId)
                || TimelessAPI.getCommonAmmoIndex(ammoId).isEmpty()) {
            return false;
        }

        if (!addAmmoType(box, ammoId)) {
            if (containsAmmoId(box, ammoId)) {
                player.displayClientMessage(Component.translatable(
                        "message.more_easier_tacz.spatial_ammo_box.already_added", ammoId.toString()), true);
                return true;
            }
            return false;
        }

        player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F,
                0.8F + player.level().getRandom().nextFloat() * 0.4F);
        player.displayClientMessage(Component.translatable(
                "message.more_easier_tacz.spatial_ammo_box.added", ammoId.toString()), true);
        return true;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack box, Slot slot, ClickAction action, Player player) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }
        return tryInsertAmmo(box, slot.getItem(), player);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack box, ItemStack other, Slot slot,
                                             ClickAction action, Player player, SlotAccess access) {
        if (action != ClickAction.SECONDARY) {
            return false;
        }
        return tryInsertAmmo(box, other, player);
    }

    @Override
    public ResourceLocation getAmmoId(ItemStack ammoBox) {
        List<ResourceLocation> stored = getStoredAmmoIds(ammoBox);
        return stored.isEmpty() ? DefaultAssets.EMPTY_AMMO_ID : stored.get(0);
    }

    @Override
    public void setAmmoId(ItemStack ammoBox, ResourceLocation ammoId) {
        if (ammoId == null || DefaultAssets.EMPTY_AMMO_ID.equals(ammoId)) {
            ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag ->
                    tag.remove(AMMO_TYPES_TAG)));
        } else {
            addAmmoType(ammoBox, ammoId);
        }
    }

    /** TACZ asks for the ammo count only after isAmmoBoxOfGun has matched a gun. */
    @Override
    public int getAmmoCount(ItemStack ammoBox) {
        return (isCreative(ammoBox) || isAllTypeCreative(ammoBox))
                ? Integer.MAX_VALUE : 0;
    }

    /** The box is infinite; TACZ's decrement is intentionally ignored. */
    @Override
    public void setAmmoCount(ItemStack ammoBox, int count) {
        // Intentionally no-op: the selected calibers are supplied infinitely.
    }

    @Override
    public boolean isAmmoBoxOfGun(ItemStack gun, ItemStack ammoBox) {
        if (!(gun.getItem() instanceof IGun gunItem)) {
            return false;
        }
        if (isAllTypeCreative(ammoBox)) {
            return true;
        }

        return TimelessAPI.getCommonGunIndex(gunItem.getGunId(gun))
                .map(index -> containsAmmoId(ammoBox, index.getGunData().getAmmoId()))
                .orElse(false);
    }

    @Override
    public ItemStack setAmmoLevel(ItemStack ammoBox, int ammoLevel) {
        ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag ->
                tag.putInt(LEVEL_TAG, Math.max(0, ammoLevel))));
        return ammoBox;
    }

    @Override
    public int getAmmoLevel(ItemStack ammoBox) {
        return readTag(ammoBox).contains(LEVEL_TAG, Tag.TAG_INT)
                ? readTag(ammoBox).getInt(LEVEL_TAG) : 2;
    }

    @Override
    public boolean isCreative(ItemStack ammoBox) {
        return !getStoredAmmoIds(ammoBox).isEmpty()
                || readTag(ammoBox).getBoolean(CREATIVE_TAG);
    }

    @Override
    public boolean isAllTypeCreative(ItemStack ammoBox) {
        return readTag(ammoBox).getBoolean(ALL_TYPE_CREATIVE_TAG);
    }

    @Override
    public ItemStack setCreative(ItemStack ammoBox, boolean isAllType) {
        ammoBox.update(DataComponents.CUSTOM_DATA, CustomData.EMPTY, data -> data.update(tag -> {
            if (isAllType) {
                tag.remove(CREATIVE_TAG);
                tag.putBoolean(ALL_TYPE_CREATIVE_TAG, true);
            } else {
                tag.remove(ALL_TYPE_CREATIVE_TAG);
                tag.putBoolean(CREATIVE_TAG, true);
            }
        }));
        return ammoBox;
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
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        List<ResourceLocation> ammoIds = getStoredAmmoIds(stack);
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_ammo_box.infinite")
                .withStyle(ChatFormatting.LIGHT_PURPLE));
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_ammo_box.types", ammoIds.size())
                .withStyle(ChatFormatting.AQUA));

        int shown = Math.min(ammoIds.size(), 6);
        for (int i = 0; i < shown; i++) {
            tooltip.add(Component.literal("• " + ammoIds.get(i)).withStyle(ChatFormatting.GRAY));
        }
        if (ammoIds.size() > shown) {
            tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_ammo_box.more",
                    ammoIds.size() - shown).withStyle(ChatFormatting.DARK_GRAY));
        }
        tooltip.add(Component.translatable("tooltip.more_easier_tacz.spatial_ammo_box.bind")
                .withStyle(ChatFormatting.GRAY));
    }
}
