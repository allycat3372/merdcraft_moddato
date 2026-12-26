package com.example.examplemod;

import net.minecraftforge.common.ForgeConfigSpec;

public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue MAX_AGGIORNAMENTI = BUILDER
            .comment("Massimo di aggiornamenti di gas per tick")
            .defineInRange("maxAggiornamentiPerTick", 512, 16, 10000);

    public static final ForgeConfigSpec.BooleanValue ESPLOSIONI = BUILDER
            .comment("Le esplosioni di gas distruggono i blocchi")
            .define("esplosioniDistruggonoBlocchi", true);

    public static final ForgeConfigSpec SPEC = BUILDER.build();
}
