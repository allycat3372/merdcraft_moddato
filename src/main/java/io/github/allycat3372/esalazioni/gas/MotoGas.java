package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.TipoGas.Infiammabilita;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.ticks.TickPriority;

/**
 * Movimento dei gas. Ogni spostamento conserva la quantità e porta il gas più
 * vicino alla quiete (prima in verticale, poi spianandosi), quindi termina sempre.
 */
public final class MotoGas {
    /** Avvisa i client ma non i vicini: a risvegliare i gas pensa {@link #risveglia}. */
    private static final int FLAG = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final Direction[] LATI = Direction.values();
    private static final Direction[] ORIZZONTALI = {
            Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
    /** Tick fra due controlli di un gas che si dissipa stando fermo. */
    private static final int PASSO_DA_FERMO = 20;

    private static final Map<ServerLevel, Conteggio> CONTEGGI = new WeakHashMap<>();

    private static final class Conteggio {
        long tick = -1;
        int fatti;
        long nanosecondi;
    }

    private MotoGas() {
    }

    /** Aggiornamenti di gas eseguiti nell'ultimo tick attivo della dimensione. */
    public static int aggiornamentiUltimoTick(ServerLevel level) {
        Conteggio c = CONTEGGI.get(level);
        return c == null ? 0 : c.fatti;
    }

    /** Tempo speso per muovere i gas nell'ultimo tick attivo della dimensione. */
    public static long nanosecondiUltimoTick(ServerLevel level) {
        Conteggio c = CONTEGGI.get(level);
        return c == null ? 0 : c.nanosecondi;
    }

    /** Il conteggio del tick in corso, oppure null se per questo tick si è già fatto abbastanza. */
    private static Conteggio entroIlLimite(ServerLevel level) {
        Conteggio c = CONTEGGI.computeIfAbsent(level, l -> new Conteggio());
        long ora = level.getGameTime();
        if (c.tick != ora) {
            c.tick = ora;
            c.fatti = 0;
            c.nanosecondi = 0;
        }
        if (c.fatti >= Config.AGGIORNAMENTI_PER_TICK.get()
                || c.nanosecondi >= Config.MILLISECONDI_PER_TICK.get() * 1_000_000L) {
            return null;
        }
        c.fatti++;
        return c;
    }

    static void aggiorna(BloccoGas gas, BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        Conteggio conteggio = entroIlLimite(level);
        if (conteggio == null) {
            // Rimandato, con precedenza: così nessun blocco aspetta all'infinito.
            level.scheduleTick(pos, gas, 1, TickPriority.HIGH);
            return;
        }
        long inizio = System.nanoTime();
        passo(gas, stato, level, pos, caso);
        conteggio.nanosecondi += System.nanoTime() - inizio;
    }

    private static void passo(BloccoGas gas, BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        if (Combustione.innescato(level, pos)) {
            level.scheduleTick(pos, gas, gas.tipo.passo);
            return;
        }
        if (gas.tipo.fuoco.siAccende() && Combustione.haInnescoVicino(level, pos)) {
            Combustione.accendi(level, pos);
            return;
        }
        int quantita = stato.getValue(BloccoGas.CONCENTRAZIONE);
        if (Reazioni.reagisci(gas.tipo, level, pos, quantita)) {
            return;
        }
        if (gas.tipo.agisceDaFermo() && caso.nextInt(4) == 0
                && Poteri.agisci(gas.tipo, level, pos, quantita, caso)) {
            return;
        }
        if (gas.tipo.fuoco == Infiammabilita.FIAMMA) {
            Combustione.propaga(level, pos);
            quantita = Combustione.consuma(level, pos, quantita);
            if (quantita == 0) {
                return;
            }
        } else if (gas.tipo.siDissipa() && caso.nextInt(gas.tipo.dissipazione) == 0) {
            quantita--;
            scrivi(level, pos, gas, quantita);
            if (quantita == 0) {
                return;
            }
        }
        boolean mosso = muovi(gas, level, pos, quantita, caso);
        if (gas.tipo.siDissipa() && level.getBlockState(pos).is(gas)) {
            boolean fiamma = gas.tipo.fuoco == Infiammabilita.FIAMMA;
            level.scheduleTick(pos, gas, mosso || fiamma ? gas.tipo.passo : PASSO_DA_FERMO);
        }
    }

    private static boolean muovi(BloccoGas gas, ServerLevel level, BlockPos pos, int quantita, RandomSource caso) {
        Direction verso = gas.tipo.verso();
        BlockPos avanti = null;
        if (verso != null) {
            avanti = pos.relative(verso);
            if (level.isOutsideBuildHeight(avanti)) {
                scrivi(level, pos, gas, 0); // uscito dal mondo
                return true;
            }
            if (!level.isLoaded(avanti)) {
                return false;
            }
            BlockState davanti = level.getBlockState(avanti);
            int posto = posto(gas, davanti);
            if (posto > 0) {
                int perso = davanti.isAir() && allAperto(level, pos) && caso.nextInt(4) == 0 ? 1 : 0;
                int spostati = Math.min(quantita - perso, posto);
                scrivi(level, pos, gas, quantita - perso - spostati);
                if (spostati > 0) {
                    scrivi(level, avanti, gas, BloccoGas.MASSIMO - posto + spostati);
                }
                return true;
            }
            if (davanti.getBlock() instanceof BloccoGas altro && altro != gas
                    && (altro.tipo.peso - gas.tipo.peso) * verso.getStepY() > 0) {
                BlockState mio = gas.con(quantita);
                level.setBlock(pos, davanti, FLAG);
                level.setBlock(avanti, mio, FLAG);
                risveglia(level, pos);
                risveglia(level, avanti);
                return true;
            }
        }

        // Verticale chiusa: scivola in diagonale dove c'è posto, poi si spiana di lato.
        boolean mosso = false;
        int primo = caso.nextInt(4);
        for (int i = 0; i < 4 && quantita > 0; i++) {
            Direction lato = ORIZZONTALI[(primo + i) & 3];
            BlockPos accanto = pos.relative(lato);
            if (!level.isLoaded(accanto)) {
                continue;
            }
            BlockState statoAccanto = level.getBlockState(accanto);
            int postoAccanto = posto(gas, statoAccanto);
            if (postoAccanto == 0 && !statoAccanto.is(gas)) {
                continue;
            }
            if (verso != null) {
                BlockPos diagonale = accanto.relative(verso);
                int postoDiagonale = posto(gas, level.getBlockState(diagonale));
                if (postoDiagonale > 0) {
                    int spostati = Math.min(quantita, postoDiagonale);
                    quantita -= spostati;
                    scrivi(level, diagonale, gas, BloccoGas.MASSIMO - postoDiagonale + spostati);
                    mosso = true;
                    continue;
                }
            }
            int laterale = BloccoGas.MASSIMO - postoAccanto;
            if (quantita - laterale >= 2) {
                int spostati = (quantita - laterale) / 2;
                quantita -= spostati;
                scrivi(level, accanto, gas, laterale + spostati);
                mosso = true;
            }
        }
        if (verso == null) {
            for (Direction lato : new Direction[] {Direction.UP, Direction.DOWN}) {
                BlockPos accanto = pos.relative(lato);
                if (level.isOutsideBuildHeight(accanto)) {
                    continue;
                }
                BlockState statoAccanto = level.getBlockState(accanto);
                int posto = posto(gas, statoAccanto);
                int altro = BloccoGas.MASSIMO - posto;
                if (posto > 0 && quantita - altro >= 2) {
                    int spostati = (quantita - altro) / 2;
                    quantita -= spostati;
                    scrivi(level, accanto, gas, altro + spostati);
                    mosso = true;
                }
            }
        }
        if (mosso) {
            scrivi(level, pos, gas, quantita);
        }
        return mosso;
    }

    /** Unità che si possono ancora aggiungere alla cella: 8 se è aria, 0 se è occupata da altro. */
    public static int posto(BloccoGas gas, BlockState stato) {
        if (stato.isAir()) {
            return BloccoGas.MASSIMO;
        }
        return stato.is(gas) ? BloccoGas.MASSIMO - stato.getValue(BloccoGas.CONCENTRAZIONE) : 0;
    }

    /** Nessun blocco solido o liquido sopra la cella (il vetro conta come tetto). */
    private static boolean allAperto(ServerLevel level, BlockPos pos) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) <= pos.getY();
    }

    /** Imposta la quantità di gas in una cella (0 = aria) e risveglia i gas vicini. */
    public static void scrivi(Level level, BlockPos pos, BloccoGas gas, int quantita) {
        level.setBlock(pos, quantita == 0 ? Blocks.AIR.defaultBlockState() : gas.con(quantita), FLAG);
        risveglia(level, pos);
    }

    /** Programma un tick per i gas a contatto con la cella e per quelli che possono scivolarci in diagonale. */
    public static void risveglia(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (Direction lato : LATI) {
            programma(level, p.setWithOffset(pos, lato));
        }
        for (Direction lato : ORIZZONTALI) {
            programma(level, p.setWithOffset(pos, lato).move(Direction.UP));
            programma(level, p.setWithOffset(pos, lato).move(Direction.DOWN));
        }
    }

    private static void programma(Level level, BlockPos pos) {
        if (level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof BloccoGas gas) {
            level.scheduleTick(pos.immutable(), gas, gas.tipo.passo);
        }
    }

    /** Blocco di gas registrato per un tipo. */
    public static BloccoGas blocco(TipoGas tipo) {
        return Registri.GAS.get(tipo).get();
    }
}
