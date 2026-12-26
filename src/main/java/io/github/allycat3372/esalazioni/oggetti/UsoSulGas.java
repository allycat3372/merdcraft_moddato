package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.Combustione;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Clic destro sul gas con oggetti del gioco base: bottiglia di vetro e accendino. */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class UsoSulGas {
    private UsoSulGas() {
    }

    @SubscribeEvent
    public static void suBlocco(PlayerInteractEvent.RightClickBlock evento) {
        InteractionResult esito = usa(evento);
        if (esito != null) {
            evento.setCanceled(true);
            evento.setCancellationResult(esito);
        }
    }

    @SubscribeEvent
    public static void inAria(PlayerInteractEvent.RightClickItem evento) {
        InteractionResult esito = usa(evento);
        if (esito != null) {
            evento.setCanceled(true);
            evento.setCancellationResult(esito);
        }
    }

    /** Null se l'oggetto non riguarda i gas o non c'è gas adatto davanti. */
    private static InteractionResult usa(PlayerInteractEvent evento) {
        ItemStack pila = evento.getItemStack();
        boolean bottiglia = pila.is(Items.GLASS_BOTTLE);
        if (!bottiglia && !pila.is(Items.FLINT_AND_STEEL)) {
            return null;
        }
        Player giocatore = evento.getEntity();
        Level level = evento.getLevel();
        BlockPos pos = Mira.gasMirato(giocatore, bottiglia ? Ampolla::raccoglibile
                : stato -> stato.getBlock() instanceof BloccoGas gas && gas.tipo.fuoco.siAccende());
        if (pos == null || giocatore.isSpectator() || !giocatore.mayBuild() || !level.mayInteract(giocatore, pos)) {
            return null;
        }
        if (level instanceof ServerLevel server) {
            if (bottiglia) {
                ItemStack piena = Ampolla.raccogli(level, pos);
                level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.PLAYERS, 1.0F, 1.0F);
                giocatore.setItemInHand(evento.getHand(), ItemUtils.createFilledResult(pila, giocatore, piena));
            } else {
                Combustione.accendi(server, pos);
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
                pila.hurtAndBreak(1, giocatore, g -> g.broadcastBreakEvent(evento.getHand()));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
