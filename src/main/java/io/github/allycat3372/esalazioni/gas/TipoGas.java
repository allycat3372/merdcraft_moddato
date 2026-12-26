package io.github.allycat3372.esalazioni.gas;

import net.minecraft.core.Direction;

/**
 * Tutti i gas della mod. Per aggiungerne uno basta una riga qui, più i file di
 * dati prodotti da strumenti/genera_risorse.py.
 */
public enum TipoGas {
    //               id                 colore    peso passo fuoco                     forza aria  offusca rallenta avvelena dissipa contatto
    GRISU(           "grisu",           0x9DBB8A,  -1,  8, Infiammabilita.INFIAMMABILE, 0,    0.5F, false, false, false, 0, Contatto.NESSUNO),
    GAS_ROGGIO(      "gas_roggio",      0xA8432F,   1,  8, Infiammabilita.ESPLOSIVO,    1,    2.0F, true,  false, false, 0, Contatto.NESSUNO),
    FUMO(            "fumo",            0x55565C,  -2,  4, Infiammabilita.NESSUNA,      0,    1.0F, true,  false, false, 4, Contatto.NESSUNO),
    GAS_ARDENTE(     "gas_ardente",     0xFF9A3C,  -3,  4, Infiammabilita.FIAMMA,       0,    0.0F, false, false, false, 1, Contatto.FUOCO),
    POLVERE_CARBONE( "polvere_carbone", 0x2E2A28,   0,  6, Infiammabilita.ESPLOSIVO,    1.5F, 1.0F, false, false, false, 2, Contatto.NESSUNO),
    MOFETA(          "mofeta",          0x35323F,   3,  8, Infiammabilita.NESSUNA,      0,    4.0F, false, true,  false, 0, Contatto.NESSUNO),
    VAPORE(          "vapore",          0xE6EEF2,  -4,  4, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 3, Contatto.USTIONE),
    FUMI_NITROSI(    "fumi_nitrosi",    0xB5722A,   2,  8, Infiammabilita.NESSUNA,      0,    0.0F, false, false, true,  0, Contatto.NESSUNO),
    VAPORE_ACIDO(    "vapore_acido",    0xC4D644,  -5,  4, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 4, Contatto.ACIDO),
    OSCURIA(         "oscuria",         0x1A1226,   5, 10, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 40, Contatto.OSCURITA),
    NUBE_ELETTRICA(  "nube_elettrica",  0x7C8CE8,   0,  8, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 0, Contatto.NESSUNO),
    NEBBIA_CORROSIVA("nebbia_corrosiva",0x7FA63A,   4,  8, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 0, Contatto.CORROSIONE),
    GAS_SOLARE(      "gas_solare",      0xFFE27A,  -1,  8, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 0, Contatto.NESSUNO),
    NEBBIA_ERRANTE(  "nebbia_errante",  0xB07AD8,   0,  8, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 0, Contatto.NESSUNO),
    ELIO(            "elio",            0xF4D9E6,  -6,  4, Infiammabilita.NESSUNA,      0,    0.0F, false, false, false, 0, Contatto.LEGGEREZZA);

    /** Che cosa fa il gas a chi lo tocca, anche senza respirarlo. */
    public enum Contatto { NESSUNO, FUOCO, USTIONE, ACIDO, OSCURITA, CORROSIONE, LEGGEREZZA }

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
    /** Forza dell'esplosione rispetto a quella configurata. */
    public final float forza;
    /** Aria consumata a ogni tick da chi respira il gas (300 = barra piena); 0 = non soffoca. */
    public final float ariaPerTick;
    public final boolean offusca;
    public final boolean rallenta;
    public final boolean avvelena;
    /** 0 = resta per sempre; altrimenti a ogni passo ha una probabilità su N di perdere un'unità. */
    public final int dissipazione;
    public final Contatto contatto;

    TipoGas(String id, int colore, int peso, int passo, Infiammabilita fuoco, float forza,
            float ariaPerTick, boolean offusca, boolean rallenta, boolean avvelena, int dissipazione,
            Contatto contatto) {
        this.id = id;
        this.colore = colore;
        this.peso = peso;
        this.passo = passo;
        this.fuoco = fuoco;
        this.forza = forza;
        this.ariaPerTick = ariaPerTick;
        this.offusca = offusca;
        this.rallenta = rallenta;
        this.avvelena = avvelena;
        this.dissipazione = dissipazione;
        this.contatto = contatto;
    }

    /** Vero per i gas che ogni tanto agiscono anche da fermi (vedi {@link Poteri}). */
    public boolean agisceDaFermo() {
        return this == NUBE_ELETTRICA || this == NEBBIA_CORROSIVA || this == GAS_SOLARE;
    }

    /** Direzione verticale in cui il gas tende ad andare, oppure null se galleggia. */
    public Direction verso() {
        return peso < 0 ? Direction.UP : peso > 0 ? Direction.DOWN : null;
    }

    public boolean siDissipa() {
        return dissipazione > 0;
    }

    /** Il tipo con questo id, oppure null. */
    public static TipoGas daId(String id) {
        for (TipoGas tipo : values()) {
            if (tipo.id.equals(id)) {
                return tipo;
            }
        }
        return null;
    }

    /** Il gas in fiamme non si può imbottigliare. */
    public boolean imbottigliabile() {
        return fuoco != Infiammabilita.FIAMMA;
    }
}
