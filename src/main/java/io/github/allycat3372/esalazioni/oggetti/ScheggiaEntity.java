package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.Combustione;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** La scheggia in volo. */
public class ScheggiaEntity extends ThrowableItemProjectile {
    public ScheggiaEntity(EntityType<? extends ScheggiaEntity> tipo, Level level) {
        super(tipo, level);
    }

    public ScheggiaEntity(Level level, LivingEntity lanciatore) {
        super(Registri.SCHEGGIA_ENTITY.get(), lanciatore, level);
    }

    @Override
    protected Item getDefaultItem() {
        return Registri.SCHEGGIA.get();
    }

    @Override
    public void tick() {
        Vec3 prima = position();
        super.tick();
        if (level().isClientSide) {
            level().addParticle(ParticleTypes.END_ROD, getX(), getY(), getZ(), 0, 0, 0);
        } else if (!isRemoved()) {
            accendiLungo(prima, position());
        }
    }

    @Override
    protected void onHit(HitResult urto) {
        super.onHit(urto);
        if (level() instanceof ServerLevel level) {
            if (!accendiLungo(position(), urto.getLocation())) {
                rompi(level);
            }
        }
    }

    /** In un tick la scheggia può attraversare più celle: si guardano tutte. */
    private boolean accendiLungo(Vec3 da, Vec3 a) {
        if (!(level() instanceof ServerLevel level)) {
            return false;
        }
        int passi = (int) Math.ceil(da.distanceTo(a) * 3) + 1;
        for (int i = 0; i <= passi; i++) {
            BlockPos pos = BlockPos.containing(da.lerp(a, i / (double) passi));
            if (level.isLoaded(pos) && (!(getOwner() instanceof Player giocatore) || level.mayInteract(giocatore, pos))
                    && Combustione.accendi(level, pos)) {
                rompi(level);
                return true;
            }
        }
        return false;
    }

    private void rompi(ServerLevel level) {
        level.sendParticles(ParticleTypes.END_ROD, getX(), getY(), getZ(), 8, 0.1, 0.1, 0.1, 0.05);
        level.playSound(null, blockPosition(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.NEUTRAL, 0.8F, 1.4F);
        discard();
    }
}
