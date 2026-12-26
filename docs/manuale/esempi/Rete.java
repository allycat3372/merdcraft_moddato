package com.example.examplemod;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Optional;

public class Rete {
    private static final String VERSIONE = "1";

    public static final SimpleChannel CANALE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(ExampleMod.MODID, "principale"),
            () -> VERSIONE, VERSIONE::equals, VERSIONE::equals);

    public record Livello(int valore) {
        static void scrivi(Livello msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.valore);
        }

        static Livello leggi(FriendlyByteBuf buf) {
            return new Livello(buf.readVarInt());
        }

        static void gestisci(Livello msg, Supplier<NetworkEvent.Context> contesto) {
            contesto.get().enqueueWork(() ->
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RicezioneClient.livello(msg.valore)));
            contesto.get().setPacketHandled(true);
        }
    }

    public static void registra() {
        CANALE.registerMessage(0, Livello.class, Livello::scrivi, Livello::leggi, Livello::gestisci,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    public static void invia(ServerPlayer giocatore, int valore) {
        CANALE.send(PacketDistributor.PLAYER.with(() -> giocatore), new Livello(valore));
    }
}
