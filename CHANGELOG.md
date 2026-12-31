# Novità

## 0.5.0 — 2026-12-31
- I gas non sono più cubi: l'altezza segue la quantità (2 pixel per unità, 8 =
  blocco pieno). Chi scende sta sul fondo, chi sale in alto, chi galleggia in mezzo.
- Allargandosi il gas si divide in pezzi sempre più bassi, con bordi irregolari
  che combaciano. Vale anche per fumo e fiamme; le particelle nascono nel gas.
- Cambia solo l'aspetto: regole, respirazione e salvataggi restano uguali.
- I mondi della 0.4.0 si aprono senza perdere nulla.

## 0.4.0 — 2026-12-30
- Gas più visibili anche quando sono radi: fiocchi, poche particelle e un filo di
  luce nel buio. Grisù e mofeta hanno un colore più acceso.
- Le macchine distinguono la destinazione piena dall'uscita bloccata.
- La pompa si piazza in orizzontale; su o giù solo da accovacciati.
- Il gas in fiamme ha l'aspetto di fiamme invece che di cubi.
- I mondi della 0.3.1 si aprono senza perdere nulla.

## 0.3.1 — 2026-12-30
- Corretto: la scheggia luminosa ha sottotitoli suoi (prima il gioco scriveva
  "Palla di neve lanciata" e "Blocco distrutto").
- Guida: spiegato come si decide il verso della freccia della pompa.

## 0.3.0 — 2026-12-26
Terza parte (Fase 3).

- Sei gas nuovi: oscuria (dalla bedrock), nube elettrica e nebbia corrosiva
  (Nether), nebbia errante (End), gas solare ed elio (Overworld).
- Cristallo sentinella, che si illumina vicino al gas, e scheggia luminosa da
  lanciare, che lo accende.
- Nove avanzamenti e una guida per giocatori in `docs/guida-gioco.md`.
- Opzioni per spegnere corrosione, teletrasporto, scariche, raffinazione e oscuria.
- Corretto: i pistoni spostano il gas invece di cancellarlo.
- Corretto: il gas già innescato resta fermo finché non esplode, così la fiamma non lo perde.
- Prestazioni: tempo massimo per tick dedicato ai gas (`millisecondiGasPerTick`).
- I mondi della 0.1.0 e della 0.2.0 si aprono senza perdere nulla.

## 0.2.0 — 2026-12-26
Seconda parte (Fase 2).

- Cinque gas nuovi: polvere di carbone, mofeta, vapore, fumi nitrosi e vapore
  acido. Sacche di mofeta e fumi nitrosi nei chunk nuovi.
- Macchine: tubo, pompa, aspiratore con filtro, serbatoio. Si fermano con la
  redstone; la sovrapressione è facoltativa e spenta di default.
- Forno a gas, che accelera fino al triplo se resta acceso.
- Lanterna a gas, che non accende il gas, e maschera di ferro.
- Corretto: un blocco o l'acqua messi sul gas ora lo spostano invece di cancellarlo.
- I mondi della 0.1.0 si aprono senza perdere le sacche già presenti.

## 0.1.0 — 2026-12-26
Prima versione giocabile (Fase 1).

- Quattro gas: grisù, gas roggio, fumo e gas in fiamme. Salgono o scendono, si
  spandono, si scambiano di posto e si fermano quando sono in quiete.
- Accensione con torce, fuoco, lava, falò accesi, accendino ed esplosioni: il
  grisù brucia e lascia fumo, il gas roggio esplode.
- Effetti su chi respira: aria che cala, danno, cecità, velo colorato.
- Sacche chiuse nella pietra dell'Overworld, solo nei chunk nuovi.
- Rilevatore di gas, ampolle, maschera di stoffa.
- Configurazione per mondo, testi in italiano e inglese.
