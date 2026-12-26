# Esalazioni

Mod per **Minecraft 1.20.1 (Forge)** che riempie il sottosuolo di gas: alcuni
salgono e bruciano, altri si raccolgono in basso ed esplodono. Una torcia nel
posto sbagliato può far saltare una galleria.

Versione 0.1.0: è la prima parte del progetto. Quello che arriverà dopo è in
[docs/specifica-mod.md](docs/specifica-mod.md), le novità in [CHANGELOG.md](CHANGELOG.md).

## Cosa c'è

| Gas | Movimento | Pericolo |
|---|---|---|
| **Grisù** | sale | brucia; soffoca lentamente |
| **Gas roggio** | scende | esplode; soffoca in fretta e toglie la vista |
| **Fumo** | sale veloce | soffoca e toglie la vista; svanisce da solo |
| **Gas in fiamme** | sale | scotta e accende il gas vicino; diventa fumo |

- **Rilevatore di gas**: tienilo in mano, ticchetta sempre più in fretta vicino
  al gas davanti a te (fino a 8 blocchi, anche dentro la roccia).
- **Ampolla di gas**: clic destro con una bottiglia di vetro su un gas abbastanza
  denso (concentrazione almeno 4) per raccoglierlo; clic destro per liberarlo.
- **Maschera di stoffa**: evita il soffocamento, ma non la cecità né il fuoco.
  Si consuma solo mentre protegge.

Le ricette compaiono nel libro quando si raccoglie rame o lana.

## Installazione
1. Serve Minecraft Java 1.20.1 con **Forge 47.4.16** (o un'altra versione 47.x;
   provata solo con questa).
2. Scarica [esalazioni-0.1.0.jar](https://github.com/allycat3372/merdcraft_moddato/raw/main/scarica/esalazioni-0.1.0.jar)
   e mettilo nella cartella `mods`, senza scompattarlo.
3. In multigiocatore la mod serve sia sul server sia su ogni computer.

Le sacche di gas nascono solo nelle zone **non ancora esplorate**.

## Come provare i gas
In un mondo creativo i gas sono nella scheda "Esalazioni". Con i comandi:

```
/setblock ~ ~1 ~ esalazioni:grisu[concentrazione=8]
/fill ~2 ~ ~2 ~5 ~2 ~5 esalazioni:gas_roggio
/place feature esalazioni:sacca_gas
```

- Chiudi una stanza, metti del grisù e guarda come si raccoglie sul soffitto.
- Avvicina una torcia, oppure usa l'accendino mirando al gas.
- Passa in sopravvivenza ed entra nel gas per vedere l'aria che cala.
- In modalità spettatore, sotto Y 48, si vedono le sacche nella pietra.

`/place feature` rispetta la frequenza configurata: può servire ripeterlo.

## Configurazione
Il file si crea da solo: `<cartella del mondo>/serverconfig/esalazioni-server.toml`.
Per usare gli stessi valori nei mondi nuovi, copialo in `defaultconfigs/`.

| Opzione | Default | Significato |
|---|---|---|
| `saccheGrisuPerChunk`, `saccheGasRoggioPerChunk` | 0.33 | sacche per chunk in media; 0 = nessuna |
| `potenza` | 2.0 | forza di base delle esplosioni |
| `esplosioniDistruggonoBlocchi` | true | se `false` feriscono soltanto; vale anche la regola `mobGriefing` |
| `massimoPerTick` | 4 | esplosioni di gas al massimo per tick |
| `soffocamento`, `offuscamento`, `rallentamento` | true | effetti attivi |
| `dannoSoffocamento` | 2.0 | danno al secondo senza aria (2 = un cuore) |
| `aggiornamentiGasPerTick` | 512 | blocchi di gas mossi al massimo per tick; abbassalo se il server rallenta |

I pacchetti dati possono cambiare che cosa accende il gas (tag di blocchi
`esalazioni:inneschi`) e chi è immune (tag di creature `esalazioni:immuni_al_gas`).

## Compilare
Serve un **JDK 17**. Al primo avvio si scarica molto materiale: ci vuole pazienza.

```
git clone https://github.com/allycat3372/merdcraft_moddato.git
cd merdcraft_moddato
gradlew build          (Windows)
./gradlew build        (Linux e macOS)
```

Il jar è in `build/libs/`. Se un download fallisce con l'errore 429, aspetta un
minuto e ripeti il comando. Altri comandi utili:

- `gradlew runClient` avvia il gioco con la mod;
- `gradlew runGameTestServer` esegue le prove automatiche (in `src/gametest`);
- `python3 strumenti/genera_risorse.py` ridisegna le texture e riscrive modelli,
  testi e ricette.

## Licenza
[MIT](LICENSE), © 2026 allycat3372.

Esalazioni è **ispirata all'idea** di Glenn's Gases, ma è scritta da zero: non è
affiliata a quella mod e non ne contiene codice, immagini, suoni o testi.
Non è un prodotto ufficiale di Minecraft e non è approvata da Mojang o Microsoft.
