package com.example.examplemod;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.data.LanguageProvider;
import net.minecraftforge.data.event.GatherDataEvent;

public class Dati {
    public static void raccogli(GatherDataEvent event) {
        DataGenerator generatore = event.getGenerator();
        PackOutput uscita = generatore.getPackOutput();
        ExistingFileHelper file = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> ricerca = event.getLookupProvider();

        generatore.addProvider(event.includeClient(), new Italiano(uscita));
        generatore.addProvider(event.includeClient(), new Modelli(uscita, file));
        generatore.addProvider(event.includeServer(), new Ricette(uscita));
        generatore.addProvider(event.includeServer(), new TagBlocchi(uscita, ricerca, file));
        generatore.addProvider(event.includeServer(), new LootTableProvider(uscita, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(Bottino::new, LootContextParamSets.BLOCK))));
    }

    static class Italiano extends LanguageProvider {
        Italiano(PackOutput uscita) {
            super(uscita, ExampleMod.MODID, "it_it");
        }

        @Override
        protected void addTranslations() {
            add(Registri.CASSA.get(), "Contatore");
            add(Registri.GAS.get(), "Gas di prova");
            add("itemGroup.examplemod", "Mod di esempio");
        }
    }

    static class Modelli extends BlockStateProvider {
        Modelli(PackOutput uscita, ExistingFileHelper file) {
            super(uscita, ExampleMod.MODID, file);
        }

        @Override
        protected void registerStatesAndModels() {
            simpleBlockWithItem(Registri.CASSA.get(), cubeAll(Registri.CASSA.get()));
        }
    }

    static class Ricette extends RecipeProvider {
        Ricette(PackOutput uscita) {
            super(uscita);
        }

        @Override
        protected void buildRecipes(Consumer<FinishedRecipe> salva) {
            ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, Registri.CASSA_ITEM.get())
                    .pattern(" I ")
                    .pattern("IRI")
                    .pattern(" I ")
                    .define('I', Items.IRON_INGOT)
                    .define('R', Items.REDSTONE)
                    .unlockedBy("ha_ferro", has(Items.IRON_INGOT))
                    .save(salva);
        }
    }

    static class TagBlocchi extends BlockTagsProvider {
        TagBlocchi(PackOutput uscita, CompletableFuture<HolderLookup.Provider> ricerca, ExistingFileHelper file) {
            super(uscita, ricerca, ExampleMod.MODID, file);
        }

        @Override
        protected void addTags(HolderLookup.Provider fornitore) {
            tag(BlockTags.MINEABLE_WITH_PICKAXE).add(Registri.CASSA.get());
        }
    }

    static class Bottino extends BlockLootSubProvider {
        Bottino() {
            super(Set.of(), FeatureFlags.REGISTRY.allFlags());
        }

        @Override
        protected void generate() {
            dropSelf(Registri.CASSA.get());
        }

        @Override
        protected Iterable<Block> getKnownBlocks() {
            return List.of(Registri.CASSA.get()); // il gas usa noLootTable()
        }
    }
}
