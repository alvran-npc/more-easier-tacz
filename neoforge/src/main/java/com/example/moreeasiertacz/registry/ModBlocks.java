package com.example.moreeasiertacz.registry;

import com.example.moreeasiertacz.MoreEasierTacz;
import com.example.moreeasiertacz.block.ArmoryGunTechTableBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, MoreEasierTacz.MOD_ID);
    public static final Supplier<Block> ARMORY_GUNTECH_TABLE = BLOCKS.register("armory_guntech_table",
            () -> new ArmoryGunTechTableBlock(BlockBehaviour.Properties.of()
                    .strength(4.0F, 6.0F)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()));
    private ModBlocks() {}
}
