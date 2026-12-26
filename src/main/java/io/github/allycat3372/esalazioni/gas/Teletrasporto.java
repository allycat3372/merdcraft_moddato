package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityTeleportEvent;

/** La nebbia errante sposta chi ci entra in un punto vicino e sicuro. */
public final class Teletrasporto {
    public static final int RAGGIO = 8;
    private static final int ALTEZZA = 4;
    private static final int TENTATIVI = 24;

    private Teletrasporto() {
    }

    /** Chiamato ogni mezzo secondo; metà delle volte non succede nulla, così la nebbia resta imprevedibile. */
    static void prova(LivingEntity creatura) {
        if (creatura.level() instanceof ServerLevel level && creatura.isAlive() && !creatura.isSpectator()
                && !creatura.isPassenger() && !creatura.getType().is(Effetti.IMMUNI)
                && (nebbia(level, creatura.blockPosition())
                        || nebbia(level, BlockPos.containing(creatura.getEyePosition())))
                && Config.TELETRASPORTO.get() && creatura.getRandom().nextBoolean()) {
            sposta(level, creatura);
        }
    }

    private static boolean nebbia(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && level.getBlockState(pos).getBlock() instanceof BloccoGas gas
                && gas.tipo == TipoGas.NEBBIA_ERRANTE;
    }

    /** Falso se nei tentativi a disposizione non si trova un posto sicuro: allora non succede nulla. */
    public static boolean sposta(ServerLevel level, LivingEntity creatura) {
        RandomSource caso = creatura.getRandom();
        BlockPos partenza = creatura.blockPosition();
        for (int i = 0; i < TENTATIVI; i++) {
            BlockPos meta = pavimento(level, creatura, partenza.offset(
                    caso.nextIntBetweenInclusive(-RAGGIO, RAGGIO), 0, caso.nextIntBetweenInclusive(-RAGGIO, RAGGIO)));
            if (meta == null || meta.distManhattan(partenza) < 3) {
                continue;
            }
            Vec3 arrivo = Vec3.atBottomCenterOf(meta);
            var evento = new EntityTeleportEvent(creatura, arrivo.x, arrivo.y, arrivo.z);
            if (MinecraftForge.EVENT_BUS.post(evento)) {
                return false; // vietato da un'altra mod, per esempio in una zona protetta
            }
            effetti(level, creatura);
            creatura.teleportTo(evento.getTargetX(), evento.getTargetY(), evento.getTargetZ());
            creatura.resetFallDistance();
            effetti(level, creatura);
            return true;
        }
        return false;
    }

    /** Il punto sicuro della colonna più vicino in altezza, oppure null. */
    private static BlockPos pavimento(ServerLevel level, LivingEntity creatura, BlockPos colonna) {
        for (int d = 0; d <= ALTEZZA; d++) {
            if (sicuro(level, creatura, colonna.above(d))) {
                return colonna.above(d);
            }
            if (d > 0 && sicuro(level, creatura, colonna.below(d))) {
                return colonna.below(d);
            }
        }
        return null;
    }

    private static void effetti(ServerLevel level, LivingEntity creatura) {
        level.sendParticles(ParticleTypes.PORTAL, creatura.getX(), creatura.getY(0.5), creatura.getZ(),
                24, 0.3, 0.5, 0.3, 0.2);
        level.playSound(null, creatura.blockPosition(), SoundEvents.CHORUS_FRUIT_TELEPORT, SoundSource.NEUTRAL,
                0.7F, 1.0F);
    }

    /** Pavimento pieno e innocuo, corpo in uno spazio vuoto (niente liquidi, fuoco o altri gas). */
    public static boolean sicuro(ServerLevel level, LivingEntity creatura, BlockPos meta) {
        BlockPos sotto = meta.below();
        if (!level.isLoaded(meta) || level.isOutsideBuildHeight(sotto) || !level.getWorldBorder().isWithinBounds(meta)
                || !level.getBlockState(sotto).isFaceSturdy(level, sotto, Direction.UP)
                || WalkNodeEvaluator.getBlockPathTypeStatic(level, meta.mutable()) != BlockPathTypes.WALKABLE) {
            return false;
        }
        var corpo = creatura.getDimensions(creatura.getPose()).makeBoundingBox(Vec3.atBottomCenterOf(meta));
        return level.noCollision(creatura, corpo) && level.getBlockStates(corpo.deflate(1.0E-4))
                .allMatch(Teletrasporto::libero);
    }

    private static boolean libero(BlockState stato) {
        return stato.getFluidState().isEmpty() && !(stato.getBlock() instanceof BloccoGas)
                && !stato.is(BlockTags.FIRE);
    }
}
