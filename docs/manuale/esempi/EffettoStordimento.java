package com.example.examplemod;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class EffettoStordimento extends MobEffect {
    public EffettoStordimento(MobEffectCategory categoria, int colore) {
        super(categoria, colore);
    }

    @Override
    public void applyEffectTick(LivingEntity creatura, int livello) {
        creatura.setDeltaMovement(creatura.getDeltaMovement().multiply(0.6, 1.0, 0.6));
    }

    @Override
    public boolean isDurationEffectTick(int durata, int livello) {
        return durata % 10 == 0;
    }
}
