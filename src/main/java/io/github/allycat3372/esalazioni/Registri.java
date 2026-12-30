package io.github.allycat3372.esalazioni;

import io.github.allycat3372.esalazioni.gas.BloccoGas;
import io.github.allycat3372.esalazioni.gas.TipoGas;
import io.github.allycat3372.esalazioni.macchine.AspiratoreEntity;
import io.github.allycat3372.esalazioni.macchine.BloccoAspiratore;
import io.github.allycat3372.esalazioni.macchine.BloccoFornoGas;
import io.github.allycat3372.esalazioni.macchine.BloccoPompa;
import io.github.allycat3372.esalazioni.macchine.BloccoSerbatoio;
import io.github.allycat3372.esalazioni.macchine.BloccoTubo;
import io.github.allycat3372.esalazioni.macchine.FornoGasEntity;
import io.github.allycat3372.esalazioni.macchine.FornoGasMenu;
import io.github.allycat3372.esalazioni.macchine.LanternaGas;
import io.github.allycat3372.esalazioni.macchine.PompaEntity;
import io.github.allycat3372.esalazioni.macchine.SerbatoioEntity;
import io.github.allycat3372.esalazioni.macchine.TuboEntity;
import io.github.allycat3372.esalazioni.mondo.SaccaGas;
import io.github.allycat3372.esalazioni.oggetti.Ampolla;
import io.github.allycat3372.esalazioni.oggetti.CristalloSentinella;
import io.github.allycat3372.esalazioni.oggetti.Maschera;
import io.github.allycat3372.esalazioni.oggetti.Rilevatore;
import io.github.allycat3372.esalazioni.oggetti.Scheggia;
import io.github.allycat3372.esalazioni.oggetti.ScheggiaEntity;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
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

    private static final DeferredRegister<BlockEntityType<?>> ENTITA =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, Esalazioni.MODID);
    private static final DeferredRegister<EntityType<?>> CREATURE =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, Esalazioni.MODID);
    private static final DeferredRegister<MenuType<?>> MENU =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, Esalazioni.MODID);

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
            OGGETTI.register("maschera_stoffa", () -> new Maschera(Maschera.Materiale.STOFFA));
    public static final RegistryObject<Item> MASCHERA_FERRO =
            OGGETTI.register("maschera_ferro", () -> new Maschera(Maschera.Materiale.FERRO));

    public static final RegistryObject<Block> TUBO =
            blocco("tubo", () -> new BloccoTubo(metallo().strength(1.0F).noOcclusion()));
    public static final RegistryObject<Block> POMPA = blocco("pompa", () -> new BloccoPompa(metallo()));
    public static final RegistryObject<Block> ASPIRATORE =
            blocco("aspiratore", () -> new BloccoAspiratore(metallo()));
    public static final RegistryObject<Block> SERBATOIO =
            blocco("serbatoio", () -> new BloccoSerbatoio(metallo().noOcclusion()));
    public static final RegistryObject<Block> LANTERNA =
            blocco("lanterna_gas", () -> new LanternaGas(metallo().sound(SoundType.LANTERN).noOcclusion()
                    .pushReaction(PushReaction.DESTROY)));
    public static final RegistryObject<Block> FORNO = blocco("forno_gas", () -> new BloccoFornoGas(metallo()));

    public static final RegistryObject<Block> SENTINELLA = blocco("cristallo_sentinella",
            () -> new CristalloSentinella(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_CYAN)
                    .sound(SoundType.AMETHYST).strength(1.0F).noOcclusion()
                    .lightLevel(s -> s.getValue(CristalloSentinella.ACCESO) ? 12 : 0)));

    public static final RegistryObject<Item> SCHEGGIA = OGGETTI.register("scheggia_luminosa", Scheggia::new);
    public static final RegistryObject<EntityType<ScheggiaEntity>> SCHEGGIA_ENTITY =
            CREATURE.register("scheggia_luminosa", () -> EntityType.Builder
                    .<ScheggiaEntity>of(ScheggiaEntity::new, MobCategory.MISC).sized(0.25F, 0.25F)
                    .clientTrackingRange(4).updateInterval(10).build("scheggia_luminosa"));

    public static final RegistryObject<BlockEntityType<TuboEntity>> TUBO_ENTITY =
            entita("tubo", TuboEntity::new, TUBO);
    public static final RegistryObject<BlockEntityType<PompaEntity>> POMPA_ENTITY =
            entita("pompa", PompaEntity::new, POMPA);
    public static final RegistryObject<BlockEntityType<AspiratoreEntity>> ASPIRATORE_ENTITY =
            entita("aspiratore", AspiratoreEntity::new, ASPIRATORE);
    public static final RegistryObject<BlockEntityType<SerbatoioEntity>> SERBATOIO_ENTITY =
            entita("serbatoio", SerbatoioEntity::new, SERBATOIO);
    public static final RegistryObject<BlockEntityType<FornoGasEntity>> FORNO_ENTITY =
            entita("forno_gas", FornoGasEntity::new, FORNO);

    public static final RegistryObject<MenuType<FornoGasMenu>> FORNO_MENU = MENU.register("forno_gas",
            () -> new MenuType<>(FornoGasMenu::new, FeatureFlags.VANILLA_SET));

    public static final RegistryObject<SoundEvent> TIC = suono("rilevatore.tic");
    // Suoni del gioco riusati, con un sottotitolo proprio: senza, la scheggia "era" una palla di neve.
    public static final RegistryObject<SoundEvent> LANCIO_SCHEGGIA = suono("scheggia.lancio");
    public static final RegistryObject<SoundEvent> ROTTURA_SCHEGGIA = suono("scheggia.rottura");

    static {
        GENERATORI.register("sacca_gas", SaccaGas::new);
        SCHEDE.register("esalazioni", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.esalazioni"))
                .icon(() -> RILEVATORE.get().getDefaultInstance())
                .displayItems((parametri, uscita) -> {
                    uscita.accept(RILEVATORE.get());
                    uscita.accept(SENTINELLA.get());
                    uscita.accept(SCHEGGIA.get());
                    uscita.accept(MASCHERA_STOFFA.get());
                    uscita.accept(MASCHERA_FERRO.get());
                    for (var macchina : List.of(LANTERNA, TUBO, POMPA, ASPIRATORE, SERBATOIO, FORNO)) {
                        uscita.accept(macchina.get());
                    }
                    AMPOLLE.values().forEach(a -> uscita.accept(a.get()));
                    OGGETTI_GAS.values().forEach(o -> uscita.accept(o.get()));
                })
                .build());
    }

    private Registri() {
    }

    private static RegistryObject<SoundEvent> suono(String id) {
        return SUONI.register(id,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(Esalazioni.MODID, id)));
    }

    private static BlockBehaviour.Properties metallo() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).sound(SoundType.METAL).strength(2.5F, 6.0F);
    }

    private static RegistryObject<Block> blocco(String id, Supplier<Block> crea) {
        RegistryObject<Block> blocco = BLOCCHI.register(id, crea);
        OGGETTI.register(id, () -> new BlockItem(blocco.get(), new Item.Properties()));
        return blocco;
    }

    private static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> entita(
            String id, BlockEntityType.BlockEntitySupplier<T> crea, RegistryObject<Block> blocco) {
        return ENTITA.register(id, () -> BlockEntityType.Builder.of(crea, blocco.get()).build(null));
    }

    static void registra(IEventBus bus) {
        BLOCCHI.register(bus);
        OGGETTI.register(bus);
        SUONI.register(bus);
        ENTITA.register(bus);
        CREATURE.register(bus);
        MENU.register(bus);
        GENERATORI.register(bus);
        SCHEDE.register(bus);
    }
}
