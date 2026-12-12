package com.example.moreeasiertacz.block;

import com.mojang.serialization.MapCodec;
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
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ArmoryGunTechTableBlock extends HorizontalDirectionalBlock {
    public static final MapCodec<ArmoryGunTechTableBlock> CODEC =
            simpleCodec(ArmoryGunTechTableBlock::new);

    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    public ArmoryGunTechTableBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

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
