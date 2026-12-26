package com.example.examplemod;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class RicezioneClient {
    public static void livello(int valore) {
        if (Minecraft.getInstance().player != null) {
            Minecraft.getInstance().player.displayClientMessage(
                    Component.translatable("messaggio.examplemod.livello", valore), true);
        }
    }
}
