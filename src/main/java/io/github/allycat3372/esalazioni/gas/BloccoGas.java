package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.gas.TipoGas.Infiammabilita;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Blocco di gas: la logica di movimento è in {@link MotoGas}, quella del fuoco in {@link Combustione}. */
public class BloccoGas extends Block {
    public static final int MASSIMO = 8;
    public static final IntegerProperty CONCENTRAZIONE = IntegerProperty.create("concentrazione", 1, MASSIMO);

    public final TipoGas tipo;

    public BloccoGas(TipoGas tipo) {
        super(proprieta(tipo)
                .noCollission().noOcclusion().replaceable().forceSolidOff().instabreak().noLootTable()
                .pushReaction(PushReaction.DESTROY)
                .isValidSpawn((s, l, p, e) -> false)
                .isSuffocating((s, l, p) -> false)
                .isViewBlocking((s, l, p) -> false)
                .isRedstoneConductor((s, l, p) -> false)
                .emissiveRendering((s, l, p) -> tipo.fuoco == Infiammabilita.FIAMMA));
        this.tipo = tipo;
        registerDefaultState(stateDefinition.any().setValue(CONCENTRAZIONE, MASSIMO));
    }

    private static BlockBehaviour.Properties proprieta(TipoGas tipo) {
        BlockBehaviour.Properties p = BlockBehaviour.Properties.of();
        if (tipo.fuoco == Infiammabilita.FIAMMA) {
            p.offsetType(BlockBehaviour.OffsetType.XYZ); // solo grafica: rompe la griglia delle fiamme
        }
        return tipo.agisceDaFermo() ? p.randomTicks() : p;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONCENTRAZIONE);
    }

    public BlockState con(int concentrazione) {
        return defaultBlockState().setValue(CONCENTRAZIONE, concentrazione);
    }

    // --- Tick programmati: il gas fermo non ne ha ---

    @Override
    public void onPlace(BlockState stato, Level level, BlockPos pos, BlockState precedente, boolean mosso) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, tipo.passo);
        }
    }

    @Override
    public void neighborChanged(BlockState stato, Level level, BlockPos pos, Block vicino, BlockPos posVicino,
                                boolean mosso) {
        if (!level.isClientSide) {
            level.scheduleTick(pos, this, tipo.passo);
        }
    }

    @Override
    public void tick(BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        MotoGas.aggiorna(this, stato, level, pos, caso);
    }

    /** Tick casuali del gioco: danno vita ai gas fermi senza programmare nulla. */
    @Override
    public void randomTick(BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        Poteri.agisci(tipo, level, pos, stato.getValue(CONCENTRAZIONE), caso);
    }

    /** Un blocco o un liquido prende il posto del gas: a fine tick il gas si sposta lì accanto. */
    @Override
    public void onRemove(BlockState stato, Level level, BlockPos pos, BlockState nuovo, boolean mosso) {
        if (level instanceof ServerLevel server && !nuovo.isAir() && !(nuovo.getBlock() instanceof BloccoGas)) {
            Rilascio.aFineTick(server, pos, tipo, stato.getValue(CONCENTRAZIONE));
        }
        super.onRemove(stato, level, pos, nuovo, mosso);
    }

    // --- Particelle: solo lato client, poche (il gioco estrae a sorte i blocchi vicini al giocatore) ---

    @Override
    public void animateTick(BlockState stato, Level level, BlockPos pos, RandomSource caso) {
        boolean fiamma = tipo.fuoco == Infiammabilita.FIAMMA;
        if (caso.nextInt(fiamma ? 3 : 5) != 0) {
            return;
        }
        level.addParticle(fiamma ? ParticleTypes.SMALL_FLAME : new DustParticleOptions(
                        Vec3.fromRGB24(tipo.colore).toVector3f(), 0.8F),
                pos.getX() + caso.nextDouble(), pos.getY() + caso.nextDouble(), pos.getZ() + caso.nextDouble(),
                0.0D, fiamma ? 0.02D : 0.0D, 0.0D);
    }

    // --- Gas che fanno male al contatto ---

    @Override
    public void entityInside(BlockState stato, Level level, BlockPos pos, Entity entita) {
        if (!level.isClientSide && tipo.contatto != TipoGas.Contatto.NESSUNO) {
            Effetti.contatto(tipo.contatto, level, entita);
        }
    }

    // --- Aspetto: niente contorno, niente ombra, facce interne nascoste ---

    @Override
    public VoxelShape getShape(BlockState stato, BlockGetter level, BlockPos pos, CollisionContext contesto) {
        return Shapes.empty();
    }

    @Override
    public boolean propagatesSkylightDown(BlockState stato, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState stato, BlockGetter level, BlockPos pos) {
        return 0;
    }

    @Override
    public float getShadeBrightness(BlockState stato, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public boolean skipRendering(BlockState stato, BlockState vicino, Direction lato) {
        return vicino.is(this) || super.skipRendering(stato, vicino, lato);
    }
}
