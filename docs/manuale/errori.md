# Errori comuni

Guardare `run/logs/latest.log` o `crash-reports/`; la riga utile è il primo
`Caused by`.

| Sintomo | Causa probabile | Rimedio |
|---|---|---|
| Texture viola/nera | percorso o nome errato, modello mancante | cercare il nome nel log |
| Nome `block.modid.x` | chiave mancante | aggiungerla in `it_it` e `en_us` |
| `Registry Object not present` | `get()` troppo presto | usare il fornitore o un evento successivo |
| Server: `invalid dist DEDICATED_SERVER` | codice client in classe comune | vedi [rete-lati](rete-lati.md) |
| Blocco che non lascia nulla | manca loot table (o il tag dello strumento) | datagen |
| Block entity invisibile | `getRenderShape` mancante | `RenderShape.MODEL` |
| Dati persi al riavvio | manca `setChanged()` | chiamarlo |
| Evento mai chiamato | bus sbagliato o manca `static` | vedi [eventi](eventi.md) |
| Ricetta assente | cartella o JSON errati | controllare il log, `/reload` |
| Errore di Java all'avvio/compilazione | versione JDK | usare JDK 17 |
| Blocco trasparente nero o opaco | manca `render_type` o `noOcclusion` | vedi [dati](dati.md) |
| Modifiche alle risorse non visibili | | F3+T (grafica), `/reload` (dati) |

Nomi dei metodi: con le mappature `official` sono quelli di Mojang. Le guide per
1.19 o 1.21 spesso **non** valgono per 1.20.1.
