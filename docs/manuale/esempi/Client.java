package com.example.examplemod;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = ExampleMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Client {
    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(Registri.CONTATORE_MENU.get(), Schermata::new));
    }

    public static class Schermata extends AbstractContainerScreen<ContatoreMenu> {
        public Schermata(ContatoreMenu menu, Inventory inventario, Component titolo) {
            super(menu, inventario, titolo);
        }

        @Override
        public void render(GuiGraphics grafica, int mouseX, int mouseY, float parziale) {
            renderBackground(grafica);
            super.render(grafica, mouseX, mouseY, parziale);
            renderTooltip(grafica, mouseX, mouseY);
        }

        @Override
        protected void renderBg(GuiGraphics grafica, float parziale, int mouseX, int mouseY) {
            grafica.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xFFC6C6C6);
        }
    }
}
