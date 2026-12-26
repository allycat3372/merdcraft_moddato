package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.gas.BloccoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Si illumina finché c'è gas entro 5 blocchi, anche dietro un muro. */
public class CristalloSentinella extends Block {
    public static final int RAGGIO = 5;
    public static final BooleanProperty ACCESO = BlockStateProperties.LIT;
    private static final int PASSO = 20;
    private static final VoxelShape FORMA = Shapes.or(box(3, 0, 3, 13, 3, 13), box(5, 3, 5, 11, 14, 11));

    public CristalloSentinella(Properties proprieta) {
        super(proprieta);
        registerDefaultState(stateDefinition.any().setValue(ACCESO, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(ACCESO);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contesto) {
        return defaultBlockState().setValue(ACCESO, gasVicino(contesto.getLevel(), contesto.getClickedPos()));
    }

    @Override
    public void onPlace(BlockState stato, Level level, BlockPos pos, BlockState precedente, boolean mosso) {
        if (!level.isClientSide && !precedente.is(this)) {
            level.scheduleTick(pos, this, PASSO);
        }
    }

    @Override
    public void tick(BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        boolean gas = gasVicino(level, pos);
        if (gas != stato.getValue(ACCESO)) {
            level.setBlock(pos, stato.setValue(ACCESO, gas), UPDATE_ALL);
        }
        level.scheduleTick(pos, this, PASSO);
    }

    public static boolean gasVicino(Level level, BlockPos centro) {
        // Le sezioni 16x16x16 senza gas si scartano subito, senza guardare i singoli blocchi.
        for (SectionPos s : (Iterable<SectionPos>) SectionPos.betweenClosedStream(
                SectionPos.blockToSectionCoord(centro.getX() - RAGGIO),
                SectionPos.blockToSectionCoord(centro.getY() - RAGGIO),
                SectionPos.blockToSectionCoord(centro.getZ() - RAGGIO),
                SectionPos.blockToSectionCoord(centro.getX() + RAGGIO),
                SectionPos.blockToSectionCoord(centro.getY() + RAGGIO),
                SectionPos.blockToSectionCoord(centro.getZ() + RAGGIO))::iterator) {
            var chunk = level.getChunkSource().getChunkNow(s.x(), s.z());
            if (chunk == null || level.isOutsideBuildHeight(s.minBlockY())) {
                continue;
            }
            LevelChunkSection sezione = chunk.getSection(level.getSectionIndexFromSectionY(s.y()));
            if (sezione.hasOnlyAir() || !sezione.maybeHas(b -> b.getBlock() instanceof BloccoGas)) {
                continue;
            }
            for (BlockPos p : BlockPos.betweenClosed(
                    Math.max(s.minBlockX(), centro.getX() - RAGGIO), Math.max(s.minBlockY(), centro.getY() - RAGGIO),
                    Math.max(s.minBlockZ(), centro.getZ() - RAGGIO),
                    Math.min(s.maxBlockX(), centro.getX() + RAGGIO), Math.min(s.maxBlockY(), centro.getY() + RAGGIO),
                    Math.min(s.maxBlockZ(), centro.getZ() + RAGGIO))) {
                if (p.distSqr(centro) <= RAGGIO * RAGGIO && chunk.getBlockState(p).getBlock() instanceof BloccoGas) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public VoxelShape getShape(BlockState stato, BlockGetter level, BlockPos pos, CollisionContext contesto) {
        return FORMA;
    }
}
