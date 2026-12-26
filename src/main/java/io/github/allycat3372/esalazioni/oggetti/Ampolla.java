package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Bottiglia con 4 unità di gas. */
public class Ampolla extends Item {
    public static final int CONTENUTO = 4;

    public final TipoGas tipo;

    public Ampolla(TipoGas tipo) {
        super(new Item.Properties().stacksTo(16));
        this.tipo = tipo;
    }

    @Override
    public void appendHoverText(ItemStack pila, Level level, List<Component> righe, TooltipFlag modo) {
        righe.add(Component.translatable("item.esalazioni.ampolla.aiuto").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player giocatore, InteractionHand mano) {
        ItemStack pila = giocatore.getItemInHand(mano);
        BlockHitResult colpo = getPlayerPOVHitResult(level, giocatore, ClipContext.Fluid.NONE);
        BlockPos pos = colpo.getType() == HitResult.Type.BLOCK
                ? colpo.getBlockPos().relative(colpo.getDirection())
                : BlockPos.containing(giocatore.getEyePosition().add(giocatore.getLookAngle().scale(2)));
        if (!level.mayInteract(giocatore, pos)) {
            return InteractionResultHolder.fail(pila);
        }
        if (level.isClientSide) {
            return InteractionResultHolder.consume(pila);
        }
        if (!libera(level, pos, tipo)) {
            return InteractionResultHolder.fail(pila);
        }
        level.playSound(null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.consume(
                ItemUtils.createFilledResult(pila, giocatore, new ItemStack(Items.GLASS_BOTTLE)));
    }

    /** Versa il contenuto nella cella o in una accanto. Falso, senza perdere nulla, se non c'è posto. */
    public static boolean libera(Level level, BlockPos pos, TipoGas tipo) {
        if (versa(level, pos, tipo)) {
            return true;
        }
        for (Direction lato : Direction.values()) {
            if (versa(level, pos.relative(lato), tipo)) {
                return true;
            }
        }
        return false;
    }

    private static boolean versa(Level level, BlockPos pos, TipoGas tipo) {
        if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
            return false;
        }
        BloccoGas gas = MotoGas.blocco(tipo);
        int posto = MotoGas.posto(gas, level.getBlockState(pos));
        if (posto < CONTENUTO) {
            return false;
        }
        MotoGas.scrivi(level, pos, gas, BloccoGas.MASSIMO - posto + CONTENUTO);
        return true;
    }

    /** Preleva 4 unità dalla cella; pila vuota se non si può. */
    public static ItemStack raccogli(Level level, BlockPos pos) {
        BlockState stato = level.getBlockState(pos);
        if (!raccoglibile(stato)) {
            return ItemStack.EMPTY;
        }
        BloccoGas gas = (BloccoGas) stato.getBlock();
        MotoGas.scrivi(level, pos, gas, stato.getValue(BloccoGas.CONCENTRAZIONE) - CONTENUTO);
        return new ItemStack(Registri.AMPOLLE.get(gas.tipo).get());
    }

    public static boolean raccoglibile(BlockState stato) {
        return stato.getBlock() instanceof BloccoGas gas && gas.tipo.imbottigliabile()
                && stato.getValue(BloccoGas.CONCENTRAZIONE) >= CONTENUTO;
    }
}
