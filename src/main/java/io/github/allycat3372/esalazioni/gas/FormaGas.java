package io.github.allycat3372.esalazioni.gas;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * La forma di un blocco di gas: solo aspetto, nessuna regola di gioco. Le misure sono in pixel
 * (16 = un blocco). Ogni unità di gas vale 2 pixel di altezza: chi scende poggia sul fondo, chi
 * sale sta in alto, chi galleggia è centrato. Verso lo stesso gas sopra o sotto il blocco si allunga
 * fino al bordo, così le colonne non hanno fessure.
 *
 * <p>Fondo e cima sono griglie di 3x3 punti (indice {@code x * 3 + z}). Le piccole irregolarità
 * dipendono solo dal punto nel mondo: due blocchi vicini hanno lo stesso bordo e combaciano.
 */
public final class FormaGas {
    private static final float IRREGOLARITA = 1.25F;

    /** Un blocco accanto: opaco, oppure lo stesso gas con la sua forma. */
    public record Vicino(boolean opaco, float[] basso, float[] alto) {
    }

    /** {@code vicini} è in ordine di {@link Direction#ordinal()}; null = non copre niente. */
    public record Forma(float[] basso, float[] alto, Vicino[] vicini) {
        public float minimo() {
            float m = 16;
            for (float y : basso) {
                m = Math.min(m, y);
            }
            return m;
        }

        public float massimo() {
            float m = 0;
            for (float y : alto) {
                m = Math.max(m, y);
            }
            return m;
        }
    }

    /** Un quadrilatero visibile: 4 angoli (x, y, z), in senso antiorario visto da fuori. */
    public record Pezzo(Direction lato, float[][] angoli) {
    }

    private FormaGas() {
    }

    public static Forma calcola(BlockGetter level, BlockPos pos, BlockState stato) {
        float[][] mia = superfici(level, pos, stato);
        Vicino[] vicini = new Vicino[6];
        for (Direction lato : Direction.values()) {
            BlockPos accanto = pos.relative(lato);
            BlockState altro = level.getBlockState(accanto);
            if (altro.is(stato.getBlock())) {
                float[][] sua = superfici(level, accanto, altro);
                vicini[lato.ordinal()] = new Vicino(false, sua[0], sua[1]);
            } else if (altro.isSolidRender(level, accanto)) {
                vicini[lato.ordinal()] = new Vicino(true, null, null);
            }
        }
        return new Forma(mia[0], mia[1], vicini);
    }

    private static float[][] superfici(BlockGetter level, BlockPos pos, BlockState stato) {
        TipoGas tipo = ((BloccoGas) stato.getBlock()).tipo;
        int c = stato.getValue(BloccoGas.CONCENTRAZIONE);
        boolean sopra = level.getBlockState(pos.above()).is(stato.getBlock());
        boolean sotto = level.getBlockState(pos.below()).is(stato.getBlock());
        float[] basso = new float[9];
        float[] alto = new float[9];
        for (int x = 0; x < 3; x++) {
            for (int z = 0; z < 3; z++) {
                float scarto = c == BloccoGas.MASSIMO ? 0
                        : irregolare(pos.getX() * 2 + x, pos.getY(), pos.getZ() * 2 + z);
                float y0;
                float y1;
                if (tipo.peso > 0) {
                    y0 = 0;
                    y1 = 2 * c + scarto;
                } else if (tipo.peso < 0) {
                    y0 = 16 - 2 * c - scarto;
                    y1 = 16;
                } else {
                    y0 = 8 - c - scarto / 2;
                    y1 = 8 + c + scarto / 2;
                }
                basso[x * 3 + z] = sotto ? 0 : y0;
                alto[x * 3 + z] = sopra ? 16 : y1;
            }
        }
        return new float[][] {basso, alto};
    }

    private static float irregolare(int x, int y, int z) {
        long h = Mth.getSeed(x, y, z);
        return ((h >>> 16 & 255) / 127.5F - 1) * IRREGOLARITA;
    }

