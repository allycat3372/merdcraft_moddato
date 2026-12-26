package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Esalazioni;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.PistonEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Un pistone toglie di mezzo il gas come farebbe con l'erba. Qui lo si annota
 * prima del movimento e, se dopo è sparito, lo si rimette nelle celle vicine.
 */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class Pistoni {
    private static final Map<ServerLevel, Map<BlockPos, BlockState>> SPOSTATI = new WeakHashMap<>();

    private Pistoni() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void prima(PistonEvent.Pre evento) {
        if (!(evento.getLevel() instanceof ServerLevel level)) {
            return;
        }
        SPOSTATI.remove(level);
        var struttura = evento.getStructureHelper();
        if (struttura == null || !struttura.resolve()) {
            return;
        }
        Map<BlockPos, BlockState> gas = new HashMap<>();
        for (BlockPos pos : struttura.getToDestroy()) {
            BlockState stato = level.getBlockState(pos);
            if (stato.getBlock() instanceof BloccoGas) {
                gas.put(pos.immutable(), stato);
            }
        }
        if (!gas.isEmpty()) {
            SPOSTATI.put(level, gas);
        }
    }

    @SubscribeEvent
    public static void dopo(PistonEvent.Post evento) {
        if (!(evento.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Map<BlockPos, BlockState> gas = SPOSTATI.remove(level);
        if (gas == null) {
            return;
        }
        gas.forEach((pos, stato) -> {
            if (!(level.getBlockState(pos).getBlock() instanceof BloccoGas)) {
                Rilascio.aFineTick(level, pos, ((BloccoGas) stato.getBlock()).tipo,
                        stato.getValue(BloccoGas.CONCENTRAZIONE));
            }
        });
    }
}
