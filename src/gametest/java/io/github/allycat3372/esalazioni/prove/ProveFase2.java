package io.github.allycat3372.esalazioni.prove;

import static io.github.allycat3372.esalazioni.prove.ProveGas.VUOTA;
import static io.github.allycat3372.esalazioni.prove.ProveGas.metti;
import static io.github.allycat3372.esalazioni.prove.ProveGas.riempi;
import static io.github.allycat3372.esalazioni.prove.ProveGas.somma;
import static io.github.allycat3372.esalazioni.prove.ProveGas.stanza;
import static io.github.allycat3372.esalazioni.prove.ProveGas.uguale;
import static io.github.allycat3372.esalazioni.prove.ProveGas.vero;

import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.macchine.AspiratoreEntity;
import io.github.allycat3372.esalazioni.macchine.BloccoMacchina;
import io.github.allycat3372.esalazioni.macchine.BloccoPompa;
import io.github.allycat3372.esalazioni.macchine.DepositoEntity;
import io.github.allycat3372.esalazioni.macchine.FornoGasEntity;
import io.github.allycat3372.esalazioni.macchine.LanternaGas;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Criteri di verifica della Fase 2. */
@GameTestHolder(Esalazioni.MODID)
@PrefixGameTestTemplate(false)
public class ProveFase2 {

    // --- Attrezzi ---

    static ServerPlayer giocatore(GameTestHelper t, ItemStack inMano) {
        ServerPlayer g = FakePlayerFactory.getMinecraft(t.getLevel());
        g.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        g.getInventory().clearContent();
        g.setPos(t.absoluteVec(new Vec3(1.5, 1, 1.5)));
        g.setItemInHand(InteractionHand.MAIN_HAND, inMano);
        return g;
    }

