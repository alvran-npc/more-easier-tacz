package com.example.moreeasiertacz.block;

import com.example.moreeasiertacz.shop.ArmoryShopMenu;
import com.example.moreeasiertacz.shop.TaczCatalog;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ArmoryGunTechTableBlock extends Block {
    public ArmoryGunTechTableBlock(Properties properties) { super(properties); }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.SUCCESS;
        var entries = TaczCatalog.createShopEntries(serverPlayer.level().registryAccess());
        MenuProvider provider = new SimpleMenuProvider(
                (containerId, inventory, openingPlayer) -> new ArmoryShopMenu(containerId, inventory, pos, entries),
                Component.translatable("menu.more_easier_tacz.armory_shop"));
        serverPlayer.openMenu(provider, buffer -> ArmoryShopMenu.writeOpenData(buffer, pos, entries));
        return InteractionResult.CONSUME;
    }
}
