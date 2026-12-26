package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.Rilascio;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.oggetti.Ampolla;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Luce sicura: non accende il gas intorno. Un'ampolla di grisù dura 10 minuti. */
public class LanternaGas extends LanternBlock {
    public static final IntegerProperty CARICA = IntegerProperty.create("carica", 0, Ampolla.CONTENUTO);
    /** Tick di luce per ogni unità di grisù. */
    public static final int TICK_PER_UNITA = 12000 / Ampolla.CONTENUTO;

    public LanternaGas(Properties proprieta) {
        super(proprieta.lightLevel(s -> s.getValue(CARICA) > 0 ? 15 : 0));
        registerDefaultState(defaultBlockState().setValue(CARICA, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CARICA);
    }

    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 BlockHitResult colpo) {
        ItemStack pila = giocatore.getItemInHand(mano);
        if (pila.getItem() instanceof BlockItem) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            int carica = stato.getValue(CARICA);
            if (carica == 0 && pila.getItem() instanceof Ampolla ampolla && ampolla.tipo == TipoGas.GRISU) {
                carica = Ampolla.CONTENUTO;
                level.setBlock(pos, stato.setValue(CARICA, carica), Block.UPDATE_ALL);
                level.scheduleTick(pos, this, TICK_PER_UNITA);
                Travaso.scambia(level, pos, giocatore, mano, new ItemStack(Items.GLASS_BOTTLE), false);
            }
            Messaggi.mostra(giocatore, carica == 0
                    ? Component.translatable("messaggio.esalazioni.lanterna.vuota")
                    : Messaggi.contenuto(TipoGas.GRISU, carica, Ampolla.CONTENUTO));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void tick(BlockState stato, ServerLevel level, BlockPos pos, RandomSource caso) {
        int carica = stato.getValue(CARICA);
        if (carica > 0) {
            level.setBlock(pos, stato.setValue(CARICA, carica - 1), Block.UPDATE_ALL);
            if (carica > 1) {
                level.scheduleTick(pos, this, TICK_PER_UNITA);
            }
        }
    }

    /** Rotta, libera il grisù che le resta. */
    @Override
    public void onRemove(BlockState stato, Level level, BlockPos pos, BlockState nuovo, boolean mosso) {
        if (!nuovo.is(this) && level instanceof ServerLevel server) {
            Rilascio.aFineTick(server, pos, TipoGas.GRISU, stato.getValue(CARICA));
        }
        super.onRemove(stato, level, pos, nuovo, mosso);
    }
}
