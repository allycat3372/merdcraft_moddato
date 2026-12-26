# Traduzione in italiano

File `assets/<modid>/lang/it_it.json` (UTF-8). `en_us.json` è la riserva: deve
essere sempre completo.

| Cosa | Chiave |
|---|---|
| Blocco / oggetto | `block.<modid>.<nome>` / `item.<modid>.<nome>` |
| Effetto | `effect.<modid>.<nome>` |
| Scheda creativa | quella passata a `Component.translatable` |
| Morte | `death.attack.<message_id>` |
| Suono (sottotitolo) | quella indicata in `sounds.json` |

```java
Component.translatable("messaggio.examplemod.livello", valore) // "Livello: %s"
```

## Regole di stile
- Usare i termini del Minecraft italiano (es. "Lingotto di ferro", "Fornace").
- Solo la prima lettera maiuscola: "Serbatoio del gas".
- Frasi brevi; dare del tu; niente inglese se esiste la parola italiana.
- `%s` e `%1$s` restano uguali; il segno % si scrive `%%`.
- Lasciare spazio: l'italiano è più lungo dell'inglese; controllare in gioco.
- Niente testo scritto nel codice o nelle texture.
- Controllare che `it_it` ed `en_us` abbiano le stesse chiavi.

## Tradurre una mod di altri (resource pack)
```
MiaTraduzione/
  pack.mcmeta      {"pack":{"pack_format":15,"description":"Traduzione italiana"}}
  assets/<modid_altrui>/lang/it_it.json
```
1. Aprire il jar (è uno zip) e leggere `assets/<modid>/lang/en_us.json`.
2. Tradurre **solo i valori**, mai le chiavi.
3. Mettere la cartella (o lo zip) in `resourcepacks/` e attivarla.

Per uso personale va bene; per pubblicare la traduzione controllare la licenza
della mod o proporla direttamente all'autore.
