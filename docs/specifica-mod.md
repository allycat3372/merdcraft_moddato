# Specifica della mod "Esalazioni" (modid `esalazioni`)

Minecraft **1.20.1**, **Forge 47.4.16**, Java 17.

> **Regola di lavoro.** Chi scrive il codice legge solo questo documento e il
> [manuale](manuale/INDICE.md). Non deve aprire il codice, le texture o i testi
> della mod originale (vedi [licenza-originale.md](licenza-originale.md)).

## 1. La mod originale in breve

"Glenn's Gases" (Minecraft 1.6, con il suo "Gases Framework"; poi rifatta per
1.12.2 da un altro autore) riempie il mondo di **gas**: blocchi invisibili o
semitrasparenti che si muovono, si diradano e reagiscono. Serve a rendere
l'esplorazione sotterranea più rischiosa (una torcia può far saltare una
galleria) e offre in cambio strumenti per individuare, catturare e usare i gas.

Quello che segue descrive **comportamenti** osservati, a parole nostre.

### 1.1 Regole generali
- Un gas occupa lo spazio come un blocco senza collisioni. Ogni blocco contiene
  una certa **quantità**: espandendosi la divide con i vicini, quindi il
  riempimento visibile cala.
- Ogni gas ha un comportamento verticale: **sale**, **scende** o **galleggia**
  (si allarga in tutte le direzioni). Più è "leggero" o "pesante", più si muove
  in fretta. Gas diversi si scambiano di posto in base al peso.
- Alcuni gas si consumano col tempo, altri restano.
- **Infiammabilità** a livelli: innocuo, utilizzabile solo come combustibile,
  infiammabile, molto infiammabile, esplosivo, molto esplosivo.
- Si accendono a contatto con torce, fuoco, gas già in fiamme o esplosioni. Il
  gas infiammabile propaga la fiamma; quello esplosivo scoppia, più forte se
  concentrato.
- Respirare un gas (testa immersa) può causare soffocamento, vista offuscata,
  rallentamento, danni. Un velo colorato copre lo schermo.
- I gas possono reagire tra loro e con i blocchi vicini.

### 1.2 Gas della versione 1.6
| Gas (descrizione) | Movimento | Pericolo | Dove si trova |
|---|---|---|---|
| Vapore | sale | scotta, si consuma | non verificato |
| Fumo | sale | soffoca, offusca | prodotto dalle combustioni |
| Gas in fiamme | — | propaga il fuoco | accensione di altri gas |
| Gas verdastro | sale | infiammabile | sacche nella pietra, quote basse-medie |
| Gas rossastro | scende | esplosivo | sacche in profondità |
| Gas tossico bruno | scende | avvelena | sacche in profondità |
| Gas del vuoto | scende | danneggia | esce dalla roccia di fondo al buio; la luce lo dissolve |
| Gas elettrico | galleggia | lancia piccole scariche sui vicini | nubi nel Nether |
| Gas corrosivo | galleggia | consuma i blocchi teneri, danneggia | nubi nel Nether |
| Vapore acido | sale in fretta | danneggia, si consuma | gas tossico a contatto con l'acqua |
| Polvere di carbone | galleggia | molto esplosiva, si deposita/sparisce | rompendo il minerale di carbone |

### 1.3 Oggetti e macchine (1.6)
- **Bottiglie di gas** per trasportarlo.
- **Rilevatore** tarato su un gas: segnala con un suono se quel gas è davanti al
  giocatore, entro una decina di blocchi.
- **Campionatori**: selezionano quali gas una macchina accetta o rifiuta.
- **Lanterne**: con torcia, glowstone o bottiglia di gas (luce a consumo).
- **Tubi** (trasportano un gas; rotti lo liberano), **pompa** (spinge il gas, si
  ferma con la redstone, se ostruita a lungo esplode), **collettore** (aspira il
  gas dall'ambiente), **serbatoio**, **fornace a gas** (accelera restando
  accesa; ha una ricetta speciale carbone → diamante).
- **Scheggia luminosa** da lanciare come proiettile; le schegge nascono anche
  dall'incontro tra gas elettrico e corrosivo.
- Impostazioni per quantità generata e forza delle esplosioni.

### 1.4 Novità della versione 1.12.2
- Gas che sotto la luce **scalda e trasforma i minerali** vicini: può raffinarli
  o rovinarli (fino a diventare lava).
- Gas nero che soffoca; nebbia che **teletrasporta** a caso; elio; nebbia molto
  esplosiva emessa da una roccia crepata.
- Due **maschere** che proteggono dagli effetti e si consumano.
- Un materiale che **si illumina quando c'è gas vicino**.

## 2. La nostra versione

Idee di gioco simili, ma **tutto nostro**: codice, immagini, suoni, testi, nomi
e numeri. I valori qui sotto sono di partenza e vanno messi in configurazione.

### 2.1 Scelte di progetto (valgono per tutte le fasi)
- **Un blocco per ogni gas**, con la proprietà `concentrazione` da 1 a 8.
  Nessuna collisione, sostituibile, non lascia oggetti, distrutto dai pistoni.
