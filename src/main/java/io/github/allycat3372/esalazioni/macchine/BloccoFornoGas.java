package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.Rilascio;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class BloccoFornoGas extends HorizontalDirectionalBlock implements EntityBlock, BloccoTubo.Collegabile {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

    public BloccoFornoGas(Properties proprieta) {
        super(proprieta.lightLevel(s -> s.getValue(LIT) ? 13 : 0));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contesto) {
        return defaultBlockState().setValue(FACING, contesto.getHorizontalDirection().getOpposite());
    }

    @Override
    public boolean siCollega(BlockState stato, Direction lato) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState stato) {
        return new FornoGasEntity(pos, stato);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState stato,
                                                                  BlockEntityType<T> genere) {
        return level.isClientSide ? null : (l, pos, s, entita) ->
                FornoGasEntity.tick((ServerLevel) l, pos, s, (FornoGasEntity) entita);
    }

    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 BlockHitResult colpo) {
        if (!(level.getBlockEntity(pos) instanceof FornoGasEntity forno)) {
            return InteractionResult.PASS;
        }
        InteractionResult esito = Travaso.usa(level, pos, giocatore, mano, forno, false);
        if (esito != InteractionResult.PASS) {
            return esito;
        }
        if (!level.isClientSide) {
            giocatore.openMenu(forno);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState stato, Level level, BlockPos pos, BlockState nuovo, boolean mosso) {
        if (!nuovo.is(this) && level instanceof ServerLevel server
                && level.getBlockEntity(pos) instanceof FornoGasEntity forno) {
            Containers.dropContents(level, pos, forno);
            forno.daiEsperienza(server, Vec3.atCenterOf(pos));
            Rilascio.aFineTick(server, pos, forno.gas(), forno.quantita());
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(stato, level, pos, nuovo, mosso);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState stato) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState stato, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }
}
