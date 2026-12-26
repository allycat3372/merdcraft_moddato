package io.github.allycat3372.esalazioni.gas;

import net.minecraft.core.Direction;

/**
 * Tutti i gas della mod. Per aggiungerne uno basta una riga qui, più i file di
 * dati prodotti da strumenti/genera_risorse.py.
 */
public enum TipoGas {
    //           id             colore    peso  passo  fuoco                        aria  offusca rallenta dissipa
    GRISU(       "grisu",       0x9DBB8A,  -1,   8,   Infiammabilita.INFIAMMABILE, 0.5F, false,  false,   false),
    GAS_ROGGIO(  "gas_roggio",  0xA8432F,   1,   8,   Infiammabilita.ESPLOSIVO,    2.0F, true,   false,   false),
    FUMO(        "fumo",        0x55565C,  -2,   4,   Infiammabilita.NESSUNA,      1.0F, true,   false,   true),
    GAS_ARDENTE( "gas_ardente", 0xFF9A3C,  -3,   4,   Infiammabilita.FIAMMA,       0.0F, false,  false,   true);

    public enum Infiammabilita {
        NESSUNA, INFIAMMABILE, ESPLOSIVO,
        /** Il gas è già in fiamme. */
        FIAMMA;

        public boolean siAccende() {
            return this == INFIAMMABILE || this == ESPLOSIVO;
        }
    }

    public final String id;
    /** Colore RGB del blocco, dell'ampolla e del velo sullo schermo. */
    public final int colore;
    /** Negativo: sale. Positivo: scende. Zero: galleggia. Due gas si scambiano di posto in base al peso. */
    public final int peso;
    /** Tick fra un movimento e il successivo. */
    public final int passo;
    public final Infiammabilita fuoco;
    /** Aria consumata a ogni tick da chi respira il gas (300 = barra piena); 0 = non soffoca. */
    public final float ariaPerTick;
    public final boolean offusca;
    public final boolean rallenta;
    /** Vero se si consuma anche da fermo e al chiuso. */
    public final boolean siDissipa;

    TipoGas(String id, int colore, int peso, int passo, Infiammabilita fuoco, float ariaPerTick,
            boolean offusca, boolean rallenta, boolean siDissipa) {
        this.id = id;
        this.colore = colore;
        this.peso = peso;
        this.passo = passo;
        this.fuoco = fuoco;
        this.ariaPerTick = ariaPerTick;
        this.offusca = offusca;
        this.rallenta = rallenta;
        this.siDissipa = siDissipa;
    }

    /** Direzione verticale in cui il gas tende ad andare, oppure null se galleggia. */
    public Direction verso() {
        return peso < 0 ? Direction.UP : peso > 0 ? Direction.DOWN : null;
    }

    /** Il gas in fiamme non si può imbottigliare. */
    public boolean imbottigliabile() {
        return fuoco != Infiammabilita.FIAMMA;
    }
}
