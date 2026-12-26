package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Accensione, propagazione della fiamma ed esplosioni. */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class Combustione {
    public static final TagKey<Block> INNESCHI =
            BlockTags.create(new ResourceLocation(Esalazioni.MODID, "inneschi"));
    /** Il gas esplosivo entro questa distanza (in blocchi) si fonde in un'unica esplosione. */
    private static final int RAGGIO_FUSIONE = 2;
    /** Unità bruciate dal gas in fiamme a ogni passo. */
    private static final int CONSUMO = 3;
    private static final Direction[] LATI = Direction.values();

    /** Celle di gas esplosivo già innescate, in attesa del loro turno. */
    private static final Map<ServerLevel, Set<BlockPos>> CODE = new WeakHashMap<>();

    private Combustione() {
    }

    public static boolean haInnescoVicino(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (Direction lato : LATI) {
            p.setWithOffset(pos, lato);
            if (level.isLoaded(p) && eInnesco(level.getBlockState(p))) {
                return true;
            }
        }
        return false;
    }

    /** I blocchi del tag che si possono spegnere (falò, candele) contano solo da accesi. */
    public static boolean eInnesco(BlockState stato) {
        return stato.is(INNESCHI) && stato.getOptionalValue(BlockStateProperties.LIT).orElse(true);
    }

    /** Accende il gas nella cella. Restituisce falso se non c'è gas che possa accendersi. */
    public static boolean accendi(ServerLevel level, BlockPos pos) {
        BlockState stato = level.getBlockState(pos);
        if (!(stato.getBlock() instanceof BloccoGas gas) || !gas.tipo.fuoco.siAccende()) {
            return false;
        }
        if (gas.tipo.fuoco == TipoGas.Infiammabilita.ESPLOSIVO) {
            CODE.computeIfAbsent(level, l -> new LinkedHashSet<>()).add(pos.immutable());
        } else {
            MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.GAS_ARDENTE), stato.getValue(BloccoGas.CONCENTRAZIONE));
        }
        return true;
    }

    /** Vero se il gas nella cella sta per esplodere: fino ad allora resta fermo, o la fiamma lo perderebbe. */
    static boolean innescato(ServerLevel level, BlockPos pos) {
        Set<BlockPos> coda = CODE.get(level);
        return coda != null && coda.contains(pos);
    }

    /** La fiamma passa al gas a contatto. */
    static void propaga(ServerLevel level, BlockPos pos) {
        for (Direction lato : LATI) {
            BlockPos vicino = pos.relative(lato);
            if (level.isLoaded(vicino)) {
                accendi(level, vicino);
            }
        }
    }

    /** Consuma il gas in fiamme; quando finisce lascia un po' di fumo. Restituisce quanto ne resta. */
    static int consuma(ServerLevel level, BlockPos pos, int quantita) {
        int resto = quantita - CONSUMO;
        if (resto > 0) {
            MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.GAS_ARDENTE), resto);
            return resto;
        }
        MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.FUMO), 2);
        return 0;
    }

    public static float potenza(TipoGas tipo, int concentrazione) {
        return (float) (Config.POTENZA_ESPLOSIONI.get() * tipo.forza * (0.25 + concentrazione / 8.0));
    }

    // --- Coda delle esplosioni ---

    @SubscribeEvent
    public static void aFineTick(TickEvent.LevelTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END || !(evento.level instanceof ServerLevel level)) {
            return;
        }
        Set<BlockPos> coda = CODE.get(level);
        if (coda == null || coda.isEmpty()) {
            return;
        }
        int restanti = Config.ESPLOSIONI_PER_TICK.get();
        while (restanti > 0 && !coda.isEmpty()) {
            Iterator<BlockPos> it = coda.iterator();
            BlockPos pos = it.next();
            it.remove();
            if (esplodi(level, pos, coda)) {
                restanti--;
            }
        }
    }

    private static boolean esplodi(ServerLevel level, BlockPos innescato, Set<BlockPos> coda) {
        // Un'esplosione legge i blocchi intorno: vicino a chunk non caricati si rinuncia.
        if (!level.hasChunksAt(innescato.offset(-16, 0, -16), innescato.offset(16, 0, 16))) {
            return false;
        }
        BlockPos centro = trovaEsplosivo(level, innescato);
        if (centro == null) {
            return false;
        }
        List<BlockPos> sacca = new ArrayList<>();
        Set<BlockPos> bordo = new LinkedHashSet<>();
        Set<BlockPos> visti = new LinkedHashSet<>();
        ArrayDeque<BlockPos> daVedere = new ArrayDeque<>();
        daVedere.add(centro);
        visti.add(centro);
        float massima = 0;
        while (!daVedere.isEmpty()) {
            BlockPos pos = daVedere.poll();
            BlockState stato = level.getBlockState(pos);
            if (!eEsplosivo(stato)) {
                continue;
            }
            if (lontano(pos, centro)) {
                bordo.add(pos);
                continue;
            }
            sacca.add(pos);
            massima = Math.max(massima,
                    potenza(((BloccoGas) stato.getBlock()).tipo, stato.getValue(BloccoGas.CONCENTRAZIONE)));
            for (Direction lato : LATI) {
                BlockPos vicino = pos.relative(lato);
                if (visti.add(vicino)) {
                    daVedere.add(vicino);
                }
            }
        }
        for (BlockPos pos : sacca) {
            level.removeBlock(pos, false);
            coda.remove(pos);
        }
        coda.addAll(bordo); // il resto della sacca scoppia subito dopo
        scoppio(level, centro, massima);
        return true;
    }

    /** Esplosione che rispetta la configurazione e la regola mobGriefing. */
    public static void scoppio(ServerLevel level, BlockPos centro, float potenza) {
        boolean rompe = Config.ESPLOSIONI_DISTRUGGONO.get()
                && level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING);
        level.explode(null, centro.getX() + 0.5, centro.getY() + 0.5, centro.getZ() + 0.5, potenza,
                rompe ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
    }

    /** Mentre aspettava in coda il gas può essersi spostato di un blocco. */
    private static BlockPos trovaEsplosivo(ServerLevel level, BlockPos pos) {
        if (eEsplosivo(level.getBlockState(pos))) {
            return pos;
        }
        for (Direction lato : LATI) {
            BlockPos vicino = pos.relative(lato);
            if (eEsplosivo(level.getBlockState(vicino))) {
                return vicino;
            }
        }
        return null;
    }

    private static boolean lontano(BlockPos a, BlockPos b) {
        return Math.max(Math.abs(a.getX() - b.getX()),
                Math.max(Math.abs(a.getY() - b.getY()), Math.abs(a.getZ() - b.getZ()))) > RAGGIO_FUSIONE;
    }

    private static boolean eEsplosivo(BlockState stato) {
        return stato.getBlock() instanceof BloccoGas gas && gas.tipo.fuoco == TipoGas.Infiammabilita.ESPLOSIVO;
    }

    /** Qualsiasi esplosione accende il gas che raggiunge; quello che non brucia resta dov'è. */
    @SubscribeEvent
    public static void suEsplosione(ExplosionEvent.Detonate evento) {
        if (evento.getLevel() instanceof ServerLevel level) {
            evento.getAffectedBlocks().removeIf(pos -> {
                if (!(level.getBlockState(pos).getBlock() instanceof BloccoGas)) {
                    return false;
                }
                accendi(level, pos);
                return true;
            });
        }
    }

    @SubscribeEvent
    public static void suChiusura(LevelEvent.Unload evento) {
        if (evento.getLevel() instanceof ServerLevel level) {
            CODE.remove(level);
        }
    }
}