    /** Le parti della faccia su questo lato che nessun vicino copre. */
    public static List<Pezzo> pezzi(Forma forma, Direction lato) {
        List<Pezzo> pezzi = new ArrayList<>();
        Vicino vicino = forma.vicini()[lato.ordinal()];
        if (lato.getAxis() == Direction.Axis.Y) {
            boolean cima = lato == Direction.UP;
            float[] y = cima ? forma.alto() : forma.basso();
            float bordo = cima ? 16 : 0;
            // Lo stesso gas sopra o sotto si unisce sempre; un blocco opaco copre solo se lo tocchiamo.
            if (vicino != null && (!vicino.opaco() || piatta(y, bordo))) {
                return pezzi;
            }
            for (int x = 0; x < 2; x++) {
                for (int z = 0; z < 2; z++) {
                    float[] a = angolo(x, z, y);
                    float[] b = angolo(x, z + 1, y);
                    float[] c = angolo(x + 1, z + 1, y);
                    float[] d = angolo(x + 1, z, y);
                    pezzi.add(new Pezzo(lato, cima ? new float[][] {a, b, c, d} : new float[][] {a, d, c, b}));
                }
            }
            return pezzi;
        }
        if (vicino != null && vicino.opaco()) {
            return pezzi;
        }
        for (int meta = 0; meta < 2; meta++) {
            // Sinistra e destra del tratto, per chi guarda la faccia da fuori.
            int[] sinistra = punto(lato, meta);
            int[] destra = punto(lato, meta + 1);
            float[] s = tratto(forma, vicino, lato, sinistra);
            float[] d = tratto(forma, vicino, lato, destra);
            // s e d: {mio fondo, mia cima, fondo del vicino, cima del vicino}
            aggiungi(pezzi, lato, sinistra, destra, s[0], Math.max(s[0], Math.min(s[1], s[2])),
                    d[0], Math.max(d[0], Math.min(d[1], d[2])));
            aggiungi(pezzi, lato, sinistra, destra, Math.min(s[1], Math.max(s[0], s[3])), s[1],
                    Math.min(d[1], Math.max(d[0], d[3])), d[1]);
        }
        return pezzi;
    }

    private static boolean piatta(float[] y, float a) {
        for (float v : y) {
            if (v != a) {
                return false;
            }
        }
        return true;
    }

    private static float[] angolo(int x, int z, float[] y) {
        return new float[] {x * 8, y[x * 3 + z], z * 8};
    }

    /** Il punto n (0..2) lungo il bordo di un lato, da sinistra a destra, come indici di griglia. */
    private static int[] punto(Direction lato, int n) {
        return switch (lato) {
            case NORTH -> new int[] {2 - n, 0};
            case SOUTH -> new int[] {n, 2};
            case WEST -> new int[] {0, n};
            default -> new int[] {2, 2 - n};
        };
    }

    private static float[] tratto(Forma forma, Vicino vicino, Direction lato, int[] p) {
        int i = p[0] * 3 + p[1];
        if (vicino == null) {
            return new float[] {forma.basso()[i], forma.alto()[i], 16, 0}; // nessuna copertura
        }
        int j = (p[0] - 2 * lato.getStepX()) * 3 + p[1] - 2 * lato.getStepZ();
        return new float[] {forma.basso()[i], forma.alto()[i], vicino.basso()[j], vicino.alto()[j]};
    }

    private static void aggiungi(List<Pezzo> pezzi, Direction lato, int[] s, int[] d,
                                 float sBasso, float sAlto, float dBasso, float dAlto) {
        // Senza vicino i due tratti sono "tutto" e "niente": il secondo è vuoto e si scarta qui.
        if (sAlto - sBasso < 0.01F && dAlto - dBasso < 0.01F) {
            return;
        }
        pezzi.add(new Pezzo(lato, new float[][] {
                {s[0] * 8, sAlto, s[1] * 8}, {s[0] * 8, sBasso, s[1] * 8},
                {d[0] * 8, dBasso, d[1] * 8}, {d[0] * 8, dAlto, d[1] * 8}}));
    }

    /** Un punto a caso dentro il gas, in coordinate del mondo: per le particelle. */
    public static Vec3 puntoDentro(BlockGetter level, BlockPos pos, BlockState stato, RandomSource caso) {
        Forma forma = calcola(level, pos, stato);
        float x = caso.nextFloat() * 2;
        float z = caso.nextFloat() * 2;
        float basso = altezza(forma.basso(), x, z);
        float y = basso + caso.nextFloat() * (altezza(forma.alto(), x, z) - basso);
        return new Vec3(pos.getX() + x / 2, pos.getY() + y / 16, pos.getZ() + z / 2);
    }

    private static float altezza(float[] y, float x, float z) {
        int i = Math.min((int) x, 1);
        int k = Math.min((int) z, 1);
        return Mth.lerp(x - i, Mth.lerp(z - k, y[i * 3 + k], y[i * 3 + k + 1]),
                Mth.lerp(z - k, y[(i + 1) * 3 + k], y[(i + 1) * 3 + k + 1]));
    }
}
