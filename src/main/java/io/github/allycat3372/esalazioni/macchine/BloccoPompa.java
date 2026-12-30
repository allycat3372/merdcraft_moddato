package io.github.allycat3372.esalazioni.macchine;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public class BloccoPompa extends BloccoMacchina {
    /** Direzione in cui spinge il gas. */
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public BloccoPompa(Properties proprieta) {
        super(proprieta);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    /** Spinge dove guarda chi la piazza: in orizzontale, o anche su e giù se è accovacciato. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext contesto) {
        return defaultBlockState().setValue(FACING, contesto.isSecondaryUseActive()
                ? contesto.getNearestLookingDirection() : contesto.getHorizontalDirection());
    }

    @Override
    public void appendHoverText(ItemStack pila, BlockGetter level, List<Component> righe, TooltipFlag modo) {
        righe.add(Component.translatable("block.esalazioni.pompa.aiuto").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public BlockState rotate(BlockState stato, Rotation giro) {
        return stato.setValue(FACING, giro.rotate(stato.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState stato, Mirror specchio) {
        return rotate(stato, specchio.getRotation(stato.getValue(FACING)));
    }

    @Override
    public boolean siCollega(BlockState stato, Direction lato) {
        return lato.getAxis() == stato.getValue(FACING).getAxis();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState stato) {
        return new PompaEntity(pos, stato);
    }

    @Override
    public InteractionResult use(BlockState stato, Level level, BlockPos pos, Player giocatore, InteractionHand mano,
                                 BlockHitResult colpo) {
        if (giocatore.getItemInHand(mano).getItem() instanceof BlockItem) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            Messaggi.mostra(giocatore, descrizione(level, pos, stato));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
