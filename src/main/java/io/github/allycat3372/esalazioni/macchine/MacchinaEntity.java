package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Pompa e aspiratore: ogni mezzo secondo spostano gas senza trattenerne. */
public abstract class MacchinaEntity extends BlockEntity {
    public static final int CICLO = 10;
    /** Cicli a vuoto prima di mostrarsi ferma: evita che la spia lampeggi. */
    private static final int PAZIENZA = 4;

    /** Esito di un ciclo: gas spostato, niente da spostare, destinazione piena, uscita bloccata. */
    protected enum Esito { SPOSTATO, NIENTE, PIENO, BLOCCATO }

    private int aVuoto;
    /** Ultimo ciclo fermo solo per mancanza di posto: cambia il messaggio, non la spia. */
    private boolean piena;

    protected MacchinaEntity(BlockEntityType<?> genere, BlockPos pos, BlockState stato) {
        super(genere, pos, stato);
    }

    static void tick(ServerLevel level, BlockPos pos, BlockState stato, MacchinaEntity macchina) {
        // Ogni macchina ha il suo turno, così non lavorano tutte nello stesso tick.
        if ((level.getGameTime() + (pos.asLong() * 31 >>> 7 & 1023)) % CICLO != 0) {
            return;
        }
        if (level.hasNeighborSignal(pos)) {
            macchina.mostra(stato, BloccoMacchina.Spia.FERMA);
            macchina.fineCiclo(level, Esito.NIENTE);
            return;
        }
        Esito esito = macchina.lavora(level, stato, Config.UNITA_PER_CICLO.get());
        macchina.piena = esito == Esito.PIENO;
        if (esito == Esito.NIENTE) {
            if (++macchina.aVuoto >= PAZIENZA) {
                macchina.mostra(stato, BloccoMacchina.Spia.FERMA);
            }
        } else {
            macchina.aVuoto = 0;
            macchina.mostra(stato, esito == Esito.SPOSTATO ? BloccoMacchina.Spia.ATTIVA
                    : BloccoMacchina.Spia.OSTRUITA);
        }
        macchina.fineCiclo(level, esito);
    }

    boolean piena() {
        return piena;
    }

    private void mostra(BlockState stato, BloccoMacchina.Spia spia) {
        if (stato.getValue(BloccoMacchina.SPIA) != spia) {
            level.setBlock(worldPosition, stato.setValue(BloccoMacchina.SPIA, spia), Block.UPDATE_CLIENTS);
        }
    }

    protected abstract Esito lavora(ServerLevel level, BlockState stato, int unita);

    protected void fineCiclo(ServerLevel level, Esito esito) {
    }

    /** Passa gas da un nodo all'altro. La quantità totale non cambia mai. */
    static int sposta(NodoGas da, NodoGas a, TipoGas tipo, int unita) {
        int possibili = Math.min(da.estrai(tipo, unita, true), a.inserisci(tipo, unita, true));
        if (possibili == 0) {
            return 0;
        }
        int prese = da.estrai(tipo, possibili, false);
        int messe = a.inserisci(tipo, prese, false);
        if (messe < prese) {
            da.inserisci(tipo, prese - messe, false); // torna dov'era: il posto si è appena liberato
        }
        return messe;
    }
}
