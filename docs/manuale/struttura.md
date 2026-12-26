# Struttura di una mod

```
src/main/java/<pacchetto>/
  MiaMod.java          classe con @Mod: collega tutto
  registro/            DeferredRegister
  blocco/ oggetto/     comportamento
  client/              SOLO codice grafico
  rete/ config/ dati/
src/main/resources/
  META-INF/mods.toml   scheda della mod (riempita da gradle.properties)
  pack.mcmeta          pack_format 15
  assets/<modid>/      lato client: blockstates, models, textures, lang, sounds
  data/<modid>/        lato server: recipes, loot_tables, tags, worldgen, damage_type
src/generated/resources/   prodotto da runData: non modificare a mano
```

Regole:
- `modid`: minuscolo, `a-z0-9_`, 2–64 caratteri, uguale in `@Mod`, in
  `gradle.properties` e nelle cartelle. Non cambiarlo dopo il rilascio.
- Nomi dei file di risorse solo minuscoli.
- In 1.20.1 le cartelle dati sono al **plurale** (`recipes`, `loot_tables`,
  `tags/blocks`, `tags/items`); dalla 1.21 cambiano.
- Classe principale corta: vedi [ExampleMod.java](esempi/ExampleMod.java).
