package com.example.moreeasiertacz.client;

import com.example.moreeasiertacz.shop.ArmoryShopMenu;
import com.example.moreeasiertacz.shop.ShopEntry;
import com.example.moreeasiertacz.shop.TaczCatalog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** TACZ-inspired shop UI with preview, catalog, and purchase-details panels. */
public final class ArmoryShopScreen extends AbstractContainerScreen<ArmoryShopMenu> {
    private static final int PREVIEW_X = 7;
    private static final int PREVIEW_Y = 34;
    private static final int PREVIEW_W = 104;
    private static final int PANEL_H = 144;
    private static final int LIST_X = 117;
    private static final int LIST_Y = 34;
    private static final int LIST_W = 146;
    private static final int DETAILS_X = 269;
    private static final int DETAILS_Y = 34;
    private static final int DETAILS_W = 108;
    private static final int ROW_TOP = 59;
    private static final int ROW_HEIGHT = 21;
    private static final int VISIBLE_ROWS = 5;

    private ShopEntry.Type selectedTab = ShopEntry.Type.GUN;
    private int selectedGlobalIndex = -1;
    private int scrollOffset;

    public ArmoryShopScreen(ArmoryShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        // Sized to fit a normal 854x480 game window at the common GUI scale of 2.
        imageWidth = 384;
        imageHeight = 194;
        titleLabelY = -1000;
        inventoryLabelY = -1000;
        selectFirstEntry();
    }

    private List<ShopEntry> filteredEntries() {
        List<ShopEntry> result = new ArrayList<>();
        for (ShopEntry entry : menu.entries()) if (entry.type() == selectedTab) result.add(entry);
        return result;
    }

    private void selectFirstEntry() {
        selectedGlobalIndex = -1;
        for (int i = 0; i < menu.entries().size(); i++) {
            if (menu.entries().get(i).type() == selectedTab) {
                selectedGlobalIndex = i;
                break;
            }
        }
    }

    private ShopEntry selectedEntry() {
        if (selectedGlobalIndex >= 0 && selectedGlobalIndex < menu.entries().size()) {
            ShopEntry entry = menu.entries().get(selectedGlobalIndex);
            if (entry.type() == selectedTab) return entry;
        }
        List<ShopEntry> current = filteredEntries();
        return current.isEmpty() ? null : current.get(0);
    }

    private ItemStack preview(ShopEntry entry) {
        if (entry == null || minecraft == null || minecraft.level == null) return ItemStack.EMPTY;
        return TaczCatalog.createPreviewStack(entry, minecraft.level.registryAccess());
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF11171D);
        g.fill(x + 1, y + 1, x + imageWidth - 1, y + imageHeight - 1, 0xFF929A9B);
        g.fill(x + 3, y + 3, x + imageWidth - 3, y + imageHeight - 3, 0xFF28343B);
        g.fill(x + 4, y + 4, x + imageWidth - 4, y + 27, 0xFF3B4952);
        g.fill(x + 4, y + 26, x + imageWidth - 4, y + 28, 0xFF151F25);
        g.fill(x + 7, y + 7, x + 9, y + 9, 0xFFE1E5DF);
        g.fill(x + imageWidth - 9, y + 7, x + imageWidth - 7, y + 9, 0xFFE1E5DF);

        panel(g, x + PREVIEW_X, y + PREVIEW_Y, PREVIEW_W, PANEL_H);
        panel(g, x + LIST_X, y + LIST_Y, LIST_W, PANEL_H);
        panel(g, x + DETAILS_X, y + DETAILS_Y, DETAILS_W, PANEL_H);
        panel(g, x + 7, y + 178, 370, 12);

        // Left item-preview window.
        g.fill(x + 12, y + 54, x + 106, y + 124, 0xFF202A30);
        g.fill(x + 14, y + 56, x + 104, y + 122, 0xFF35444C);
        g.fill(x + 17, y + 59, x + 101, y + 119, 0xFF28343B);
        ShopEntry selected = selectedEntry();
        ItemStack selectedStack = preview(selected);
        if (!selectedStack.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(x + 40, y + 77, 80.0F);
            g.pose().scale(2.15F, 2.15F, 1.0F);
            g.renderItem(selectedStack, 0, 0);
            g.pose().popPose();
        }

        // Category tabs, matching the segmented TACZ crafting tabs.
        button(g, x + 121, y + 39, 65, 17, selectedTab == ShopEntry.Type.GUN);
        button(g, x + 190, y + 39, 65, 17, selectedTab == ShopEntry.Type.AMMO);

        List<ShopEntry> entries = filteredEntries();
        int visible = Math.min(VISIBLE_ROWS, Math.max(0, entries.size() - scrollOffset));
        for (int row = 0; row < visible; row++) {
            ShopEntry entry = entries.get(scrollOffset + row);
            int rowY = y + ROW_TOP + row * ROW_HEIGHT;
            boolean active = menu.entries().indexOf(entry) == selectedGlobalIndex;
            g.fill(x + 121, rowY, x + 256, rowY + ROW_HEIGHT - 1,
                    active ? 0xFF2B8184 : ((row & 1) == 0 ? 0xFFC3C9C5 : 0xFFB2BBB8));
            g.fill(x + 122, rowY + 1, x + 124, rowY + ROW_HEIGHT - 2,
                    active ? 0xFF82EADD : 0xFF788387);
            ItemStack rowStack = preview(entry);
            if (!rowStack.isEmpty()) g.renderItem(rowStack, x + 126, rowY + 2);
        }

