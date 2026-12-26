package io.github.allycat3372.esalazioni.macchine;

import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

/** Cuoce come una fornace bruciando grisù; restando acceso senza pause arriva al triplo della velocità. */
public class FornoGasEntity extends DepositoEntity implements WorldlyContainer, MenuProvider {
    public static final int CAPIENZA = 16;
    public static final int INGRESSO = 0;
    public static final int USCITA = 1;
    /** Tick di fuoco per unità: un'ampolla cuoce 4 oggetti da freddo, 12 a pieno calore. */
    public static final int TICK_PER_UNITA = 200;
    /** Tick di fuoco continuo per arrivare alla velocità massima (2 minuti). */
    public static final int CALORE_MASSIMO = 2400;
    private static final int RAFFREDDAMENTO = 10;
    /** Il progresso è in centesimi di tick, per poter crescere di velocità gradualmente. */
    private static final int SCALA = 100;
    private static final int[] SOLO_INGRESSO = {INGRESSO};
    private static final int[] SOLO_USCITA = {USCITA};

    private final NonNullList<ItemStack> oggetti = NonNullList.withSize(2, ItemStack.EMPTY);
    private final RecipeManager.CachedCheck<Container, SmeltingRecipe> ricette =
            RecipeManager.createCheck(RecipeType.SMELTING);
    private LazyOptional<IItemHandlerModifiable>[] lati = SidedInvWrapper.create(this, Direction.values());
    private int fuoco;
    private int calore;
    private int progresso;
    private int durata = 200;
    private float esperienza;

