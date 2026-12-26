package io.github.allycat3372.esalazioni;

import net.minecraftforge.common.ForgeConfigSpec;

/** Opzioni del mondo: file serverconfig/esalazioni-server.toml. */
public final class Config {
    public static final ForgeConfigSpec.DoubleValue SACCHE_GRISU;
    public static final ForgeConfigSpec.DoubleValue SACCHE_GAS_ROGGIO;
    public static final ForgeConfigSpec.DoubleValue POTENZA_ESPLOSIONI;
    public static final ForgeConfigSpec.BooleanValue ESPLOSIONI_DISTRUGGONO;
    public static final ForgeConfigSpec.IntValue ESPLOSIONI_PER_TICK;
    public static final ForgeConfigSpec.IntValue AGGIORNAMENTI_PER_TICK;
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
        b.pop();

        b.comment("Esplosioni del gas roggio.").push("esplosioni");
        POTENZA_ESPLOSIONI = b
                .comment("Forza di base. Con 2.0 il gas piu' denso arriva a 2.5 (un creeper vale 3, la TNT 4).")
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
                .comment("Alcuni gas rallentano (effetto Lentezza). Nessuno dei gas attuali lo usa.")
                .define("rallentamento", true);
        b.pop();

        b.comment("Prestazioni del server.").push("prestazioni");
        AGGIORNAMENTI_PER_TICK = b
                .comment("Quanti blocchi di gas al massimo si muovono per tick in ogni dimensione.",
                        "Se il server rallenta, abbassare questo numero: i gas saranno solo piu' lenti.")
                .defineInRange("aggiornamentiGasPerTick", 512, 16, 8192);
        b.pop();

        SPEC = b.build();
    }

    private Config() {
    }
}
