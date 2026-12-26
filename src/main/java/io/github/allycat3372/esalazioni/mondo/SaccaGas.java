package io.github.allycat3372.esalazioni.mondo;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.common.Tags;

/**
 * Chiamata una volta per ogni chunk nuovo: scava nella pietra sacche di gas
 * completamente chiuse. La frequenza arriva dalla configurazione.
 */
public class SaccaGas extends Feature<NoneFeatureConfiguration> {
    private static final int MINIMO = 6;
    private static final int MASSIMO = 24;
    /** Punti provati per ogni sacca prima di rinunciare (grotte, acqua, ghiaia...). */
    private static final int TENTATIVI = 10;
    private static final Direction[] LATI = Direction.values();

    public SaccaGas() {
        super(NoneFeatureConfiguration.CODEC);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> contesto) {
        WorldGenLevel level = contesto.level();
        RandomSource caso = contesto.random();
        BlockPos origine = contesto.origin();
        var bioma = level.getBiome(origine);
        if (bioma.is(BiomeTags.IS_NETHER)) {
            return genera(level, caso, origine, TipoGas.NUBE_ELETTRICA, Config.SACCHE_NUBE_ELETTRICA.get(), 10, 115)
                    | genera(level, caso, origine, TipoGas.NEBBIA_CORROSIVA, Config.SACCHE_NEBBIA_CORROSIVA.get(),
                            10, 115);
        }
        if (bioma.is(BiomeTags.IS_END)) {
            return genera(level, caso, origine, TipoGas.NEBBIA_ERRANTE, Config.SACCHE_NEBBIA_ERRANTE.get(), 30, 65);
        }
        boolean fatto = genera(level, caso, origine, TipoGas.GRISU, Config.SACCHE_GRISU.get(), -32, 48);
        fatto |= genera(level, caso, origine, TipoGas.GAS_ROGGIO, Config.SACCHE_GAS_ROGGIO.get(), -60, 0);
        fatto |= genera(level, caso, origine, TipoGas.MOFETA, Config.SACCHE_MOFETA.get(), -60, 20);
        fatto |= genera(level, caso, origine, TipoGas.FUMI_NITROSI, Config.SACCHE_FUMI_NITROSI.get(), -60, -10);
        fatto |= genera(level, caso, origine, TipoGas.GAS_SOLARE, Config.SACCHE_GAS_SOLARE.get(), 0, 64);
        fatto |= genera(level, caso, origine, TipoGas.ELIO, Config.SACCHE_ELIO.get(), -20, 64);
        return fatto;
    }

    private static boolean genera(WorldGenLevel level, RandomSource caso, BlockPos origine, TipoGas tipo,
                                  double frequenza, int yMin, int yMax) {
        int quante = (int) frequenza + (caso.nextDouble() < frequenza % 1 ? 1 : 0);
        boolean fatto = false;
        for (int i = 0; i < quante; i++) {
            for (int prova = 0; prova < TENTATIVI; prova++) {
                // Lontano dal bordo del chunk: la sacca non esce e le vene vicine difficilmente la bucano.
                BlockPos centro = new BlockPos((origine.getX() & ~15) + 5 + caso.nextInt(6),
                        caso.nextIntBetweenInclusive(yMin, yMax), (origine.getZ() & ~15) + 5 + caso.nextInt(6));
                if (scava(level, caso, centro, tipo, yMin, yMax)) {
                    fatto = true;
                    break;
                }
            }
        }
        return fatto;
    }

    /** Fa crescere una sacca da un punto. Non scrive nulla se non raggiunge la misura minima. */
    public static boolean scava(WorldGenLevel level, RandomSource caso, BlockPos centro, TipoGas tipo,
                                int yMin, int yMax) {
        int obiettivo = caso.nextIntBetweenInclusive(MINIMO, MASSIMO);
        Set<BlockPos> sacca = new HashSet<>();
        Set<BlockPos> visti = new HashSet<>();
        List<BlockPos> frontiera = new ArrayList<>();
        frontiera.add(centro);
        visti.add(centro);
        while (!frontiera.isEmpty() && sacca.size() < obiettivo) {
            int i = caso.nextInt(frontiera.size());
            BlockPos pos = frontiera.set(i, frontiera.get(frontiera.size() - 1));
            frontiera.remove(frontiera.size() - 1);
            if (!scavabile(level, pos)) {
                continue;
            }
            sacca.add(pos);
            for (Direction lato : LATI) {
                BlockPos vicino = pos.relative(lato);
                if (Math.abs(vicino.getX() - centro.getX()) <= 3 && Math.abs(vicino.getZ() - centro.getZ()) <= 3
                        && Math.abs(vicino.getY() - centro.getY()) <= 2
                        && vicino.getY() >= yMin && vicino.getY() <= yMax && visti.add(vicino)) {
                    frontiera.add(vicino);
                }
            }
        }
        if (sacca.size() < MINIMO) {
            return false;
        }
        BlockState gas = MotoGas.blocco(tipo).con(BloccoGas.MASSIMO);
        for (BlockPos pos : sacca) {
            level.setBlock(pos, gas, Block.UPDATE_CLIENTS);
        }
        return true;
    }

    /** Pietra naturale circondata da ogni lato da blocchi pieni e stabili. */
    private static boolean scavabile(WorldGenLevel level, BlockPos pos) {
        BlockState pietra = level.getBlockState(pos);
        if (!pietra.is(BlockTags.BASE_STONE_OVERWORLD) && !pietra.is(BlockTags.BASE_STONE_NETHER)
                && !pietra.is(Tags.Blocks.END_STONES)) {
            return false;
        }
        for (Direction lato : LATI) {
            BlockPos vicino = pos.relative(lato);
            BlockState stato = level.getBlockState(vicino);
            if (!stato.isCollisionShapeFullBlock(level, vicino) || !stato.getFluidState().isEmpty()
                    || stato.getBlock() instanceof FallingBlock) {
                return false;
            }
        }
        return true;
    }
}
