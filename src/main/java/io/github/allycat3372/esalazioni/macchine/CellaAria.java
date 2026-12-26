package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Una cella del mondo, con o senza gas, vista come nodo. */
record CellaAria(Level level, BlockPos pos) implements NodoGas {
    @Override
    public TipoGas gas() {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof BloccoGas gas
                && gas.tipo.imbottigliabile() ? gas.tipo : null;
    }

    @Override
    public int inserisci(TipoGas tipo, int quantita, boolean prova) {
        if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos)) {
            return 0;
        }
        BloccoGas gas = MotoGas.blocco(tipo);
        int posto = MotoGas.posto(gas, level.getBlockState(pos));
        int messe = Math.min(posto, quantita);
        if (!prova && messe > 0) {
            MotoGas.scrivi(level, pos, gas, BloccoGas.MASSIMO - posto + messe);
        }
        return messe;
    }

    @Override
    public int estrai(TipoGas tipo, int quantita, boolean prova) {
        if (tipo == null || gas() != tipo) {
            return 0;
        }
        BlockState stato = level.getBlockState(pos);
        int presenti = stato.getValue(BloccoGas.CONCENTRAZIONE);
        int tolte = Math.min(presenti, quantita);
        if (!prova && tolte > 0) {
            MotoGas.scrivi(level, pos, MotoGas.blocco(tipo), presenti - tolte);
        }
        return tolte;
    }
}
