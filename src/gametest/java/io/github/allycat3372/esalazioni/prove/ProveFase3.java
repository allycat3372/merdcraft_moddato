package io.github.allycat3372.esalazioni.prove;

import static io.github.allycat3372.esalazioni.prove.ProveGas.VUOTA;
import static io.github.allycat3372.esalazioni.prove.ProveGas.metti;
import static io.github.allycat3372.esalazioni.prove.ProveGas.riempi;
import static io.github.allycat3372.esalazioni.prove.ProveGas.stanza;
import static io.github.allycat3372.esalazioni.prove.ProveGas.uguale;
import static io.github.allycat3372.esalazioni.prove.ProveGas.vero;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.allycat3372.esalazioni.Config;
import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.MotoGas;
import io.github.allycat3372.esalazioni.gas.Poteri;
import io.github.allycat3372.esalazioni.gas.Teletrasporto;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.mondo.EmissioneOscuria;
import io.github.allycat3372.esalazioni.oggetti.CristalloSentinella;
import io.github.allycat3372.esalazioni.oggetti.ScheggiaEntity;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

/** Criteri di verifica della Fase 3. */
@GameTestHolder(Esalazioni.MODID)
@PrefixGameTestTemplate(false)
public class ProveFase3 {

    // --- Suoni ---

    @GameTest(template = VUOTA)
    public static void ogniSuonoHaUnSottotitoloTradotto(GameTestHelper t) {
        JsonObject suoni = risorsa("sounds.json");
        List<JsonObject> lingue = List.of(risorsa("lang/it_it.json"), risorsa("lang/en_us.json"));
        for (ResourceLocation id : ForgeRegistries.SOUND_EVENTS.getKeys()) {
            if (!id.getNamespace().equals(Esalazioni.MODID)) {
                continue;
            }
            vero(t, "manca in sounds.json: " + id, suoni.has(id.getPath()));
            String chiave = suoni.getAsJsonObject(id.getPath()).get("subtitle").getAsString();
            vero(t, "sottotitolo non tradotto: " + chiave, lingue.stream().allMatch(l -> l.has(chiave)));
        }
        vero(t, "suoni scheggia", Registri.LANCIO_SCHEGGIA.isPresent() && Registri.ROTTURA_SCHEGGIA.isPresent());
        t.succeed();
    }

