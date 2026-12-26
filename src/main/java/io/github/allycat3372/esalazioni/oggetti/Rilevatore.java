package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Tenuto in mano, ticchetta se davanti (anche dentro la roccia) c'è un gas. */
public class Rilevatore extends Item {
    public static final int RAGGIO = 8;
    /** Coseno di metà apertura del cono di ricerca: circa 45 gradi. */
    private static final double APERTURA = 0.7;
    private static final int TICK_FRA_RICERCHE = 10;

    /** Ultima lettura di ogni giocatore; solo sul server. */
    private static final Map<Player, Lettura> LETTURE = new WeakHashMap<>();

    public record Trovato(BloccoGas gas, double distanza) {
    }

    private static final class Lettura {
        Trovato trovato;
        int prossimaRicerca;
        int prossimoTic;
    }

    public Rilevatore() {
        super(new Item.Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack pila, Level level, List<Component> righe, TooltipFlag modo) {
        righe.add(Component.translatable("item.esalazioni.rilevatore.aiuto").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public void inventoryTick(ItemStack pila, Level level, Entity entita, int posto, boolean selezionato) {
        if (level.isClientSide || !(entita instanceof Player giocatore)) {
            return;
        }
        // Un solo rilevatore attivo: quello nella mano principale o, in mancanza, nella secondaria.
        ItemStack principale = giocatore.getMainHandItem();
        if (pila != principale && (pila != giocatore.getOffhandItem() || principale.is(this))) {
            return;
        }
        Lettura lettura = LETTURE.computeIfAbsent(giocatore, g -> new Lettura());
        int ora = giocatore.tickCount;
        if (ora >= lettura.prossimaRicerca) {
            lettura.prossimaRicerca = ora + TICK_FRA_RICERCHE;
            lettura.trovato = cerca(level, giocatore.getEyePosition(), giocatore.getLookAngle());
            if (lettura.trovato != null) {
                giocatore.displayClientMessage(Component.translatable("item.esalazioni.rilevatore.lettura",
                        lettura.trovato.gas.getName(), Math.max(1, Math.round(lettura.trovato.distanza))), true);
            }
        }
        if (lettura.trovato != null && ora >= lettura.prossimoTic) {
            lettura.prossimoTic = ora + pausa(lettura.trovato.distanza);
            giocatore.playNotifySound(Registri.TIC.get(), SoundSource.PLAYERS, 0.6F, 1.6F);
        }
    }

    /** Tick fra due "tic": 3 a contatto, 24 al limite del raggio. */
    public static int pausa(double distanza) {
        return 3 + (int) Math.round(21 * Math.min(1, distanza / RAGGIO));
    }

    /** Il gas più vicino nel cono davanti agli occhi, oppure null. */
    public static Trovato cerca(Level level, Vec3 occhi, Vec3 sguardo) {
        BlockPos centro = BlockPos.containing(occhi);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double migliore = RAGGIO * RAGGIO;
        BloccoGas gas = null;
        for (int x = -RAGGIO; x <= RAGGIO; x++) {
            for (int y = -RAGGIO; y <= RAGGIO; y++) {
                for (int z = -RAGGIO; z <= RAGGIO; z++) {
                    p.setWithOffset(centro, x, y, z);
                    double dx = p.getX() + 0.5 - occhi.x;
                    double dy = p.getY() + 0.5 - occhi.y;
                    double dz = p.getZ() + 0.5 - occhi.z;
                    double quadrato = dx * dx + dy * dy + dz * dz;
                    if (quadrato > migliore) {
                        continue;
                    }
                    double avanti = dx * sguardo.x + dy * sguardo.y + dz * sguardo.z;
                    // Entro un blocco e mezzo si è praticamente dentro al gas: la direzione non conta.
                    if (quadrato > 2.25 && avanti < APERTURA * Math.sqrt(quadrato) || !level.isLoaded(p)) {
                        continue;
                    }
                    if (level.getBlockState(p).getBlock() instanceof BloccoGas trovato) {
                        migliore = quadrato;
                        gas = trovato;
                    }
                }
            }
        }
        return gas == null ? null : new Trovato(gas, Math.sqrt(migliore));
    }
}
