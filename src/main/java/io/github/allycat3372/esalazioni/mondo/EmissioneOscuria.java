package io.github.allycat3372.esalazioni.mondo;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.Reazioni;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * L'oscuria trasuda dalla bedrock scoperta. Una volta al secondo si provano
 * poche colonne a caso intorno a ogni giocatore che si trova in profondità.
 */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class EmissioneOscuria {
    /** L'oscuria nasce solo sotto questa altezza. */
    public static final int Y_MASSIMA = -50;
    private static final int COLONNE = 12;
    private static final int RAGGIO = 24;
    private static final int QUANTITA = 4;

    private EmissioneOscuria() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent evento) {
        if (evento.phase != TickEvent.Phase.END || !(evento.level instanceof ServerLevel level)
                || level.getGameTime() % 20 != 0 || level.getMinBuildHeight() >= Y_MASSIMA
                || !Config.OSCURIA_DA_BEDROCK.get()) {
            return;
        }
        RandomSource caso = level.getRandom();
        for (ServerPlayer giocatore : level.players()) {
            if (giocatore.isSpectator() || giocatore.getY() > Y_MASSIMA + RAGGIO) {
                continue;
            }
            for (int i = 0; i < COLONNE; i++) {
                trasuda(level, giocatore.getBlockX() + caso.nextIntBetweenInclusive(-RAGGIO, RAGGIO),
                        giocatore.getBlockZ() + caso.nextIntBetweenInclusive(-RAGGIO, RAGGIO));
            }
        }
    }

    /** Cerca nella colonna la bedrock più alta con aria buia sopra e ci mette un po' di oscuria. */
    public static boolean trasuda(ServerLevel level, int x, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, Y_MASSIMA - 1, z);
        if (!level.isLoaded(p)) {
            return false;
        }
        boolean aria = false;
        for (; p.getY() >= level.getMinBuildHeight(); p.setY(p.getY() - 1)) {
            var stato = level.getBlockState(p);
            if (aria && stato.is(Blocks.BEDROCK)) {
                BlockPos sopra = p.above();
                if (level.getMaxLocalRawBrightness(sopra) > Reazioni.LUCE_CHE_DISSOLVE) {
                    return false;
                }
                MotoGas.scrivi(level, sopra, MotoGas.blocco(TipoGas.OSCURIA), QUANTITA);
                return true;
            }
            aria = stato.isAir();
        }
        return false;
    }
}
