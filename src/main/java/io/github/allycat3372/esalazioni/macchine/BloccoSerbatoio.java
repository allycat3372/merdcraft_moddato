package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.TipoGas;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** 64 unità di un solo gas; rotto conserva il contenuto. */
public class BloccoSerbatoio extends Block implements EntityBlock, BloccoTubo.Collegabile {
    public static final int LIVELLO_MASSIMO = 8;
    public static final IntegerProperty LIVELLO = IntegerProperty.create("livello", 0, LIVELLO_MASSIMO);

    public BloccoSerbatoio(Properties proprieta) {
        super(proprieta);
        registerDefaultState(stateDefinition.any().setValue(LIVELLO, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIVELLO);
    }

    @Override
    public boolean siCollega(BlockState stato, Direction lato) {
        return true;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState stato) {
        return new SerbatoioEntity(pos, stato);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState stato, LivingEntity chi, ItemStack pila) {
        if (level.getBlockEntity(pos) instanceof SerbatoioEntity serbatoio) {
            serbatoio.aggiornaAspetto(true);
        }
    }

    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 BlockHitResult colpo) {
        if (!(level.getBlockEntity(pos) instanceof SerbatoioEntity serbatoio)) {
            return InteractionResult.PASS;
        }
        InteractionResult esito = Travaso.usa(level, pos, giocatore, mano, serbatoio, true);
        if (esito != InteractionResult.PASS) {
            return esito;
        }
        if (giocatore.getItemInHand(mano).getItem() instanceof BlockItem) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Messaggi.contenuto(giocatore, serbatoio);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState stato) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState stato, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof SerbatoioEntity s
                ? (s.quantita() * 15 + SerbatoioEntity.CAPIENZA - 1) / SerbatoioEntity.CAPIENZA : 0;
    }

    @Override
    public void appendHoverText(ItemStack pila, BlockGetter level, List<Component> righe, TooltipFlag modo) {
        CompoundTag dati = BlockItem.getBlockEntityData(pila);
        TipoGas tipo = dati == null ? null : TipoGas.daId(dati.getString("gas"));
        righe.add(Messaggi.contenuto(tipo, dati == null ? 0 : dati.getInt("quantita"), SerbatoioEntity.CAPIENZA)
                .withStyle(ChatFormatting.GRAY));
    }
}
