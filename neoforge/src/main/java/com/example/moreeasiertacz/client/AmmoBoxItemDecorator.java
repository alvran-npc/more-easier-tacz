package com.example.moreeasiertacz.client;

import com.example.moreeasiertacz.item.NetheriteAmmoBoxItem;
import com.example.moreeasiertacz.item.SpatialAmmoBoxItem;
import com.tacz.guns.api.DefaultAssets;
import com.tacz.guns.api.item.builder.AmmoItemBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

import java.util.List;

/**
 * Draws a tiny rotating ammunition preview on ammo-box icons in inventory GUIs.
 * The overlay is presentation-only: it does not mutate the item or ammo data.
 */
public final class AmmoBoxItemDecorator implements IItemDecorator {
    public static final AmmoBoxItemDecorator INSTANCE = new AmmoBoxItemDecorator();
    private static final int CYCLE_TICKS = 20;
    private static final float ICON_SCALE = 0.48F;

    private AmmoBoxItemDecorator() {}

    @Override
    public boolean render(GuiGraphics graphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        List<ResourceLocation> ammoTypes = getAmmoTypes(stack);
        if (ammoTypes.isEmpty()) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        long ticks = minecraft.level != null
                ? minecraft.level.getGameTime()
                : System.currentTimeMillis() / 50L;
        int index = (int) Math.floorMod(ticks / CYCLE_TICKS, ammoTypes.size());
        ResourceLocation ammoId = ammoTypes.get(index);
        if (ammoId == null || DefaultAssets.EMPTY_AMMO_ID.equals(ammoId)) {
            return false;
        }

        ItemStack ammoIcon = AmmoItemBuilder.create().setId(ammoId).setCount(1).build();
        if (ammoIcon.isEmpty()) {
            return false;
        }

        // A recessed 10x10 display badge sits at the top-left so it never overlaps
        // Minecraft's stack-count text at the bottom-right of the inventory slot.
        int x = xOffset + 1;
        int y = yOffset + 1;
        graphics.fill(x, y, x + 10, y + 10, 0xFF080E12);
        graphics.fill(x + 1, y + 1, x + 9, y + 9, 0xFF3A515B);
        graphics.fill(x + 2, y + 2, x + 8, y + 8, 0xFF14232B);
        graphics.fill(x + 1, y + 1, x + 9, y + 2, 0xFF9BCBC5);
        graphics.fill(x + 1, y + 8, x + 9, y + 9, 0xFF9A7443);

        graphics.pose().pushPose();
        graphics.pose().translate(x + 1.0F, y + 1.0F, 250.0F);
        graphics.pose().scale(ICON_SCALE, ICON_SCALE, 1.0F);
        graphics.renderItem(ammoIcon, 0, 0);
        graphics.pose().popPose();
        return false;
    }

    private static List<ResourceLocation> getAmmoTypes(ItemStack stack) {
        if (stack.getItem() instanceof SpatialAmmoBoxItem) {
            return SpatialAmmoBoxItem.getStoredAmmoIds(stack);
        }
        if (stack.getItem() instanceof NetheriteAmmoBoxItem box) {
            ResourceLocation ammoId = box.getAmmoId(stack);
            if (ammoId != null && !DefaultAssets.EMPTY_AMMO_ID.equals(ammoId)) {
                return List.of(ammoId);
            }
        }
        return List.of();
    }
}