- **Aspetto** (dalla 0.5.0): altezza disegnata di 2 pixel per unità, sul fondo se
  il peso è positivo, in alto se negativo, al centro se zero. Verso lo stesso gas
  sopra o sotto il blocco si allunga fino al bordo. Una faccia si nasconde solo
  nella parte coperta (stesso gas o blocco opaco). Irregolarità di ±1,25 pixel
  uguali per i blocchi vicini; a 8 il blocco è pieno. Solo grafica.
  Verifica: prove in `ProveForma`.
- Il gas si muove con **tick programmati** (mai tutti i blocchi a ogni tick) e
  non si riprogramma quando è fermo; si risveglia se un vicino cambia.
- La quantità si **conserva**: spostarsi non crea gas. Si perde solo per
  dissipazione, combustione o raccolta.
- **Limiti di sicurezza** configurabili: massimo di aggiornamenti di gas per tick
  e per dimensione (default 512; gli altri si rimandano). Nessun caricamento di
  chunk non già caricati. Il gas a concentrazione 1 in movimento libero si
  dissipa lentamente.
- Effetti e logica solo sul **server**; grafica solo sul client.
- Testi in **italiano e inglese** (`it_it.json`, `en_us.json`).
- Aggiunta di un nuovo gas = una riga di definizione (colore, peso,
  infiammabilità, effetti) più i file di dati.

### 2.2 Comandi e strumenti di prova
In creativa ogni gas ha un oggetto nella scheda "Esalazioni" per piazzarlo.
`/setblock ~ ~1 ~ esalazioni:grisu[concentrazione=8]` deve funzionare.

---

## Fase 1 — nucleo giocabile

### F1.1 Gas e movimento
| ID | Nome | Peso | Fuoco | Effetto | Dissipazione |
|---|---|---|---|---|---|
| `grisu` | Grisù | sale | infiammabile | soffoca piano | no |
| `gas_roggio` | Gas roggio | scende | esplosivo | soffoca, offusca | no |
| `fumo` | Fumo | sale veloce | no | offusca, soffoca | sì |
| `gas_ardente` | Gas in fiamme | sale | è fuoco | brucia | rapida, lascia fumo |

Criteri di verifica:
- In una stanza chiusa il grisù si raccoglie sul soffitto, il gas roggio sul
  pavimento; dopo 30 secondi non si muovono più.
- La somma delle concentrazioni resta uguale in una stanza sigillata (gas che
  non si dissipano).
- Il fumo all'aperto sparisce entro circa un minuto.
- Uscendo e rientrando nel mondo il gas è ancora lì.

### F1.2 Accensione ed esplosioni
- Inneschi: blocco nel tag `esalazioni:inneschi` (torce, fuoco, lava, falò
  accesi, gas ardente), accendino, esplosioni.
- Grisù: diventa gas ardente e la fiamma corre ai vicini con un piccolo ritardo
  (circa 4 tick).
- Gas roggio: esplosione di potenza `2.0 × (0.25 + concentrazione/8)`; il
  blocco di gas sparisce. Le esplosioni di una stessa sacca si fondono o si
  limitano (max 4 per tick).
- I danni ai blocchi rispettano la regola `mobGriefing` e l'opzione
  `esplosioniDistruggonoBlocchi`.

Verifica: una torcia in una galleria con grisù incendia tutta la sacca; con gas
roggio esplode; con l'opzione disattivata i blocchi restano; 500 blocchi di gas
accesi insieme non bloccano il server.

### F1.3 Effetti sui giocatori e sulle creature
- Vale quando gli **occhi** sono nel blocco di gas; controllo ogni 10 tick.
- Soffocamento: cala la barra dell'aria come sott'acqua, poi danno (tipo di
  danno proprio, con messaggio di morte in italiano). Recupero all'aria pulita.
- Offuscamento: effetto Oscurità o Cecità breve. Rallentamento: Lentezza.
- Velo colorato sullo schermo.
- Non colpiti: creativa, spettatore, non morti, creature nel tag
  `esalazioni:immuni_al_gas`.

Verifica: in sacca di gas roggio l'aria cala e si subisce danno; in creativa no;
usciti, l'aria risale; il messaggio di morte è tradotto.

### F1.4 Generazione nel mondo
- Sacche **chiuse dentro la pietra** (mai comunicanti con aria, sabbia, ghiaia o
  liquidi), 6–24 blocchi, concentrazione 8.
- Grisù: Y da -32 a 48. Gas roggio: Y da -60 a 0. Frequenza per chunk
  configurabile (0 = spento); default prudente: in media 1 sacca ogni 3 chunk
  per tipo.
- Solo Overworld, solo chunk nuovi.

Verifica: in spettatore si vedono sacche nella pietra;
il gas non fuoriesce finché non si scava; a frequenza 0 non ne compaiono; creare
un mondo non rallenta in modo evidente.

