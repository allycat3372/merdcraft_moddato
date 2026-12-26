package io.github.allycat3372.esalazioni;

import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.mondo.SaccaGas;
import io.github.allycat3372.esalazioni.oggetti.Ampolla;
import io.github.allycat3372.esalazioni.oggetti.MascheraStoffa;
import io.github.allycat3372.esalazioni.oggetti.Rilevatore;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class Registri {
    private static final DeferredRegister<Block> BLOCCHI =
            DeferredRegister.create(ForgeRegistries.BLOCKS, Esalazioni.MODID);
    private static final DeferredRegister<Item> OGGETTI =
            DeferredRegister.create(ForgeRegistries.ITEMS, Esalazioni.MODID);
    private static final DeferredRegister<SoundEvent> SUONI =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, Esalazioni.MODID);
    private static final DeferredRegister<Feature<?>> GENERATORI =
            DeferredRegister.create(ForgeRegistries.FEATURES, Esalazioni.MODID);
    private static final DeferredRegister<CreativeModeTab> SCHEDE =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Esalazioni.MODID);

    public static final Map<TipoGas, RegistryObject<BloccoGas>> GAS = new EnumMap<>(TipoGas.class);
    public static final Map<TipoGas, RegistryObject<Item>> OGGETTI_GAS = new EnumMap<>(TipoGas.class);
    public static final Map<TipoGas, RegistryObject<Ampolla>> AMPOLLE = new EnumMap<>(TipoGas.class);

    static {
        for (TipoGas tipo : TipoGas.values()) {
            RegistryObject<BloccoGas> blocco = BLOCCHI.register(tipo.id, () -> new BloccoGas(tipo));
            GAS.put(tipo, blocco);
            OGGETTI_GAS.put(tipo, OGGETTI.register(tipo.id,
                    () -> new BlockItem(blocco.get(), new Item.Properties())));
            if (tipo.imbottigliabile()) {
                AMPOLLE.put(tipo, OGGETTI.register("ampolla_" + tipo.id, () -> new Ampolla(tipo)));
            }
        }
    }

    public static final RegistryObject<Item> RILEVATORE = OGGETTI.register("rilevatore", Rilevatore::new);
    public static final RegistryObject<Item> MASCHERA_STOFFA =
            OGGETTI.register("maschera_stoffa", MascheraStoffa::new);

    public static final RegistryObject<SoundEvent> TIC = SUONI.register("rilevatore.tic",
            () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Esalazioni.MODID, "rilevatore.tic")));

    static {
        GENERATORI.register("sacca_gas", SaccaGas::new);
        SCHEDE.register("esalazioni", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.esalazioni"))
                .icon(() -> RILEVATORE.get().getDefaultInstance())
                .displayItems((parametri, uscita) -> {
                    uscita.accept(RILEVATORE.get());
                    uscita.accept(MASCHERA_STOFFA.get());
                    AMPOLLE.values().forEach(a -> uscita.accept(a.get()));
                    OGGETTI_GAS.values().forEach(o -> uscita.accept(o.get()));
                })
                .build());
    }

    private Registri() {
    }

    static void registra(IEventBus bus) {
        BLOCCHI.register(bus);
        OGGETTI.register(bus);
        SUONI.register(bus);
        GENERATORI.register(bus);
        SCHEDE.register(bus);
    }
}
