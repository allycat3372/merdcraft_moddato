package io.github.allycat3372.esalazioni;

import net.minecraftforge.common.ForgeConfigSpec;

/** Opzioni del mondo: file serverconfig/esalazioni-server.toml. */
public final class Config {
    public static final ForgeConfigSpec.DoubleValue SACCHE_GRISU;
    public static final ForgeConfigSpec.DoubleValue SACCHE_GAS_ROGGIO;
    public static final ForgeConfigSpec.DoubleValue SACCHE_MOFETA;
    public static final ForgeConfigSpec.DoubleValue SACCHE_FUMI_NITROSI;
    public static final ForgeConfigSpec.DoubleValue SACCHE_GAS_SOLARE;
    public static final ForgeConfigSpec.DoubleValue SACCHE_ELIO;
    public static final ForgeConfigSpec.DoubleValue SACCHE_NUBE_ELETTRICA;
    public static final ForgeConfigSpec.DoubleValue SACCHE_NEBBIA_CORROSIVA;
    public static final ForgeConfigSpec.DoubleValue SACCHE_NEBBIA_ERRANTE;
    public static final ForgeConfigSpec.BooleanValue OSCURIA_DA_BEDROCK;
    public static final ForgeConfigSpec.BooleanValue CORROSIONE;
    public static final ForgeConfigSpec.BooleanValue RAFFINAZIONE;
    public static final ForgeConfigSpec.DoubleValue MINERALI_ROVINATI;
    public static final ForgeConfigSpec.DoubleValue DANNO_SCARICA;
    public static final ForgeConfigSpec.BooleanValue TELETRASPORTO;
    public static final ForgeConfigSpec.IntValue POLVERE_PER_MINERALE;
    public static final ForgeConfigSpec.BooleanValue VAPORE_DA_LAVA;
    public static final ForgeConfigSpec.BooleanValue VELENO;
    public static final ForgeConfigSpec.BooleanValue DANNI_DA_CONTATTO;
    public static final ForgeConfigSpec.IntValue UNITA_PER_CICLO;
    public static final ForgeConfigSpec.BooleanValue SOVRAPRESSIONE;
    public static final ForgeConfigSpec.DoubleValue POTENZA_ESPLOSIONI;
    public static final ForgeConfigSpec.BooleanValue ESPLOSIONI_DISTRUGGONO;
    public static final ForgeConfigSpec.IntValue ESPLOSIONI_PER_TICK;
    public static final ForgeConfigSpec.IntValue AGGIORNAMENTI_PER_TICK;
    public static final ForgeConfigSpec.IntValue MILLISECONDI_PER_TICK;
    public static final ForgeConfigSpec.BooleanValue SOFFOCAMENTO;
    public static final ForgeConfigSpec.DoubleValue DANNO_SOFFOCAMENTO;
    public static final ForgeConfigSpec.BooleanValue OFFUSCAMENTO;
    public static final ForgeConfigSpec.BooleanValue RALLENTAMENTO;
    public static final ForgeConfigSpec SPEC;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.comment("Sacche di gas sotto terra. Vale solo per le zone del mondo non ancora esplorate.")
                .push("generazione");
        SACCHE_GRISU = b
                .comment("Quante sacche di grisu' per chunk, in media. 0 = nessuna; 0.33 = circa una ogni 3 chunk.")
                .defineInRange("saccheGrisuPerChunk", 0.33, 0.0, 16.0);
        SACCHE_GAS_ROGGIO = b
                .comment("Quante sacche di gas roggio per chunk, in media. 0 = nessuna.")
                .defineInRange("saccheGasRoggioPerChunk", 0.33, 0.0, 16.0);
        SACCHE_MOFETA = b
                .comment("Quante sacche di mofeta per chunk, in media. 0 = nessuna.")
                .defineInRange("saccheMofetaPerChunk", 0.15, 0.0, 16.0);
        SACCHE_FUMI_NITROSI = b
                .comment("Quante sacche di fumi nitrosi per chunk, in media. 0 = nessuna.")
                .defineInRange("saccheFumiNitrosiPerChunk", 0.15, 0.0, 16.0);
        SACCHE_GAS_SOLARE = b
                .comment("Quante sacche di gas solare per chunk, in media. 0 = nessuna.")
                .defineInRange("saccheGasSolarePerChunk", 0.08, 0.0, 16.0);
        SACCHE_ELIO = b
                .comment("Quante sacche di elio per chunk, in media. 0 = nessuna.")
                .defineInRange("saccheElioPerChunk", 0.12, 0.0, 16.0);
        SACCHE_NUBE_ELETTRICA = b
                .comment("Quante sacche di nube elettrica per chunk del Nether, in media. 0 = nessuna.")
                .defineInRange("saccheNubeElettricaPerChunk", 0.25, 0.0, 16.0);
        SACCHE_NEBBIA_CORROSIVA = b
                .comment("Quante sacche di nebbia corrosiva per chunk del Nether, in media. 0 = nessuna.")
                .defineInRange("saccheNebbiaCorrosivaPerChunk", 0.2, 0.0, 16.0);
        SACCHE_NEBBIA_ERRANTE = b
                .comment("Quante sacche di nebbia errante per chunk dell'End, in media. 0 = nessuna.")
                .defineInRange("saccheNebbiaErrantePerChunk", 0.2, 0.0, 16.0);
        OSCURIA_DA_BEDROCK = b
                .comment("L'oscuria esce dalla bedrock scoperta e buia, sotto Y -50, vicino ai giocatori.")
                .define("oscuriaDaBedrock", true);
        b.pop();

