package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Registri;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** Scheggia luminosa: si lancia e accende da lontano i gas che attraversa. */
public class Scheggia extends Item {
    public Scheggia() {
        super(new Item.Properties().stacksTo(16));
    }

    @Override
    public void appendHoverText(ItemStack pila, Level level, List<Component> righe, TooltipFlag modo) {
        righe.add(Component.translatable("item.esalazioni.scheggia_luminosa.aiuto").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player giocatore, InteractionHand mano) {
        ItemStack pila = giocatore.getItemInHand(mano);
        level.playSound(null, giocatore.blockPosition(), Registri.LANCIO_SCHEGGIA.get(), SoundSource.PLAYERS, 0.5F, 1.4F);
        giocatore.getCooldowns().addCooldown(this, 10);
        if (!level.isClientSide) {
            ScheggiaEntity scheggia = new ScheggiaEntity(level, giocatore);
            scheggia.setItem(pila);
            scheggia.shootFromRotation(giocatore, giocatore.getXRot(), giocatore.getYRot(), 0, 1.5F, 0.5F);
            level.addFreshEntity(scheggia);
        }
        giocatore.awardStat(Stats.ITEM_USED.get(this));
        if (!giocatore.getAbilities().instabuild) {
            pila.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(pila, level.isClientSide);
    }
}
