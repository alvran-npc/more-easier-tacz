package com.example.moreeasiertacz.registry;

import com.example.moreeasiertacz.MoreEasierTacz;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MoreEasierTacz.MOD_ID);
    public static final Supplier<Item> ARMORY_GUNTECH_TABLE = ITEMS.register("armory_guntech_table",
            () -> new BlockItem(ModBlocks.ARMORY_GUNTECH_TABLE.get(), new Item.Properties()));
    private ModItems() {}
}
