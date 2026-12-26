# Rete e lati client/server

Anche in singolo giocatore ci sono un **server** (regole) e un **client**
(schermo). Il server decide, il client mostra.

- `level.isClientSide` = lato *logico*: modifiche al mondo solo se `false`.
- `Dist.CLIENT` = lato *fisico*: le classi `net.minecraft.client.*` **non
  esistono** sul server dedicato. Se una classe comune le nomina, il server va in
  crash. Tenerle in `client/` e richiamarle con
  `@Mod.EventBusSubscriber(value = Dist.CLIENT)` o `DistExecutor`.
- Blocchi, inventari, effetti ed entità si sincronizzano da soli: i pacchetti
  servono solo per il resto.

Esempio: [Rete.java](esempi/Rete.java) e
[RicezioneClient.java](esempi/RicezioneClient.java).
- Cambiando il formato dei messaggi, aumentare `VERSIONE`.
- Nel gestore usare `enqueueWork` e `setPacketHandled(true)`.
- I pacchetti dal client non sono affidabili: controllare sul server mittente,
  distanza e valori.
- Provare sempre anche con `./gradlew runServer`.
