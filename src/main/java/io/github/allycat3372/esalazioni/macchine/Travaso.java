package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.oggetti.Ampolla;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/** Ampolle e bottiglie usate su un deposito. */
final class Travaso {
    private Travaso() {
    }

    /** PASS se l'oggetto in mano non c'entra. */
    static InteractionResult usa(Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 DepositoEntity deposito, boolean siPreleva) {
        ItemStack pila = giocatore.getItemInHand(mano);
        if (pila.getItem() instanceof Ampolla ampolla) {
            if (!level.isClientSide) {
                if (deposito.inserisci(ampolla.tipo, Ampolla.CONTENUTO, true) == Ampolla.CONTENUTO) {
                    deposito.inserisci(ampolla.tipo, Ampolla.CONTENUTO, false);
                    scambia(level, pos, giocatore, mano, new ItemStack(Items.GLASS_BOTTLE), false);
                }
                Messaggi.contenuto(giocatore, deposito);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (siPreleva && pila.is(Items.GLASS_BOTTLE)) {
            if (!level.isClientSide) {
                TipoGas tipo = deposito.gas();
                if (tipo != null && deposito.estrai(tipo, Ampolla.CONTENUTO, true) == Ampolla.CONTENUTO) {
                    deposito.estrai(tipo, Ampolla.CONTENUTO, false);
                    scambia(level, pos, giocatore, mano, new ItemStack(Registri.AMPOLLE.get(tipo).get()), true);
                }
                Messaggi.contenuto(giocatore, deposito);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return InteractionResult.PASS;
    }

    static void scambia(Level level, BlockPos pos, Player giocatore, InteractionHand mano, ItemStack nuovo,
                        boolean riempita) {
        giocatore.setItemInHand(mano,
                ItemUtils.createFilledResult(giocatore.getItemInHand(mano), giocatore, nuovo));
        level.playSound(null, pos, riempita ? SoundEvents.BOTTLE_FILL : SoundEvents.BOTTLE_EMPTY,
                SoundSource.BLOCKS, 1.0F, 1.0F);
    }
}
