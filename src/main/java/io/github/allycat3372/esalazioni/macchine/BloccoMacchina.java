package io.github.allycat3372.esalazioni.macchine;

import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/** Parte comune di pompa e aspiratore: la spia che dice se la macchina lavora. */
public abstract class BloccoMacchina extends Block implements EntityBlock, BloccoTubo.Collegabile {
    public static final EnumProperty<Spia> SPIA = EnumProperty.create("spia", Spia.class);

    public enum Spia implements StringRepresentable {
        FERMA, ATTIVA, OSTRUITA;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    protected BloccoMacchina(Properties proprieta) {
        super(proprieta);
        registerDefaultState(stateDefinition.any().setValue(SPIA, Spia.FERMA));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SPIA);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState stato,
                                                                  BlockEntityType<T> genere) {
        return level.isClientSide ? null : (l, pos, s, entita) ->
                MacchinaEntity.tick((ServerLevel) l, pos, s, (MacchinaEntity) entita);
    }

    public static Component descrizione(Level level, BlockPos pos, BlockState stato) {
        String chiave = level.hasNeighborSignal(pos) ? "spenta" : stato.getValue(SPIA).getSerializedName();
        if (chiave.equals("ostruita") && level.getBlockEntity(pos) instanceof MacchinaEntity m && m.piena()) {
            chiave = "piena";
        }
        return Component.translatable("messaggio.esalazioni.macchina." + chiave);
    }
}
