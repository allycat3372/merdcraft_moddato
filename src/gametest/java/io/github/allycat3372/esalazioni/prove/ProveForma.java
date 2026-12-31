package io.github.allycat3372.esalazioni.prove;

import static io.github.allycat3372.esalazioni.prove.ProveGas.VUOTA;
import static io.github.allycat3372.esalazioni.prove.ProveGas.metti;
import static io.github.allycat3372.esalazioni.prove.ProveGas.vero;

import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.gas.FormaGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * La forma disegnata dei gas. Ogni prova posa i blocchi e controlla subito, prima che si muovano.
 * Il gas roggio scende, il grisù sale, la nube elettrica galleggia.
 */
@GameTestHolder(Esalazioni.MODID)
@PrefixGameTestTemplate(false)
public class ProveForma {
    private static final BlockPos QUI = new BlockPos(5, 5, 5);

    private static FormaGas.Forma forma(GameTestHelper t, BlockPos p) {
        BlockPos mondo = t.absolutePos(p);
        return FormaGas.calcola(t.getLevel(), mondo, t.getLevel().getBlockState(mondo));
    }

    private static void metti5(GameTestHelper t, TipoGas tipo, int quantita) {
        metti(t, tipo, quantita, 5, 5, 5);
    }

    private static boolean vicino(float a, float b) {
        return Math.abs(a - b) <= 1.26F;
    }

    private static List<FormaGas.Pezzo> pezzi(GameTestHelper t, Direction lato) {
        return FormaGas.pezzi(forma(t, QUI), lato);
    }

    @GameTest(template = VUOTA)
    public static void lAltezzaSegueLaQuantita(GameTestHelper t) {
        for (TipoGas tipo : new TipoGas[] {TipoGas.GAS_ROGGIO, TipoGas.GRISU, TipoGas.NUBE_ELETTRICA}) {
            float prima = 0;
            for (int c = 1; c <= 8; c++) {
                metti5(t, tipo, c);
                FormaGas.Forma f = forma(t, QUI);
                float somma = 0;
                for (int i = 0; i < 9; i++) {
                    float h = f.alto()[i] - f.basso()[i];
                    vero(t, tipo.id + " " + c + ": altezza " + h, vicino(h, 2 * c) && h > 0);
                    somma += h;
                }
                vero(t, "più gas, più alto", somma / 9 > prima);
                prima = somma / 9;
            }
            vero(t, "8 è un blocco pieno", forma(t, QUI).minimo() == 0 && forma(t, QUI).massimo() == 16);
        }
        t.succeed();
    }

    @GameTest(template = VUOTA)
    public static void ilVersoSegueIlPeso(GameTestHelper t) {
        metti5(t, TipoGas.GAS_ROGGIO, 2);
        vero(t, "chi scende sta sul fondo", forma(t, QUI).minimo() == 0 && forma(t, QUI).massimo() < 8);
        metti5(t, TipoGas.GRISU, 2);
        vero(t, "chi sale sta in alto", forma(t, QUI).massimo() == 16 && forma(t, QUI).minimo() > 8);
        metti5(t, TipoGas.NUBE_ELETTRICA, 2);
        float basso = forma(t, QUI).minimo();
        float alto = forma(t, QUI).massimo();
        vero(t, "chi galleggia sta in mezzo", basso > 3 && alto < 13 && vicino(basso + alto, 16));
        metti(t, TipoGas.NUBE_ELETTRICA, 2, 5, 6, 5);
        vero(t, "si unisce sopra", forma(t, QUI).alto()[4] == 16);
        vero(t, "e sotto", forma(t, QUI.above()).basso()[4] == 0);
        vero(t, "niente facce in mezzo", pezzi(t, Direction.UP).isEmpty()
                && FormaGas.pezzi(forma(t, QUI.above()), Direction.DOWN).isEmpty());
        t.succeed();
    }

    @GameTest(template = VUOTA)
    public static void unaFacciaSparisceSoloSeCoperta(GameTestHelper t) {
        for (TipoGas tipo : new TipoGas[] {TipoGas.GAS_ROGGIO, TipoGas.GRISU, TipoGas.NUBE_ELETTRICA}) {
            metti5(t, tipo, 6);
            vero(t, "senza vicini si vede", !pezzi(t, Direction.EAST).isEmpty());
            for (int altro = 1; altro <= 8; altro++) {
                metti(t, tipo, altro, 6, 5, 5);
                boolean nascosta = pezzi(t, Direction.EAST).isEmpty();
                vero(t, tipo.id + " accanto a " + altro, nascosta == (altro >= 6));
                // Il pezzo scoperto arriva esattamente al bordo del vicino: nessun buco.
                float[] suo = forma(t, QUI.east()).alto();
                float[] mio = forma(t, QUI).alto();
                for (FormaGas.Pezzo p : pezzi(t, Direction.EAST)) {
                    float[] a = p.angoli()[1];
                    if (a[1] > forma(t, QUI).basso()[4] + 2) {
                        int z = (int) a[2] / 8;
                        vero(t, "gradino continuo", Math.abs(a[1] - suo[z]) < 0.01F && a[1] < mio[6 + z]);
                    }
                }
            }
            metti(t, TipoGas.FUMO, 8, 6, 5, 5);
            vero(t, "un altro gas non copre", !pezzi(t, Direction.EAST).isEmpty());
            t.setBlock(QUI.east(), Blocks.GLASS);
            vero(t, "il vetro non copre", !pezzi(t, Direction.EAST).isEmpty());
            t.setBlock(QUI.east(), Blocks.STONE);
            vero(t, "la pietra copre", pezzi(t, Direction.EAST).isEmpty());
            t.setBlock(QUI.east(), Blocks.AIR);
        }
        // Sopra e sotto un blocco pieno si nasconde solo la faccia che lo tocca.
        t.setBlock(QUI.above(), Blocks.STONE);
        t.setBlock(QUI.below(), Blocks.STONE);
        metti5(t, TipoGas.GAS_ROGGIO, 4);
        vero(t, "cima staccata dalla pietra: si vede", !pezzi(t, Direction.UP).isEmpty());
        vero(t, "fondo appoggiato: nascosto", pezzi(t, Direction.DOWN).isEmpty());
        metti5(t, TipoGas.GRISU, 4);
        vero(t, "cima appoggiata: nascosta", pezzi(t, Direction.UP).isEmpty());
        vero(t, "fondo staccato: si vede", !pezzi(t, Direction.DOWN).isEmpty());
        t.succeed();
    }

    @GameTest(template = VUOTA)
    public static void leParticelleNasconoNelGas(GameTestHelper t) {
        for (TipoGas tipo : new TipoGas[] {TipoGas.GAS_ROGGIO, TipoGas.GRISU, TipoGas.NUBE_ELETTRICA}) {
            metti5(t, tipo, 1);
            BlockPos mondo = t.absolutePos(QUI);
            FormaGas.Forma f = forma(t, QUI);
            for (int i = 0; i < 200; i++) {
                Vec3 p = FormaGas.puntoDentro(t.getLevel(), mondo, t.getLevel().getBlockState(mondo),
                        t.getLevel().random);
                double y = (p.y - mondo.getY()) * 16;
                vero(t, "dentro il volume", y >= f.minimo() - 0.01 && y <= f.massimo() + 0.01);
            }
        }
        t.succeed();
    }
}