### F1.5 Primi strumenti
- **Rilevatore di gas** (`rilevatore`): tenuto in mano, fa "tic" tanto più
  rapidi quanto più vicino è un gas davanti (raggio 8) e mostra il nome sopra la
  barra rapida.
- **Ampolla di gas**: clic destro con bottiglia di vetro su un gas a
  concentrazione ≥ 4 per raccoglierne 4; clic destro per liberarlo.

Verifica: ricette visibili nel libro; raccolta e rilascio conservano la
quantità; il rilevatore tace senza gas.

### F1.6 Protezione base
- **Maschera di stoffa** (elmo, carbone + lana + filo): annulla soffocamento;
  si consuma 1 punto ogni 5 secondi di uso.

### F1.7 Configurazione e testi
File `esalazioni-server.toml`: generazione, forza esplosioni, danni ai blocchi,
limite di aggiornamenti, effetti attivi. Verifica: cambiando un valore e
ricaricando il mondo il comportamento cambia; nessuna chiave di traduzione
grezza in gioco.

---

## Fase 2 — ampliamento

### F2.1 Nuovi gas
| ID | Nome | Comportamento |
|---|---|---|
| `polvere_carbone` | Polvere di carbone | esce rompendo il minerale di carbone (non con Tocco di velluto); galleggia, molto esplosiva (potenza 3), si deposita in fretta |
| `mofeta` | Mofeta | scende, incolore-scura, soffoca forte, spegne le torce (le fa cadere come oggetto) |
| `vapore` | Vapore | nasce quando l'acqua spegne la lava; sale, scotta, si dissipa |
| `fumi_nitrosi` | Fumi nitrosi | scende, avvelena; a contatto con l'acqua diventa vapore acido |
| `vapore_acido` | Vapore acido | sale, danneggia, si dissipa |

Ogni riga è un criterio di verifica: riprodurre la condizione in gioco e
osservare il comportamento descritto.

### F2.2 Macchine
- **Tubo del gas** (`tubo`): collega le macchine; un solo tipo di gas per rete;
  rotto, libera il contenuto. Il trasporto si calcola dalle macchine, non con un
  tick su ogni tubo.
- **Pompa del gas** (`pompa`): sposta gas in una direzione; ferma con redstone;
  se l'uscita è bloccata si ferma e lo segnala (niente esplosioni di default,
  opzione `sovrapressione`).
- **Aspiratore** (`aspiratore`): raccoglie il gas entro 2 blocchi e lo immette
  nei tubi; ha un filtro impostabile con un'ampolla.
- **Serbatoio** (`serbatoio`): 64 unità di un solo gas; si riempie e svuota con
  ampolle; conserva il contenuto se rotto; segnale comparatore proporzionale.

Verifica: aspiratore → tubi → serbatoio sposta il gas senza crearne né
perderne; il contenuto resta dopo riavvio; con redstone tutto si ferma.

### F2.3 Luce e protezione
- **Lanterna a gas** (`lanterna_gas`): alimentata con un'ampolla di grisù, luce
  15 per 10 minuti; non accende il gas intorno. La torcia resta pericolosa: è la
  lanterna la luce "sicura".
- **Maschera di ferro**: annulla anche offuscamento e rallentamento, dura di più.

### F2.4 Forno a gas
**Forno a gas** (`forno_gas`): brucia grisù dai tubi al posto del combustibile;
più resta acceso senza pause, più è veloce (fino al triplo).

---

## Fase 3 — contenuti avanzati
- `oscuria`: esce dalla bedrock al buio, sotto Y -50; danneggia; la luce
  (livello > 7) la dissolve.
- `nube_elettrica` e `nebbia_corrosiva`: nel Nether. La prima lancia scariche
  (raggio 5, danno basso); la seconda consuma blocchi con durezza < 2, esclusi
  quelli nel tag `esalazioni:resiste_alla_corrosione` e i blocchi con contenuto.
  Opzione per disattivare la corrosione.
- `gas_solare` ("Gas solare"): con luce, scalda i minerali vicini e può
  raffinarli (lingotto) o rovinarli.
- `nebbia_errante`: teletrasporta di pochi blocchi in un punto sicuro.
- `elio`: innocuo, sale; rende più lenta la caduta.
- **Cristallo sentinella**: si illumina se c'è gas entro 5 blocchi.
- **Scheggia luminosa** da lanciare, che accende i gas.
- Avanzamenti e, se utile, compatibilità con JEI.

Verifica: ogni voce ha la sua condizione di prova come nelle fasi precedenti;
tutto ciò che distrugge o teletrasporta ha un'opzione per spegnerlo.

## 3. Criteri comuni di "finito"
1. `gradlew build` senza errori; client e **server dedicato** si avviano.
2. Nessun errore nel log usando la funzione.
3. Testi presenti in italiano e inglese; texture originali.
4. Con 2000 blocchi di gas in movimento il tempo per tick resta sotto 50 ms
   (misurare con `/forge tps` o spark).
5. Configurazione documentata nel README.
