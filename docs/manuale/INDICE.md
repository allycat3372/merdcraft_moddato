# Manuale: mod per Minecraft 1.20.1 con Forge 47.x

Apri **solo** il capitolo che serve.

| Argomento | File | Quando usarlo | Parole chiave |
|---|---|---|---|
| Ambiente e Gradle | [ambiente.md](ambiente.md) | iniziare un progetto, compilare, avviare il gioco | JDK 17, MDK, gradlew, runClient, IDE |
| Struttura di una mod | [struttura.md](struttura.md) | decidere dove mettere i file | mods.toml, assets, data, pacchetti |
| Registrazione | [registrazione.md](registrazione.md) | aggiungere blocchi, oggetti, block entity, menu, effetti | DeferredRegister, BlockState, scheda creativa |
| Eventi | [eventi.md](eventi.md) | reagire a qualcosa nel gioco, tick | SubscribeEvent, mod bus, forge bus |
| Dati e data generation | [dati.md](dati.md) | ricette, bottino, tag, modelli, danni | runData, datagen, loot table, damage type |
| Generazione del mondo | [worldgen.md](worldgen.md) | far comparire cose nel terreno | Feature, placed feature, biome modifier |
| Rete e lati | [rete-lati.md](rete-lati.md) | client e server, pacchetti, crash sul server | SimpleChannel, Dist, isClientSide |
| Configurazione | [configurazione.md](configurazione.md) | opzioni modificabili dall'utente | ForgeConfigSpec, toml, serverconfig |
| Traduzione in italiano | [traduzione.md](traduzione.md) | testi della mod o tradurre mod altrui | it_it.json, resource pack, lang |
| Progettazione user friendly | [interfaccia.md](interfaccia.md) | rendere chiara e comoda la mod | tooltip, ricette, JEI, accessibilità |
| Prestazioni | [prestazioni.md](prestazioni.md) | lag, TPS bassi, tanti blocchi che cambiano | tick, spark, allocazioni, aggiornamenti a catena |
| Dopo il rilascio | [rilascio.md](rilascio.md) | pubblicare e mantenere | versioni, changelog, issue, GitHub Release |
| Errori comuni | [errori.md](errori.md) | qualcosa non funziona | crash, log, texture viola, registry |
| Licenze | [licenze.md](licenze.md) | scegliere la licenza, usare cose altrui | MIT, LGPL, tutti i diritti riservati |

Il codice di esempio completo è in [esempi/](esempi/) (mod id `examplemod`):
cambiare pacchetto e id quando si copia.