        b.comment("Gas che nascono da altri eventi.").push("reazioni");
        POLVERE_PER_MINERALE = b
                .comment("Unita' di polvere di carbone liberate rompendo un minerale di carbone. 0 = nessuna.")
                .defineInRange("polverePerMinerale", 4, 0, 8);
        VAPORE_DA_LAVA = b
                .comment("L'acqua che spegne la lava produce vapore.")
                .define("vaporeDaLava", true);
        CORROSIONE = b
                .comment("La nebbia corrosiva consuma i blocchi teneri (durezza sotto 2) vicino ai giocatori.",
                        "Restano intatti i blocchi con un contenuto e quelli nel tag",
                        "esalazioni:resiste_alla_corrosione. Anche mobGriefing, se disattivata, li protegge.")
                .define("corrosione", true);
        RAFFINAZIONE = b
                .comment("Il gas solare illuminato raffina i minerali che tocca, oppure li rovina.")
                .define("raffinazioneSolare", true);
        MINERALI_ROVINATI = b
                .comment("Probabilita' che il gas solare rovini un minerale invece di raffinarlo.")
                .defineInRange("mineraliRovinati", 0.25, 0.0, 1.0);
        b.pop();

        b.comment("Esplosioni dei gas.").push("esplosioni");
        POTENZA_ESPLOSIONI = b
                .comment("Forza di base. Con 2.0 il gas roggio piu' denso arriva a 2.5 (un creeper vale 3, la TNT 4).",
                        "La polvere di carbone vale una volta e mezza.")
                .defineInRange("potenza", 2.0, 0.0, 10.0);
        ESPLOSIONI_DISTRUGGONO = b
                .comment("Se false, le esplosioni feriscono ma non rompono blocchi.",
                        "Anche la regola di gioco mobGriefing, se disattivata, protegge i blocchi.")
                .define("esplosioniDistruggonoBlocchi", true);
        ESPLOSIONI_PER_TICK = b
                .comment("Quante esplosioni di gas al massimo per tick in ogni dimensione; le altre aspettano.")
                .defineInRange("massimoPerTick", 4, 1, 64);
        b.pop();

        b.comment("Che cosa succede a chi respira un gas.").push("effetti");
        SOFFOCAMENTO = b
                .comment("La barra dell'aria cala e poi si subiscono danni.")
                .define("soffocamento", true);
        DANNO_SOFFOCAMENTO = b
                .comment("Danno al secondo quando l'aria e' finita. 2 = un cuore.")
                .defineInRange("dannoSoffocamento", 2.0, 0.0, 100.0);
        OFFUSCAMENTO = b
                .comment("Alcuni gas tolgono la vista (effetto Cecita').")
                .define("offuscamento", true);
        RALLENTAMENTO = b
                .comment("Alcuni gas rallentano (effetto Lentezza).")
                .define("rallentamento", true);
        VELENO = b
                .comment("Alcuni gas avvelenano.")
                .define("veleno", true);
        DANNI_DA_CONTATTO = b
                .comment("Vapore, vapore acido, nebbia corrosiva e oscuria feriscono chi li tocca.")
                .define("danniDaContatto", true);
        DANNO_SCARICA = b
                .comment("Danno di una scarica della nube elettrica. 2 = un cuore, 0 = nessuna scarica.")
                .defineInRange("dannoScarica", 2.0, 0.0, 100.0);
        TELETRASPORTO = b
                .comment("La nebbia errante sposta di pochi blocchi chi ci entra.")
                .define("teletrasporto", true);
        b.pop();

        b.comment("Pompe e aspiratori.").push("macchine");
        UNITA_PER_CICLO = b
                .comment("Unita' di gas spostate da ogni macchina ogni mezzo secondo.")
                .defineInRange("unitaPerCiclo", 8, 1, 64);
        SOVRAPRESSIONE = b
                .comment("Se true, una pompa rimasta ostruita per 30 secondi esplode.")
                .define("sovrapressione", false);
        b.pop();

        b.comment("Prestazioni del server.").push("prestazioni");
        AGGIORNAMENTI_PER_TICK = b
                .comment("Quanti blocchi di gas al massimo si muovono per tick in ogni dimensione.",
                        "Se il server rallenta, abbassare questo numero: i gas saranno solo piu' lenti.")
                .defineInRange("aggiornamentiGasPerTick", 512, 16, 8192);
        MILLISECONDI_PER_TICK = b
                .comment("Tempo massimo, in millesimi di secondo, dedicato ai gas in ogni tick e dimensione.",
                        "Un tick intero ne ha 50. Il lavoro rimasto passa ai tick seguenti.")
                .defineInRange("millisecondiGasPerTick", 8, 1, 50);
        b.pop();

        SPEC = b.build();
    }

    private Config() {
    }
}
