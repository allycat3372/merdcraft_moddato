package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Registri;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** Contiene il gas che non ha trovato posto più avanti. Non ha tick. */
public class TuboEntity extends DepositoEntity {
    public static final int CAPIENZA = 4;

    public TuboEntity(BlockPos pos, BlockState stato) {
        super(Registri.TUBO_ENTITY.get(), pos, stato, CAPIENZA);
    }
}
