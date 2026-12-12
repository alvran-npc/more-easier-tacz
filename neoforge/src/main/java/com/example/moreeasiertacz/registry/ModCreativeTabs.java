package com.example.moreeasiertacz.registry;

import com.example.moreeasiertacz.MoreEasierTacz;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MoreEasierTacz.MOD_ID);
    public static final Supplier<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.more_easier_tacz"))
            .icon(() -> ModItems.ARMORY_GUNTECH_TABLE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.ARMORY_GUNTECH_TABLE.get());
                output.accept(ModItems.SPATIAL_AMMO_BOX.get());
                output.accept(ModItems.NETHERITE_AMMO_BOX.get());
                if (ModList.get().isLoaded("touhou_little_maid")) {
                    output.accept(ModItems.SPATIAL_MAID_AMMO.get());
                }
            })
            .build());
    private ModCreativeTabs() {}
}
