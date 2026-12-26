package com.example.examplemod;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ContatoreEntity extends BlockEntity {
    private int conteggio;

    public ContatoreEntity(BlockPos pos, BlockState stato) {
        super(Registri.CONTATORE.get(), pos, stato);
    }

    public static void tickServer(Level level, BlockPos pos, BlockState stato, ContatoreEntity entita) {
        if (level.getGameTime() % 20 == 0) { // una volta al secondo, non a ogni tick
            entita.conteggio++;
            entita.setChanged(); // altrimenti può non essere salvato
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("conteggio", conteggio);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        conteggio = tag.getInt("conteggio");
    }
}
