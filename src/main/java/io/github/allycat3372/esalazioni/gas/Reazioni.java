package io.github.allycat3372.esalazioni.gas;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Gas che nascono da eventi del gioco o cambiano a contatto con i blocchi vicini. */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID)
public final class Reazioni {
    /** Luci che la mofeta spegne facendole cadere. */
    public static final TagKey<Block> SPENTI_DALLA_MOFETA =
            BlockTags.create(new ResourceLocation(Esalazioni.MODID, "spenti_dalla_mofeta"));
    private static final int VAPORE_PER_LAVA = 4;
    private static final Direction[] LATI = Direction.values();

    /** Oltre questa luce l'oscuria svanisce. */
    public static final int LUCE_CHE_DISSOLVE = 7;

    private Reazioni() {
    }

    /** Vero se il gas nella cella è diventato qualcos'altro. */
    static boolean reagisci(TipoGas tipo, ServerLevel level, BlockPos pos, int quantita) {
        if (tipo == TipoGas.OSCURIA && level.getMaxLocalRawBrightness(pos) > LUCE_CHE_DISSOLVE) {
            MotoGas.scrivi(level, pos, MotoGas.blocco(tipo), Math.max(0, quantita - 2));
            return true;
        }
        if (tipo != TipoGas.MOFETA && tipo != TipoGas.FUMI_NITROSI) {
            return false;
        }
        for (Direction lato : LATI) {
            BlockPos vicino = pos.relative(lato);
            if (!level.isLoaded(vicino)) {
                continue;
            }
            if (tipo == TipoGas.MOFETA) {
                if (level.getBlockState(vicino).is(SPENTI_DALLA_MOFETA)) {
                    level.destroyBlock(vicino, true);
                }
            } else if (level.getFluidState(vicino).is(FluidTags.WATER)) {
                MotoGas.scrivi(level, pos, MotoGas.blocco(TipoGas.VAPORE_ACIDO), quantita);
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void minerale(BlockEvent.BreakEvent evento) {
        if (evento.getLevel() instanceof ServerLevel level && evento.getState().is(Tags.Blocks.ORES_COAL)
                && !evento.getPlayer().isCreative()
                && EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH,
                        evento.getPlayer().getMainHandItem()) == 0) {
            Rilascio.aFineTick(level, evento.getPos(), TipoGas.POLVERE_CARBONE, Config.POLVERE_PER_MINERALE.get());
        }
    }

    /** L'acqua che tocca la lava la trasforma in ossidiana, pietra o pietrisco. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void lavaSpenta(BlockEvent.FluidPlaceBlockEvent evento) {
        if (evento.getLevel() instanceof ServerLevel level && Config.VAPORE_DA_LAVA.get()
                && (evento.getNewState().is(Blocks.OBSIDIAN) || evento.getNewState().is(Blocks.STONE)
                        || evento.getNewState().is(Blocks.COBBLESTONE))) {
            Rilascio.aFineTick(level, evento.getPos(), TipoGas.VAPORE, VAPORE_PER_LAVA);
        }
    }
}
