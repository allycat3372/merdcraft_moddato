package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;

/** Gas che agiscono su ciò che hanno intorno: scariche, corrosione, raffinazione dei minerali. */
public final class Poteri {
    public static final TagKey<Block> RESISTE_ALLA_CORROSIONE =
            BlockTags.create(new ResourceLocation(Esalazioni.MODID, "resiste_alla_corrosione"));
    private static final ResourceKey<DamageType> SCARICA = ResourceKey.create(
            Registries.DAMAGE_TYPE, new ResourceLocation(Esalazioni.MODID, "scarica"));

    public static final int RAGGIO_SCARICA = 5;
    private static final float DUREZZA_CORRODIBILE = 2;
    /** La nebbia corrode solo vicino ai giocatori: altrimenti il Nether si scaverebbe da solo. */
    private static final double RAGGIO_CORROSIONE = 24;
    /** Unità di gas spese per ogni blocco consumato o minerale trattato. */
    public static final int COSTO = 2;

    private Poteri() {
    }

    /** Vero se il gas ha agito, e quindi la sua quantità può essere cambiata. */
    static boolean agisci(TipoGas tipo, ServerLevel level, BlockPos pos, int quantita, RandomSource caso) {
        return switch (tipo) {
            case NUBE_ELETTRICA -> scarica(level, pos, quantita);
            case NEBBIA_CORROSIVA -> level.hasNearbyAlivePlayer(pos.getX(), pos.getY(), pos.getZ(), RAGGIO_CORROSIONE)
                    && corrodi(level, pos, quantita, caso);
            case GAS_SOLARE -> raffina(level, pos, quantita, caso);
            default -> false;
        };
    }

    /** Colpisce la creatura più vicina in vista entro il raggio e consuma un'unità di gas. */
    public static boolean scarica(ServerLevel level, BlockPos pos, int quantita) {
        float danno = Config.DANNO_SCARICA.get().floatValue();
        if (danno <= 0) {
            return false;
        }
        Vec3 centro = Vec3.atCenterOf(pos);
        LivingEntity bersaglio = level.getEntitiesOfClass(LivingEntity.class,
                        new AABB(pos).inflate(RAGGIO_SCARICA), c -> c.isAlive() && !Effetti.immune(c)
                                && corpo(c).distanceToSqr(centro) <= RAGGIO_SCARICA * RAGGIO_SCARICA
                                && inVista(level, centro, c))
                .stream().min(Comparator.comparingDouble(c -> corpo(c).distanceToSqr(centro))).orElse(null);
        if (bersaglio == null) {
            return false;
        }
        Vec3 fine = corpo(bersaglio);
        for (int i = 0; i <= 12; i++) {
            Vec3 p = centro.lerp(fine, i / 12.0);
            // La prima nasce dentro il gas, le altre lungo il tragitto fino al bersaglio.
            Vec3 q = i == 0 ? FormaGas.puntoDentro(level, pos, MotoGas.blocco(TipoGas.NUBE_ELETTRICA).con(quantita), level.random) : p;
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, q.x, q.y, q.z, 2, i == 0 ? 0 : 0.08,
                    i == 0 ? 0 : 0.08, i == 0 ? 0 : 0.08, 0.02);
        }
        level.playSound(null, pos, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 0.4F, 1.8F);
        bersaglio.hurt(Effetti.danno(level, SCARICA), danno);
        MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.NUBE_ELETTRICA), quantita - 1);
        return true;
    }

    private static Vec3 corpo(LivingEntity creatura) {
        return creatura.getBoundingBox().getCenter();
    }

    private static boolean inVista(ServerLevel level, Vec3 da, LivingEntity creatura) {
        return level.clip(new ClipContext(da, corpo(creatura), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE,
                creatura)).getType() == HitResult.Type.MISS;
    }

    /** Consuma un blocco tenero a contatto, senza lasciare oggetti. */
    public static boolean corrodi(ServerLevel level, BlockPos pos, int quantita, RandomSource caso) {
        BlockPos vicino = pos.relative(Direction.getRandom(caso));
        if (quantita < COSTO || !Config.CORROSIONE.get()
                || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)
                || !level.isLoaded(vicino) || !corrodibile(level, vicino)) {
            return false;
        }
        level.playSound(null, vicino, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 0.3F, 1.6F);
        level.destroyBlock(vicino, false);
        MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.NEBBIA_CORROSIVA), quantita - COSTO);
        return true;
    }

    public static boolean corrodibile(ServerLevel level, BlockPos pos) {
        BlockState stato = level.getBlockState(pos);
        float durezza = stato.getDestroySpeed(level, pos);
        return !stato.isAir() && !(stato.getBlock() instanceof BloccoGas) && !stato.hasBlockEntity()
                && stato.getFluidState().isEmpty() && durezza >= 0 && durezza < DUREZZA_CORRODIBILE
                && !stato.is(RESISTE_ALLA_CORROSIONE);
    }

    /** Alla luce scalda un minerale a contatto: ne esce il prodotto della fornace, oppure niente. */
    public static boolean raffina(ServerLevel level, BlockPos pos, int quantita, RandomSource caso) {
        if (quantita < COSTO || !Config.RAFFINAZIONE.get()
                || level.getMaxLocalRawBrightness(pos) <= Reazioni.LUCE_CHE_DISSOLVE) {
            return false;
        }
        for (Direction lato : Direction.allShuffled(caso)) {
            BlockPos vicino = pos.relative(lato);
            if (!level.isLoaded(vicino) || !level.getBlockState(vicino).is(Tags.Blocks.ORES)) {
                continue;
            }
            BlockState minerale = level.getBlockState(vicino);
            SimpleContainer dentro = new SimpleContainer(new ItemStack(minerale.getBlock()));
            ItemStack prodotto = level.getRecipeManager()
                    .getRecipeFor(RecipeType.SMELTING, dentro, level)
                    .map(r -> r.assemble(dentro, level.registryAccess())).orElse(ItemStack.EMPTY);
            if (prodotto.isEmpty()) {
                continue;
            }
            level.setBlockAndUpdate(vicino, roccia(minerale));
            if (caso.nextDouble() < Config.MINERALI_ROVINATI.get()) {
                level.levelEvent(LevelEvent.LAVA_FIZZ, vicino, 0);
            } else {
                Block.popResource(level, pos, prodotto);
                level.playSound(null, vicino, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0F, 1.2F);
                for (int i = 0; i < 10; i++) {
                    Vec3 p = FormaGas.puntoDentro(level, pos, MotoGas.blocco(TipoGas.GAS_SOLARE).con(quantita), caso);
                    level.sendParticles(ParticleTypes.FLAME, p.x, p.y, p.z, 1, 0, 0, 0, 0.01);
                }
            }
            MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.GAS_SOLARE), quantita - COSTO);
            return true;
        }
        return false;
    }

    /** La roccia che resta al posto del minerale. */
    private static BlockState roccia(BlockState minerale) {
        return (minerale.is(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE) ? Blocks.DEEPSLATE
                : minerale.is(Tags.Blocks.ORES_IN_GROUND_NETHERRACK)
                        || minerale.is(Tags.Blocks.ORES_NETHERITE_SCRAP) ? Blocks.NETHERRACK
                : Blocks.STONE).defaultBlockState();
    }
}