    private static void usa(GameTestHelper t, ServerPlayer g, BlockPos pos) {
        BlockPos p = t.absolutePos(pos);
        g.gameMode.useItemOn(g, t.getLevel(), g.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
    }

    private static BlockPos p(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    private static void blocco(GameTestHelper t, Block b, int x, int y, int z) {
        // Come un blocco piazzato davvero: i tubi guardano i vicini.
        BlockPos pos = t.absolutePos(p(x, y, z));
        t.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(b.defaultBlockState(), t.getLevel(), pos));
    }

    private static void pompaVersoEst(GameTestHelper t, int x, int y, int z) {
        t.setBlock(p(x, y, z), Registri.POMPA.get().defaultBlockState().setValue(BloccoPompa.FACING, Direction.EAST));
    }

    private static DepositoEntity deposito(GameTestHelper t, int x, int y, int z) {
        return (DepositoEntity) t.getBlockEntity(p(x, y, z));
    }

    /** Gas di un tipo ovunque: in aria, nei tubi e nei depositi. */
    private static int ovunque(GameTestHelper t, TipoGas tipo) {
        return somma(t, tipo, 0, 12) + chiuso(t, tipo);
    }

    private static int chiuso(GameTestHelper t, TipoGas tipo) {
        int s = 0;
        for (BlockPos q : BlockPos.betweenClosed(0, 0, 0, 12, 12, 12)) {
            if (t.getLevel().getBlockEntity(t.absolutePos(q)) instanceof DepositoEntity d && d.gas() == tipo) {
                s += d.quantita();
            }
        }
        return s;
    }

    private static int oggettiATerra(GameTestHelper t, net.minecraft.world.item.Item oggetto) {
        AABB zona = new AABB(t.absolutePos(BlockPos.ZERO), t.absolutePos(p(13, 13, 13)));
        return t.getLevel().getEntitiesOfClass(ItemEntity.class, zona, e -> e.getItem().is(oggetto)).stream()
                .mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static BloccoMacchina.Spia spia(GameTestHelper t, int x, int y, int z) {
        return t.getBlockState(p(x, y, z)).getValue(BloccoMacchina.SPIA);
    }

    private static Mob creatura(GameTestHelper t, TipoGas tipo) {
        stanza(t, 4, 5, 4);
        riempi(t, tipo, 1, 1, 1, 3, 4, 3);
        return t.spawnWithNoFreeWill(EntityType.VILLAGER, p(2, 1, 2));
    }

    // --- F2.1 Gas ---

    @GameTest(template = VUOTA, timeoutTicks = 100, batch = "giocatoreFinto")
    public static void ilMineraleDiCarboneLiberaPolvere(GameTestHelper t) {
        stanza(t, 6, 5, 6);
        t.setBlock(p(2, 2, 2), Blocks.COAL_ORE);
        t.setBlock(p(4, 2, 4), Blocks.DEEPSLATE_COAL_ORE);
        ItemStack tocco = new ItemStack(Items.IRON_PICKAXE);
        tocco.enchant(Enchantments.SILK_TOUCH, 1);
        vero(t, "minerale non rotto", giocatore(t, tocco).gameMode.destroyBlock(t.absolutePos(p(2, 2, 2))));
        t.runAfterDelay(3, () -> {
            uguale(t, "polvere con Tocco di velluto", 0, somma(t, TipoGas.POLVERE_CARBONE, 0, 12));
            giocatore(t, new ItemStack(Items.IRON_PICKAXE)).gameMode.destroyBlock(t.absolutePos(p(4, 2, 4)));
        });
        t.runAfterDelay(5, () -> {
            uguale(t, "polvere", 4, somma(t, TipoGas.POLVERE_CARBONE, 0, 12));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 700)
    public static void laPolvereGalleggiaPoiSiDeposita(GameTestHelper t) {
        stanza(t, 6, 8, 6);
        riempi(t, TipoGas.POLVERE_CARBONE, 2, 4, 2, 4, 4, 4);
        t.runAfterDelay(20, () -> {
            // Si allarga in ogni direzione, ma non cade e non sale come gli altri gas.
            int totale = somma(t, TipoGas.POLVERE_CARBONE, 0, 12);
            vero(t, "sparita subito", totale > 0);
            uguale(t, "caduta o salita", totale, somma(t, TipoGas.POLVERE_CARBONE, 2, 6));
            vero(t, "strato iniziale vuoto", somma(t, TipoGas.POLVERE_CARBONE, 4, 4) > totale / 3);
        });
        t.runAfterDelay(600, () -> {
            uguale(t, "polvere dopo 30 secondi", 0, somma(t, TipoGas.POLVERE_CARBONE, 0, 12));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laPolvereEsplode(GameTestHelper t) {
        stanza(t, 8, 6, 8);
        t.setBlock(p(4, 1, 6), Blocks.DIRT);
        riempi(t, TipoGas.POLVERE_CARBONE, 3, 1, 3, 5, 1, 5);
        t.setBlock(p(2, 1, 4), Blocks.TORCH);
        t.runAfterDelay(100, () -> {
            uguale(t, "polvere non esplosa", 0, somma(t, TipoGas.POLVERE_CARBONE, 0, 12));
            vero(t, "terra intatta", !t.getBlockState(p(4, 1, 6)).is(Blocks.DIRT));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 500)
    public static void laMofetaScendeESpegneLeTorce(GameTestHelper t) {
        stanza(t, 6, 6, 6);
        t.setBlock(p(1, 1, 1), Blocks.TORCH);
        t.setBlock(p(5, 1, 5), Blocks.SOUL_TORCH);
        riempi(t, TipoGas.MOFETA, 2, 4, 2, 4, 5, 4);
        t.runAfterDelay(400, () -> {
            uguale(t, "mofeta sul pavimento", 144, somma(t, TipoGas.MOFETA, 1, 1));
            t.assertBlockNotPresent(Blocks.TORCH, p(1, 1, 1));
            uguale(t, "torce a terra", 1, oggettiATerra(t, Items.TORCH));
            uguale(t, "torce dell'anima a terra", 1, oggettiATerra(t, Items.SOUL_TORCH));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laMofetaSoffocaInFretta(GameTestHelper t) {
        Mob m = creatura(t, TipoGas.MOFETA);
        t.runAfterDelay(120, () -> { // con il gas roggio a questo punto c'è ancora aria
            vero(t, "nessun danno", m.getHealth() < m.getMaxHealth());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 300)
    public static void acquaSuLavaFaVapore(GameTestHelper t) {
        stanza(t, 8, 8, 4);
        t.setBlock(p(1, 1, 2), Blocks.LAVA);
        t.setBlock(p(6, 1, 2), Blocks.WATER);
        AtomicInteger massimo = new AtomicInteger();
        AtomicInteger inAlto = new AtomicInteger();
        t.onEachTick(() -> {
            massimo.set(Math.max(massimo.get(), somma(t, TipoGas.VAPORE, 0, 12)));
            inAlto.set(Math.max(inAlto.get(), somma(t, TipoGas.VAPORE, 4, 7)));
        });
        t.runAfterDelay(280, () -> {
            vero(t, "nessun vapore", massimo.get() > 0);
            vero(t, "il vapore non sale", inAlto.get() > 0);
            uguale(t, "vapore non dissipato", 0, somma(t, TipoGas.VAPORE, 0, 12));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 100)
    public static void ilVaporeScotta(GameTestHelper t) {
        Mob m = creatura(t, TipoGas.VAPORE);
        t.runAfterDelay(45, () -> {
            vero(t, "nessuna ustione", m.getHealth() < m.getMaxHealth());
            uguale(t, "aria", m.getMaxAirSupply(), m.getAirSupply());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 100)
    public static void ilVaporeAcidoCorrode(GameTestHelper t) {
        Mob m = creatura(t, TipoGas.VAPORE_ACIDO);
        t.runAfterDelay(45, () -> {
            vero(t, "nessun danno", m.getHealth() < m.getMaxHealth());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 300)
    public static void iFumiNitrosiAvvelenano(GameTestHelper t) {
        Mob m = creatura(t, TipoGas.FUMI_NITROSI);
        t.runAfterDelay(200, () -> {
            vero(t, "non avvelenato", m.hasEffect(MobEffects.POISON));
            vero(t, "nessun danno", m.getHealth() < m.getMaxHealth());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 2000)
    public static void fumiNitrosiConAcquaDiventanoAcido(GameTestHelper t) {
        stanza(t, 6, 8, 6);
        for (BlockPos q : BlockPos.betweenClosed(1, 1, 1, 5, 1, 5)) {
            t.setBlock(q, Blocks.WATER);
        }
        riempi(t, TipoGas.FUMI_NITROSI, 2, 6, 2, 4, 6, 4);
        AtomicInteger acido = new AtomicInteger();
        t.onEachTick(() -> acido.set(Math.max(acido.get(), somma(t, TipoGas.VAPORE_ACIDO, 0, 12))));
        // Il vapore acido svanisce un po' alla volta, a caso: si aspetta che sia finito.
        t.succeedWhen(() -> {
            vero(t, "nessun vapore acido", acido.get() > 0);
            uguale(t, "fumi rimasti", 0, somma(t, TipoGas.FUMI_NITROSI, 0, 12));
            uguale(t, "acido non dissipato", 0, somma(t, TipoGas.VAPORE_ACIDO, 0, 12));
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void bloccoOAcquaSpostanoIlGas(GameTestHelper t) {
        stanza(t, 6, 5, 6);
        riempi(t, TipoGas.GRISU, 1, 4, 1, 5, 4, 5);
        t.setBlock(p(3, 4, 3), Blocks.STONE);
        t.runAfterDelay(20, () -> {
            uguale(t, "grisù dopo il blocco", 200, somma(t, TipoGas.GRISU, 0, 12));
            t.setBlock(p(1, 4, 1), Blocks.WATER);
        });
        t.runAfterDelay(120, () -> {
            uguale(t, "grisù dopo l'acqua", 200, somma(t, TipoGas.GRISU, 0, 12));
            t.succeed();
        });
    }

    // --- F2.2 Macchine ---

    /** Stanza con gas, aspiratore nel muro, tubi con curve, serbatoio fuori. */
    private static void impianto(GameTestHelper t, TipoGas tipo) {
        stanza(t, 5, 5, 5);
        blocco(t, Registri.ASPIRATORE.get(), 5, 3, 3);
        blocco(t, Registri.TUBO.get(), 6, 3, 3);
        blocco(t, Registri.TUBO.get(), 7, 3, 3);
        blocco(t, Registri.TUBO.get(), 7, 2, 3);
        blocco(t, Registri.TUBO.get(), 7, 1, 3);
        blocco(t, Registri.SERBATOIO.get(), 8, 1, 3);
        riempi(t, tipo, 3, 2, 2, 4, 3, 3); // 64 unità
    }

    @GameTest(template = VUOTA, timeoutTicks = 1300)
    public static void aspiratoreTubiSerbatoioConservano(GameTestHelper t) {
        impianto(t, TipoGas.GAS_ROGGIO);
        riempi(t, TipoGas.GAS_ROGGIO, 1, 1, 1, 4, 1, 1); // 96 in tutto: più di quanto sta nel serbatoio
        t.onEachTick(() -> uguale(t, "gas totale", 96, ovunque(t, TipoGas.GAS_ROGGIO)));
        t.runAfterDelay(1200, () -> {
            uguale(t, "nel serbatoio", 64, deposito(t, 8, 1, 3).quantita());
            uguale(t, "nel tubo vicino al serbatoio", 4, deposito(t, 7, 1, 3).quantita());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 500)
    public static void redstoneFermaTutto(GameTestHelper t) {
        impianto(t, TipoGas.GAS_ROGGIO);
        t.setBlock(p(5, 4, 3), Blocks.REDSTONE_BLOCK);
        deposito(t, 8, 1, 3).inserisci(TipoGas.GAS_ROGGIO, 40, false);
        pompaVersoEst(t, 9, 1, 3);
        blocco(t, Registri.SERBATOIO.get(), 10, 1, 3);
        t.setBlock(p(9, 2, 3), Blocks.REDSTONE_BLOCK);
        t.runAfterDelay(100, () -> {
            uguale(t, "aspirato con redstone", 64, somma(t, TipoGas.GAS_ROGGIO, 0, 12));
            uguale(t, "pompato con redstone", 0, deposito(t, 10, 1, 3).quantita());
            vero(t, "spie", spia(t, 5, 3, 3) == BloccoMacchina.Spia.FERMA && spia(t, 9, 1, 3) == BloccoMacchina.Spia.FERMA);
            t.setBlock(p(5, 4, 3), Blocks.OBSIDIAN);
            t.setBlock(p(9, 2, 3), Blocks.AIR);
        });
        t.runAfterDelay(200, () -> {
            vero(t, "aspiratore non riparte", somma(t, TipoGas.GAS_ROGGIO, 0, 12) < 64);
            vero(t, "pompa non riparte", deposito(t, 10, 1, 3).quantita() > 0);
            uguale(t, "totale", 104, ovunque(t, TipoGas.GAS_ROGGIO));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 300)
    public static void pompaBloccataSiFermaELoSegnala(GameTestHelper t) {
        blocco(t, Registri.SERBATOIO.get(), 1, 1, 1);
        deposito(t, 1, 1, 1).inserisci(TipoGas.GRISU, 64, false);
        pompaVersoEst(t, 2, 1, 1);
        blocco(t, Registri.TUBO.get(), 3, 1, 1);
        blocco(t, Registri.TUBO.get(), 4, 1, 1);
        t.runAfterDelay(100, () -> {
            uguale(t, "nei tubi", 4, deposito(t, 3, 1, 1).quantita());
            uguale(t, "nei tubi", 4, deposito(t, 4, 1, 1).quantita());
            uguale(t, "nel serbatoio", 56, deposito(t, 1, 1, 1).quantita());
            vero(t, "spia: " + spia(t, 2, 1, 1), spia(t, 2, 1, 1) == BloccoMacchina.Spia.OSTRUITA);
            t.setBlock(p(4, 1, 1), Blocks.STONE); // tubo tolto: le sue 4 unità escono
        });
        t.runAfterDelay(105, () -> {
            uguale(t, "liberato dal tubo rotto", 4, somma(t, TipoGas.GRISU, 0, 12));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void pompaSpingeInAria(GameTestHelper t) {
        stanza(t, 8, 4, 2);
        blocco(t, Registri.SERBATOIO.get(), 1, 1, 1);
        deposito(t, 1, 1, 1).inserisci(TipoGas.GAS_ROGGIO, 24, false);
        pompaVersoEst(t, 2, 1, 1);
        t.runAfterDelay(150, () -> {
            // 24 unità: con di più il pendio a riposo (8,7,6,5,4) riempirebbe la cella davanti alla pompa.
            uguale(t, "uscito", 24, somma(t, TipoGas.GAS_ROGGIO, 0, 12));
            uguale(t, "rimasto", 0, deposito(t, 1, 1, 1).quantita());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 300)
    public static void unSoloGasPerRete(GameTestHelper t) {
        blocco(t, Registri.SERBATOIO.get(), 1, 1, 1);
        blocco(t, Registri.SERBATOIO.get(), 1, 1, 3);
        deposito(t, 1, 1, 1).inserisci(TipoGas.GRISU, 20, false);
        deposito(t, 1, 1, 3).inserisci(TipoGas.MOFETA, 20, false);
        pompaVersoEst(t, 2, 1, 1);
        pompaVersoEst(t, 2, 1, 3);
        for (int z = 1; z <= 3; z++) {
            blocco(t, Registri.TUBO.get(), 3, 1, z);
        }
        t.runAfterDelay(100, () -> {
            uguale(t, "un gas nella rete, l'altro fuori", 28, deposito(t, 1, 1, 1).quantita()
                    + deposito(t, 1, 1, 3).quantita());
            TipoGas nellaRete = deposito(t, 3, 1, 1).gas();
            for (int z = 1; z <= 3; z++) {
                vero(t, "gas mescolati", deposito(t, 3, 1, z).gas() == nellaRete);
            }
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 700, batch = "sovrapressione")
    public static void sovrapressioneFaScoppiareLaPompa(GameTestHelper t) {
        stanza(t, 5, 4, 4);
        blocco(t, Registri.SERBATOIO.get(), 1, 1, 1);
        deposito(t, 1, 1, 1).inserisci(TipoGas.MOFETA, 64, false);
        pompaVersoEst(t, 2, 1, 1);
        t.setBlock(p(3, 1, 1), Blocks.OBSIDIAN);
        t.runAfterDelay(500, () -> t.assertBlockPresent(Registri.POMPA.get(), p(2, 1, 1)));
        t.runAfterDelay(650, () -> {
            t.assertBlockNotPresent(Registri.POMPA.get(), p(2, 1, 1));
            t.succeed();
        });
    }

    @BeforeBatch(batch = "sovrapressione")
    public static void accendiSovrapressione(ServerLevel level) {
        Config.SOVRAPRESSIONE.set(true);
    }

    @AfterBatch(batch = "sovrapressione")
    public static void spegniSovrapressione(ServerLevel level) {
        Config.SOVRAPRESSIONE.set(false);
    }

    @GameTest(template = VUOTA, timeoutTicks = 300, batch = "giocatoreFinto")
    public static void filtroDellAspiratore(GameTestHelper t) {
        stanza(t, 6, 6, 6);
        blocco(t, Registri.ASPIRATORE.get(), 3, 3, 3);
        blocco(t, Registri.SERBATOIO.get(), 3, 4, 3);
        riempi(t, TipoGas.GRISU, 2, 4, 2, 2, 4, 4);
        riempi(t, TipoGas.MOFETA, 4, 3, 2, 4, 3, 4);
        ServerPlayer g = giocatore(t, new ItemStack(Registri.AMPOLLE.get(TipoGas.GRISU).get()));
        usa(t, g, p(3, 3, 3));
        AspiratoreEntity a = (AspiratoreEntity) t.getBlockEntity(p(3, 3, 3));
        vero(t, "filtro non impostato", a.filtro() == TipoGas.GRISU);
        vero(t, "ampolla consumata", g.getMainHandItem().is(Registri.AMPOLLE.get(TipoGas.GRISU).get()));
        t.runAfterDelay(200, () -> {
            uguale(t, "mofeta", 24, somma(t, TipoGas.MOFETA, 0, 12));
            vero(t, "grisù non raccolto", deposito(t, 3, 4, 3).gas() == TipoGas.GRISU);
            uguale(t, "grisù in tutto", 24, ovunque(t, TipoGas.GRISU));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 100, batch = "giocatoreFinto")
    public static void serbatoioAmpolleComparatoreERottura(GameTestHelper t) {
        stanza(t, 6, 5, 6);
        blocco(t, Registri.SERBATOIO.get(), 3, 1, 3);
        ItemStack piene = new ItemStack(Registri.AMPOLLE.get(TipoGas.MOFETA).get(), 8);
        ServerPlayer g = giocatore(t, piene);
        BlockState vuoto = t.getBlockState(p(3, 1, 3));
        uguale(t, "comparatore vuoto", 0, vuoto.getAnalogOutputSignal(t.getLevel(), t.absolutePos(p(3, 1, 3))));
        for (int i = 0; i < 8; i++) {
            usa(t, g, p(3, 1, 3));
        }
        uguale(t, "contenuto", 32, deposito(t, 3, 1, 3).quantita());
        uguale(t, "comparatore a metà", 8,
                t.getBlockState(p(3, 1, 3)).getAnalogOutputSignal(t.getLevel(), t.absolutePos(p(3, 1, 3))));
        uguale(t, "bottiglie restituite", 8, g.getInventory().countItem(Items.GLASS_BOTTLE));
        g.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Registri.AMPOLLE.get(TipoGas.GRISU).get()));
        usa(t, g, p(3, 1, 3));
        uguale(t, "un altro gas entra", 32, deposito(t, 3, 1, 3).quantita());
        g.getInventory().clearContent();
        g.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.GLASS_BOTTLE));
        usa(t, g, p(3, 1, 3));
        uguale(t, "dopo il prelievo", 28, deposito(t, 3, 1, 3).quantita());
        vero(t, "ampolla riempita", g.getMainHandItem().is(Registri.AMPOLLE.get(TipoGas.MOFETA).get()));
        g.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_PICKAXE));
        g.gameMode.destroyBlock(t.absolutePos(p(3, 1, 3)));
        t.runAfterDelay(2, () -> {
            uguale(t, "gas perso nell'aria", 0, somma(t, TipoGas.MOFETA, 0, 12));
            AABB zona = new AABB(t.absolutePos(p(0, 0, 0)), t.absolutePos(p(7, 7, 7)));
            ItemEntity caduto = t.getLevel().getEntitiesOfClass(ItemEntity.class, zona).stream()
                    .filter(e -> e.getItem().is(Registri.SERBATOIO.get().asItem())).findFirst().orElse(null);
            vero(t, "serbatoio non caduto", caduto != null);
            g.setItemInHand(InteractionHand.MAIN_HAND, caduto.getItem().copy());
            caduto.discard();
            usa(t, g, p(5, 0, 5));
            uguale(t, "contenuto dopo averlo ripiazzato", 28, deposito(t, 5, 1, 5).quantita());
            vero(t, "gas dopo averlo ripiazzato", deposito(t, 5, 1, 5).gas() == TipoGas.MOFETA);
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 400, batch = "molteMacchine")
    public static void molteMacchineCostanoPoco(GameTestHelper t) {
        // 7 piani: aspiratori, pompe, tubi tutti collegati fra loro, serbatoi.
        int macchine = 0;
        int tubi = 0;
        for (int y = 0; y < 13; y += 2) {
            for (int z = 0; z < 13; z++) {
                for (int x = 0; x < 13; x++) {
                    if (x == 0) {
                        blocco(t, Registri.ASPIRATORE.get(), x, y, z);
                        macchine++;
                    } else if (x == 5 || x == 9) {
                        pompaVersoEst(t, x, y, z);
                        macchine++;
                    } else if (x == 12) {
                        blocco(t, Registri.SERBATOIO.get(), x, y, z);
                    } else {
                        blocco(t, Registri.TUBO.get(), x, y, z);
                        tubi++;
                    }
                }
            }
        }
        int nMacchine = macchine;
        int nTubi = tubi;
        riempi(t, TipoGas.GRISU, 0, 1, 0, 3, 1, 12);
        riempi(t, TipoGas.GRISU, 0, 7, 0, 3, 7, 12);
        ProveGas.Misure.azzera();
        t.runAfterDelay(200, () -> {
            double media = ProveGas.Misure.totale / 1e6 / Math.max(1, ProveGas.Misure.tick);
            ProveGas.LOG.info("MISURA {} macchine e {} tubi: media {} ms per tick, peggiore {} ms", nMacchine, nTubi,
                    String.format("%.2f", media), ProveGas.Misure.peggiore / 1_000_000);
            vero(t, "niente nei serbatoi", chiuso(t, TipoGas.GRISU) > 0);
            vero(t, "media troppo alta: " + media, media < 10);
            for (BlockPos q : BlockPos.betweenClosed(0, 0, 0, 12, 12, 12)) {
                t.setBlock(q, Blocks.AIR);
            }
        });
        t.runAfterDelay(202, () -> {
            for (BlockPos q : BlockPos.betweenClosed(-8, 0, -8, 20, 40, 20)) {
                if (t.getBlockState(q).getBlock() instanceof io.github.allycat3372.esalazioni.gas.BloccoGas) {
                    t.setBlock(q, Blocks.AIR);
                }
            }
            t.succeed();
        });
    }

    // --- F2.3 Luce e protezione ---

    @GameTest(template = VUOTA, timeoutTicks = 100, batch = "giocatoreFinto")
    public static void lanternaSicuraNelGrisu(GameTestHelper t) {
        stanza(t, 5, 4, 5);
        t.setBlock(p(2, 1, 2), Registri.LANTERNA.get());
        riempi(t, TipoGas.GRISU, 1, 2, 1, 4, 3, 4);
        ServerPlayer g = giocatore(t, new ItemStack(Registri.AMPOLLE.get(TipoGas.GRISU).get()));
        usa(t, g, p(2, 1, 2));
        BlockPos dove = t.absolutePos(p(2, 1, 2));
        uguale(t, "luce", 15, t.getBlockState(p(2, 1, 2)).getLightEmission(t.getLevel(), dove));
        vero(t, "bottiglia non restituita", g.getMainHandItem().is(Items.GLASS_BOTTLE));
        vero(t, "nessun consumo programmato",
                t.getLevel().getBlockTicks().hasScheduledTick(dove, Registri.LANTERNA.get()));
        uguale(t, "durata in tick", 12000, LanternaGas.TICK_PER_UNITA * 4);
        t.runAfterDelay(80, () -> {
            uguale(t, "grisù bruciato", 32 * 8, somma(t, TipoGas.GRISU, 0, 12));
            for (int i = 0; i < 4; i++) { // i quattro consumi, senza aspettare dieci minuti
                uguale(t, "luce prima del consumo " + i, 15,
                        t.getBlockState(p(2, 1, 2)).getLightEmission(t.getLevel(), dove));
                t.getBlockState(p(2, 1, 2)).tick(t.getLevel(), dove, t.getLevel().random);
            }
            uguale(t, "luce a gas finito", 0, t.getBlockState(p(2, 1, 2)).getLightEmission(t.getLevel(), dove));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 300)
    public static void mascheraDiFerroFiltraTutto(GameTestHelper t) {
        stanza(t, 9, 5, 4);
        for (BlockPos q : BlockPos.betweenClosed(4, 1, 1, 4, 4, 3)) {
            t.setBlock(q, Blocks.OBSIDIAN);
        }
        riempi(t, TipoGas.GAS_ROGGIO, 1, 1, 1, 3, 4, 3);
        riempi(t, TipoGas.MOFETA, 5, 1, 1, 8, 4, 3);
        Mob roggio = t.spawnWithNoFreeWill(EntityType.VILLAGER, p(2, 1, 2));
        Mob mofeta = t.spawnWithNoFreeWill(EntityType.VILLAGER, p(6, 1, 2));
        Mob stoffa = t.spawnWithNoFreeWill(EntityType.VILLAGER, p(7, 1, 2));
        roggio.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Registri.MASCHERA_FERRO.get()));
        mofeta.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Registri.MASCHERA_FERRO.get()));
        stoffa.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Registri.MASCHERA_STOFFA.get()));
        t.runAfterDelay(250, () -> {
            vero(t, "ferro: effetti presenti",
                    roggio.getActiveEffects().isEmpty() && mofeta.getActiveEffects().isEmpty());
            vero(t, "ferro: ferito", roggio.getHealth() == roggio.getMaxHealth()
                    && mofeta.getHealth() == mofeta.getMaxHealth());
            vero(t, "stoffa: il rallentamento deve restare", stoffa.hasEffect(MobEffects.MOVEMENT_SLOWDOWN));
            vero(t, "usura", mofeta.getItemBySlot(EquipmentSlot.HEAD).getDamageValue() > 0);
            vero(t, "durata", Registri.MASCHERA_FERRO.get().getMaxDamage() > Registri.MASCHERA_STOFFA.get().getMaxDamage());
            t.succeed();
        });
    }

    // --- F2.4 Forno ---

    @GameTest(template = VUOTA, timeoutTicks = 3200, batch = "forno")
    public static void fornoCuoceConIlGasDeiTubi(GameTestHelper t) {
        blocco(t, Registri.SERBATOIO.get(), 1, 2, 1);
        deposito(t, 1, 2, 1).inserisci(TipoGas.GRISU, 64, false);
        pompaVersoEst(t, 2, 2, 1);
        blocco(t, Registri.TUBO.get(), 3, 2, 1);
        blocco(t, Registri.TUBO.get(), 4, 2, 1);
        blocco(t, Registri.FORNO.get(), 5, 2, 1);
        t.setBlock(p(5, 1, 1), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        FornoGasEntity forno = (FornoGasEntity) t.getBlockEntity(p(5, 2, 1));
        forno.setItem(FornoGasEntity.INGRESSO, new ItemStack(Items.RAW_IRON, 64));
        // Un secondo forno senza gas: non deve cuocere.
        blocco(t, Registri.FORNO.get(), 9, 2, 1);
        FornoGasEntity senzaGas = (FornoGasEntity) t.getBlockEntity(p(9, 2, 1));
        senzaGas.setItem(FornoGasEntity.INGRESSO, new ItemStack(Items.RAW_IRON, 8));
        uguale(t, "velocità da freddo", 100, forno.velocita());
        t.runAfterDelay(260, () -> {
            int cotti = 64 - forno.getItem(FornoGasEntity.INGRESSO).getCount();
            vero(t, "all'inizio va come una fornace: " + cotti, cotti == 1);
            vero(t, "ferro nella tramoggia",
                    ((HopperBlockEntity) t.getBlockEntity(p(5, 1, 1))).countItem(Items.IRON_INGOT) == 1);
        });
        AtomicInteger prima = new AtomicInteger();
        t.runAfterDelay(2500, () -> {
            uguale(t, "velocità massima", 300, forno.velocita());
            prima.set(forno.getItem(FornoGasEntity.INGRESSO).getCount());
        });
        t.runAfterDelay(3100, () -> {
            int cotti = prima.get() - forno.getItem(FornoGasEntity.INGRESSO).getCount();
            vero(t, "in 600 tick dovrebbe cuocerne circa 9: " + cotti, cotti >= 8 && cotti <= 9);
            uguale(t, "cotti senza gas", 8, senzaGas.getItem(FornoGasEntity.INGRESSO).getCount());
            t.succeed();
        });
    }
}
