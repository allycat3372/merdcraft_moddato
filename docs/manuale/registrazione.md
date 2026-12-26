# Registrazione

Tutto ciò che il gioco conosce per nome va **registrato** con un
`DeferredRegister`, collegato al *mod event bus*. Esempio completo:
[Registri.java](esempi/Registri.java).

```java
public static final DeferredRegister<Block> BLOCCHI =
        DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
public static final RegistryObject<Block> CASSA = BLOCCHI.register("cassa",
        () -> new Block(BlockBehaviour.Properties.of().strength(2.0F)));
// nel costruttore della mod:
BLOCCHI.register(modBus);
```

- Mai `new Block(...)` fuori dal fornitore; usare `CASSA.get()` solo dopo la
  registrazione (non in campi statici calcolati subito).
- Un blocco **non** crea da solo l'oggetto: registrare anche un `BlockItem`.
- Scheda creativa: registro `Registries.CREATIVE_MODE_TAB`; per aggiungere a
  schede esistenti, evento `BuildCreativeModeTabContentsEvent` (mod bus).

## Blocchi con stato
Proprietà in `createBlockStateDefinition`, valore iniziale con
`registerDefaultState` ([BloccoGas.java](esempi/BloccoGas.java)). Ogni
combinazione è uno stato in memoria: poche proprietà, pochi valori.

## Block entity
Solo se il blocco deve ricordare dati o fare calcoli continui.
[BloccoContatore.java](esempi/BloccoContatore.java) +
[ContatoreEntity.java](esempi/ContatoreEntity.java).
- `BaseEntityBlock` rende invisibile: sovrascrivere `getRenderShape`.
- Dati: `saveAdditional` / `load`, e `setChanged()` dopo ogni modifica.
- Se il client deve vederli: `getUpdateTag`, `getUpdatePacket`
  (`ClientboundBlockEntityDataPacket.create(this)`) e
  `level.sendBlockUpdated(...)`.
- Contenuto da non perdere quando si rompe: gestirlo in `onRemove` o nel bottino.

## Menu (finestre)
Menu sul server ([ContatoreMenu.java](esempi/ContatoreMenu.java)), schermata sul
client ([Client.java](esempi/Client.java)), collegati con `MenuScreens.register`
in `FMLClientSetupEvent`. Si apre con `NetworkHooks.openScreen`. Con gli slot,
implementare bene `quickMoveStack` (maiusc+clic) o si duplicano oggetti.

## Effetti
[EffettoStordimento.java](esempi/EffettoStordimento.java): registro
`MOB_EFFECTS`; icona in `textures/mob_effect/<nome>.png` (18×18), nome con chiave
`effect.<modid>.<nome>`.
