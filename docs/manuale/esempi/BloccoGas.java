package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Gas minimo: sale di un blocco ogni 8 tick finché trova aria. */
public class BloccoGas extends Block {
    public static final IntegerProperty CONCENTRAZIONE = IntegerProperty.create("concentrazione", 1, 8);

    public BloccoGas(Properties proprieta) {
        super(proprieta);
        registerDefaultState(stateDefinition.any().setValue(CONCENTRAZIONE, 8));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONCENTRAZIONE);
    }

    @Override
    public void onPlace(BlockState stato, Level level, BlockPos pos, BlockState precedente, boolean mosso) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 8);
        }
    }

    @Override
    public void neighborChanged(BlockState stato, Level level, BlockPos pos, Block vicino,
                                BlockPos posVicino, boolean mosso) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, 8);
        }
    }

    @Override
    public void tick(BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        BlockPos sopra = pos.above();
        if (level.isLoaded(sopra) && level.isEmptyBlock(sopra)) {
            level.removeBlock(pos, false);
            level.setBlock(sopra, stato, Block.UPDATE_ALL);
        }
    }

    @Override
    public RenderShape getRenderShape(BlockState stato) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState stato, BlockGetter level, BlockPos pos, CollisionContext contesto) {
        return Shapes.empty(); // non si può mirare né colpire
    }

    @Override
    public boolean skipRendering(BlockState stato, BlockState vicino, Direction lato) {
        return vicino.is(this) || super.skipRendering(stato, vicino, lato);
    }
}
