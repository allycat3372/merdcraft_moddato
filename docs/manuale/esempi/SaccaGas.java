package com.example.examplemod;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Piccola sacca chiusa nella pietra. Va registrata in ForgeRegistries.FEATURES
 * con un DeferredRegister.
 */
public class SaccaGas extends Feature<NoneFeatureConfiguration> {
    public SaccaGas(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> contesto) {
        WorldGenLevel level = contesto.level();
        BlockPos centro = contesto.origin();
        boolean messo = false;
        for (BlockPos pos : BlockPos.betweenClosed(centro.offset(-1, 0, -1), centro.offset(1, 1, 1))) {
            if (chiuso(level, pos)) {
                level.setBlock(pos, Registri.GAS.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                messo = true;
            }
        }
        return messo;
    }

    private boolean chiuso(WorldGenLevel level, BlockPos pos) {
        if (!level.getBlockState(pos).canOcclude()) {
            return false;
        }
        for (Direction lato : Direction.values()) {
            var vicino = level.getBlockState(pos.relative(lato));
            if (!vicino.canOcclude() && !vicino.is(Registri.GAS.get())) {
                return false;
            }
        }
        return true;
    }
}
