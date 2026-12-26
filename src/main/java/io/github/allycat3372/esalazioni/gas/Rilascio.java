package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Esalazioni;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Mette nel mondo gas che non ha ancora una cella: spostato da un blocco, uscito
 * da un tubo rotto, nato da una reazione. Si aspetta la fine del tick perché
 * scrivere blocchi mentre un altro blocco sta cambiando confonderebbe il gioco.
 */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class Rilascio {
    private static final int RAGGIO = 5;
    private static final Direction[] LATI = Direction.values();
    private static final Map<ServerLevel, List<Voce>> IN_ATTESA = new WeakHashMap<>();

    private record Voce(BlockPos pos, TipoGas tipo, int quantita) {
    }

    private Rilascio() {
    }

    public static void aFineTick(ServerLevel level, BlockPos pos, TipoGas tipo, int quantita) {
        if (quantita > 0) {
            IN_ATTESA.computeIfAbsent(level, l -> new ArrayList<>()).add(new Voce(pos.immutable(), tipo, quantita));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tick(TickEvent.LevelTickEvent evento) {
        if (evento.phase == TickEvent.Phase.END && evento.level instanceof ServerLevel level) {
            List<Voce> voci = IN_ATTESA.remove(level);
            if (voci != null) {
                voci.forEach(v -> spargi(level, v.pos, v.tipo, v.quantita));
            }
        }
    }

    /** Riempie le celle libere più vicine. Restituisce quanto non ha trovato posto (e va perso). */
    public static int spargi(ServerLevel level, BlockPos origine, TipoGas tipo, int quantita) {
        BloccoGas gas = MotoGas.blocco(tipo);
        ArrayDeque<BlockPos> daVedere = new ArrayDeque<>();
        Set<BlockPos> visti = new HashSet<>();
        daVedere.add(origine);
        visti.add(origine);
        while (!daVedere.isEmpty() && quantita > 0) {
            BlockPos pos = daVedere.poll();
            if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) {
                continue;
            }
            BlockState stato = level.getBlockState(pos);
            boolean libera = stato.isAir() || stato.getBlock() instanceof BloccoGas;
            if (!libera && !pos.equals(origine)) {
                continue;
            }
            int posto = MotoGas.posto(gas, stato);
            if (posto > 0) {
                int messi = Math.min(posto, quantita);
                MotoGas.scrivi(level, pos, gas, BloccoGas.MASSIMO - posto + messi);
                quantita -= messi;
            }
            for (Direction lato : LATI) {
                BlockPos vicino = pos.relative(lato);
                if (vicino.distManhattan(origine) <= RAGGIO && visti.add(vicino)) {
                    daVedere.add(vicino);
                }
            }
        }
        return quantita;
    }

    @SubscribeEvent
    public static void suChiusura(LevelEvent.Unload evento) {
        if (evento.getLevel() instanceof ServerLevel level) {
            IN_ATTESA.remove(level);
        }
    }
}
