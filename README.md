# Esalazioni

Mod per **Minecraft 1.20.1 (Forge)** che riempie il sottosuolo di gas: alcuni
salgono e bruciano, altri si raccolgono in basso ed esplodono. Una torcia nel
posto sbagliato può far saltare una galleria.

Versione 0.2.0: seconda parte del progetto. Quello che arriverà dopo è in
[docs/specifica-mod.md](docs/specifica-mod.md), le novità in [CHANGELOG.md](CHANGELOG.md).

## Cosa c'è

| Gas | Movimento | Pericolo |
|---|---|---|
| **Grisù** | sale | brucia; soffoca lentamente |
| **Gas roggio** | scende | esplode; soffoca in fretta e toglie la vista |
| **Fumo** | sale veloce | soffoca e toglie la vista; svanisce da solo |
| **Gas in fiamme** | sale | scotta e accende il gas vicino; diventa fumo |
| **Polvere di carbone** | galleggia | esce dal minerale di carbone (non con Tocco di velluto); esplode forte, ma si deposita in pochi secondi |
| **Mofeta** | scende | soffoca molto in fretta, rallenta, fa cadere le torce |
| **Vapore** | sale veloce | nasce quando l'acqua spegne la lava; scotta e svanisce |
| **Fumi nitrosi** | scende | avvelenano; a contatto con l'acqua diventano vapore acido |
| **Vapore acido** | sale veloce | corrode e svanisce |

Grisù, gas roggio, mofeta e fumi nitrosi si trovano in sacche chiuse nella roccia.

- **Rilevatore di gas**: tienilo in mano, ticchetta sempre più in fretta vicino
  al gas davanti a te (fino a 8 blocchi, anche dentro la roccia).
- **Ampolla di gas**: clic destro con una bottiglia di vetro su un gas abbastanza
  denso (concentrazione almeno 4) per raccoglierlo; clic destro per liberarlo.
- **Maschera di stoffa**: evita il soffocamento, ma non la cecità né il fuoco.
  Si consuma solo mentre protegge.
- **Maschera di ferro**: evita anche cecità e rallentamento e dura quattro volte
  tanto. Non protegge da veleno, ustioni e acido.
- **Lanterna a gas**: caricala con un'ampolla di grisù. Fa luce 15 per 10 minuti
  e, a differenza di una torcia, non accende il gas intorno.

### Macchine
Il gas si misura in unità: un blocco ne contiene fino a 8, un'ampolla 4.

- **Aspiratore**: raccoglie il gas entro 2 blocchi (non attraverso i muri) e lo
  mette in tubi o serbatoi vicini. Clic con un'ampolla per scegliere un solo gas;
  accovacciati a mani vuote per tornare a tutti.
- **Tubo del gas**: collega le macchine. Un solo gas per rete; se lo rompi, il gas
  che contiene esce.
- **Pompa del gas**: sposta il gas nel verso della freccia, anche da e verso l'aria.
- **Serbatoio**: 64 unità di un solo gas. Si riempie con le ampolle, si svuota con
  le bottiglie, conserva il contenuto quando lo rompi e dà un segnale al comparatore.
- **Forno a gas**: cuoce come una fornace bruciando grisù, da tubi o ampolle. Se
  resta acceso senza pause accelera, fino al triplo in due minuti.

Pompa e aspiratore si fermano con un segnale di redstone. La loro spia è verde se
lavorano, rossa se l'uscita è bloccata, grigia se sono fermi; un clic a mani vuote
dice il motivo.

Impianto minimo: aspiratore vicino al grisù → tubi → serbatoio → pompa → forno.

Le ricette compaiono nel libro: rilevatore e tubi raccogliendo rame, maschera di
stoffa raccogliendo lana, le macchine dopo il primo tubo, la lanterna con la prima
ampolla di grisù, la maschera di ferro con quella di stoffa.

## Installazione
1. Serve Minecraft Java 1.20.1 con **Forge 47.4.16** (o un'altra versione 47.x;
   provata solo con questa).
2. Scarica [esalazioni-0.2.0.jar](https://github.com/allycat3372/merdcraft_moddato/raw/main/scarica/esalazioni-0.2.0.jar)
   e mettilo nella cartella `mods`, senza scompattarlo.
3. In multigiocatore la mod serve sia sul server sia su ogni computer.

Le sacche di gas nascono solo nelle zone **non ancora esplorate**. Un mondo creato
con la 0.1.0 si può aprire con la 0.2.0: togli il vecchio jar da `mods` e fai prima
una copia del mondo.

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
| `saccheMofetaPerChunk`, `saccheFumiNitrosiPerChunk` | 0.15 | come sopra |
| `polverePerMinerale` | 4 | unità di polvere per minerale di carbone rotto; 0 = nessuna |
| `vaporeDaLava` | true | l'acqua che spegne la lava produce vapore |
| `potenza` | 2.0 | forza di base delle esplosioni; la polvere di carbone vale una volta e mezza |
| `esplosioniDistruggonoBlocchi` | true | se `false` feriscono soltanto; vale anche la regola `mobGriefing` |
| `massimoPerTick` | 4 | esplosioni di gas al massimo per tick |
| `soffocamento`, `offuscamento`, `rallentamento`, `veleno`, `danniDaContatto` | true | effetti attivi |
| `dannoSoffocamento` | 2.0 | danno al secondo senza aria (2 = un cuore) |
| `unitaPerCiclo` | 8 | gas spostato da ogni macchina ogni mezzo secondo |
| `sovrapressione` | false | se `true`, una pompa bloccata per 30 secondi esplode |
| `aggiornamentiGasPerTick` | 512 | blocchi di gas mossi al massimo per tick; abbassalo se il server rallenta |

I pacchetti dati possono cambiare che cosa accende il gas (tag di blocchi
`esalazioni:inneschi`), quali luci spegne la mofeta (`esalazioni:spenti_dalla_mofeta`) e chi è immune (tag di creature `esalazioni:immuni_al_gas`).

## Limiti noti
- Un blocco o l'acqua messi sul gas lo spingono nelle celle libere vicine; se non
  c'è posto entro 5 blocchi il gas va perso. I pistoni lo cancellano ancora.
- A riposo il gas può restare in leggero pendio invece che perfettamente piatto,
  quindi una pompa può fermarsi poco prima di aver riempito una stanza.
- All'aperto ogni gas che sale o scende si disperde un po' alla volta.
- Una rete lavora con al massimo 512 tubi.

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
