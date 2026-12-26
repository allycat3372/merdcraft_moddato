package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.oggetti.MascheraStoffa;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingBreatheEvent;
import net.minecraftforge.event.entity.living.LivingDrownEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Che cosa succede a chi ha gli occhi dentro un gas. */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class Effetti {
    public static final ResourceKey<DamageType> SOFFOCAMENTO = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Esalazioni.MODID, "soffocamento_gas"));
    public static final TagKey<EntityType<?>> IMMUNI = TagKey.create(
            Registries.ENTITY_TYPE, new ResourceLocation(Esalazioni.MODID, "immuni_al_gas"));

    private static final int DURATA_EFFETTO = 60;

    private Effetti() {
    }

    /** Il gas in cui si trovano gli occhi, oppure null. */
    public static TipoGas gasAgliOcchi(LivingEntity creatura) {
        Level level = creatura.level();
        BlockPos occhi = BlockPos.containing(creatura.getEyePosition());
        return level.isLoaded(occhi) && level.getBlockState(occhi).getBlock() instanceof BloccoGas gas
                ? gas.tipo : null;
    }

    public static boolean immune(LivingEntity creatura) {
        return creatura.isInvulnerable() || creatura.isSpectator()
                || creatura instanceof Player giocatore && giocatore.getAbilities().invulnerable
                || creatura.getMobType() == MobType.UNDEAD
                || creatura.getType().is(IMMUNI);
    }

    /** Vero se il gas toglie davvero l'aria a questa creatura (maschera compresa). */
    private static TipoGas gasCheSoffoca(LivingEntity creatura) {
        TipoGas tipo = gasAgliOcchi(creatura);
        return tipo != null && tipo.ariaPerTick > 0 && Config.SPEC.isLoaded() && Config.SOFFOCAMENTO.get()
                && !immune(creatura) ? tipo : null;
    }

    @SubscribeEvent
    public static void respira(LivingBreatheEvent evento) {
        LivingEntity creatura = evento.getEntity();
        TipoGas tipo = gasCheSoffoca(creatura);
        if (tipo == null || MascheraStoffa.indossata(creatura)) {
            return;
        }
        evento.setCanBreathe(false);
        // Consumi frazionari: 0,5 significa un'unità ogni due tick.
        int intero = (int) tipo.ariaPerTick;
        float resto = tipo.ariaPerTick - intero;
        boolean unoInPiu = resto > 0 && creatura.tickCount % Math.round(1 / resto) == 0;
        evento.setConsumeAirAmount(intero + (unoInPiu ? 1 : 0));
    }

    /** Aria finita: danno da gas al posto dell'annegamento. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void aFineAria(LivingDrownEvent evento) {
        LivingEntity creatura = evento.getEntity();
        if (gasCheSoffoca(creatura) == null) {
            return;
        }
        evento.setCanceled(true);
        creatura.setAirSupply(0);
        if (!creatura.level().isClientSide && creatura.tickCount % 20 == 0) {
            creatura.hurt(danno(creatura.level()), Config.DANNO_SOFFOCAMENTO.get().floatValue());
        }
    }

    public static DamageSource danno(Level level) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(SOFFOCAMENTO));
    }

    @SubscribeEvent
    public static void ogniTick(LivingEvent.LivingTickEvent evento) {
        LivingEntity creatura = evento.getEntity();
        if (creatura.level().isClientSide || creatura.tickCount % 10 != 0) {
            return;
        }
        TipoGas tipo = gasAgliOcchi(creatura);
        if (tipo == null || immune(creatura)) {
            return;
        }
        if (tipo.offusca && creatura instanceof Player && Config.OFFUSCAMENTO.get()) {
            applica(creatura, MobEffects.BLINDNESS);
        }
        if (tipo.rallenta && Config.RALLENTAMENTO.get()) {
            applica(creatura, MobEffects.MOVEMENT_SLOWDOWN);
        }
        if (creatura.tickCount % MascheraStoffa.TICK_PER_PUNTO == 0 && gasCheSoffoca(creatura) != null) {
            MascheraStoffa.consuma(creatura);
        }
    }

    private static void applica(LivingEntity creatura, MobEffect effetto) {
        creatura.addEffect(new MobEffectInstance(effetto, DURATA_EFFETTO, 0, true, false));
    }
}
