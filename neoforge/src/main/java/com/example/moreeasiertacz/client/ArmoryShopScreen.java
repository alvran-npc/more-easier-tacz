package com.example.moreeasiertacz.client;

import com.example.moreeasiertacz.shop.ArmoryShopMenu;
import com.example.moreeasiertacz.shop.ShopEntry;
import com.example.moreeasiertacz.shop.TaczCatalog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class ArmoryShopScreen extends AbstractContainerScreen<ArmoryShopMenu> {
    private ShopEntry.Type selectedTab = ShopEntry.Type.GUN;
    private int scrollOffset = 0;
    private static final int ROWS_VISIBLE = 4;
    private static final int ROW_HEIGHT = 30;

    public ArmoryShopScreen(ArmoryShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 326;
        imageHeight = 230;
        inventoryLabelY = 9999;
        titleLabelY = 9999;
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = leftPos, y = topPos;
        graphics.fill(x, y, x + imageWidth, y + imageHeight, 0xEE111820);
        graphics.fill(x + 2, y + 2, x + imageWidth - 2, y + 29, 0xFF263746);
        graphics.fill(x + 10, y + 36, x + 151, y + 59, selectedTab == ShopEntry.Type.GUN ? 0xFF566E7D : 0xFF263746);
        graphics.fill(x + 155, y + 36, x + 296, y + 59, selectedTab == ShopEntry.Type.AMMO ? 0xFF566E7D : 0xFF263746);
        graphics.fill(x + 10, y + 65, x + 316, y + 207, 0xCC1D2932);
        graphics.fill(x + 10, y + 211, x + 316, y + 226, 0xFF263746);

        List<ShopEntry> filtered = visibleEntries();
        for (int row = 0; row < Math.min(ROWS_VISIBLE, Math.max(0, filtered.size() - scrollOffset)); row++) {
            ShopEntry entry = filtered.get(scrollOffset + row);
            int rowY = y + 69 + row * ROW_HEIGHT;
            if ((row & 1) == 0) graphics.fill(x + 13, rowY, x + 313, rowY + ROW_HEIGHT - 1, 0x553A5363);
            ItemStack icon = TaczCatalog.createPreviewStack(entry, minecraft.level.registryAccess());
            if (!icon.isEmpty()) graphics.renderItem(icon, x + 17, rowY + 5);
            graphics.fill(x + 261, rowY + 4, x + 308, rowY + 25, 0xFF4C7E61);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, Component.translatable("menu.more_easier_tacz.armory_shop"), 10, 9, 0xFFFFFF, false);
        graphics.drawString(font, Component.translatable("screen.more_easier_tacz.guns"), 59, 44, 0xFFFFFF, false);
        graphics.drawString(font, Component.translatable("screen.more_easier_tacz.ammo"), 207, 44, 0xFFFFFF, false);
        graphics.drawString(font, Component.translatable("screen.more_easier_tacz.currency", menu.emeraldCount(), menu.diamondCount()), 164, 12, 0xF2E7B2, false);

        List<ShopEntry> filtered = visibleEntries();
        int visible = Math.min(ROWS_VISIBLE, Math.max(0, filtered.size() - scrollOffset));
        for (int row = 0; row < visible; row++) {
            ShopEntry entry = filtered.get(scrollOffset + row);
            int rowY = 69 + row * ROW_HEIGHT;
            ItemStack displayStack = TaczCatalog.createPreviewStack(entry, minecraft.level.registryAccess());
            Component itemName = displayStack.isEmpty() ? Component.literal(entry.id().toString()) : displayStack.getHoverName();
            graphics.drawString(font, font.plainSubstrByWidth(itemName.getString(), 158), 46, rowY + 4, 0xFFFFFF, false);
            String currency = entry.type() == ShopEntry.Type.GUN ? "♦" : "✦";
            graphics.drawString(font, entry.price() + " " + currency, 210, rowY + 13, 0xF4D77A, false);
            graphics.drawString(font, Component.translatable("screen.more_easier_tacz.buy"), 271, rowY + 11, 0xFFFFFF, false);
        }
        graphics.drawString(font, Component.translatable("screen.more_easier_tacz.scroll", scrollOffset + 1, Math.max(1, filtered.size())), 15, 214, 0xB8C6CC, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double localX = mouseX - leftPos;
            double localY = mouseY - topPos;
            if (localY >= 36 && localY <= 59) {
                if (localX >= 10 && localX <= 151) { selectedTab = ShopEntry.Type.GUN; scrollOffset = 0; return true; }
                if (localX >= 155 && localX <= 296) { selectedTab = ShopEntry.Type.AMMO; scrollOffset = 0; return true; }
            }
            if (localY >= 69 && localY < 69 + ROWS_VISIBLE * ROW_HEIGHT && localX >= 261 && localX <= 308) {
                int row = (int) ((localY - 69) / ROW_HEIGHT);
                List<ShopEntry> filtered = visibleEntries();
                int index = scrollOffset + row;
                if (index >= 0 && index < filtered.size()) {
                    ShopEntry selected = filtered.get(index);
                    int serverIndex = menu.entries().indexOf(selected);
                    if (serverIndex >= 0 && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, serverIndex);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        List<ShopEntry> filtered = visibleEntries();
        int max = Math.max(0, filtered.size() - ROWS_VISIBLE);
        scrollOffset = Math.max(0, Math.min(max, scrollOffset - (int) Math.signum(scrollY)));
        return true;
    }

    private List<ShopEntry> visibleEntries() {
        List<ShopEntry> result = new ArrayList<>();
        for (ShopEntry entry : menu.entries()) if (entry.type() == selectedTab) result.add(entry);
        return result;
    }
}
