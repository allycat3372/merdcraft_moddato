package io.github.allycat3372.esalazioni.prove;

import com.electronwill.nightconfig.core.file.FileWatcher;
import com.mojang.logging.LogUtils;
import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.Combustione;
import io.github.allycat3372.esalazioni.gas.Effetti;
import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.mondo.SaccaGas;
import io.github.allycat3372.esalazioni.oggetti.Ampolla;
import io.github.allycat3372.esalazioni.oggetti.Rilevatore;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.AfterBatch;
import net.minecraft.gametest.framework.BeforeBatch;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import org.slf4j.Logger;

/** Criteri di verifica della Fase 1. Ogni prova lavora in uno spazio vuoto di 13x13x13. */
@GameTestHolder(Esalazioni.MODID)
@PrefixGameTestTemplate(false)
public class ProveGas {
    static final Logger LOG = LogUtils.getLogger();
    static final String VUOTA = "vuota";

    // --- Attrezzi ---

    /** Stanza vuota chiusa da ossidiana (a prova di esplosione); gli estremi sono i muri. */
    static void stanza(GameTestHelper t, int x2, int y2, int z2) {
        for (BlockPos p : BlockPos.betweenClosed(0, 0, 0, x2, y2, z2)) {
            boolean muro = p.getX() == 0 || p.getY() == 0 || p.getZ() == 0
                    || p.getX() == x2 || p.getY() == y2 || p.getZ() == z2;
            t.setBlock(p, muro ? Blocks.OBSIDIAN : Blocks.AIR);
        }
    }

    static void metti(GameTestHelper t, TipoGas tipo, int quantita, int x, int y, int z) {
        t.setBlock(new BlockPos(x, y, z), MotoGas.blocco(tipo).con(quantita));
    }

    static void riempi(GameTestHelper t, TipoGas tipo, int x1, int y1, int z1, int x2, int y2, int z2) {
        for (BlockPos p : BlockPos.betweenClosed(x1, y1, z1, x2, y2, z2)) {
            t.setBlock(p, MotoGas.blocco(tipo).con(8));
        }
    }

    static int unita(BlockState stato, TipoGas tipo) {
        return stato.is(MotoGas.blocco(tipo)) ? stato.getValue(BloccoGas.CONCENTRAZIONE) : 0;
    }

    static int somma(GameTestHelper t, TipoGas tipo, int yMin, int yMax) {
        int s = 0;
        for (BlockPos p : BlockPos.betweenClosed(0, yMin, 0, 12, yMax, 12)) {
            s += unita(t.getBlockState(p), tipo);
        }
        return s;
    }

    static Map<BlockPos, BlockState> fotografia(GameTestHelper t) {
        Map<BlockPos, BlockState> m = new HashMap<>();
        for (BlockPos p : BlockPos.betweenClosed(0, 0, 0, 12, 12, 12)) {
            m.put(p.immutable(), t.getBlockState(p));
        }
        return m;
    }

    static void uguale(GameTestHelper t, String cosa, int atteso, int trovato) {
        if (atteso != trovato) {
            t.fail(cosa + ": atteso " + atteso + ", trovato " + trovato);
        }
    }

    static void vero(GameTestHelper t, String cosa, boolean condizione) {
        if (!condizione) {
            t.fail(cosa);
        }
    }

    // --- F1.1 Movimento ---

