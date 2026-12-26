# Ottimizzazione e profiling

Il server ha **50 ms per tick** (20 al secondo). Prima misurare, poi ottimizzare.

## Misurare
- `/forge tps` (tempo medio per tick); F3 sul client.
- Mod **spark**: `/spark profiler start`, riprodurre il lag, `/spark profiler stop`;
  `/spark tps`, `/spark gc`.
- Scenario ripetibile: stessa struttura riempita con `/fill`, stesso mondo.

## Aggiornamenti a catena (il rischio dei gas)
- Usare `scheduleTick`, non i tick casuali né una scansione del mondo.
- Non riprogrammare un blocco che non può muoversi; lo risveglia
  `neighborChanged`.
- Tetto di lavoro per tick e per dimensione; il resto si rimanda.
- Un movimento = il minor numero di `setBlock` possibile. `UPDATE_CLIENTS` evita
  di avvisare i vicini quando non serve.
- Non caricare chunk: `level.isLoaded(pos)` prima di leggere oltre il confine.
- Niente ricorsione da un blocco al vicino: usare una coda.

## Memoria
- Nei punti frequenti usare `BlockPos.MutableBlockPos`, evitare `new`, stream e
  array creati a ogni giro (`Direction.values()` crea una copia: salvarlo).
- Non conservare `BlockPos` mutabili in liste (usare `immutable()`).

## Altro
- Block entity: ticker solo se serve, e non a ogni tick.
- Pacchetti: inviare solo quando il valore cambia.
- Luce: blocchi che cambiano luce o opacità costano; per i gas tenerli nulli.
- Molti blocchi traslucidi pesano sul client: nascondere le facce interne
  (`skipRendering`).