        // Slim list scrollbar.
        g.fill(x + 257, y + ROW_TOP, x + 260, y + ROW_TOP + VISIBLE_ROWS * ROW_HEIGHT - 1, 0xFF4B565B);
        int maxScroll = Math.max(0, entries.size() - VISIBLE_ROWS);
        int trackHeight = VISIBLE_ROWS * ROW_HEIGHT - 1;
        int thumbHeight = Math.max(10, trackHeight * VISIBLE_ROWS / Math.max(VISIBLE_ROWS, entries.size()));
        int thumbY = y + ROW_TOP + (maxScroll == 0 ? 0 : (trackHeight - thumbHeight) * scrollOffset / maxScroll);
        g.fill(x + 257, thumbY, x + 260, thumbY + thumbHeight, 0xFFE6E9E3);

        // Right information card and active purchase button.
        g.fill(x + 274, y + 57, x + 372, y + 145, 0xFFB8BFBC);
        g.fill(x + 276, y + 59, x + 370, y + 143, 0xFFD7DAD4);
        button(g, x + 276, y + 150, 94, 22, selected != null);
        g.fill(x + 278, y + 152, x + 368, y + 169, selected == null ? 0xFF687176 : 0xFF147D80);
        g.fill(x + 281, y + 153, x + 365, y + 154, selected == null ? 0xFF929A9B : 0xFF8CF3E4);

