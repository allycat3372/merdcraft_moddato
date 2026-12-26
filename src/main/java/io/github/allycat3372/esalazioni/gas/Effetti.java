package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.oggetti.Maschera;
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
import net.minecraft.world.entity.Entity;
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

    private static final ResourceKey<DamageType> USTIONE = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Esalazioni.MODID, "ustione_vapore"));
    private static final ResourceKey<DamageType> ACIDO = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Esalazioni.MODID, "vapore_acido"));
    private static final ResourceKey<DamageType> OSCURITA = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Esalazioni.MODID, "oscuria"));
    private static final ResourceKey<DamageType> CORROSIONE = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Esalazioni.MODID, "nebbia_corrosiva"));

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
        if (tipo == null || Maschera.indossata(creatura) != null) {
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
            creatura.hurt(danno(creatura.level(), SOFFOCAMENTO), Config.DANNO_SOFFOCAMENTO.get().floatValue());
        }
    }

    public static DamageSource danno(Level level, ResourceKey<DamageType> tipo) {
        return new DamageSource(level.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(tipo));
    }

    @SubscribeEvent
    public static void ogniTick(LivingEvent.LivingTickEvent evento) {
        LivingEntity creatura = evento.getEntity();
        if (creatura.level().isClientSide || creatura.tickCount % 10 != 0) {
            return;
        }
        Teletrasporto.prova(creatura);
        TipoGas tipo = gasAgliOcchi(creatura);
        if (tipo == null || immune(creatura)) {
            return;
        }
        Maschera maschera = Maschera.indossata(creatura);
        boolean filtra = maschera != null && maschera.filtraTutto;
        boolean usata = gasCheSoffoca(creatura) != null;
        if (tipo.offusca && !filtra && creatura instanceof Player && Config.OFFUSCAMENTO.get()) {
            applica(creatura, MobEffects.BLINDNESS);
        }
        if (tipo.rallenta && !filtra && Config.RALLENTAMENTO.get()) {
            applica(creatura, MobEffects.MOVEMENT_SLOWDOWN);
        }
        if (tipo.avvelena && Config.VELENO.get() && !creatura.hasEffect(MobEffects.POISON)) {
            // Non si rinnova mentre dura: rinnovarlo di continuo azzererebbe il ritmo dei danni.
            applica(creatura, MobEffects.POISON);
        }
        if (usata && creatura.tickCount % Maschera.TICK_PER_PUNTO == 0) {
            Maschera.consuma(creatura);
        }
    }

    /** Chiamato a ogni tick per chi tocca un gas che scotta, corrode o sostiene. */
    static void contatto(TipoGas.Contatto contatto, Level level, Entity entita) {
        if (contatto == TipoGas.Contatto.FUOCO) {
            if (!entita.fireImmune()) {
                entita.setSecondsOnFire(3);
                entita.hurt(level.damageSources().inFire(), 1.0F);
            }
        } else if (contatto == TipoGas.Contatto.LEGGEREZZA) {
            // Dura poco dopo esserne usciti; si rinnova solo quando sta per finire.
            if (entita instanceof LivingEntity creatura && !creatura.isSpectator()) {
                MobEffectInstance attuale = creatura.getEffect(MobEffects.SLOW_FALLING);
                if (attuale == null || attuale.endsWithin(10)) {
                    creatura.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, true, false));
                }
            }
        } else if (entita instanceof LivingEntity creatura && creatura.tickCount % 20 == 0
                && Config.DANNI_DA_CONTATTO.get() && !immune(creatura)) {
            if (contatto == TipoGas.Contatto.ACIDO) {
                creatura.hurt(danno(level, ACIDO), 2.0F);
            } else if (contatto == TipoGas.Contatto.CORROSIONE) {
                creatura.hurt(danno(level, CORROSIONE), 2.0F);
            } else if (contatto == TipoGas.Contatto.OSCURITA) {
                creatura.hurt(danno(level, OSCURITA), 2.0F);
            } else if (!creatura.fireImmune()) {
                creatura.hurt(danno(level, USTIONE), 1.0F);
            }
        }
    }

    private static void applica(LivingEntity creatura, MobEffect effetto) {
        creatura.addEffect(new MobEffectInstance(effetto, DURATA_EFFETTO, 0, true, false));
    }
}
