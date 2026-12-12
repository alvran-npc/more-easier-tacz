package com.example.moreeasiertacz.shop;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/** Server-only transaction boundary. Client-supplied prices or stacks are never trusted. */
public final class PurchaseService {
    public static boolean purchase(ServerPlayer player, ShopEntry requested) {
        if (player.isSpectator() || !player.isAlive()) return false;
        var live = TaczCatalog.find(requested.type(), requested.id(), player.level().registryAccess());
        if (live.isEmpty()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.more_easier_tacz.item_unavailable"), true);
            return false;
        }
        ShopEntry entry = live.get();
        ItemStack currency = entry.type() == ShopEntry.Type.GUN ? new ItemStack(Items.DIAMOND) : new ItemStack(Items.EMERALD);
        if (countCurrency(player, currency) < entry.price()) {
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.more_easier_tacz.not_enough_currency"), true);
            return false;
        }
        List<ItemStack> output = TaczCatalog.createPurchaseStacks(entry, player.level().registryAccess());
        if (output.isEmpty() || output.stream().anyMatch(ItemStack::isEmpty)) return false;

        // Validate the whole transaction first, then charge once. Output overflow is dropped rather than lost.
        removeCurrency(player, currency, entry.price());
        for (ItemStack stack : output) {
            ItemStack remainder = stack.copy();
            if (!player.getInventory().add(remainder) && !remainder.isEmpty()) {
                player.drop(remainder, false);
            }
        }
        player.getInventory().setChanged();
        player.containerMenu.broadcastChanges();
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.more_easier_tacz.purchase_success"), true);
        return true;
    }

    private static int countCurrency(ServerPlayer player, ItemStack currency) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (ItemStack.isSameItem(stack, currency)) total += stack.getCount();
        }
        return total;
    }

    private static void removeCurrency(ServerPlayer player, ItemStack currency, int amount) {
        int remaining = amount;
        for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!ItemStack.isSameItem(stack, currency)) continue;
            int taken = Math.min(stack.getCount(), remaining);
            stack.shrink(taken);
            remaining -= taken;
        }
        if (remaining != 0) throw new IllegalStateException("Currency changed during a single-threaded server transaction");
    }

    private PurchaseService() {}
}
