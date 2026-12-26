package com.example.examplemod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class Registri {
    public static final DeferredRegister<Block> BLOCCHI =
            DeferredRegister.create(ForgeRegistries.BLOCKS, ExampleMod.MODID);
    public static final DeferredRegister<Item> OGGETTI =
            DeferredRegister.create(ForgeRegistries.ITEMS, ExampleMod.MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, ExampleMod.MODID);
    public static final DeferredRegister<MenuType<?>> MENU =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, ExampleMod.MODID);
    public static final DeferredRegister<MobEffect> EFFETTI =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ExampleMod.MODID);
    public static final DeferredRegister<CreativeModeTab> SCHEDE =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ExampleMod.MODID);

    public static final RegistryObject<Block> GAS = BLOCCHI.register("gas",
            () -> new BloccoGas(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.NONE).replaceable().noCollission().noOcclusion().noLootTable()
                    .pushReaction(PushReaction.DESTROY)));

    public static final RegistryObject<Block> CASSA = BLOCCHI.register("contatore",
            () -> new BloccoContatore(BlockBehaviour.Properties.of().strength(2.0F)));

    public static final RegistryObject<Item> CASSA_ITEM = OGGETTI.register("contatore",
            () -> new BlockItem(CASSA.get(), new Item.Properties()));

    public static final RegistryObject<BlockEntityType<ContatoreEntity>> CONTATORE =
            BLOCK_ENTITY.register("contatore",
                    () -> BlockEntityType.Builder.of(ContatoreEntity::new, CASSA.get()).build(null));

    public static final RegistryObject<MenuType<ContatoreMenu>> CONTATORE_MENU =
            MENU.register("contatore",
                    () -> IForgeMenuType.create((id, inventario, buf) -> new ContatoreMenu(id, inventario)));

    public static final RegistryObject<MobEffect> STORDIMENTO = EFFETTI.register("stordimento",
            () -> new EffettoStordimento(MobEffectCategory.HARMFUL, 0x556B2F));

    public static final RegistryObject<CreativeModeTab> SCHEDA = SCHEDE.register("generale",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.examplemod"))
                    .icon(() -> CASSA_ITEM.get().getDefaultInstance())
                    .displayItems((parametri, uscita) -> uscita.accept(CASSA_ITEM.get()))
                    .build());

    public static void registra(IEventBus bus) {
        BLOCCHI.register(bus);
        OGGETTI.register(bus);
        BLOCK_ENTITY.register(bus);
        MENU.register(bus);
        EFFETTI.register(bus);
        SCHEDE.register(bus);
    }
}
