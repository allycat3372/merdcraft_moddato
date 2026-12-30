package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.gas.TipoGas;

/**
 * Qualcosa da cui si può prendere o in cui si può mettere gas: un serbatoio, una
 * rete di tubi, una cella d'aria. Con {@code prova} vero si calcola soltanto.
 */
public interface NodoGas {
    /** Gas che si può prelevare, oppure null. */
    TipoGas gas();

    /** Restituisce le unità accettate. */
    int inserisci(TipoGas tipo, int quantita, boolean prova);

    /** Restituisce le unità prelevate. */
    int estrai(TipoGas tipo, int quantita, boolean prova);

    /** Vero se rifiuta questo gas solo perché un serbatoio o un forno non ha più posto. */
    default boolean pieno(TipoGas tipo) {
        return false;
    }
}
