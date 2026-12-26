# Dopo il rilascio

## Versioni
`MAGGIORE.MINORE.CORREZIONE` in `mod_version`; nel nome del file indicare la
versione del gioco (`esalazioni-1.20.1-1.2.0.jar`). MAGGIORE = rompe i mondi o
le configurazioni.

## Changelog
`CHANGELOG.md` con data e sezioni "Aggiunto / Cambiato / Corretto".

## Prima di pubblicare
- [ ] `./gradlew build` pulito; client **e** server provati
- [ ] un mondo della versione precedente si apre senza perdite
- [ ] LICENSE e README aggiornati; nessun file personale nel repository

## GitHub Release
```
git tag v1.0.0 && git push origin v1.0.0
gh release create v1.0.0 build/libs/*.jar --title "1.0.0" --notes-file note.md
```
(Oppure dal sito: Releases → Draft a new release, allegando il jar.)

## Non rompere i mondi
- Non rinominare id di blocchi/oggetti; se serve, usare `MissingMappingsEvent`.
- Non togliere proprietà dei blocchi senza pensare ai mondi esistenti.
- Dati salvati nuovi: prevedere un valore se mancano.

## Issue
Modello con: versione di mod/Forge, passi per riprodurre, `latest.log` o
crash report (controllare che non contenga dati personali). Etichette: bug,
richiesta, compatibilità. Un bug chiuso = una riga nel changelog.

## Compatibilità
Provare con JEI e le mod grafiche più usate. Usare eventi e tag invece di mixin.
Cambiare versione di Minecraft è un porting: ramo separato.

## Avviso aggiornamenti (facoltativo)
In `mods.toml`, `updateJSONURL` verso un file:
```json
{ "promos": { "1.20.1-latest": "1.0.0", "1.20.1-recommended": "1.0.0" },
  "1.20.1": { "1.0.0": "Prima versione" } }
```
