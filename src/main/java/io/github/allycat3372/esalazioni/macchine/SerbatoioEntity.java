package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class SerbatoioEntity extends DepositoEntity {
    public static final int CAPIENZA = 64;

    public SerbatoioEntity(BlockPos pos, BlockState stato) {
        super(Registri.SERBATOIO_ENTITY.get(), pos, stato, CAPIENZA);
    }

    @Override
    protected void imposta(TipoGas nuovo, int unita) {
        TipoGas prima = gas();
        super.imposta(nuovo, unita);
        aggiornaAspetto(prima != gas());
    }

    /** Il livello visibile sta nello stato del blocco; ai client si manda altro solo se cambia il gas. */
    void aggiornaAspetto(boolean gasCambiato) {
        if (level == null || level.isClientSide) {
            return;
        }
        int livello = (quantita() * BloccoSerbatoio.LIVELLO_MASSIMO + CAPIENZA - 1) / CAPIENZA;
        BlockState stato = getBlockState();
        if (stato.getValue(BloccoSerbatoio.LIVELLO) != livello) {
            level.setBlock(worldPosition, stato.setValue(BloccoSerbatoio.LIVELLO, livello), Block.UPDATE_CLIENTS);
        }
        if (gasCambiato) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void onDataPacket(Connection rete, ClientboundBlockEntityDataPacket pacchetto) {
        load(pacchetto.getTag() == null ? new CompoundTag() : pacchetto.getTag());
        if (level != null) { // ridisegna con il colore del nuovo gas
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }
}