        g.fill(x + 13, y + 181, x + 18, y + 185, selected == null ? 0xFF9A7770 : 0xFF43CFB5);
    }

    private static void panel(GuiGraphics g, int x, int y, int width, int height) {
        g.fill(x, y, x + width, y + height, 0xFF10171B);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, 0xFFE8EAE4);
        g.fill(x + 2, y + 2, x + width - 2, y + height - 2, 0xFF858D8D);
        g.fill(x + 4, y + 4, x + width - 4, y + height - 4, 0xFFC3C9C5);
        g.fill(x + 4, y + 4, x + width - 4, y + 5, 0xFFF4F5EF);
        g.fill(x + 4, y + height - 5, x + width - 4, y + height - 4, 0xFF657074);
    }

    private static void button(GuiGraphics g, int x, int y, int width, int height, boolean enabled) {
        g.fill(x, y, x + width, y + height, 0xFF1D282E);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, enabled ? 0xFF17A6A2 : 0xFF687176);
        g.fill(x + 2, y + 2, x + width - 2, y + 3, enabled ? 0xFF8BF1E3 : 0xFFA1A7A5);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, Component.translatable("menu.more_easier_tacz.armory_shop"), 13, 9, 0xFFF3F5F2, false);
        g.renderItem(new ItemStack(Items.EMERALD), 257, 6);
        g.drawString(font, Integer.toString(menu.emeraldCount()), 275, 10, 0xFFE8F0E9, false);
        g.renderItem(new ItemStack(Items.DIAMOND), 322, 6);
        g.drawString(font, Integer.toString(menu.diamondCount()), 340, 10, 0xFFE8F0E9, false);

        g.drawString(font, Component.translatable("screen.more_easier_tacz.preview"), PREVIEW_X + 7, PREVIEW_Y + 7, 0xFF303A3E, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.catalog"), LIST_X + 7, LIST_Y + 7, 0xFF303A3E, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.details"), DETAILS_X + 7, DETAILS_Y + 7, 0xFF303A3E, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.guns"), 153, 43, 0xFFF4F8F5, true);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.ammo"), 222, 43, 0xFFF4F8F5, true);

        List<ShopEntry> entries = filteredEntries();
        int visible = Math.min(VISIBLE_ROWS, Math.max(0, entries.size() - scrollOffset));
        for (int row = 0; row < visible; row++) {
            ShopEntry entry = entries.get(scrollOffset + row);
            int rowY = ROW_TOP + row * ROW_HEIGHT;
            ItemStack rowStack = preview(entry);
            String name = rowStack.isEmpty() ? entry.id().getPath() : rowStack.getHoverName().getString();
            g.drawString(font, font.plainSubstrByWidth(name, 70), 145, rowY + 6, 0xFF263238, false);
            String price = Integer.toString(entry.price());
            g.drawString(font, price, 250 - font.width(price), rowY + 6, 0xFF343A3B, false);
        }

        ShopEntry selected = selectedEntry();
        ItemStack stack = preview(selected);
        if (selected == null || stack.isEmpty()) {
            g.drawString(font, Component.translatable("screen.more_easier_tacz.empty"), DETAILS_X + 8, DETAILS_Y + 37, 0xFF465256, false);
            g.drawString(font, Component.translatable("screen.more_easier_tacz.select_hint"), PREVIEW_X + 8, PREVIEW_Y + 112, 0xFF465256, false);
            g.drawString(font, Component.translatable("screen.more_easier_tacz.buy"), DETAILS_X + 54, 158, 0xFFFFFFFF, true);
            g.drawString(font, Component.translatable("screen.more_easier_tacz.scroll", 0, entries.size()), 24, 180, 0xFFE1E7E4, false);
            return;
        }

        String selectedName = stack.getHoverName().getString();
        g.drawString(font, font.plainSubstrByWidth(selectedName, 88), PREVIEW_X + 8, PREVIEW_Y + 112, 0xFF263238, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.preview_hint"), PREVIEW_X + 8, PREVIEW_Y + 124, 0xFF596365, false);
        g.drawString(font, font.plainSubstrByWidth(selectedName, 82), DETAILS_X + 8, DETAILS_Y + 36, 0xFF182329, false);
        g.drawString(font, selected.type() == ShopEntry.Type.GUN
                ? Component.translatable("screen.more_easier_tacz.weapon_entry")
                : Component.translatable("screen.more_easier_tacz.ammo_entry"), DETAILS_X + 8, DETAILS_Y + 49, 0xFF596365, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.quantity", selected.outputCount()), DETAILS_X + 8, DETAILS_Y + 66, 0xFF343D40, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.cost"), DETAILS_X + 8, DETAILS_Y + 82, 0xFF343D40, false);
        boolean gun = selected.type() == ShopEntry.Type.GUN;
        g.renderItem(new ItemStack(gun ? Items.DIAMOND : Items.EMERALD), DETAILS_X + 8, DETAILS_Y + 94);
        g.drawString(font, Integer.toString(selected.price()), DETAILS_X + 27, DETAILS_Y + 98, 0xFF202C30, false);
        g.drawString(font, gun ? Component.translatable("screen.more_easier_tacz.diamonds")
                : Component.translatable("screen.more_easier_tacz.emeralds"), DETAILS_X + 44, DETAILS_Y + 98, 0xFF465256, false);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.buy"), DETAILS_X + 54, 158, 0xFFFFFFFF, true);
        g.drawString(font, Component.translatable("screen.more_easier_tacz.scroll", Math.min(entries.size(), scrollOffset + 1), entries.size()), 24, 180, 0xFFE1E7E4, false);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        int row = hoveredRow(mouseX, mouseY);
        if (row >= 0) {
            List<ShopEntry> entries = filteredEntries();
            int index = scrollOffset + row;
            if (index < entries.size()) {
                ItemStack stack = preview(entries.get(index));
                if (!stack.isEmpty()) graphics.renderTooltip(font, stack, mouseX, mouseY);
            }
        }
    }

    private int hoveredRow(double mouseX, double mouseY) {
        double lx = mouseX - leftPos;
        double ly = mouseY - topPos;
        if (lx < LIST_X + 3 || lx >= LIST_X + LIST_W - 5 || ly < ROW_TOP || ly >= ROW_TOP + VISIBLE_ROWS * ROW_HEIGHT) return -1;
        return (int) ((ly - ROW_TOP) / ROW_HEIGHT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double lx = mouseX - leftPos;
            double ly = mouseY - topPos;
            if (ly >= 39 && ly <= 56) {
                if (lx >= 121 && lx <= 186) {
                    selectedTab = ShopEntry.Type.GUN;
                    scrollOffset = 0;
                    selectFirstEntry();
                    return true;
                }
                if (lx >= 190 && lx <= 255) {
                    selectedTab = ShopEntry.Type.AMMO;
                    scrollOffset = 0;
                    selectFirstEntry();
                    return true;
                }
            }
            if (lx >= LIST_X + 3 && lx < LIST_X + LIST_W - 5
                    && ly >= ROW_TOP && ly < ROW_TOP + VISIBLE_ROWS * ROW_HEIGHT) {
                int index = scrollOffset + (int) ((ly - ROW_TOP) / ROW_HEIGHT);
                List<ShopEntry> entries = filteredEntries();
                if (index >= 0 && index < entries.size()) {
                    selectedGlobalIndex = menu.entries().indexOf(entries.get(index));
                    return true;
                }
            }
            if (lx >= 276 && lx <= 370 && ly >= 150 && ly <= 172) {
                if (selectedEntry() != null && minecraft.gameMode != null && selectedGlobalIndex >= 0) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, selectedGlobalIndex);
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double lx = mouseX - leftPos;
        double ly = mouseY - topPos;
        if (lx < LIST_X || lx >= LIST_X + LIST_W || ly < ROW_TOP || ly >= ROW_TOP + VISIBLE_ROWS * ROW_HEIGHT) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int max = Math.max(0, filteredEntries().size() - VISIBLE_ROWS);
        scrollOffset = Math.max(0, Math.min(max, scrollOffset - (int) Math.signum(scrollY)));
        return true;
    }
}
