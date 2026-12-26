package com.example.examplemod;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** Menu senza slot. Con gli slot, quickMoveStack va scritto per intero. */
public class ContatoreMenu extends AbstractContainerMenu {
    public ContatoreMenu(int id, Inventory inventario) {
        super(Registri.CONTATORE_MENU.get(), id);
    }

    @Override
    public ItemStack quickMoveStack(Player giocatore, int indice) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player giocatore) {
        return true; // in una mod vera: controllare distanza e blocco
    }
}
