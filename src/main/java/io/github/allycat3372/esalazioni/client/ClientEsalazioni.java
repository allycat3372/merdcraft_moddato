package io.github.allycat3372.esalazioni.client;

import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.Registri;
import io.github.allycat3372.esalazioni.gas.Effetti;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.macchine.SerbatoioEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Solo grafica: colori dei gas e velo sullo schermo. */
@Mod.EventBusSubscriber(modid = Esalazioni.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEsalazioni {
    private static final int OPACITA_VELO = 0x50;

    private ClientEsalazioni() {
    }

    @SubscribeEvent
    public static void avvio(FMLClientSetupEvent evento) {
        evento.enqueueWork(() -> MenuScreens.register(Registri.FORNO_MENU.get(), SchermataFornoGas::new));
    }

    @SubscribeEvent
    public static void formaDeiGas(ModelEvent.ModifyBakingResult evento) {
        for (TipoGas tipo : TipoGas.values()) {
            for (BlockState stato : Registri.GAS.get(tipo).get().getStateDefinition().getPossibleStates()) {
                evento.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(stato),
                        (nome, modello) -> new ModelloGas(modello, tipo == TipoGas.GAS_ARDENTE));
            }
        }
    }

    @SubscribeEvent
    public static void creature(EntityRenderersEvent.RegisterRenderers evento) {
        evento.registerEntityRenderer(Registri.SCHEGGIA_ENTITY.get(),
                contesto -> new ThrownItemRenderer<>(contesto, 1.0F, true)); // sempre luminosa
    }

    @SubscribeEvent
    public static void coloriBlocchi(RegisterColorHandlersEvent.Block evento) {
        evento.register((stato, level, pos, indice) -> level != null && pos != null
                && level.getBlockEntity(pos) instanceof SerbatoioEntity serbatoio && serbatoio.gas() != null
                ? serbatoio.gas().colore : -1, Registri.SERBATOIO.get());
        for (TipoGas tipo : TipoGas.values()) {
            evento.register((stato, level, pos, indice) -> tipo.colore, Registri.GAS.get(tipo).get());
        }
    }

    @SubscribeEvent
    public static void coloriOggetti(RegisterColorHandlersEvent.Item evento) {
        for (TipoGas tipo : TipoGas.values()) {
            evento.register((pila, strato) -> strato == 0 ? tipo.colore : -1, Registri.OGGETTI_GAS.get(tipo).get());
        }
        Registri.AMPOLLE.forEach((tipo, ampolla) ->
                evento.register((pila, strato) -> strato == 0 ? tipo.colore : -1, ampolla.get()));
    }

    @SubscribeEvent
    public static void velo(RegisterGuiOverlaysEvent evento) {
        evento.registerBelowAll("velo_gas", (gui, grafica, parziale, larghezza, altezza) -> {
            var giocatore = Minecraft.getInstance().player;
            if (giocatore == null || giocatore.isSpectator()
                    || !Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
                return;
            }
            TipoGas tipo = Effetti.gasAgliOcchi(giocatore);
            if (tipo != null) {
                grafica.fill(0, 0, larghezza, altezza, OPACITA_VELO << 24 | tipo.colore);
            }
        });
    }
}