    @GameTest(template = VUOTA, timeoutTicks = 800)
    public static void grisuSalePoiSiFerma(GameTestHelper t) {
        stanza(t, 6, 5, 6);
        for (int x = 2; x <= 4; x++) {
            metti(t, TipoGas.GRISU, 8, x, 1, 3);
        }
        AtomicInteger diversi = new AtomicInteger();
        Map<BlockPos, BlockState> prima = new HashMap<>();
        t.runAfterDelay(600, () -> {
            uguale(t, "grisù in tutto", 24, somma(t, TipoGas.GRISU, 0, 12));
            uguale(t, "grisù sul soffitto", 24, somma(t, TipoGas.GRISU, 4, 4));
            prima.putAll(fotografia(t));
        });
        t.runAfterDelay(700, () -> {
            fotografia(t).forEach((p, s) -> diversi.addAndGet(prima.get(p) == s ? 0 : 1));
            uguale(t, "celle ancora in movimento", 0, diversi.get());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 800)
    public static void gasRoggioScendePoiSiFerma(GameTestHelper t) {
        stanza(t, 6, 5, 6);
        for (int x = 2; x <= 4; x++) {
            metti(t, TipoGas.GAS_ROGGIO, 8, x, 4, 3);
        }
        Map<BlockPos, BlockState> prima = new HashMap<>();
        t.runAfterDelay(600, () -> {
            uguale(t, "gas roggio in tutto", 24, somma(t, TipoGas.GAS_ROGGIO, 0, 12));
            uguale(t, "gas roggio sul pavimento", 24, somma(t, TipoGas.GAS_ROGGIO, 1, 1));
            prima.putAll(fotografia(t));
        });
        t.runAfterDelay(700, () -> {
            vero(t, "il gas roggio si muove ancora", prima.equals(fotografia(t)));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 800)
    public static void gasMescolatiConservanoLaQuantita(GameTestHelper t) {
        stanza(t, 12, 8, 12);
        RandomSource caso = RandomSource.create(42);
        int[] messi = new int[2];
        for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 11, 7, 11)) {
            int scelta = caso.nextInt(8);
            if (scelta < 2) {
                int q = 1 + caso.nextInt(8);
                t.setBlock(p, MotoGas.blocco(scelta == 0 ? TipoGas.GRISU : TipoGas.GAS_ROGGIO).con(q));
                messi[scelta] += q;
            }
        }
        // Controllo a ogni tick: nessun momento in cui il gas cresce o cala.
        t.onEachTick(() -> {
            if (t.getTick() % 10 == 0) {
                uguale(t, "grisù", messi[0], somma(t, TipoGas.GRISU, 0, 12));
                uguale(t, "gas roggio", messi[1], somma(t, TipoGas.GAS_ROGGIO, 0, 12));
            }
        });
        Map<BlockPos, BlockState> prima = new HashMap<>();
        t.runAfterDelay(600, () -> prima.putAll(fotografia(t)));
        t.runAfterDelay(700, () -> {
            vero(t, "dopo 30 secondi i gas si muovono ancora", prima.equals(fotografia(t)));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 1300)
    public static void fumoAllApertoSparisce(GameTestHelper t) {
        for (int x = 4; x <= 8; x++) {
            metti(t, TipoGas.FUMO, 8, x, 1, 6);
        }
        t.runAfterDelay(1200, () -> {
            BlockPos base = t.absolutePos(new BlockPos(6, 0, 6));
            int resto = 0;
            for (BlockPos p : BlockPos.betweenClosed(base.offset(-20, 0, -20), base.offset(20, 150, 20))) {
                resto += unita(t.getLevel().getBlockState(p), TipoGas.FUMO);
            }
            uguale(t, "fumo rimasto dopo un minuto", 0, resto);
            t.succeed();
        });
    }

    // --- F1.2 Fuoco ---

    @GameTest(template = VUOTA, timeoutTicks = 400)
    public static void torciaIncendiaTuttoIlGrisu(GameTestHelper t) {
        stanza(t, 12, 3, 3);
        riempi(t, TipoGas.GRISU, 2, 1, 1, 11, 2, 2);
        t.setBlock(new BlockPos(1, 1, 1), Blocks.TORCH);
        AtomicInteger fiamma = new AtomicInteger();
        t.onEachTick(() -> fiamma.set(Math.max(fiamma.get(), somma(t, TipoGas.GAS_ARDENTE, 0, 12))));
        t.runAfterDelay(200, () -> {
            uguale(t, "grisù non bruciato", 0, somma(t, TipoGas.GRISU, 0, 12));
            uguale(t, "fiamme ancora accese", 0, somma(t, TipoGas.GAS_ARDENTE, 0, 12));
            vero(t, "nessuna fiamma vista", fiamma.get() > 0);
            t.assertBlockPresent(Blocks.OBSIDIAN, new BlockPos(5, 0, 1));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 100)
    public static void soloIFaloAccesiInnescano(GameTestHelper t) {
        BlockState falo = Blocks.CAMPFIRE.defaultBlockState();
        vero(t, "falò acceso", Combustione.eInnesco(falo));
        vero(t, "falò spento",
                !Combustione.eInnesco(falo.setValue(net.minecraft.world.level.block.CampfireBlock.LIT, false)));
        vero(t, "lava", Combustione.eInnesco(Blocks.LAVA.defaultBlockState()));
        vero(t, "pietra", !Combustione.eInnesco(Blocks.STONE.defaultBlockState()));
        t.succeed();
    }

    private static void scoppioConTerra(GameTestHelper t, boolean siRompe) {
        stanza(t, 8, 6, 8);
        t.setBlock(new BlockPos(4, 1, 6), Blocks.DIRT);
        riempi(t, TipoGas.GAS_ROGGIO, 3, 1, 3, 5, 1, 5);
        t.setBlock(new BlockPos(2, 1, 4), Blocks.TORCH);
        t.runAfterDelay(100, () -> {
            uguale(t, "gas roggio non esploso", 0, somma(t, TipoGas.GAS_ROGGIO, 0, 12));
            vero(t, "blocco di terra " + (siRompe ? "intatto" : "distrutto"),
                    t.getBlockState(new BlockPos(4, 1, 6)).is(Blocks.DIRT) != siRompe);
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void gasRoggioEsplode(GameTestHelper t) {
        scoppioConTerra(t, true);
    }

    @GameTest(template = VUOTA, timeoutTicks = 200, batch = "senzaDanni")
    public static void opzioneProteggeIBlocchi(GameTestHelper t) {
        scoppioConTerra(t, false);
    }

    @BeforeBatch(batch = "senzaDanni")
    public static void spegniDanni(ServerLevel level) {
        Config.ESPLOSIONI_DISTRUGGONO.set(false);
    }

    @AfterBatch(batch = "senzaDanni")
    public static void riaccendiDanni(ServerLevel level) {
        Config.ESPLOSIONI_DISTRUGGONO.set(true);
    }

    @GameTest(template = VUOTA, timeoutTicks = 200, batch = "senzaMobGriefing")
    public static void mobGriefingProteggeIBlocchi(GameTestHelper t) {
        scoppioConTerra(t, false);
    }

    @BeforeBatch(batch = "senzaMobGriefing")
    public static void spegniRegola(ServerLevel level) {
        level.getGameRules().getRule(GameRules.RULE_MOBGRIEFING).set(false, level.getServer());
    }

    @AfterBatch(batch = "senzaMobGriefing")
    public static void riaccendiRegola(ServerLevel level) {
        level.getGameRules().getRule(GameRules.RULE_MOBGRIEFING).set(true, level.getServer());
    }

    @GameTest(template = VUOTA, timeoutTicks = 100)
    public static void esplosioneQualsiasiAccendeIlGrisu(GameTestHelper t) {
        stanza(t, 6, 4, 6);
        riempi(t, TipoGas.GRISU, 1, 3, 1, 5, 3, 5);
        Vec3 c = t.absoluteVec(new Vec3(3.5, 1.5, 3.5));
        t.getLevel().explode(null, c.x, c.y, c.z, 3, net.minecraft.world.level.Level.ExplosionInteraction.NONE);
        t.runAfterDelay(60, () -> {
            uguale(t, "grisù non acceso", 0, somma(t, TipoGas.GRISU, 0, 12));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 400, batch = "scoppioGrande")
    public static void cinquecentoBlocchiEsplodonoSenzaBloccare(GameTestHelper t) {
        stanza(t, 9, 9, 9);
        riempi(t, TipoGas.GAS_ROGGIO, 1, 1, 1, 8, 8, 8);
        Misure.azzera();
        Combustione.accendi(t.getLevel(), t.absolutePos(new BlockPos(1, 1, 1)));
        t.runAfterDelay(200, () -> {
            LOG.info("MISURA 512 blocchi di gas roggio: {} esplosioni, al massimo {} per tick, tick peggiore {} ms ({})",
                    Misure.esplosioni, Misure.massimoPerTick, Misure.peggiore / 1_000_000, Misure.nelPeggiore);
            uguale(t, "gas roggio non esploso", 0, somma(t, TipoGas.GAS_ROGGIO, 0, 12));
            vero(t, "troppe esplosioni in un tick: " + Misure.massimoPerTick, Misure.massimoPerTick <= 4);
            vero(t, "tick troppo lungo", Misure.peggiore < 1_000_000_000L);
            t.succeed();
        });
    }

    // --- Limiti e prestazioni ---

    @GameTest(template = VUOTA, timeoutTicks = 1500, batch = "limiteBasso")
    public static void limitePerTickRispettato(GameTestHelper t) {
        stanza(t, 12, 12, 12);
        riempi(t, TipoGas.GRISU, 1, 1, 1, 11, 2, 11);
        t.onEachTick(() -> vero(t, "limite superato",
                MotoGas.aggiornamentiUltimoTick(t.getLevel()) <= 16));
        t.runAfterDelay(1400, () -> {
            uguale(t, "grisù", 2 * 121 * 8, somma(t, TipoGas.GRISU, 0, 12));
            // Riempirebbe due strati esatti; a riposo è ammesso un leggero pendio, quindi se ne contano tre.
            uguale(t, "grisù arrivato in alto", 2 * 121 * 8, somma(t, TipoGas.GRISU, 9, 11));
            t.succeed();
        });
    }

    @BeforeBatch(batch = "limiteBasso")
    public static void abbassaLimite(ServerLevel level) {
        Config.AGGIORNAMENTI_PER_TICK.set(16);
    }

    @AfterBatch(batch = "limiteBasso")
    public static void rialzaLimite(ServerLevel level) {
        Config.AGGIORNAMENTI_PER_TICK.set(512);
    }

    @GameTest(template = VUOTA, timeoutTicks = 400, batch = "duemilaBlocchi")
    public static void duemilaBlocchiInMovimento(GameTestHelper t) {
        // Senza muri: 2028 blocchi liberi di salire e spandersi.
        Misure.azzera();
        riempi(t, TipoGas.GRISU, 0, 0, 0, 12, 11, 12);
        t.runAfterDelay(100, () -> {
            double media = Misure.totale / 1e6 / Math.max(1, Misure.tick);
            LOG.info("MISURA 2028 blocchi di grisù in moto: media {} ms per tick, peggiore {} ms ({})",
                    String.format("%.2f", media), Misure.peggiore / 1_000_000, Misure.nelPeggiore);
            vero(t, "media oltre 50 ms: " + media, media < 50);
            for (BlockPos p : BlockPos.betweenClosed(-12, 0, -12, 24, 60, 24)) {
                if (t.getBlockState(p).getBlock() instanceof BloccoGas) {
                    t.setBlock(p, Blocks.AIR);
                }
            }
            t.succeed();
        });
    }

    // --- F1.3 Effetti e F1.6 maschera ---

    private static Mob creatura(GameTestHelper t, EntityType<? extends Mob> tipo) {
        stanza(t, 4, 5, 4);
        riempi(t, TipoGas.GAS_ROGGIO, 1, 1, 1, 3, 4, 3);
        return t.spawnWithNoFreeWill(tipo, new BlockPos(2, 1, 2));
    }

    @GameTest(template = VUOTA, timeoutTicks = 500)
    public static void gasRoggioSoffocaPoiSiRiprendeFiato(GameTestHelper t) {
        Mob m = creatura(t, EntityType.VILLAGER);
        t.runAfterDelay(60, () -> vero(t, "l'aria non cala: " + m.getAirSupply(), m.getAirSupply() < 200));
        t.runAfterDelay(240, () -> {
            vero(t, "nessun danno", m.getHealth() < m.getMaxHealth());
            vero(t, "danno di tipo sbagliato", m.getLastDamageSource() != null
                    && m.getLastDamageSource().is(Effetti.SOFFOCAMENTO));
            for (BlockPos p : BlockPos.betweenClosed(1, 1, 1, 3, 4, 3)) {
                t.setBlock(p, Blocks.AIR);
            }
        });
        t.runAfterDelay(400, () -> {
            uguale(t, "aria dopo il recupero", m.getMaxAirSupply(), m.getAirSupply());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 300)
    public static void nonMortiImmuni(GameTestHelper t) {
        Mob m = creatura(t, EntityType.ZOMBIE);
        t.runAfterDelay(250, () -> {
            uguale(t, "aria", m.getMaxAirSupply(), m.getAirSupply());
            vero(t, "ferito", m.getHealth() == m.getMaxHealth());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 400)
    public static void mascheraProteggeESiConsuma(GameTestHelper t) {
        Mob m = creatura(t, EntityType.VILLAGER);
        m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Registri.MASCHERA_STOFFA.get()));
        t.runAfterDelay(305, () -> {
            uguale(t, "aria", m.getMaxAirSupply(), m.getAirSupply());
            vero(t, "ferito", m.getHealth() == m.getMaxHealth());
            uguale(t, "usura in 15 secondi", 3, m.getItemBySlot(EquipmentSlot.HEAD).getDamageValue());
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 100)
    public static void giocatoreSoffocaMaNonInCreativa(GameTestHelper t) {
        stanza(t, 4, 5, 4);
        riempi(t, TipoGas.GAS_ROGGIO, 1, 1, 1, 3, 4, 3);
        Player g = t.makeMockPlayer();
        g.setPos(t.absoluteVec(new Vec3(2.5, 1, 2.5)));
        g.getAbilities().invulnerable = false;
        ForgeHooks.onLivingBreathe(g, 1, 4);
        uguale(t, "aria in sopravvivenza", 298, g.getAirSupply());
        g.getAbilities().invulnerable = true;
        g.setAirSupply(200);
        ForgeHooks.onLivingBreathe(g, 1, 4);
        uguale(t, "aria in creativa", 204, g.getAirSupply());
        t.succeed();
    }

    // --- F1.4 Sacche ---

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void saccaChiusaNellaPietra(GameTestHelper t) {
        for (BlockPos p : BlockPos.betweenClosed(0, 0, 0, 12, 12, 12)) {
            t.setBlock(p, Blocks.STONE);
        }
        // Una grotta e una vena di ghiaia vicine: la sacca deve starne alla larga.
        for (BlockPos p : BlockPos.betweenClosed(8, 5, 4, 12, 8, 8)) {
            t.setBlock(p, Blocks.CAVE_AIR);
        }
        t.setBlock(new BlockPos(4, 6, 6), Blocks.ANDESITE);
        BlockPos centro = t.absolutePos(new BlockPos(6, 6, 6));
        vero(t, "sacca non creata", SaccaGas.scava(t.getLevel(), RandomSource.create(5), centro,
                TipoGas.GRISU, -64, 300));
        int blocchi = 0;
        for (BlockPos p : BlockPos.betweenClosed(0, 0, 0, 12, 12, 12)) {
            if (unita(t.getBlockState(p), TipoGas.GRISU) == 0) {
                continue;
            }
            blocchi++;
            uguale(t, "concentrazione", 8, unita(t.getBlockState(p), TipoGas.GRISU));
            for (Direction lato : Direction.values()) {
                Block vicino = t.getBlockState(p.relative(lato)).getBlock();
                vero(t, "sacca aperta verso " + vicino, vicino == Blocks.STONE || vicino == Blocks.ANDESITE
                        || vicino instanceof BloccoGas);
            }
        }
        vero(t, "misura fuori da 6-24: " + blocchi, blocchi >= 6 && blocchi <= 24);
        int attesi = blocchi * 8;
        t.runAfterDelay(100, () -> {
            uguale(t, "gas uscito dalla sacca chiusa", attesi, somma(t, TipoGas.GRISU, 0, 12));
            t.succeed();
        });
    }

    // --- F1.5 Strumenti ---

    @GameTest(template = VUOTA, timeoutTicks = 100)
    public static void ampollaConservaLaQuantita(GameTestHelper t) {
        stanza(t, 2, 4, 2);
        metti(t, TipoGas.GRISU, 8, 1, 3, 1);
        BlockPos cella = t.absolutePos(new BlockPos(1, 3, 1));
        ItemStack piena = Ampolla.raccogli(t.getLevel(), cella);
        vero(t, "ampolla sbagliata: " + piena, piena.is(Registri.AMPOLLE.get(TipoGas.GRISU).get()));
        uguale(t, "resto dopo la raccolta", 4, somma(t, TipoGas.GRISU, 0, 12));
        vero(t, "rilascio", Ampolla.libera(t.getLevel(), cella, TipoGas.GRISU));
        uguale(t, "dopo il rilascio", 8, somma(t, TipoGas.GRISU, 0, 12));
        metti(t, TipoGas.GRISU, 3, 1, 3, 1);
        vero(t, "sotto 4 non si raccoglie", Ampolla.raccogli(t.getLevel(), cella).isEmpty());
        t.setBlock(new BlockPos(1, 1, 1), Blocks.STONE);
        t.setBlock(new BlockPos(1, 2, 1), Blocks.STONE);
        t.setBlock(new BlockPos(1, 3, 1), Blocks.STONE);
        vero(t, "rilascio senza spazio", !Ampolla.libera(t.getLevel(), cella, TipoGas.GRISU));
        t.succeed();
    }

    @GameTest(template = VUOTA, timeoutTicks = 100, batch = "rilevatore")
    public static void rilevatoreTrovaSoloDavanti(GameTestHelper t) {
        Vec3 occhi = t.absoluteVec(new Vec3(1.5, 6.5, 6.5));
        Vec3 est = t.absoluteVec(new Vec3(2.5, 6.5, 6.5)).subtract(occhi);
        vero(t, "trova gas che non c'è", Rilevatore.cerca(t.getLevel(), occhi, est) == null);
        stanza(t, 0, 0, 0);
        for (BlockPos p : BlockPos.betweenClosed(5, 5, 5, 7, 7, 7)) {
            t.setBlock(p, Blocks.STONE);
        }
        metti(t, TipoGas.GAS_ROGGIO, 8, 6, 6, 6);
        Rilevatore.Trovato davanti = Rilevatore.cerca(t.getLevel(), occhi, est);
        vero(t, "non trova il gas nella pietra", davanti != null && davanti.gas().tipo == TipoGas.GAS_ROGGIO);
        uguale(t, "distanza", 5, (int) Math.round(davanti.distanza()));
        vero(t, "trova gas alle spalle", Rilevatore.cerca(t.getLevel(), occhi, est.scale(-1)) == null);
        vero(t, "ritmo", Rilevatore.pausa(1) < Rilevatore.pausa(7));
        t.succeed();
    }

    /** Conta esplosioni e durata dei tick durante le prove di carico. */
    @Mod.EventBusSubscriber(modid = Esalazioni.MODID)
    public static class Misure {
        static int esplosioni;
        static int massimoPerTick;
        static int tick;
        static long peggiore;
        static long totale;
        private static int inQuestoTick;
        private static long inizio;
        private static long puliziaPrima;
        private static long processorePrima;
        static String nelPeggiore;

        static void azzera() {
            esplosioni = massimoPerTick = tick = inQuestoTick = 0;
            peggiore = totale = 0;
            inizio = System.nanoTime();
            puliziaPrima = pulizia();
            nelPeggiore = "";
        }

        /** Tempo di processore usato davvero: se è molto meno della durata, il computer era occupato altrove. */
        private static long processore() {
            return ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
        }

        /** Millisecondi passati finora da Java a liberare memoria: aiuta a capire da dove viene un picco. */
        private static long pulizia() {
            return ManagementFactory.getGarbageCollectorMXBeans().stream()
                    .mapToLong(GarbageCollectorMXBean::getCollectionTime).sum();
        }

        /**
         * Le prove cambiano le opzioni di continuo e Forge, che sorveglia il file, le rileggerebbe
         * dal disco nel mezzo di un'altra prova, con valori vecchi. Qui il file non si sorveglia.
         */
        @SubscribeEvent
        public static void nonRileggereLeOpzioni(ServerStartedEvent evento) {
            for (ModConfig c : ConfigTracker.INSTANCE.configSets().get(ModConfig.Type.SERVER)) {
                if (c.getModId().equals(Esalazioni.MODID)) {
                    FileWatcher.defaultInstance().removeWatch(c.getFullPath());
                }
            }
        }

        @SubscribeEvent
        public static void scoppio(ExplosionEvent.Detonate evento) {
            esplosioni++;
            massimoPerTick = Math.max(massimoPerTick, ++inQuestoTick);
        }

        @SubscribeEvent
        public static void tick(TickEvent.ServerTickEvent evento) {
            if (evento.phase == TickEvent.Phase.START) {
                inizio = System.nanoTime();
                puliziaPrima = pulizia();
                processorePrima = processore();
                inQuestoTick = 0;
            } else {
                long durata = System.nanoTime() - inizio;
                tick++;
                totale += durata;
                if (durata > peggiore) {
                    peggiore = durata;
                    nelPeggiore = String.format("tick %d: %.1f ms di gas, %.1f ms di processore, %d ms di pulizia della memoria",
                            tick, MotoGas.nanosecondiUltimoTick(evento.getServer().overworld()) / 1e6,
                            (processore() - processorePrima) / 1e6, pulizia() - puliziaPrima);
                }
            }
        }
    }
}
