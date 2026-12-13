package com.example.moreeasiertacz.client;

import com.example.moreeasiertacz.shop.ArmoryShopMenu;
import com.example.moreeasiertacz.shop.ShopEntry;
import com.example.moreeasiertacz.shop.TaczCatalog;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Armory catalogue screen. Its metal-console background is a pixel-art texture;
 * buttons, selection states, hover lighting and the list are drawn dynamically.
 */
public final class ArmoryShopScreen extends AbstractContainerScreen<ArmoryShopMenu> {
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            "more_easier_tacz", "textures/gui/armory_shop.png");

    private static final int PREVIEW_X = 7;
    private static final int PREVIEW_Y = 32;
    private static final int PREVIEW_W = 95;
    private static final int LIST_X = 105;
    private static final int LIST_Y = 32;
    private static final int LIST_W = 194;
    private static final int DETAILS_X = 302;
    private static final int DETAILS_Y = 32;
    private static final int DETAILS_W = 104;

    private static final int GUN_TAB_X = 112;
    private static final int AMMO_TAB_X = 200;
    private static final int TAB_Y = 57;
    private static final int TAB_W = 82;
    private static final int TAB_H = 16;

    private static final int CATEGORY_LEFT_X = 109;
    private static final int CATEGORY_RIGHT_X = 282;
    private static final int CATEGORY_Y = 77;
    private static final int CATEGORY_W = 50;
    private static final int CATEGORY_H = 15;
    private static final int CATEGORY_VISIBLE = 3;

    private static final int ROW_X = 111;
    private static final int ROW_TOP = 97;
    private static final int ROW_W = 177;
    private static final int ROW_HEIGHT = 18;
    private static final int VISIBLE_ROWS = 5;
    private static final int BUY_X = 311;
    private static final int BUY_Y = 158;
    private static final int BUY_W = 86;
    private static final int BUY_H = 25;

    private ShopEntry.Type selectedTab = ShopEntry.Type.GUN;
    private String activeGunCategory = "all";
    private int categoryScrollOffset;
    private int selectedGlobalIndex = -1;
    private int scrollOffset;

    public ArmoryShopScreen(ArmoryShopMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 414;
        imageHeight = 220;
        titleLabelY = -1000;
        inventoryLabelY = -1000;
        selectFirstEntry();
    }

    private List<String> gunCategories() {
        List<String> categories = new ArrayList<>();
        categories.add("all");
        String[] order = {"ar", "shotgun", "lmg", "smg", "sniper", "pistol", "launcher", "other"};
        for (String category : order) {
            boolean exists = menu.entries().stream().anyMatch(entry ->
                    entry.type() == ShopEntry.Type.GUN && category.equals(entry.category()));
            if (exists) categories.add(category);
        }
        return categories;
    }

    private List<ShopEntry> filteredEntries() {
        List<ShopEntry> result = new ArrayList<>();
        for (ShopEntry entry : menu.entries()) {
            if (entry.type() != selectedTab) continue;
            if (selectedTab == ShopEntry.Type.GUN && !"all".equals(activeGunCategory)
                    && !activeGunCategory.equals(entry.category())) continue;
            result.add(entry);
        }
        return result;
    }

    private void selectFirstEntry() {
        selectedGlobalIndex = -1;
        for (ShopEntry entry : filteredEntries()) {
            selectedGlobalIndex = menu.entries().indexOf(entry);
            break;
        }
    }

    private ShopEntry selectedEntry() {
        if (selectedGlobalIndex >= 0 && selectedGlobalIndex < menu.entries().size()) {
            ShopEntry selected = menu.entries().get(selectedGlobalIndex);
            if (selected.type() == selectedTab && (selectedTab != ShopEntry.Type.GUN
                    || "all".equals(activeGunCategory) || activeGunCategory.equals(selected.category()))) {
                return selected;
            }
        }
        List<ShopEntry> visibleEntries = filteredEntries();
        return visibleEntries.isEmpty() ? null : visibleEntries.get(0);
    }

    private ItemStack preview(ShopEntry entry) {
        if (entry == null || minecraft == null || minecraft.level == null) return ItemStack.EMPTY;
        return TaczCatalog.createPreviewStack(entry, minecraft.level.registryAccess());
    }

    private void playClick() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        int x = leftPos;
        int y = topPos;
        int localMouseX = mouseX - x;
        int localMouseY = mouseY - y;

        // Textured steel body with a soft drop shadow; the PNG supplies bevels and panel recesses.
        g.fill(x - 3, y - 3, x + imageWidth + 3, y + imageHeight + 4, 0xB9000000);
        g.blit(BACKGROUND, x, y, 0.0F, 0.0F, imageWidth, imageHeight, imageWidth, imageHeight);

        drawHeaderCurrency(g, x, y);
        drawPreviewPane(g, x, y, localMouseX, localMouseY);
        drawCataloguePane(g, x, y, localMouseX, localMouseY);
        drawDetailsPane(g, x, y, localMouseX, localMouseY);

        List<ShopEntry> entries = filteredEntries();
        int current = entries.isEmpty() ? 0 : Math.min(entries.size(), scrollOffset + 1);
        g.fill(x + 13, y + 204, x + 18, y + 209,
                selectedEntry() == null ? 0xFF9B6A5F : 0xFF51D5BE);
        drawClipped(g, Component.translatable("screen.more_easier_tacz.scroll", current, entries.size()),
                x + 24, y + 203, 204, 0xFFE0E8E4);
        drawClipped(g, selectedTab == ShopEntry.Type.GUN
                        ? Component.translatable("screen.more_easier_tacz.status_guns")
                        : Component.translatable("screen.more_easier_tacz.status_ammo"),
                x + 239, y + 203, 162, 0xFF8FCFC3);
    }

    private void drawHeaderCurrency(GuiGraphics g, int x, int y) {
        drawClipped(g, Component.translatable("menu.more_easier_tacz.armory_shop"),
                x + 13, y + 9, 244, 0xFFF1F5F1);
        g.renderItem(new ItemStack(Items.EMERALD), x + 270, y + 7);
        drawClipped(g, Component.literal(Integer.toString(menu.emeraldCount())),
                x + 290, y + 10, 40, 0xFFBDF2C8);
        g.renderItem(new ItemStack(Items.DIAMOND), x + 337, y + 7);
        drawClipped(g, Component.literal(Integer.toString(menu.diamondCount())),
                x + 357, y + 10, 43, 0xFFC4EBF6);
    }

    private void drawPreviewPane(GuiGraphics g, int x, int y, int mx, int my) {
        drawPanelTitle(g, x + PREVIEW_X, y + PREVIEW_Y,
                Component.translatable("screen.more_easier_tacz.preview"), PREVIEW_W);

        // Subtle targeting reticle on the inset preview glass.
        g.fill(x + 54, y + 67, x + 55, y + 132, 0x183FE0D0);
        g.fill(x + 23, y + 99, x + 87, y + 100, 0x183FE0D0);

        ShopEntry selected = selectedEntry();
        ItemStack stack = preview(selected);
        if (!stack.isEmpty()) {
            g.pose().pushPose();
            g.pose().translate(x + 40, y + 84, 80.0F);
            g.pose().scale(2.5F, 2.5F, 1.0F);
            g.renderItem(stack, 0, 0);
            g.pose().popPose();
        }

        String name = selected == null || stack.isEmpty() ? "—" : stack.getHoverName().getString();
        drawClipped(g, Component.literal(name), x + 14, y + 147, 82, 0xFFE9F0EA);
        drawClipped(g, Component.translatable("screen.more_easier_tacz.preview_hint"),
                x + 14, y + 162, 82, 0xFF93A8A7);
        if (inside(mx, my, PREVIEW_X + 6, PREVIEW_Y + 25, PREVIEW_W - 12, 84)) {
            g.fill(x + 13, y + 57, x + 96, y + 140, 0x083BE5D0);
        }
    }

    private void drawCataloguePane(GuiGraphics g, int x, int y, int mx, int my) {
        drawPanelTitle(g, x + LIST_X, y + LIST_Y,
                Component.translatable("screen.more_easier_tacz.catalog"), LIST_W);

        boolean gunsHovered = inside(mx, my, GUN_TAB_X, TAB_Y, TAB_W, TAB_H);
        boolean ammoHovered = inside(mx, my, AMMO_TAB_X, TAB_Y, TAB_W, TAB_H);
        drawMetalButton(g, x + GUN_TAB_X, y + TAB_Y, TAB_W, TAB_H,
                selectedTab == ShopEntry.Type.GUN, gunsHovered, true);
        drawMetalButton(g, x + AMMO_TAB_X, y + TAB_Y, TAB_W, TAB_H,
                selectedTab == ShopEntry.Type.AMMO, ammoHovered, true);
        drawCentered(g, Component.translatable("screen.more_easier_tacz.guns"),
                x + GUN_TAB_X, y + TAB_Y + 5, TAB_W, 0xFFF0F7F3);
        drawCentered(g, Component.translatable("screen.more_easier_tacz.ammo"),
                x + AMMO_TAB_X, y + TAB_Y + 5, TAB_W, 0xFFF0F7F3);

        if (selectedTab == ShopEntry.Type.GUN) {
            drawCategoryStrip(g, x, y, mx, my);
        } else {
            drawClipped(g, Component.translatable("screen.more_easier_tacz.ammo_all_in_one"),
                    x + 117, y + CATEGORY_Y + 5, 162, 0xFFA9DCD2);
        }

        List<ShopEntry> entries = filteredEntries();
        int visible = Math.min(VISIBLE_ROWS, Math.max(0, entries.size() - scrollOffset));
        for (int row = 0; row < VISIBLE_ROWS; row++) {
            int rowY = ROW_TOP + row * ROW_HEIGHT;
            if (row >= visible) {
                drawInset(g, x + ROW_X, y + rowY, ROW_W, ROW_HEIGHT - 1,
                        0xFF26343A, 0xFF3B4A50);
                continue;
            }

            ShopEntry entry = entries.get(scrollOffset + row);
            int globalIndex = menu.entries().indexOf(entry);
            boolean active = globalIndex == selectedGlobalIndex;
            boolean hovered = inside(mx, my, ROW_X, rowY, ROW_W, ROW_HEIGHT - 1);
            drawListRow(g, x + ROW_X, y + rowY, ROW_W, ROW_HEIGHT - 1, active, hovered, row);

            ItemStack rowStack = preview(entry);
            if (!rowStack.isEmpty()) g.renderItem(rowStack, x + ROW_X + 5, y + rowY + 2);
            String name = rowStack.isEmpty() ? entry.id().getPath() : rowStack.getHoverName().getString();
            int nameColor = active || hovered ? 0xFFF3FFFA : 0xFFD1DCD8;
            String price = Integer.toString(entry.price());
            int nameX = x + ROW_X + 25;
            int priceX = x + ROW_X + ROW_W - 20 - font.width(price);
            int nameMaxWidth = Math.max(12, Math.min(96, priceX - nameX - 4));
            drawClipped(g, Component.literal(name), nameX, y + rowY + 6, nameMaxWidth, nameColor);

            g.drawString(font, price, priceX,
                    y + rowY + 6, selectedTab == ShopEntry.Type.GUN ? 0xFF9EDDF1 : 0xFFB7E8B9, false);
            g.renderItem(new ItemStack(selectedTab == ShopEntry.Type.GUN ? Items.DIAMOND : Items.EMERALD),
                    x + ROW_X + ROW_W - 16, y + rowY + 2);
        }

        // Metal scrollbar: a dark recessed rail and a luminous movable thumb.
        int trackX = x + 290;
        int trackY = y + ROW_TOP;
        int trackHeight = VISIBLE_ROWS * ROW_HEIGHT - 1;
        g.fill(trackX, trackY, trackX + 3, trackY + trackHeight, 0xFF111A20);
        g.fill(trackX + 1, trackY + 1, trackX + 2, trackY + trackHeight - 1, 0xFF42545A);
        int maxScroll = Math.max(0, entries.size() - VISIBLE_ROWS);
        int thumbHeight = Math.max(12, trackHeight * VISIBLE_ROWS / Math.max(VISIBLE_ROWS, entries.size()));
        int thumbY = trackY + (maxScroll == 0 ? 0 : (trackHeight - thumbHeight) * scrollOffset / maxScroll);
        g.fill(trackX - 1, thumbY, trackX + 4, thumbY + thumbHeight, 0xFF17262C);
        g.fill(trackX, thumbY + 1, trackX + 3, thumbY + thumbHeight - 1, 0xFF95D8CF);
    }

    private void drawCategoryStrip(GuiGraphics g, int x, int y, int mx, int my) {
        List<String> categories = gunCategories();
        int maxOffset = Math.max(0, categories.size() - CATEGORY_VISIBLE);
        categoryScrollOffset = Math.max(0, Math.min(categoryScrollOffset, maxOffset));

        boolean leftEnabled = categoryScrollOffset > 0;
        boolean rightEnabled = categoryScrollOffset + CATEGORY_VISIBLE < categories.size();
        boolean leftHovered = inside(mx, my, CATEGORY_LEFT_X, CATEGORY_Y, 12, CATEGORY_H);
        boolean rightHovered = inside(mx, my, CATEGORY_RIGHT_X, CATEGORY_Y, 12, CATEGORY_H);
        drawMetalButton(g, x + CATEGORY_LEFT_X, y + CATEGORY_Y, 12, CATEGORY_H,
                leftEnabled, leftHovered, leftEnabled);
        drawMetalButton(g, x + CATEGORY_RIGHT_X, y + CATEGORY_Y, 12, CATEGORY_H,
                rightEnabled, rightHovered, rightEnabled);
        drawCentered(g, Component.literal("‹"), x + CATEGORY_LEFT_X, y + CATEGORY_Y + 3,
                12, 0xFFE3F0EA);
        drawCentered(g, Component.literal("›"), x + CATEGORY_RIGHT_X, y + CATEGORY_Y + 3,
                12, 0xFFE3F0EA);

        for (int i = 0; i < CATEGORY_VISIBLE; i++) {
            int optionIndex = categoryScrollOffset + i;
            if (optionIndex >= categories.size()) break;
            String category = categories.get(optionIndex);
            int chipX = 123 + i * 51;
            boolean active = activeGunCategory.equals(category);
            boolean hovered = inside(mx, my, chipX, CATEGORY_Y, CATEGORY_W, CATEGORY_H);
            drawMetalButton(g, x + chipX, y + CATEGORY_Y, CATEGORY_W, CATEGORY_H,
                    active, hovered, true);
            Component label = Component.translatable("screen.more_easier_tacz.category." + category);
            drawCentered(g, label, x + chipX, y + CATEGORY_Y + 5, CATEGORY_W,
                    active || hovered ? 0xFFF4FFFA : 0xFFCEDBD6);
        }
    }

    private void drawDetailsPane(GuiGraphics g, int x, int y, int mx, int my) {
        drawPanelTitle(g, x + DETAILS_X, y + DETAILS_Y,
                Component.translatable("screen.more_easier_tacz.details"), DETAILS_W);
        ShopEntry selected = selectedEntry();
        ItemStack stack = preview(selected);
        boolean buyHovered = inside(mx, my, BUY_X, BUY_Y, BUY_W, BUY_H);

        if (selected == null || stack.isEmpty()) {
            drawClipped(g, Component.translatable("screen.more_easier_tacz.empty"),
                    x + DETAILS_X + 11, y + 72, DETAILS_W - 22, 0xFFD3DFD9);
            drawMetalButton(g, x + BUY_X, y + BUY_Y, BUY_W, BUY_H,
                    false, buyHovered, false);
            drawCentered(g, Component.translatable("screen.more_easier_tacz.buy"),
                    x + BUY_X, y + BUY_Y + 8, BUY_W, 0xFF9AA8A5);
            return;
        }

        String name = stack.getHoverName().getString();
        drawClipped(g, Component.literal(name),
                x + DETAILS_X + 11, y + 61, DETAILS_W - 22, 0xFFF4F7F1);
        drawClipped(g, selected.type() == ShopEntry.Type.GUN
                        ? Component.translatable("screen.more_easier_tacz.weapon_entry")
                        : Component.translatable("screen.more_easier_tacz.ammo_entry"),
                x + DETAILS_X + 11, y + 75, DETAILS_W - 22, 0xFF91BDB6);
        g.fill(x + DETAILS_X + 11, y + 88, x + DETAILS_X + DETAILS_W - 11, y + 89, 0xFF4F696E);
        drawClipped(g, Component.translatable("screen.more_easier_tacz.cost"),
                x + DETAILS_X + 11, y + 96, DETAILS_W - 22, 0xFFB7C7C1);

        boolean gun = selected.type() == ShopEntry.Type.GUN;
        g.renderItem(new ItemStack(gun ? Items.DIAMOND : Items.EMERALD),
                x + DETAILS_X + 11, y + 109);
        drawClipped(g, Component.literal(Integer.toString(selected.price())),
                x + DETAILS_X + 31, y + 113, DETAILS_W - 44,
                gun ? 0xFFBEEBFA : 0xFFC5F0C6);
        drawClipped(g, gun ? Component.translatable("screen.more_easier_tacz.diamonds")
                        : Component.translatable("screen.more_easier_tacz.emeralds"),
                x + DETAILS_X + 11, y + 132, DETAILS_W - 22, 0xFF9AAFA8);
        drawClipped(g, Component.translatable("screen.more_easier_tacz.quantity", selected.outputCount()),
                x + DETAILS_X + 11, y + 144, DETAILS_W - 22, 0xFFB9C9C2);

        drawMetalButton(g, x + BUY_X, y + BUY_Y, BUY_W, BUY_H, true, buyHovered, true);
        drawCentered(g, Component.translatable("screen.more_easier_tacz.buy"),
                x + BUY_X, y + BUY_Y + 8, BUY_W, 0xFFF4FFFB);
    }

    private void drawPanelTitle(GuiGraphics g, int x, int y, Component title, int panelWidth) {
        g.fill(x + 5, y + 8, x + 7, y + 18, 0xFF42CDB9);
        g.fill(x + 5, y + 8, x + 6, y + 10, 0xFFB9FFF0);
        // Keep the title inside its own panel; the three panels have different widths.
        int maxWidth = Math.max(20, panelWidth - 18);
        drawClipped(g, title, x + 11, y + 10, maxWidth, 0xFFF0F5EF);
    }

    private static void drawInset(GuiGraphics g, int x, int y, int width, int height, int face, int edge) {
        g.fill(x, y + 1, x + width, y + height + 1, 0x99070D11);
        g.fill(x, y, x + width, y + height, 0xFF0D151A);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, edge);
        g.fill(x + 2, y + 2, x + width - 2, y + height - 2, face);
        g.fill(x + 2, y + 2, x + width - 2, y + 3, 0x33FFFFFF);
    }

    private static void drawMetalButton(GuiGraphics g, int x, int y, int width, int height,
                                        boolean active, boolean hovered, boolean enabled) {
        int edge = active ? 0xFF48D7C4 : (hovered && enabled ? 0xFF8ACFC4 : 0xFF0C151A);
        int face = !enabled ? 0xFF3B484D
                : active ? 0xFF176C70
                : hovered ? 0xFF41636A : 0xFF273840;
        g.fill(x, y + 2, x + width, y + height + 2, 0xB0000000);
        g.fill(x, y, x + width, y + height, 0xFF0C1419);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, edge);
        g.fill(x + 2, y + 2, x + width - 2, y + height - 2, face);
        g.fill(x + 2, y + 2, x + width - 2, y + 3,
                active || hovered ? 0xFFB8FFF0 : 0xFF71878A);
        if (hovered && enabled) {
            g.fill(x + 2, y + 4, x + width - 2, y + height - 2, 0x223FE5D1);
        }
        if (active) g.fill(x + 3, y + height - 3, x + width - 3, y + height - 2, 0xFF8DF5E3);
    }

    private static void drawListRow(GuiGraphics g, int x, int y, int width, int height,
                                    boolean active, boolean hovered, int row) {
        g.fill(x, y + 1, x + width, y + height + 1, 0x88070D11);
        int base = active ? 0xFF145D63
                : hovered ? 0xFF3C555D
                : ((row & 1) == 0 ? 0xFF263941 : 0xFF202F36);
        g.fill(x, y, x + width, y + height, active || hovered ? 0xFF6CD8C7 : 0xFF111A20);
        g.fill(x + 1, y + 1, x + width - 1, y + height - 1, base);
        g.fill(x + 2, y + 2, x + width - 2, y + 3,
                active || hovered ? 0xFF78E3D2 : 0xFF42575E);
        if (active) g.fill(x + 2, y + 4, x + 4, y + height - 2, 0xFFB0FFF0);
    }

    private String fitText(String text, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (font.width(text) <= maxWidth) return text;
        String ellipsis = "…";
        int contentWidth = Math.max(1, maxWidth - font.width(ellipsis));
        return font.plainSubstrByWidth(text, contentWidth) + ellipsis;
    }

    private void drawCentered(GuiGraphics g, Component text, int x, int y, int width, int color) {
        String fitted = fitText(text.getString(), Math.max(1, width - 4));
        int textWidth = font.width(fitted);
        g.drawString(font, fitted, x + Math.max(0, (width - textWidth) / 2), y, color, false);
    }

    /** Draw a label within its panel bounds so long translations never spill across borders. */
    private void drawClipped(GuiGraphics g, Component text, int x, int y, int maxWidth, int color) {
        if (maxWidth <= 0) return;
        g.drawString(font, fitText(text.getString(), maxWidth), x, y, color, false);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        // Labels are drawn with their panel surfaces in renderBg to share one coordinate space.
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
        double localX = mouseX - leftPos;
        double localY = mouseY - topPos;
        if (localX < ROW_X || localX >= ROW_X + ROW_W
                || localY < ROW_TOP || localY >= ROW_TOP + VISIBLE_ROWS * ROW_HEIGHT) return -1;
        return (int) ((localY - ROW_TOP) / ROW_HEIGHT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double localX = mouseX - leftPos;
            double localY = mouseY - topPos;

            if (inside(localX, localY, GUN_TAB_X, TAB_Y, TAB_W, TAB_H)) {
                if (selectedTab != ShopEntry.Type.GUN) {
                    selectedTab = ShopEntry.Type.GUN;
                    scrollOffset = 0;
                    activeGunCategory = "all";
                    categoryScrollOffset = 0;
                    selectFirstEntry();
                }
                playClick();
                return true;
            }
            if (inside(localX, localY, AMMO_TAB_X, TAB_Y, TAB_W, TAB_H)) {
                if (selectedTab != ShopEntry.Type.AMMO) {
                    selectedTab = ShopEntry.Type.AMMO;
                    scrollOffset = 0;
                    selectFirstEntry();
                }
                playClick();
                return true;
            }

            if (selectedTab == ShopEntry.Type.GUN
                    && inside(localX, localY, CATEGORY_LEFT_X, CATEGORY_Y, 12, CATEGORY_H)) {
                if (categoryScrollOffset > 0) {
                    categoryScrollOffset--;
                    playClick();
                }
                return true;
            }
            if (selectedTab == ShopEntry.Type.GUN
                    && inside(localX, localY, CATEGORY_RIGHT_X, CATEGORY_Y, 12, CATEGORY_H)) {
                if (categoryScrollOffset + CATEGORY_VISIBLE < gunCategories().size()) {
                    categoryScrollOffset++;
                    playClick();
                }
                return true;
            }
            if (selectedTab == ShopEntry.Type.GUN) {
                List<String> categories = gunCategories();
                for (int i = 0; i < CATEGORY_VISIBLE; i++) {
                    int optionIndex = categoryScrollOffset + i;
                    if (optionIndex >= categories.size()) break;
                    int chipX = 123 + i * 51;
                    if (inside(localX, localY, chipX, CATEGORY_Y, CATEGORY_W, CATEGORY_H)) {
                        activeGunCategory = categories.get(optionIndex);
                        scrollOffset = 0;
                        selectFirstEntry();
                        playClick();
                        return true;
                    }
                }
            }

            if (inside(localX, localY, ROW_X, ROW_TOP, ROW_W, VISIBLE_ROWS * ROW_HEIGHT)) {
                int index = scrollOffset + (int) ((localY - ROW_TOP) / ROW_HEIGHT);
                List<ShopEntry> entries = filteredEntries();
                if (index >= 0 && index < entries.size()) {
                    selectedGlobalIndex = menu.entries().indexOf(entries.get(index));
                    playClick();
                    return true;
                }
            }

            if (inside(localX, localY, BUY_X, BUY_Y, BUY_W, BUY_H)) {
                if (selectedEntry() != null && minecraft != null && minecraft.gameMode != null
                        && selectedGlobalIndex >= 0) {
                    minecraft.gameMode.handleInventoryButtonClick(menu.containerId, selectedGlobalIndex);
                    playClick();
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double localX = mouseX - leftPos;
        double localY = mouseY - topPos;
        if (localX < ROW_X || localX >= ROW_X + ROW_W
                || localY < ROW_TOP || localY >= ROW_TOP + VISIBLE_ROWS * ROW_HEIGHT) {
            return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        }
        int maxScroll = Math.max(0, filteredEntries().size() - VISIBLE_ROWS);
        int nextScroll = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(scrollY)));
        if (nextScroll != scrollOffset) scrollOffset = nextScroll;
        return true;
    }
}
