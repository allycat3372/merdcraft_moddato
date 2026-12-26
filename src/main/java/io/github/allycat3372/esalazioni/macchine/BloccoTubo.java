package io.github.allycat3372.esalazioni.macchine;

import com.google.common.collect.ImmutableMap;
import io.github.allycat3372.esalazioni.gas.Rilascio;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BloccoTubo extends Block implements EntityBlock {
    private static final Map<Direction, BooleanProperty> LATI = PipeBlock.PROPERTY_BY_DIRECTION;
    private static final VoxelShape CENTRO = Block.box(5, 5, 5, 11, 11, 11);
    private static final Map<Direction, VoxelShape> BRACCI = new EnumMap<>(Map.of(
            Direction.DOWN, Block.box(5, 0, 5, 11, 5, 11), Direction.UP, Block.box(5, 11, 5, 11, 16, 11),
            Direction.NORTH, Block.box(5, 5, 0, 11, 11, 5), Direction.SOUTH, Block.box(5, 5, 11, 11, 11, 16),
            Direction.WEST, Block.box(0, 5, 5, 5, 11, 11), Direction.EAST, Block.box(11, 5, 5, 16, 11, 11)));

    private final ImmutableMap<BlockState, VoxelShape> forme;

    /** Blocchi a cui un tubo si attacca. */
    public interface Collegabile {
        boolean siCollega(BlockState stato, Direction lato);
    }

    public BloccoTubo(Properties proprieta) {
        super(proprieta);
        BlockState base = stateDefinition.any();
        for (BooleanProperty lato : LATI.values()) {
            base = base.setValue(lato, false);
        }
        registerDefaultState(base);
        forme = getShapeForEachState(stato -> {
            VoxelShape forma = CENTRO;
            for (Direction lato : Direction.values()) {
                if (stato.getValue(LATI.get(lato))) {
                    forma = Shapes.or(forma, BRACCI.get(lato));
                }
            }
            return forma;
        });
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        LATI.values().forEach(builder::add);
    }

    private static boolean collegato(BlockState vicino, Direction latoDelVicino) {
        return vicino.getBlock() instanceof BloccoTubo
                || vicino.getBlock() instanceof Collegabile c && c.siCollega(vicino, latoDelVicino);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contesto) {
        BlockState stato = defaultBlockState();
        for (Direction lato : Direction.values()) {
            BlockState vicino = contesto.getLevel().getBlockState(contesto.getClickedPos().relative(lato));
            stato = stato.setValue(LATI.get(lato), collegato(vicino, lato.getOpposite()));
        }
        return stato;
    }

    @Override
    public BlockState updateShape(BlockState stato, Direction lato, BlockState vicino, LevelAccessor level,
                                  BlockPos pos, BlockPos posVicino) {
        return stato.setValue(LATI.get(lato), collegato(vicino, lato.getOpposite()));
    }

    @Override
    public VoxelShape getShape(BlockState stato, BlockGetter level, BlockPos pos, CollisionContext contesto) {
        return forme.get(stato);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState stato) {
        return new TuboEntity(pos, stato);
    }

    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 BlockHitResult colpo) {
        if (!giocatore.getItemInHand(mano).isEmpty()) {
            return InteractionResult.PASS; // con un blocco in mano si continua a costruire
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof TuboEntity tubo) {
            Messaggi.contenuto(giocatore, tubo);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Rotto, il tubo libera il gas che contiene. */
    @Override
    public void onRemove(BlockState stato, Level level, BlockPos pos, BlockState nuovo, boolean mosso) {
        if (!nuovo.is(this) && level instanceof ServerLevel server
                && level.getBlockEntity(pos) instanceof TuboEntity tubo) {
            Rilascio.aFineTick(server, pos, tubo.gas(), tubo.quantita());
        }
        super.onRemove(stato, level, pos, nuovo, mosso);
    }
}
