package io.github.allycat3372.esalazioni.client;

import io.github.allycat3372.esalazioni.gas.FormaGas;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

/**
 * Sostituisce il cubo dei blocchi di gas con la forma di {@link FormaGas}. Tutte le facce escono
 * nella lista senza lato: le parti coperte sono già tolte qui, non dal gioco.
 */
public final class ModelloGas extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<Luogo> LUOGO = new ModelProperty<>();
    /** Un filo di luce propria: nel buio il gas si intravede senza illuminare nulla. */
    private static final int LUCE = 5 << 4;

    private record Luogo(FormaGas.Forma forma, long seme) {
    }

    private final boolean fiamma;

    public ModelloGas(BakedModel originale, boolean fiamma) {
        super(originale);
        this.fiamma = fiamma;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState stato, ModelData dati) {
        return dati.derive().with(LUOGO, new Luogo(FormaGas.calcola(level, pos, stato), Mth.getSeed(pos))).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState stato, Direction lato, RandomSource caso, ModelData dati,
                                    RenderType tipo) {
        Luogo luogo = dati.get(LUOGO);
        if (luogo == null) { // fuori dal mondo (oggetto, animazioni): il modello semplice
            return super.getQuads(stato, lato, caso, dati, tipo);
        }
        if (lato != null) {
            return List.of();
        }
        if (fiamma) {
            return fiamme(super.getQuads(stato, null, caso, ModelData.EMPTY, tipo), luogo.forma());
        }
        List<BakedQuad> facce = new ArrayList<>();
        for (Direction d : Direction.values()) {
            for (FormaGas.Pezzo pezzo : FormaGas.pezzi(luogo.forma(), d)) {
                facce.add(faccia(pezzo, getParticleIcon(ModelData.EMPTY), luogo.seme()));
            }
        }
        return facce;
    }

    /** Le lamine di fiamma, schiacciate all'altezza del gas. */
    private static List<BakedQuad> fiamme(List<BakedQuad> lamine, FormaGas.Forma forma) {
        float altezza = forma.massimo() - forma.minimo();
        float basso = (forma.minimo() - 3 * altezza / 16) / 16;
        float alto = (forma.massimo() + 3 * altezza / 16) / 16;
        List<BakedQuad> facce = new ArrayList<>(lamine.size());
        for (BakedQuad q : lamine) {
            int[] v = q.getVertices().clone();
            for (int i = 1; i < v.length; i += 8) {
                float quota = (Float.intBitsToFloat(v[i]) * 16 + 3) / 22; // le lamine vanno da -3 a 19
                v[i] = Float.floatToRawIntBits(Mth.lerp(quota, basso, alto));
            }
            facce.add(new BakedQuad(v, q.getTintIndex(), q.getDirection(), q.getSprite(), q.isShade(),
                    q.hasAmbientOcclusion()));
        }
        return facce;
    }

    private static BakedQuad faccia(FormaGas.Pezzo pezzo, TextureAtlasSprite immagine, long seme) {
        Direction lato = pezzo.lato();
        int[] v = new int[32];
        for (int i = 0; i < 4; i++) {
            float[] p = pezzo.angoli()[i];
            float u;
            float t;
            if (lato.getAxis() == Direction.Axis.Y) {
                // Girata a caso in base al posto, così i fiocchi non si ripetono in fila.
                u = p[0];
                t = p[2];
                for (int giro = (int) (seme >>> 20 & 3); giro > 0; giro--) {
                    float prima = u;
                    u = t;
                    t = 16 - prima;
                }
            } else {
                u = lato.getAxis() == Direction.Axis.Z ? p[0] : p[2];
                u = (seme >>> 24 + lato.ordinal() & 1) == 0 ? u : 16 - u;
                t = 16 - p[1];
            }
            int o = i * 8;
            v[o] = Float.floatToRawIntBits(p[0] / 16);
            v[o + 1] = Float.floatToRawIntBits(p[1] / 16);
            v[o + 2] = Float.floatToRawIntBits(p[2] / 16);
            v[o + 3] = -1;
            v[o + 4] = Float.floatToRawIntBits(immagine.getU(u));
            v[o + 5] = Float.floatToRawIntBits(immagine.getV(t));
            v[o + 6] = LUCE;
        }
        return new BakedQuad(v, 0, lato, immagine, false, false);
    }
}
