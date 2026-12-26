# Dati e data generation

Ricette, bottino, tag, modelli e traduzioni sono file JSON. Invece di scriverli
a mano si generano con `./gradlew runData`: [Dati.java](esempi/Dati.java).

```java
generatore.addProvider(event.includeServer(), new Ricette(uscita));
generatore.addProvider(event.includeClient(), new Italiano(uscita));
```

- Il bottino controlla che **ogni** blocco in `getKnownBlocks` abbia una tabella;
  i blocchi senza oggetti usano `noLootTable()` e restano fuori dall'elenco.
- Un blocco senza tabella di bottino non lascia niente quando si rompe.
- I modelli generati richiedono che le texture esistano già.
- Tag propri: `TagKey<Block> X = BlockTags.create(new ResourceLocation(MODID, "x"));`
  poi nel provider `tag(X).add(...)`. Rendono la mod estendibile dai modpack.
- Per blocchi trasparenti, nel modello: `"render_type": "minecraft:translucent"`.

## Tipo di danno (1.20.1)
File `data/<modid>/damage_type/soffocamento_gas.json`:
```json
{ "message_id": "examplemod.soffocamento_gas", "scaling": "never", "exhaustion": 0.0 }
```
Uso: [Danni.java](esempi/Danni.java), poi
`creatura.hurt(Danni.soffocamento(level), 1.0F)`. Messaggio di morte: chiave
`death.attack.examplemod.soffocamento_gas`, con `%1$s` per il nome.
Per ignorare l'armatura: aggiungere il tipo al tag
`data/minecraft/tags/damage_type/bypasses_armor.json`.
