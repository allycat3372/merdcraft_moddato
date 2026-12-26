package io.github.allycat3372.esalazioni.oggetti;

import io.github.allycat3372.esalazioni.gas.BloccoGas;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Il gas non ha contorno e il gioco non lo "vede": qui si cerca quello puntato dal giocatore. */
public final class Mira {
    private Mira() {
    }

    /** Il primo gas adatto sulla linea di vista, non coperto da altri blocchi; altrimenti null. */
    public static BlockPos gasMirato(Player giocatore, Predicate<BlockState> adatto) {
        Vec3 occhi = giocatore.getEyePosition();
        Vec3 fine = occhi.add(giocatore.getLookAngle().scale(giocatore.getBlockReach()));
        BlockHitResult colpo = giocatore.level().clip(
                new ClipContext(occhi, fine, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, giocatore) {
                    @Override
                    public VoxelShape getBlockShape(BlockState stato, BlockGetter level, BlockPos pos) {
                        return stato.getBlock() instanceof BloccoGas
                                ? (adatto.test(stato) ? Shapes.block() : Shapes.empty())
                                : super.getBlockShape(stato, level, pos);
                    }
                });
        if (colpo.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        BlockPos pos = colpo.getBlockPos();
        return giocatore.level().getBlockState(pos).getBlock() instanceof BloccoGas ? pos : null;
    }
}
