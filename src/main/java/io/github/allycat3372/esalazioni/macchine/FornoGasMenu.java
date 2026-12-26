package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Registri;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FornoGasMenu extends AbstractContainerMenu {
    private final Container forno;
    private final ContainerData dati;

    /** Lato client: i valori arrivano dal server. */
    public FornoGasMenu(int id, Inventory zaino) {
        this(id, zaino, new SimpleContainer(2), new SimpleContainerData(5));
    }

    FornoGasMenu(int id, Inventory zaino, Container forno, ContainerData dati) {
        super(Registri.FORNO_MENU.get(), id);
        this.forno = forno;
        this.dati = dati;
        addSlot(new Slot(forno, FornoGasEntity.INGRESSO, 56, 35));
        addSlot(new Slot(forno, FornoGasEntity.USCITA, 116, 35) {
            @Override
            public boolean mayPlace(ItemStack pila) {
                return false;
            }

            @Override
            public void onTake(Player giocatore, ItemStack pila) {
                pila.onCraftedBy(giocatore.level(), giocatore, pila.getCount());
                if (container instanceof FornoGasEntity entita && giocatore.level() instanceof ServerLevel level) {
                    entita.daiEsperienza(level, giocatore.position());
                }
                super.onTake(giocatore, pila);
            }
        });
        for (int riga = 0; riga < 3; riga++) {
            for (int colonna = 0; colonna < 9; colonna++) {
                addSlot(new Slot(zaino, 9 + riga * 9 + colonna, 8 + colonna * 18, 84 + riga * 18));
            }
        }
        for (int colonna = 0; colonna < 9; colonna++) {
            addSlot(new Slot(zaino, colonna, 8 + colonna * 18, 142));
        }
        addDataSlots(dati);
    }

    /** Avanzamento della cottura, da 0 a {@code larghezza}. */
    public int progresso(int larghezza) {
        int durata = dati.get(1);
        return durata == 0 ? 0 : Math.min(larghezza, dati.get(0) * larghezza / durata);
    }

    public int gas() {
        return dati.get(2);
    }

    /** Centesimi: 100 = velocità normale. */
    public int velocita() {
        return dati.get(3);
    }

    public boolean acceso() {
        return dati.get(4) > 0;
    }

    @Override
    public ItemStack quickMoveStack(Player giocatore, int indice) {
        Slot posto = slots.get(indice);
        if (!posto.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack pila = posto.getItem();
        ItemStack copia = pila.copy();
        boolean spostato = indice < 2 ? moveItemStackTo(pila, 2, slots.size(), true)
                : moveItemStackTo(pila, FornoGasEntity.INGRESSO, FornoGasEntity.INGRESSO + 1, false);
        if (!spostato) {
            return ItemStack.EMPTY;
        }
        if (pila.isEmpty()) {
            posto.set(ItemStack.EMPTY);
        } else {
            posto.setChanged();
        }
        if (pila.getCount() == copia.getCount()) {
            return ItemStack.EMPTY;
        }
        posto.onTake(giocatore, pila);
        return copia;
    }

    @Override
    public boolean stillValid(Player giocatore) {
        return forno.stillValid(giocatore);
    }
}
