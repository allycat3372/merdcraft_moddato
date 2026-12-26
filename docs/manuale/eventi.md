# Eventi

Due "bus" diversi, l'errore più comune è confonderli.

| Bus | Quando | Esempi |
|---|---|---|
| **Mod** (`FMLJavaModLoadingContext.get().getModEventBus()`) | avvio della mod | `FMLCommonSetupEvent`, `FMLClientSetupEvent`, `GatherDataEvent`, registri, schede creative |
| **Forge** (`MinecraftForge.EVENT_BUS`) | durante il gioco | `LivingEvent.LivingTickEvent`, `BlockEvent.BreakEvent`, `PlayerEvent`, `TickEvent` |

```java
MinecraftForge.EVENT_BUS.register(EventiGioco.class); // metodi static
```
Esempio: [EventiGioco.java](esempi/EventiGioco.java).

- Con una classe registrata i metodi `@SubscribeEvent` sono `static`; con
  un'istanza (`register(new X())`) non lo sono.
- `TickEvent` scatta due volte: controllare `event.phase == TickEvent.Phase.END`.
- Molti eventi scattano su entrambi i lati: controllare `level.isClientSide`.
- Nei tick filtrare subito (`tickCount % 10`) prima di fare calcoli.
- `FMLCommonSetupEvent` è parallelo: ciò che tocca il gioco va in
  `event.enqueueWork(...)`.
