package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Eventi del bus di gioco (MinecraftForge.EVENT_BUS). */
public class EventiGioco {
    @SubscribeEvent
    public static void tickCreatura(LivingEvent.LivingTickEvent event) {
        LivingEntity creatura = event.getEntity();
        if (creatura.level().isClientSide || creatura.tickCount % 10 != 0) {
            return;
        }
        BlockPos occhi = BlockPos.containing(creatura.getEyePosition());
        if (creatura.level().getBlockState(occhi).is(Registri.GAS.get())) {
            creatura.addEffect(new MobEffectInstance(Registri.STORDIMENTO.get(), 40));
        }
    }
}