    private static JsonObject risorsa(String nome) {
        try (Reader lettore = new InputStreamReader(Objects.requireNonNull(Esalazioni.class
                .getResourceAsStream("/assets/esalazioni/" + nome), nome), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(lettore).getAsJsonObject();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // --- Attrezzi ---

    private static BlockPos p(int x, int y, int z) {
        return new BlockPos(x, y, z);
    }

    private static Mob maiale(GameTestHelper t, int x, int y, int z) {
        Mob m = t.spawnWithNoFreeWill(EntityType.PIG, p(x, y, z));
        m.setPersistenceRequired();
        return m;
    }

    /** Esegue con un valore diverso di un'opzione, e poi lo rimette a posto nello stesso tick. */
    private static <T> void con(ConfigValue<T> opzione, T valore, Runnable azione) {
        T prima = opzione.get();
        opzione.set(valore);
        try {
            azione.run();
        } finally {
            opzione.set(prima);
        }
    }

    private static int somma(GameTestHelper t, TipoGas tipo) {
        return ProveGas.somma(t, tipo, 0, 12);
    }

    private static int quantita(GameTestHelper t, BlockPos pos) {
        var stato = t.getBlockState(pos);
        return stato.getBlock() instanceof BloccoGas ? stato.getValue(BloccoGas.CONCENTRAZIONE) : 0;
    }

    private static int oggetti(GameTestHelper t, Item oggetto) {
        BlockPos a = t.absolutePos(BlockPos.ZERO);
        return t.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(a, a.offset(13, 13, 13)),
                e -> e.getItem().is(oggetto)).size();
    }

    // --- Oscuria ---

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void oscuriaFeriscaAlBuio(GameTestHelper t) {
        stanza(t, 4, 4, 4);
        Mob m = maiale(t, 2, 1, 2);
        t.runAfterDelay(20, () -> riempi(t, TipoGas.OSCURIA, 1, 1, 1, 3, 2, 3));
        t.runAfterDelay(100, () -> {
            vero(t, "l'oscuria non ferisce", m.getHealth() < m.getMaxHealth());
            vero(t, "l'oscuria svanisce troppo in fretta al buio", somma(t, TipoGas.OSCURIA) > 100);
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laLuceDissolveLOscuria(GameTestHelper t) {
        stanza(t, 4, 4, 4);
        t.runAfterDelay(20, () -> riempi(t, TipoGas.OSCURIA, 1, 1, 1, 3, 2, 3));
        t.runAfterDelay(60, () -> {
            vero(t, "svanita prima della luce", somma(t, TipoGas.OSCURIA) > 100);
            t.setBlock(p(2, 4, 2), Blocks.GLOWSTONE);
        });
        t.runAfterDelay(180, () -> {
            uguale(t, "oscuria rimasta alla luce", 0, somma(t, TipoGas.OSCURIA));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laBedrockTrasudaSoloAlBuioEInProfondita(GameTestHelper t) {
        stanza(t, 6, 4, 3);
        t.setBlock(p(3, 1, 1), Blocks.OBSIDIAN); // divisorio fra camera buia e camera illuminata
        for (BlockPos q : BlockPos.betweenClosed(3, 1, 1, 3, 3, 2)) {
            t.setBlock(q, Blocks.OBSIDIAN);
        }
        t.setBlock(p(1, 0, 1), Blocks.BEDROCK);
        t.setBlock(p(5, 0, 1), Blocks.BEDROCK);
        t.setBlock(p(5, 3, 1), Blocks.GLOWSTONE);
        t.runAfterDelay(40, () -> {
            BlockPos buio = t.absolutePos(p(1, 0, 1));
            BlockPos luce = t.absolutePos(p(5, 0, 1));
            vero(t, "la prova deve stare sotto Y -50", buio.getY() < EmissioneOscuria.Y_MASSIMA);
            vero(t, "niente oscuria al buio", EmissioneOscuria.trasuda(t.getLevel(), buio.getX(), buio.getZ()));
            vero(t, "oscuria in piena luce", !EmissioneOscuria.trasuda(t.getLevel(), luce.getX(), luce.getZ()));
            vero(t, "nessun blocco di oscuria", somma(t, TipoGas.OSCURIA) > 0);
            t.succeed();
        });
    }

    // --- Nube elettrica ---

    @GameTest(template = VUOTA)
    public static void scaricaEntroCinqueBlocchi(GameTestHelper t) {
        stanza(t, 12, 4, 4);
        metti(t, TipoGas.NUBE_ELETTRICA, 8, 1, 1, 2);
        BlockPos nube = t.absolutePos(p(1, 1, 2));
        Mob lontano = maiale(t, 9, 1, 2);
        vero(t, "scarica oltre il raggio", !Poteri.scarica(t.getLevel(), nube, 8));
        Mob vicino = maiale(t, 5, 1, 2);
        con(Config.DANNO_SCARICA, 0.0,
                () -> vero(t, "scarica anche se spenta", !Poteri.scarica(t.getLevel(), nube, 8)));
        t.setBlock(p(3, 1, 2), Blocks.STONE);
        vero(t, "scarica attraverso il muro", !Poteri.scarica(t.getLevel(), nube, 8));
        t.setBlock(p(3, 1, 2), Blocks.AIR);
        vero(t, "nessuna scarica", Poteri.scarica(t.getLevel(), nube, 8));
        vero(t, "danno sbagliato: " + vicino.getHealth(), vicino.getHealth() == vicino.getMaxHealth() - 2);
        vero(t, "colpito anche quello lontano", lontano.getHealth() == lontano.getMaxHealth());
        uguale(t, "la scarica consuma un'unità", 7, quantita(t, p(1, 1, 2)));
        t.succeed();
    }

    /** Senza chiamare nulla a mano: bastano i tick casuali del gioco. */
    @GameTest(template = VUOTA, timeoutTicks = 1200)
    public static void laNubeFermaScarica(GameTestHelper t) {
        stanza(t, 6, 6, 6);
        riempi(t, TipoGas.NUBE_ELETTRICA, 1, 1, 1, 5, 5, 5);
        Mob m = maiale(t, 3, 1, 3);
        t.succeedWhen(() -> vero(t, "ancora nessuna scarica", m.getHealth() < m.getMaxHealth()));
    }

    // --- Nebbia corrosiva ---

    @GameTest(template = VUOTA)
    public static void corrodeSoloIlTenero(GameTestHelper t) {
        var level = t.getLevel();
        for (Block b : List.of(Blocks.NETHERRACK, Blocks.DIRT, Blocks.OAK_LEAVES, Blocks.STONE)) {
            t.setBlock(p(1, 1, 1), b);
            vero(t, b + " dovrebbe corrodersi", Poteri.corrodibile(level, t.absolutePos(p(1, 1, 1))));
        }
        for (Block b : List.of(Blocks.OBSIDIAN, Blocks.BEDROCK, Blocks.OAK_PLANKS, Blocks.GLASS, Blocks.BREWING_STAND,
                Blocks.BARREL, Blocks.WATER, Blocks.AIR, Registri.TUBO.get(), MotoGas.blocco(TipoGas.GRISU))) {
            t.setBlock(p(1, 1, 1), b);
            vero(t, b + " dovrebbe resistere", !Poteri.corrodibile(level, t.absolutePos(p(1, 1, 1))));
        }
        // Un cubo di terra intorno al gas: si consuma, a 2 unità per blocco, senza lasciare oggetti.
        for (BlockPos q : BlockPos.betweenClosed(4, 1, 4, 6, 3, 6)) {
            t.setBlock(q, Blocks.DIRT);
        }
        metti(t, TipoGas.NEBBIA_CORROSIVA, 8, 5, 2, 5);
        BlockPos nebbia = t.absolutePos(p(5, 2, 5));
        con(Config.CORROSIONE, false,
                () -> vero(t, "corrode anche se spenta", !Poteri.corrodi(level, nebbia, 8, level.random)));
        vero(t, "non corrode", Poteri.corrodi(level, nebbia, 8, level.random));
        uguale(t, "costo della corrosione", 6, quantita(t, p(5, 2, 5)));
        vero(t, "corrode anche con una sola unità", !Poteri.corrodi(level, nebbia, 1, level.random));
        uguale(t, "oggetti lasciati", 0, oggetti(t, Items.DIRT));
        t.succeed();
    }

    // --- Gas solare ---

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void ilGasSolareRaffinaAllaLuce(GameTestHelper t) {
        stanza(t, 4, 4, 4);
        t.setBlock(p(1, 1, 1), Blocks.IRON_ORE);
        var level = t.getLevel();
        // Niente gas nella stanza: altrimenti lavorerebbe da solo prima delle chiamate a mano.
        BlockPos cella = t.absolutePos(p(2, 1, 1));
        t.runAfterDelay(30, () -> {
            vero(t, "raffina al buio", !Poteri.raffina(level, cella, 8, level.random));
            t.setBlock(p(2, 4, 2), Blocks.GLOWSTONE);
        });
        t.runAfterDelay(60, () -> {
            con(Config.RAFFINAZIONE, false,
                    () -> vero(t, "raffina anche se spento", !Poteri.raffina(level, cella, 8, level.random)));
            con(Config.MINERALI_ROVINATI, 0.0,
                    () -> vero(t, "non raffina alla luce", Poteri.raffina(level, cella, 8, level.random)));
            t.assertBlockPresent(Blocks.STONE, p(1, 1, 1));
            uguale(t, "lingotti", 1, oggetti(t, Items.IRON_INGOT));
            t.setBlock(p(1, 1, 1), Blocks.DEEPSLATE_GOLD_ORE);
            con(Config.MINERALI_ROVINATI, 1.0,
                    () -> vero(t, "non rovina", Poteri.raffina(level, cella, 8, level.random)));
            t.assertBlockPresent(Blocks.DEEPSLATE, p(1, 1, 1));
            uguale(t, "un minerale rovinato non dà lingotti", 0, oggetti(t, Items.GOLD_INGOT));
            t.succeed();
        });
    }

    /** Senza chiamare nulla a mano: il gas si muove, incontra i minerali e ne tratta la maggior parte. */
    @GameTest(template = VUOTA, timeoutTicks = 2400)
    public static void ilGasSolareLavoraDaSolo(GameTestHelper t) {
        stanza(t, 4, 5, 4);
        t.setBlock(p(2, 0, 2), Blocks.GLOWSTONE);
        for (BlockPos q : BlockPos.betweenClosed(1, 5, 1, 3, 5, 3)) {
            t.setBlock(q, Blocks.COPPER_ORE);
        }
        riempi(t, TipoGas.GAS_SOLARE, 1, 1, 1, 3, 2, 3);
        t.succeedWhen(() -> {
            vero(t, "nessun lingotto", oggetti(t, Items.COPPER_INGOT) > 0);
            int trattati = 0;
            for (BlockPos q : BlockPos.betweenClosed(1, 5, 1, 3, 5, 3)) {
                trattati += t.getBlockState(q).is(Blocks.STONE) ? 1 : 0;
            }
            vero(t, "minerali trattati: " + trattati, trattati >= 5);
        });
    }

    // --- Nebbia errante ---

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laNebbiaErranteSpostaInUnPuntoSicuro(GameTestHelper t) {
        stanza(t, 12, 5, 12);
        for (BlockPos q : BlockPos.betweenClosed(6, 1, 1, 8, 1, 11)) {
            t.setBlock(q, Blocks.LAVA);
        }
        Mob m = maiale(t, 2, 1, 2);
        for (int i = 0; i < 40; i++) {
            BlockPos prima = m.blockPosition();
            if (Teletrasporto.sposta(t.getLevel(), m)) {
                vero(t, "spostamento troppo corto", m.blockPosition().distManhattan(prima) >= 3);
                vero(t, "punto non sicuro", Teletrasporto.sicuro(t.getLevel(), m, m.blockPosition()));
                vero(t, "troppo lontano", m.distanceToSqr(Vec3.atBottomCenterOf(prima)) <= 8 * 8 * 2 + 4 * 4 + 1);
            }
        }
        BlockPos fermo = m.blockPosition();
        riempi(t, TipoGas.NEBBIA_ERRANTE, 1, 1, 1, 5, 4, 11);
        riempi(t, TipoGas.NEBBIA_ERRANTE, 9, 1, 1, 11, 4, 11);
        // Tutto lo spazio è gas: nessun posto sicuro nella stanza, quindi resta (o esce sopra il tetto).
        vero(t, "spostato senza motivo", m.blockPosition().equals(fermo));
        t.succeed();
    }

    /** Il teletrasporto parte da solo entrando nella nebbia. */
    @GameTest(template = VUOTA, timeoutTicks = 400)
    public static void entrareNellaNebbiaTeletrasporta(GameTestHelper t) {
        stanza(t, 12, 4, 12);
        for (BlockPos q : BlockPos.betweenClosed(4, 1, 1, 4, 3, 11)) {
            t.setBlock(q, Blocks.GLASS);
        }
        riempi(t, TipoGas.NEBBIA_ERRANTE, 1, 1, 1, 3, 3, 11);
        Mob m = maiale(t, 2, 1, 6);
        Vec3 prima = m.position();
        t.succeedWhen(() -> vero(t, "ancora fermo nella nebbia", m.distanceToSqr(prima) >= 4));
    }

    // --- Elio ---

    @GameTest(template = VUOTA)
    public static void lElioRallentaLaCadutaESale(GameTestHelper t) {
        stanza(t, 4, 11, 4);
        riempi(t, TipoGas.ELIO, 1, 1, 1, 3, 3, 3);
        Mob m = maiale(t, 2, 8, 2);
        t.runAfterDelay(90, () -> {
            vero(t, "caduta non attutita", m.hasEffect(MobEffects.SLOW_FALLING) || m.getHealth() == m.getMaxHealth());
            vero(t, "l'elio deve essere innocuo", m.getHealth() == m.getMaxHealth());
            uguale(t, "l'elio non è salito", 0, quantita(t, p(2, 1, 2)));
            uguale(t, "elio perso", 27 * 8, somma(t, TipoGas.ELIO));
            t.succeed();
        });
        t.runAfterDelay(12, () -> vero(t, "manca la caduta lenta", m.hasEffect(MobEffects.SLOW_FALLING)));
    }

    // --- Cristallo sentinella ---

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void ilCristalloVedeIlGasEntroCinque(GameTestHelper t) {
        Block vetro = Blocks.GLASS;
        t.setBlock(p(1, 1, 1), Registri.SENTINELLA.get());
        for (int x : new int[] {6, 7}) { // celle chiuse a distanza 5 e 6
            for (Direction d : Direction.values()) {
                t.setBlock(p(x, 1, 1).relative(d), vetro);
            }
        }
        t.setBlock(p(6, 1, 1), vetro);
        metti(t, TipoGas.ELIO, 8, 7, 1, 1);
        t.runAfterDelay(30, () -> {
            vero(t, "acceso a 6 blocchi", !t.getBlockState(p(1, 1, 1)).getValue(CristalloSentinella.ACCESO));
            metti(t, TipoGas.ELIO, 8, 6, 1, 1);
        });
        t.runAfterDelay(60, () -> {
            vero(t, "spento a 5 blocchi", t.getBlockState(p(1, 1, 1)).getValue(CristalloSentinella.ACCESO));
            t.setBlock(p(6, 1, 1), vetro);
            t.setBlock(p(7, 1, 1), vetro);
        });
        // Il gas scacciato dal vetro può finire lì accanto: si toglie tutto.
        t.runAfterDelay(64, () -> BlockPos.betweenClosed(0, 0, 0, 12, 12, 12).forEach(q -> {
            if (t.getBlockState(q).getBlock() instanceof BloccoGas) {
                t.setBlock(q, Blocks.AIR);
            }
        }));
        t.runAfterDelay(100, () -> {
            vero(t, "acceso senza gas", !t.getBlockState(p(1, 1, 1)).getValue(CristalloSentinella.ACCESO));
            t.succeed();
        });
    }

    // --- Scheggia luminosa ---

    private static void lancia(GameTestHelper t, Vec3 da, Vec3 spinta) {
        ScheggiaEntity s = new ScheggiaEntity(Registri.SCHEGGIA_ENTITY.get(), t.getLevel());
        s.setPos(t.absoluteVec(da));
        s.setDeltaMovement(spinta);
        t.getLevel().addFreshEntity(s);
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laScheggiaAccendeIlGas(GameTestHelper t) {
        stanza(t, 12, 4, 4);
        riempi(t, TipoGas.GRISU, 8, 1, 1, 11, 3, 3);
        lancia(t, new Vec3(1.5, 2.5, 2.5), new Vec3(1.5, 0, 0));
        t.succeedWhen(() -> vero(t, "gas non acceso", somma(t, TipoGas.GAS_ARDENTE) + somma(t, TipoGas.FUMO) > 0));
    }

    /** Il lancio vero, fatto da un giocatore con l'oggetto in mano. */
    @GameTest(template = VUOTA, timeoutTicks = 200, batch = "giocatoreFinto")
    public static void unGiocatoreAccendeIlGasLanciando(GameTestHelper t) {
        stanza(t, 12, 4, 4);
        riempi(t, TipoGas.GRISU, 8, 1, 1, 11, 3, 3);
        ServerPlayer g = ProveFase2.giocatore(t, new ItemStack(Registri.SCHEGGIA.get(), 2));
        g.setPos(t.absoluteVec(new Vec3(1.5, 1, 2.5)));
        g.setYRot(-90);
        g.setXRot(0);
        g.gameMode.useItem(g, t.getLevel(), g.getMainHandItem(), InteractionHand.MAIN_HAND);
        uguale(t, "schegge rimaste", 1, g.getMainHandItem().getCount());
        t.succeedWhen(() -> vero(t, "gas non acceso", somma(t, TipoGas.GAS_ARDENTE) + somma(t, TipoGas.FUMO) > 0));
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void laScheggiaSiRompeSenzaGas(GameTestHelper t) {
        stanza(t, 12, 4, 4);
        metti(t, TipoGas.MOFETA, 8, 8, 1, 2);
        lancia(t, new Vec3(1.5, 2.5, 2.5), new Vec3(1.5, 0, 0));
        t.runAfterDelay(40, () -> {
            BlockPos a = t.absolutePos(BlockPos.ZERO);
            vero(t, "la scheggia è ancora in volo", t.getLevel().getEntitiesOfClass(ScheggiaEntity.class,
                    new AABB(a, a.offset(13, 13, 13))).isEmpty());
            uguale(t, "la mofeta non deve bruciare", 8, somma(t, TipoGas.MOFETA));
            t.succeed();
        });
    }

    // --- Pistoni ---

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void iPistoniSpostanoIlGas(GameTestHelper t) {
        stanza(t, 8, 4, 4);
        riempi(t, TipoGas.MOFETA, 1, 1, 1, 7, 2, 3);
        int prima = somma(t, TipoGas.MOFETA);
        t.setBlock(p(2, 1, 2), Blocks.STICKY_PISTON.defaultBlockState()
                .setValue(PistonBaseBlock.FACING, Direction.EAST));
        t.setBlock(p(3, 1, 2), Blocks.SLIME_BLOCK);
        t.runAfterDelay(20, () -> t.setBlock(p(2, 0, 2), Blocks.REDSTONE_BLOCK));
        t.runAfterDelay(40, () -> {
            t.assertBlockPresent(Blocks.PISTON_HEAD, p(3, 1, 2));
            uguale(t, "gas dopo la spinta", prima, somma(t, TipoGas.MOFETA));
            t.setBlock(p(2, 0, 2), Blocks.OBSIDIAN);
        });
        t.runAfterDelay(70, () -> {
            t.assertBlockPresent(Blocks.SLIME_BLOCK, p(3, 1, 2));
            uguale(t, "gas dopo il ritorno", prima, somma(t, TipoGas.MOFETA));
            t.succeed();
        });
    }

    // --- Dati ---

    @GameTest(template = VUOTA)
    public static void avanzamentiERicetteCaricati(GameTestHelper t) {
        var server = t.getLevel().getServer();
        for (String nome : List.of("radice", "ampolla", "maschera", "sentinella", "scheggia", "impianto", "forno",
                "nether", "collezione")) {
            vero(t, "manca l'avanzamento " + nome, server.getAdvancements().getAdvancement(id(nome)) != null);
        }
        for (String nome : List.of("cristallo_sentinella", "scheggia_luminosa")) {
            vero(t, "manca la ricetta " + nome, server.getRecipeManager().byKey(id(nome)).isPresent());
        }
        t.succeed();
    }

    private static ResourceLocation id(String nome) {
        return new ResourceLocation(Esalazioni.MODID, nome);
    }
}
