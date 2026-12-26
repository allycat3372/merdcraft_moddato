package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.oggetti.Ampolla;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class BloccoAspiratore extends BloccoMacchina {
    public BloccoAspiratore(Properties proprieta) {
        super(proprieta);
    }

    @Override
    public boolean siCollega(BlockState stato, Direction lato) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState stato) {
        return new AspiratoreEntity(pos, stato);
    }

    /** Un'ampolla imposta il filtro (senza consumarsi); accovacciati a mani vuote lo si toglie. */
    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 BlockHitResult colpo) {
        ItemStack pila = giocatore.getItemInHand(mano);
        if (pila.getItem() instanceof BlockItem) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof AspiratoreEntity aspiratore) {
            if (pila.getItem() instanceof Ampolla ampolla) {
                aspiratore.filtro(ampolla.tipo);
            } else if (pila.isEmpty() && giocatore.isShiftKeyDown()) {
                aspiratore.filtro(null);
            }
            Component filtro = aspiratore.filtro() == null
                    ? Component.translatable("messaggio.esalazioni.filtro.tutti")
                    : MotoGas.blocco(aspiratore.filtro()).getName();
            Messaggi.mostra(giocatore, Component.translatable("messaggio.esalazioni.aspiratore",
                    descrizione(level, pos, stato), filtro));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
