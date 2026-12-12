package com.example.moreeasiertacz.registry;

import com.example.moreeasiertacz.MoreEasierTacz;
import com.example.moreeasiertacz.item.NetheriteAmmoBoxItem;
import com.example.moreeasiertacz.item.SpatialAmmoBoxItem;
import com.example.moreeasiertacz.item.SpatialMaidAmmoItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, MoreEasierTacz.MOD_ID);

    public static final Supplier<Item> ARMORY_GUNTECH_TABLE = ITEMS.register("armory_guntech_table",
            () -> new BlockItem(ModBlocks.ARMORY_GUNTECH_TABLE.get(), new Item.Properties()));

    /** Plain token item; only the optional Touhou Little Maid compat recognizes it. */
    public static final Supplier<Item> SPATIAL_MAID_AMMO = ITEMS.register("spatial_maid_ammo",
            SpatialMaidAmmoItem::new);

    /** TACZ IAmmoBox: stores multiple registered ammo IDs with infinite reserve counts. */
    public static final Supplier<Item> SPATIAL_AMMO_BOX = ITEMS.register("spatial_ammo_box",
            SpatialAmmoBoxItem::new);

    /** TACZ IAmmoBox: consumes stored ammo, with a very large capacity. */
    public static final Supplier<Item> NETHERITE_AMMO_BOX = ITEMS.register("netherite_ammo_box",
            NetheriteAmmoBoxItem::new);

    private ModItems() {}
}
