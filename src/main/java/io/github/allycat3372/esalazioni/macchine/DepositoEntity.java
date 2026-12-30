package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Blocco che contiene un solo gas per volta: tubo, serbatoio, forno. */
public abstract class DepositoEntity extends BlockEntity implements NodoGas {
    private final int capienza;
    private TipoGas tipo;
    private int quantita;

    protected DepositoEntity(BlockEntityType<?> genere, BlockPos pos, BlockState stato, int capienza) {
        super(genere, pos, stato);
        this.capienza = capienza;
    }

    @Override
    public TipoGas gas() {
        return tipo;
    }

    public int quantita() {
        return quantita;
    }

    public int capienza() {
        return capienza;
    }

    protected boolean accetta(TipoGas nuovo) {
        return tipo == null || tipo == nuovo;
    }

    @Override
    public boolean pieno(TipoGas nuovo) {
        return quantita == capienza && accetta(nuovo);
    }

    @Override
    public int inserisci(TipoGas nuovo, int unita, boolean prova) {
        int messe = accetta(nuovo) ? Math.min(unita, capienza - quantita) : 0;
        if (!prova && messe > 0) {
            imposta(nuovo, quantita + messe);
        }
        return messe;
    }

    @Override
    public int estrai(TipoGas richiesto, int unita, boolean prova) {
        int tolte = richiesto != null && richiesto == tipo ? Math.min(unita, quantita) : 0;
        if (!prova && tolte > 0) {
            imposta(tipo, quantita - tolte);
        }
        return tolte;
    }

    protected void imposta(TipoGas nuovo, int unita) {
        quantita = unita;
        tipo = unita == 0 ? null : nuovo;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag dati) {
        super.saveAdditional(dati);
        if (quantita > 0) {
            dati.putString("gas", tipo.id);
            dati.putInt("quantita", quantita);
        }
    }

    @Override
    public void load(CompoundTag dati) {
        super.load(dati);
        tipo = TipoGas.daId(dati.getString("gas"));
        quantita = tipo == null ? 0 : Math.max(0, Math.min(capienza, dati.getInt("quantita")));
        if (quantita == 0) {
            tipo = null;
        }
    }

    // Quando un pezzo compare o sparisce (anche con il suo chunk) le reti si ricalcolano.

    @Override
    public void onLoad() {
        super.onLoad();
        Rete.cambiata(level);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        Rete.cambiata(level);
    }
}
