package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.Combustione;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Prende gas da dietro e lo spinge davanti: tubi, depositi o aria. */
public class PompaEntity extends MacchinaEntity {
    private static final int CICLI_PRIMA_DI_SCOPPIARE = 60; // 30 secondi

    private final Rete.Memoria dietro = new Rete.Memoria();
    private final Rete.Memoria davanti = new Rete.Memoria();
    private int cicliOstruita;

    public PompaEntity(BlockPos pos, BlockState stato) {
        super(Registri.POMPA_ENTITY.get(), pos, stato);
    }

    @Override
    protected Esito lavora(ServerLevel level, BlockState stato, int unita) {
        Direction verso = stato.getValue(BloccoPompa.FACING);
        NodoGas sorgente = nodo(level, dietro, worldPosition.relative(verso.getOpposite()));
        TipoGas tipo = sorgente.gas();
        if (tipo == null) {
            return Esito.NIENTE;
        }
        NodoGas uscita = nodo(level, davanti, worldPosition.relative(verso));
        if (sposta(sorgente, uscita, tipo, unita) > 0) {
            return Esito.SPOSTATO;
        }
        return uscita.pieno(tipo) ? Esito.PIENO : Esito.BLOCCATO;
    }

    private static NodoGas nodo(ServerLevel level, Rete.Memoria memoria, BlockPos pos) {
        NodoGas trovato = memoria.trova(level, pos);
        return trovato != null ? trovato : new CellaAria(level, pos);
    }

    @Override
    protected void fineCiclo(ServerLevel level, Esito esito) {
        cicliOstruita = esito == Esito.BLOCCATO || esito == Esito.PIENO ? cicliOstruita + 1 : 0;
        if (cicliOstruita >= CICLI_PRIMA_DI_SCOPPIARE && Config.SOVRAPRESSIONE.get()) {
            level.removeBlock(worldPosition, false);
            Combustione.scoppio(level, worldPosition, 2.0F);
        }
    }
}
