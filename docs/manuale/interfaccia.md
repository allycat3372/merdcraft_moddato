# Progettazione user friendly

- **Si capisce senza wiki**: ogni oggetto ha una ricetta sbloccata nel libro
  (`unlockedBy`) e, se non è ovvio, un suggerimento
  (`appendHoverText`, testo traducibile).
- **Ogni pericolo si annuncia** prima di fare danni: particelle, suono con
  sottotitolo, velo sullo schermo, messaggio di morte chiaro.
- **Niente punizioni inspiegabili**: se una macchina si ferma, dire perché
  (messaggio sopra la barra: `displayClientMessage(testo, true)`).
- **Tutto ciò che distrugge si può spegnere** dal file di configurazione.
- Colore **e** forma/testo: non affidarsi solo al colore (daltonici).
- Evitare lampeggi e veli troppo opachi; offrire un'opzione client per l'intensità.
- Ricette con materiali comuni e coerenti con la fase di gioco.
- Comportamenti come nel Minecraft normale: clic destro apre, redstone ferma,
  comparatore legge, maiusc+clic sposta.
- Avanzamenti (`data/<modid>/advancements`) come piccolo tutorial.
- Prova finale: far giocare qualcuno senza spiegargli niente e guardare dove si
  blocca.
