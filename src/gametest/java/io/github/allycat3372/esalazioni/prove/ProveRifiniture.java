package io.github.allycat3372.esalazioni.prove;

import static io.github.allycat3372.esalazioni.prove.ProveGas.VUOTA;
import static io.github.allycat3372.esalazioni.prove.ProveGas.vero;

import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.macchine.BloccoMacchina;
import io.github.allycat3372.esalazioni.macchine.BloccoPompa;
import io.github.allycat3372.esalazioni.macchine.DepositoEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** 0.4.0: messaggi delle macchine e verso della pompa. */
@GameTestHolder(Esalazioni.MODID)
@PrefixGameTestTemplate(false)
public class ProveRifiniture {

    private static final BlockPos SORGENTE = new BlockPos(1, 1, 1);
    private static final BlockPos MACCHINA = new BlockPos(2, 1, 1);
    private static final BlockPos USCITA = new BlockPos(3, 1, 1);

    private static void blocco(GameTestHelper t, Block b, BlockPos dove) {
        BlockPos pos = t.absolutePos(dove);
        t.getLevel().setBlockAndUpdate(pos, Block.updateFromNeighbourShapes(b.defaultBlockState(), t.getLevel(), pos));
    }

    private static void deposito(GameTestHelper t, Block b, BlockPos dove, TipoGas tipo, int unita) {
        blocco(t, b, dove);
        ((DepositoEntity) t.getBlockEntity(dove)).inserisci(tipo, unita, false);
    }

    private static void pompa(GameTestHelper t) {
        deposito(t, Registri.SERBATOIO.get(), SORGENTE, TipoGas.GRISU, 64);
        t.setBlock(MACCHINA, Registri.POMPA.get().defaultBlockState().setValue(BloccoPompa.FACING, Direction.EAST));
    }

    private static void aspetta(GameTestHelper t, String chiave) {
        t.runAfterDelay(100, () -> {
            var testo = BloccoMacchina.descrizione(t.getLevel(), t.absolutePos(MACCHINA), t.getBlockState(MACCHINA));
            String trovata = ((TranslatableContents) testo.getContents()).getKey();
            vero(t, "messaggio: " + trovata, trovata.equals("messaggio.esalazioni.macchina." + chiave));
            t.succeed();
        });
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void serbatoioPienoNonEUscitaBloccata(GameTestHelper t) {
        pompa(t);
        deposito(t, Registri.SERBATOIO.get(), USCITA, TipoGas.GRISU, 64);
        aspetta(t, "piena");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void fornoPienoNonEUscitaBloccata(GameTestHelper t) {
        pompa(t);
        deposito(t, Registri.FORNO.get(), USCITA, TipoGas.GRISU, 1000);
        aspetta(t, "piena");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void serbatoioPienoOltreITubi(GameTestHelper t) {
        pompa(t);
        blocco(t, Registri.TUBO.get(), USCITA);
        deposito(t, Registri.SERBATOIO.get(), USCITA.east(), TipoGas.GRISU, 64);
        aspetta(t, "piena");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void tubiSenzaUscitaSonoBloccati(GameTestHelper t) {
        pompa(t);
        blocco(t, Registri.TUBO.get(), USCITA);
        aspetta(t, "ostruita");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void muroDavantiAllaPompaBlocca(GameTestHelper t) {
        pompa(t);
        blocco(t, Blocks.STONE, USCITA);
        aspetta(t, "ostruita");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void serbatoioConAltroGasBlocca(GameTestHelper t) {
        pompa(t);
        deposito(t, Registri.SERBATOIO.get(), USCITA, TipoGas.FUMO, 64);
        aspetta(t, "ostruita");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void aspiratoreConSerbatoioPieno(GameTestHelper t) {
        blocco(t, Registri.ASPIRATORE.get(), MACCHINA);
        deposito(t, Registri.SERBATOIO.get(), USCITA, TipoGas.MOFETA, 64);
        ProveGas.metti(t, TipoGas.MOFETA, 8, SORGENTE.getX(), SORGENTE.getY(), SORGENTE.getZ());
        aspetta(t, "piena");
    }

    @GameTest(template = VUOTA, timeoutTicks = 200)
    public static void aspiratoreSenzaTubiEBloccato(GameTestHelper t) {
        blocco(t, Registri.ASPIRATORE.get(), MACCHINA);
        ProveGas.metti(t, TipoGas.MOFETA, 8, SORGENTE.getX(), SORGENTE.getY(), SORGENTE.getZ());
        aspetta(t, "ostruita");
    }

    private static Direction piazzata(GameTestHelper t, float guardaInGiu, boolean accovacciato) {
        Player g = t.makeMockPlayer();
        g.setYRot(-90); // verso est
        g.setYHeadRot(-90);
        g.setXRot(guardaInGiu);
        g.setShiftKeyDown(accovacciato);
        BlockPos sotto = t.absolutePos(new BlockPos(1, 0, 1));
        var contesto = new BlockPlaceContext(g, InteractionHand.MAIN_HAND, new ItemStack(Registri.POMPA.get()),
                new BlockHitResult(Vec3.atCenterOf(sotto), Direction.UP, sotto, false));
        return Registri.POMPA.get().getStateForPlacement(contesto).getValue(BloccoPompa.FACING);
    }

    @GameTest(template = VUOTA)
    public static void pompaInVerticaleSoloDaAccovacciati(GameTestHelper t) {
        for (float angolo : new float[] {-90, -60, 0, 60, 90}) {
            vero(t, "in piedi a " + angolo, piazzata(t, angolo, false) == Direction.EAST);
        }
        vero(t, "accovacciato in giù", piazzata(t, 80, true) == Direction.DOWN);
        vero(t, "accovacciato in su", piazzata(t, -80, true) == Direction.UP);
        vero(t, "accovacciato dritto", piazzata(t, 0, true) == Direction.EAST);
        t.succeed();
    }
}
