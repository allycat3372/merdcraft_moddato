package io.github.allycat3372.esalazioni.client;

import io.github.allycat3372.esalazioni.Esalazioni;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.macchine.FornoGasEntity;
import io.github.allycat3372.esalazioni.macchine.FornoGasMenu;
import io.github.allycat3372.esalazioni.macchine.Messaggi;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class SchermataFornoGas extends AbstractContainerScreen<FornoGasMenu> {
    private static final ResourceLocation SFONDO =
            new ResourceLocation(Esalazioni.MODID, "textures/gui/forno_gas.png");
    private static final int BARRA_X = 27;
    private static final int BARRA_Y = 19;
    private static final int BARRA_LARGA = 10;
    private static final int BARRA_ALTA = 48;

    public SchermataFornoGas(FornoGasMenu menu, Inventory zaino, Component titolo) {
        super(menu, zaino, titolo);
    }

    @Override
    protected void renderBg(GuiGraphics grafica, float parziale, int topoX, int topoY) {
        grafica.blit(SFONDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        int altezza = menu.gas() * BARRA_ALTA / FornoGasEntity.CAPIENZA;
        int base = topPos + BARRA_Y + BARRA_ALTA;
        grafica.fill(leftPos + BARRA_X, base - altezza, leftPos + BARRA_X + BARRA_LARGA, base,
                0xFF000000 | TipoGas.GRISU.colore);
        grafica.blit(SFONDO, leftPos + 80, topPos + 35, 176, 0, menu.progresso(24), 16);
        if (menu.acceso()) {
            grafica.blit(SFONDO, leftPos + 57, topPos + 54, 176, 16, 14, 14);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics grafica, int topoX, int topoY) {
        super.renderLabels(grafica, topoX, topoY);
        String velocita = String.format(Locale.ROOT, "×%.1f", menu.velocita() / 100.0);
        grafica.drawString(font, velocita, 82, 56, menu.velocita() > 100 ? 0xB04A10 : 0x404040, false);
    }

    @Override
    public void render(GuiGraphics grafica, int topoX, int topoY, float parziale) {
        renderBackground(grafica);
        super.render(grafica, topoX, topoY, parziale);
        renderTooltip(grafica, topoX, topoY);
        if (isHovering(BARRA_X, BARRA_Y, BARRA_LARGA, BARRA_ALTA, topoX, topoY)) {
            grafica.renderTooltip(font,
                    Messaggi.contenuto(TipoGas.GRISU, menu.gas(), FornoGasEntity.CAPIENZA), topoX, topoY);
        } else if (isHovering(80, 54, 34, 12, topoX, topoY)) {
            grafica.renderTooltip(font, Component.translatable("messaggio.esalazioni.forno.velocita"), topoX, topoY);
        }
    }
}
