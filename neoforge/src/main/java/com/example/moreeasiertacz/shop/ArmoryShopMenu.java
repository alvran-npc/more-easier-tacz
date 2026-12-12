package com.example.moreeasiertacz.shop;

import com.example.moreeasiertacz.registry.ModBlocks;
import com.example.moreeasiertacz.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class ArmoryShopMenu extends AbstractContainerMenu {
    private final BlockPos tablePos;
    private final List<ShopEntry> entries;
    private final Player owner;
    private final DataSlot emeraldCount = DataSlot.standalone();
    private final DataSlot diamondCount = DataSlot.standalone();

    public ArmoryShopMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf data) {
        this(containerId, inventory, data.readBlockPos(), readEntries(data, inventory));
    }

    public ArmoryShopMenu(int containerId, Inventory inventory, BlockPos tablePos, List<ShopEntry> entries) {
        super(ModMenus.ARMORY_SHOP.get(), containerId);
        this.tablePos = tablePos;
        this.entries = List.copyOf(entries);
        this.owner = inventory.player;
        addDataSlot(emeraldCount);
        addDataSlot(diamondCount);
    }

    public static void writeOpenData(RegistryFriendlyByteBuf buffer, BlockPos pos, List<ShopEntry> entries) {
        buffer.writeBlockPos(pos);
        buffer.writeVarInt(entries.size());
        for (ShopEntry entry : entries) {
            buffer.writeUtf(entry.id().toString(), 256);
            buffer.writeByte(entry.type().ordinal());
            buffer.writeUtf(entry.category(), 64);
            buffer.writeVarInt(entry.price());
            buffer.writeVarInt(entry.outputCount());
        }
    }

    private static List<ShopEntry> readEntries(RegistryFriendlyByteBuf buffer, Inventory inventory) {
        int size = Math.max(0, Math.min(buffer.readVarInt(), 4096));
        List<ShopEntry> result = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            var id = net.minecraft.resources.ResourceLocation.parse(buffer.readUtf(256));
            int typeId = buffer.readUnsignedByte();
            ShopEntry.Type type = typeId == ShopEntry.Type.AMMO.ordinal() ? ShopEntry.Type.AMMO : ShopEntry.Type.GUN;
            String category = buffer.readUtf(64);
            int price = Math.max(1, Math.min(64, buffer.readVarInt()));
            int amount = Math.max(1, Math.min(1024, buffer.readVarInt()));
            result.add(new ShopEntry(id, type, category, price, amount));
        }
        return result;
    }

    public List<ShopEntry> entries() { return entries; }
    public int emeraldCount() { return emeraldCount.get(); }
    public int diamondCount() { return diamondCount.get(); }

    @Override
    public void broadcastChanges() {
        if (!owner.level().isClientSide) {
            emeraldCount.set(Math.min(Short.MAX_VALUE, owner.getInventory().countItem(net.minecraft.world.item.Items.EMERALD)));
            diamondCount.set(Math.min(Short.MAX_VALUE, owner.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND)));
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int buttonId) {
        if (!(player instanceof ServerPlayer serverPlayer)) return false;
        if (buttonId < 0 || buttonId >= entries.size()) return false;
        if (!stillValid(player)) return false;
        return PurchaseService.purchase(serverPlayer, entries.get(buttonId));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(player.level(), tablePos), player, ModBlocks.ARMORY_GUNTECH_TABLE.get());
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
}
