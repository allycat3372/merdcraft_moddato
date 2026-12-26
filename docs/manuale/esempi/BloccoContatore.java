package com.example.examplemod;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

public class BloccoContatore extends BaseEntityBlock {
    public BloccoContatore(Properties proprieta) {
        super(proprieta);
    }

    @Override
    public RenderShape getRenderShape(BlockState stato) {
        return RenderShape.MODEL; // BaseEntityBlock di base è invisibile
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState stato) {
        return new ContatoreEntity(pos, stato);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState stato,
                                                                  BlockEntityType<T> tipo) {
        return level.isClientSide ? null
                : createTickerHelper(tipo, Registri.CONTATORE.get(), ContatoreEntity::tickServer);
    }

    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore,
                                 InteractionHand mano, BlockHitResult colpo) {
        if (!level.isClientSide && giocatore instanceof ServerPlayer server) {
            NetworkHooks.openScreen(server, new SimpleMenuProvider(
                    (id, inventario, p) -> new ContatoreMenu(id, inventario),
                    Component.translatable("container.examplemod.contatore")), pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
