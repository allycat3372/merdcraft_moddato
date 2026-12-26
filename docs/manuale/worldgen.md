# Generazione del mondo

In 1.20.1 servono quattro pezzi:
1. una **Feature** (il codice che piazza i blocchi), registrata in
   `ForgeRegistries.FEATURES`: [SaccaGas.java](esempi/SaccaGas.java);
2. `data/<modid>/worldgen/configured_feature/sacca_gas.json`;
3. `data/<modid>/worldgen/placed_feature/sacca_gas.json` (quante, dove);
4. `data/<modid>/forge/biome_modifier/sacca_gas.json` (in quali biomi).

```json
{ "type": "examplemod:sacca_gas", "config": {} }
```
```json
{ "feature": "examplemod:sacca_gas",
  "placement": [
    { "type": "minecraft:rarity_filter", "chance": 3 },
    { "type": "minecraft:in_square" },
    { "type": "minecraft:height_range", "height": { "type": "minecraft:uniform",
      "min_inclusive": { "absolute": -32 }, "max_inclusive": { "absolute": 48 } } },
    { "type": "minecraft:biome" } ] }
```
```json
{ "type": "forge:add_features", "biomes": "#minecraft:is_overworld",
  "features": "examplemod:sacca_gas", "step": "underground_decoration" }
```

- La feature scrive solo vicino all'origine (chunk vicini), altrimenti errore
  "far chunk".
- Appare solo in **chunk nuovi**: provare con un mondo nuovo o con
  `/place feature examplemod:sacca_gas`.
- La frequenza nei JSON non si cambia dal file di configurazione: per farlo,
  leggere il config dentro la feature (o creare un `PlacementModifier`).
- Durante la generazione usare `Block.UPDATE_CLIENTS`: niente aggiornamenti dei
  vicini. Con quel flag non aspettarsi che i blocchi si attivino subito;
  se serve, programmare il tick con `level.scheduleTick` (da verificare in gioco).
