package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

/** Righe mostrate sopra la barra rapida o nei suggerimenti. */
public final class Messaggi {
    private Messaggi() {
    }

    public static MutableComponent contenuto(TipoGas tipo, int quantita, int capienza) {
        return tipo == null || quantita == 0 ? Component.translatable("messaggio.esalazioni.vuoto")
                : Component.translatable("messaggio.esalazioni.contenuto", MotoGas.blocco(tipo).getName(),
                        quantita, capienza);
    }

    static void contenuto(Player giocatore, DepositoEntity deposito) {
        mostra(giocatore, contenuto(deposito.gas(), deposito.quantita(), deposito.capienza()));
    }

    static void mostra(Player giocatore, Component testo) {
        giocatore.displayClientMessage(testo, true);
    }
}
