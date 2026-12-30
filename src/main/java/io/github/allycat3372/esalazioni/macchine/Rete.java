package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.TipoGas;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Un gruppo di tubi collegati con i depositi che toccano. I tubi non lavorano da
 * soli: sono le macchine a usare la rete, che resta valida finché nessun pezzo
 * viene aggiunto o tolto nella dimensione.
 */
public final class Rete implements NodoGas {
    /** Oltre questo numero di tubi la rete viene troncata. */
    public static final int TUBI_MASSIMI = 512;
    private static final Direction[] LATI = Direction.values();
    private static final Map<Level, int[]> VERSIONI = new WeakHashMap<>();

    private final List<TuboEntity> tubi = new ArrayList<>();
    private final List<DepositoEntity> depositi = new ArrayList<>();

    private Rete() {
    }

    static void cambiata(Level level) {
        if (level != null && !level.isClientSide) {
            VERSIONI.computeIfAbsent(level, l -> new int[1])[0]++;
        }
    }

    static int versione(Level level) {
        return VERSIONI.computeIfAbsent(level, l -> new int[1])[0];
    }

    /** Calcola la rete a cui appartiene il tubo. Non carica mai chunk. */
    static Rete da(TuboEntity primo) {
        Level level = primo.getLevel();
        Rete rete = new Rete();
        Set<BlockPos> visti = new HashSet<>();
        ArrayDeque<TuboEntity> daVedere = new ArrayDeque<>();
        daVedere.add(primo);
        visti.add(primo.getBlockPos());
        while (!daVedere.isEmpty() && rete.tubi.size() < TUBI_MASSIMI) {
            TuboEntity tubo = daVedere.poll();
            rete.tubi.add(tubo);
            for (Direction lato : LATI) {
                BlockPos vicino = tubo.getBlockPos().relative(lato);
                if (!level.isLoaded(vicino) || !visti.add(vicino)) {
                    continue;
                }
                BlockEntity entita = level.getBlockEntity(vicino);
                if (entita instanceof TuboEntity altro) {
                    daVedere.add(altro);
                } else if (entita instanceof FornoGasEntity forno) {
                    rete.depositi.add(0, forno); // chi consuma viene servito per primo
                } else if (entita instanceof DepositoEntity deposito) {
                    rete.depositi.add(deposito);
                }
            }
        }
        return rete;
    }

    /** Gas che sta nei tubi: finché c'è, la rete non ne accetta altri. */
    private TipoGas neiTubi() {
        for (TuboEntity tubo : tubi) {
            if (tubo.gas() != null) {
                return tubo.gas();
            }
        }
        return null;
    }

    @Override
    public TipoGas gas() {
        TipoGas tipo = neiTubi();
        for (int i = 0; tipo == null && i < depositi.size(); i++) {
            if (!(depositi.get(i) instanceof FornoGasEntity)) {
                tipo = depositi.get(i).gas();
            }
        }
        return tipo;
    }

    /** Piena se lo è una destinazione; un tratto di tubi senza uscita conta invece come bloccato. */
    @Override
    public boolean pieno(TipoGas tipo) {
        TipoGas presente = neiTubi();
        return (presente == null || presente == tipo) && depositi.stream().anyMatch(d -> d.pieno(tipo));
    }

    @Override
    public int inserisci(TipoGas tipo, int quantita, boolean prova) {
        if (!prova) {
            svuotaTubi();
        }
        TipoGas presente = neiTubi();
        if (presente != null && presente != tipo) {
            return 0;
        }
        int resto = quantita;
        for (int i = 0; resto > 0 && i < depositi.size(); i++) {
            resto -= depositi.get(i).inserisci(tipo, resto, prova);
        }
        for (int i = 0; resto > 0 && i < tubi.size(); i++) {
            resto -= tubi.get(i).inserisci(tipo, resto, prova);
        }
        return quantita - resto;
    }

    /** Il gas rimasto nei tubi raggiunge i depositi che ora hanno posto. */
    void svuotaTubi() {
        if (depositi.isEmpty()) {
            return;
        }
        for (TuboEntity tubo : tubi) {
            for (int i = 0; tubo.gas() != null && i < depositi.size(); i++) {
                TipoGas tipo = tubo.gas();
                int messe = depositi.get(i).inserisci(tipo, tubo.quantita(), false);
                tubo.estrai(tipo, messe, false);
            }
        }
    }

    @Override
    public int estrai(TipoGas tipo, int quantita, boolean prova) {
        int resto = quantita;
        for (int i = 0; resto > 0 && i < tubi.size(); i++) {
            resto -= tubi.get(i).estrai(tipo, resto, prova);
        }
        for (int i = 0; resto > 0 && i < depositi.size(); i++) {
            if (!(depositi.get(i) instanceof FornoGasEntity)) {
                resto -= depositi.get(i).estrai(tipo, resto, prova);
            }
        }
        return quantita - resto;
    }

    /** Ultima rete vista attraverso una faccia di una macchina. */
    static final class Memoria {
        private Rete rete;
        private int versione;
        private boolean valida;

        /** Il nodo nella posizione data: tubi, deposito oppure null. */
        NodoGas trova(Level level, BlockPos pos) {
            if (!level.isLoaded(pos)) {
                return null;
            }
            BlockEntity entita = level.getBlockEntity(pos);
            if (!(entita instanceof TuboEntity tubo)) {
                valida = false;
                return entita instanceof DepositoEntity deposito ? deposito : null;
            }
            int attuale = versione(level);
            if (!valida || versione != attuale) {
                rete = da(tubo);
                versione = attuale;
                valida = true;
            }
            return rete;
        }
    }
}
