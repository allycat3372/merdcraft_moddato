package com.example.examplemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.level.Level;

/** Tipo di danno definito in data/examplemod/damage_type/soffocamento_gas.json */
public class Danni {
    public static final ResourceKey<DamageType> SOFFOCAMENTO = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(ExampleMod.MODID, "soffocamento_gas"));

    public static DamageSource soffocamento(Level level) {
        return new DamageSource(level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(SOFFOCAMENTO));
    }
}
