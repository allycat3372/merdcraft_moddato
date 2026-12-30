package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Raccoglie il gas che può raggiungerlo (non attraverso i muri) entro 2 blocchi e lo mette nei tubi. */
public class AspiratoreEntity extends MacchinaEntity {
    public static final int RAGGIO = 2;
    private static final Direction[] LATI = Direction.values();

    private final Rete.Memoria[] uscite = new Rete.Memoria[LATI.length];
    private TipoGas filtro;

    public AspiratoreEntity(BlockPos pos, BlockState stato) {
        super(Registri.ASPIRATORE_ENTITY.get(), pos, stato);
        for (int i = 0; i < uscite.length; i++) {
            uscite[i] = new Rete.Memoria();
        }
    }

    public TipoGas filtro() {
        return filtro;
    }

    public void filtro(TipoGas nuovo) {
        filtro = nuovo;
        setChanged();
    }

    @Override
    protected Esito lavora(ServerLevel level, BlockState stato, int unita) {
        List<CellaAria> celle = celleConGas(level);
        if (celle.isEmpty()) {
            return Esito.NIENTE;
        }
        List<NodoGas> nodi = new ArrayList<>(2);
        for (int i = 0; i < LATI.length; i++) {
            NodoGas nodo = uscite[i].trova(level, worldPosition.relative(LATI[i]));
            if (nodo != null && !nodi.contains(nodo)) {
                nodi.add(nodo);
            }
        }
        int resto = unita;
        for (CellaAria cella : celle) {
            TipoGas tipo = cella.gas();
            for (int i = 0; tipo != null && resto > 0 && i < nodi.size(); i++) {
                resto -= sposta(cella, nodi.get(i), tipo, resto);
            }
            if (resto == 0) {
                break;
            }
        }
        if (resto < unita) {
            return Esito.SPOSTATO;
        }
        boolean pieno = celle.stream().map(CellaAria::gas)
                .anyMatch(tipo -> tipo != null && nodi.stream().anyMatch(nodo -> nodo.pieno(tipo)));
        return pieno ? Esito.PIENO : Esito.BLOCCATO;
    }

    private List<CellaAria> celleConGas(ServerLevel level) {
        List<CellaAria> trovate = new ArrayList<>();
        ArrayDeque<BlockPos> daVedere = new ArrayDeque<>();
        Set<BlockPos> visti = new HashSet<>();
        daVedere.add(worldPosition);
        visti.add(worldPosition);
        while (!daVedere.isEmpty()) {
            BlockPos pos = daVedere.poll();
            for (Direction lato : LATI) {
                BlockPos p = pos.relative(lato);
                if (Math.abs(p.getX() - worldPosition.getX()) > RAGGIO
                        || Math.abs(p.getY() - worldPosition.getY()) > RAGGIO
                        || Math.abs(p.getZ() - worldPosition.getZ()) > RAGGIO
                        || !visti.add(p) || !level.isLoaded(p)) {
                    continue;
                }
                BlockState stato = level.getBlockState(p);
                if (stato.getBlock() instanceof BloccoGas gas) {
                    if (gas.tipo.imbottigliabile() && (filtro == null || filtro == gas.tipo)) {
                        trovate.add(new CellaAria(level, p));
                    }
                } else if (!stato.isAir()) {
                    continue;
                }
                daVedere.add(p);
            }
        }
        return trovate;
    }

    @Override
    protected void saveAdditional(CompoundTag dati) {
        super.saveAdditional(dati);
        if (filtro != null) {
            dati.putString("filtro", filtro.id);
        }
    }

    @Override
    public void load(CompoundTag dati) {
        super.load(dati);
        filtro = TipoGas.daId(dati.getString("filtro"));
    }
}