    /** Numeri mostrati nella schermata. */
    final ContainerData dati = new ContainerData() {
        @Override
        public int get(int i) {
            return switch (i) {
                case 0 -> progresso / SCALA;
                case 1 -> durata;
                case 2 -> quantita();
                case 3 -> velocita();
                default -> fuoco;
            };
        }

        @Override
        public void set(int i, int valore) {
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public FornoGasEntity(BlockPos pos, BlockState stato) {
        super(Registri.FORNO_ENTITY.get(), pos, stato, CAPIENZA);
    }

    @Override
    protected boolean accetta(TipoGas nuovo) {
        return nuovo == TipoGas.GRISU;
    }

    /** Velocità in centesimi: 100 da freddo, 300 al massimo. */
    public int velocita() {
        return SCALA + 2 * SCALA * calore / CALORE_MASSIMO;
    }

    static void tick(ServerLevel level, BlockPos pos, BlockState stato, FornoGasEntity forno) {
        SmeltingRecipe ricetta = forno.oggetti.get(INGRESSO).isEmpty() ? null
                : forno.ricette.getRecipeFor(forno, level).orElse(null);
        ItemStack prodotto = ricetta == null ? ItemStack.EMPTY : ricetta.assemble(forno, level.registryAccess());
        boolean puoCuocere = !prodotto.isEmpty() && forno.cePosto(prodotto);
        if (forno.fuoco == 0 && puoCuocere && forno.estrai(TipoGas.GRISU, 1, false) == 1) {
            forno.fuoco = TICK_PER_UNITA;
        }
        boolean cambiato = forno.fuoco > 0 || forno.calore > 0 || forno.progresso > 0;
        boolean acceso = forno.fuoco > 0;
        if (acceso) {
            forno.fuoco--;
            forno.calore = Math.min(CALORE_MASSIMO, forno.calore + 1);
        } else {
            forno.calore = Math.max(0, forno.calore - RAFFREDDAMENTO);
        }
        if (acceso && puoCuocere) {
            forno.durata = ricetta.getCookingTime();
            forno.progresso += forno.velocita();
            if (forno.progresso >= forno.durata * SCALA) {
                forno.progresso = 0;
                forno.esperienza += ricetta.getExperience();
                ItemStack uscita = forno.oggetti.get(USCITA);
                if (uscita.isEmpty()) {
                    forno.oggetti.set(USCITA, prodotto.copy());
                } else {
                    uscita.grow(prodotto.getCount());
                }
                forno.oggetti.get(INGRESSO).shrink(1);
            }
        } else {
            forno.progresso = puoCuocere ? Math.max(0, forno.progresso - 2 * SCALA) : 0;
        }
        if (stato.getValue(BloccoFornoGas.LIT) != acceso) {
            level.setBlock(pos, stato.setValue(BloccoFornoGas.LIT, acceso), Block.UPDATE_ALL);
        }
        if (cambiato) {
            forno.setChanged();
        }
    }

    private boolean cePosto(ItemStack prodotto) {
        ItemStack uscita = oggetti.get(USCITA);
        return uscita.isEmpty() || ItemStack.isSameItemSameTags(uscita, prodotto)
                && uscita.getCount() + prodotto.getCount() <= uscita.getMaxStackSize();
    }

    /** Consegna l'esperienza accumulata, come fa la fornace. */
    void daiEsperienza(ServerLevel level, Vec3 dove) {
        int intera = (int) esperienza;
        if (level.random.nextFloat() < esperienza - intera) {
            intera++;
        }
        esperienza = 0;
        if (intera > 0) {
            ExperienceOrb.award(level, dove, intera);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, oggetti);
        tag.putInt("fuoco", fuoco);
        tag.putInt("calore", calore);
        tag.putInt("progresso", progresso);
        tag.putFloat("esperienza", esperienza);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        oggetti.clear();
        ContainerHelper.loadAllItems(tag, oggetti);
        fuoco = tag.getInt("fuoco");
        calore = tag.getInt("calore");
        progresso = tag.getInt("progresso");
        esperienza = tag.getFloat("esperienza");
    }

    // --- Tramogge: si carica da ogni lato, si scarica da sotto ---

    @Override
    public int[] getSlotsForFace(Direction lato) {
        return lato == Direction.DOWN ? SOLO_USCITA : SOLO_INGRESSO;
    }

    @Override
    public boolean canPlaceItemThroughFace(int posto, ItemStack pila, Direction lato) {
        return canPlaceItem(posto, pila);
    }

    @Override
    public boolean canTakeItemThroughFace(int posto, ItemStack pila, Direction lato) {
        return posto == USCITA;
    }

    @Override
    public boolean canPlaceItem(int posto, ItemStack pila) {
        return posto == INGRESSO;
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> capacita, Direction lato) {
        if (capacita == ForgeCapabilities.ITEM_HANDLER && lato != null && !isRemoved()) {
            return lati[lato.ordinal()].cast();
        }
        return super.getCapability(capacita, lato);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        for (LazyOptional<?> lato : lati) {
            lato.invalidate();
        }
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        lati = SidedInvWrapper.create(this, Direction.values());
    }

    @Override
    public int getContainerSize() {
        return oggetti.size();
    }

    @Override
    public boolean isEmpty() {
        return oggetti.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public ItemStack getItem(int posto) {
        return oggetti.get(posto);
    }

    @Override
    public ItemStack removeItem(int posto, int quanti) {
        setChanged();
        return ContainerHelper.removeItem(oggetti, posto, quanti);
    }

    @Override
    public ItemStack removeItemNoUpdate(int posto) {
        return ContainerHelper.takeItem(oggetti, posto);
    }

    @Override
    public void setItem(int posto, ItemStack pila) {
        if (posto == INGRESSO && !ItemStack.isSameItemSameTags(pila, oggetti.get(posto))) {
            progresso = 0;
        }
        oggetti.set(posto, pila);
        setChanged();
    }

    @Override
    public boolean stillValid(Player giocatore) {
        return Container.stillValidBlockEntity(this, giocatore);
    }

    @Override
    public void clearContent() {
        oggetti.clear();
    }

    @Override
    public Component getDisplayName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory zaino, Player giocatore) {
        return new FornoGasMenu(id, zaino, this, dati);
    }
}
