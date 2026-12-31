#!/usr/bin/env python3
"""Disegna le texture e scrive i file JSON della mod. Usa solo la libreria standard.

Uso, dalla radice del repository:  python3 strumenti/genera_risorse.py
Le immagini nascono tutte da questo codice: nessuna è presa da altre mod.
"""
import gzip, json, math, random, struct, zlib
from pathlib import Path

RADICE = Path(__file__).resolve().parent.parent
ASSETS = RADICE / "src/main/resources/assets/esalazioni"
DATI = RADICE / "src/main/resources/data"
PROVE = RADICE / "src/gametest/resources/data/esalazioni/structures"

# id, nome italiano, nome inglese, si può imbottigliare
GAS = [
    ("grisu", "Grisù", "Firedamp", True),
    ("gas_roggio", "Gas roggio", "Russet Gas", True),
    ("fumo", "Fumo", "Smoke", True),
    ("gas_ardente", "Gas in fiamme", "Burning Gas", False),
    ("polvere_carbone", "Polvere di carbone", "Coal Dust", True),
    ("mofeta", "Mofeta", "Mofette", True),
    ("vapore", "Vapore", "Steam", True),
    ("fumi_nitrosi", "Fumi nitrosi", "Nitrous Fumes", True),
    ("vapore_acido", "Vapore acido", "Acid Vapor", True),
    ("oscuria", "Oscuria", "Murk", True),
    ("nube_elettrica", "Nube elettrica", "Electric Cloud", True),
    ("nebbia_corrosiva", "Nebbia corrosiva", "Corrosive Mist", True),
    ("gas_solare", "Gas solare", "Solar Gas", True),
    ("nebbia_errante", "Nebbia errante", "Wandering Mist", True),
    ("elio", "Elio", "Helium", True),
]
TUTTE_LE_AMPOLLE = [f"ampolla_{g[0]}" for g in GAS if g[3]]
# id, genitore, icona, titolo it/en, descrizione it/en, oggetti (tutti o uno solo), tipo di riquadro
AVANZAMENTI = [
    ("radice", None, "rilevatore", "Esalazioni", "Esalazioni", "Sotto terra l'aria non è sempre aria",
     "Underground, air is not always air", ("uno", ["rilevatore", "maschera_stoffa"] + TUTTE_LE_AMPOLLE), "task"),
    ("ampolla", "radice", "ampolla_grisu", "Genio della bottiglia", "Genie in a Bottle",
     "Raccogli un gas con una bottiglia di vetro", "Collect a gas with a glass bottle",
     ("uno", TUTTE_LE_AMPOLLE), "task"),
    ("maschera", "radice", "maschera_ferro", "Respira pure", "Breathe Easy", "Costruisci una maschera di ferro",
     "Craft an iron mask", ("uno", ["maschera_ferro"]), "task"),
    ("sentinella", "radice", "cristallo_sentinella", "Canarino di cristallo", "Crystal Canary",
     "Costruisci un cristallo sentinella", "Craft a sentinel crystal", ("uno", ["cristallo_sentinella"]), "task"),
    ("scheggia", "ampolla", "scheggia_luminosa", "A distanza di sicurezza", "At a Safe Distance",
     "Costruisci una scheggia luminosa: accende i gas da lontano", "Craft a glowing shard: it ignites gases from afar",
     ("uno", ["scheggia_luminosa"]), "task"),
    ("impianto", "ampolla", "pompa", "Sotto pressione", "Under Pressure",
     "Procurati tubo, pompa e serbatoio", "Get a pipe, a pump and a tank",
     ("tutti", ["tubo", "pompa", "serbatoio"]), "task"),
    ("forno", "impianto", "forno_gas", "Cucina a gas", "Cooking with Gas", "Costruisci un forno a gas",
     "Craft a gas furnace", ("uno", ["forno_gas"]), "goal"),
    ("nether", "ampolla", "ampolla_nube_elettrica", "Aria di tempesta", "Storm in a Flask",
     "Imbottiglia un gas del Nether", "Bottle a gas from the Nether",
     ("uno", ["ampolla_nube_elettrica", "ampolla_nebbia_corrosiva"]), "goal"),
    ("collezione", "nether", "ampolla_nebbia_errante", "Collezione rarefatta", "Rarefied Collection",
     "Tieni nell'inventario un'ampolla di ogni gas", "Hold a flask of every gas at once",
     ("tutti", TUTTE_LE_AMPOLLE), "challenge"),
]
SPIE = {"ferma": (92, 96, 104, 255), "attiva": (96, 226, 110, 255), "ostruita": (236, 74, 52, 255)}


# --- Immagini ---------------------------------------------------------------

def salva_png(percorso, righe):
    """righe: lista di righe di pixel (r, g, b, a)."""
    percorso.parent.mkdir(parents=True, exist_ok=True)
    h, w = len(righe), len(righe[0])
    grezzo = b"".join(b"\0" + b"".join(bytes(p) for p in riga) for riga in righe)

    def pezzo(tipo, dati):
        return struct.pack(">I", len(dati)) + tipo + dati + struct.pack(">I", zlib.crc32(tipo + dati))
    percorso.write_bytes(b"\x89PNG\r\n\x1a\n" + pezzo(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
                         + pezzo(b"IDAT", zlib.compress(grezzo, 9)) + pezzo(b"IEND", b""))


def rumore(seme, lato=16):
    """Nuvola morbida da 0 a 1 che si ripete senza giunture."""
    caso = random.Random(seme)
    onde = [(caso.randint(-2, 2), caso.randint(-2, 2), caso.random() * math.tau) for _ in range(9)]
    onde = [o for o in onde if o[0] or o[1]]
    v = [[sum(math.sin(math.tau * (a * x + b * y) / lato + f) for a, b, f in onde)
          for x in range(lato)] for y in range(lato)]
    basso, alto = min(map(min, v)), max(map(max, v))
    return [[(q - basso) / (alto - basso) for q in riga] for riga in v]


def texture_gas():
    nube = rumore(7)
    caso = random.Random(8)
    # Fiocchi irregolari, più densi e chiari: fanno riconoscere il gas anche quando è rado.
    forme = [[(0, 0), (1, 0), (0, 1), (1, 1)], [(0, 0), (1, 0), (2, 0), (1, 1)], [(0, 0), (0, 1), (1, 1)],
             [(0, 0), (1, 0)], [(0, 0)]]
    punti = set()
    for x in (0, 4, 8, 12):
        for y in (0, 5, 10):
            x0, y0 = x + caso.randrange(4), y + caso.randrange(5)
            punti |= {((x0 + dx) % 16, (y0 + dy) % 16) for dx, dy in caso.choice(forme)}
    for c in range(1, 9):
        velo, fiocco = 90 + 6 * c, 170 + 3 * c  # la quantità si legge dall'altezza: anche il poco si vede
        salva_png(ASSETS / f"textures/block/gas_{c}.png",
                  [[(255, 255, 255, fiocco) if (x, y) in punti else
                    (g := 180 + int(60 * q), g, g, int(velo * (0.7 + 0.3 * q)))
                    for x, q in enumerate(riga)] for y, riga in enumerate(nube)])
    texture_fiamma()


def texture_fiamma():
    """Sbuffo tondo dai bordi frastagliati, 32x32, 8 fotogrammi che salgono; fuori è trasparente."""
    nube = rumore(21, 32)
    righe = []
    for f in range(8):
        for y in range(32):
            riga = []
            for x in range(32):
                q = nube[(y + 4 * f) % 32][x]
                raggio = math.hypot(x - 15.5, (y - 16.5) * 0.9) / 15.5
                forza = max(0.0, min(1.0, (0.55 + 0.9 * q - raggio) * 1.8))
                caldo = max(0.0, min(1.0, q * 1.3 - raggio * 0.7))
                riga.append((255, 80 + int(170 * caldo), int(150 * caldo * caldo), int(215 * forza)))
            righe.append(riga)
    salva_png(ASSETS / "textures/block/gas_ardente.png", righe)
    scrivi(ASSETS / "textures/block/gas_ardente.png.mcmeta", {"animation": {"frametime": 3}})


VUOTO = (0, 0, 0, 0)


def da_disegno(nome, disegno, colori):
    righe = [r.ljust(16, ".") for r in disegno.strip("\n").split("\n")]
    righe += ["." * 16] * (16 - len(righe))
    assert len(righe) == 16 and all(len(r) == 16 for r in righe), nome
    salva_png(ASSETS / f"textures/item/{nome}.png",
              [[VUOTO if c == "." else colori[c] for c in r] for r in righe])


def texture_oggetti():
    vetro = {"o": (98, 124, 138, 255), "v": (190, 214, 224, 150), "l": (255, 255, 255, 230),
             "t": (122, 86, 52, 255), "T": (92, 62, 36, 255)}
    da_disegno("ampolla", """
................
......tttt......
......tTTt......
......oTTo......
......ovvo......
......ovvo......
.....ovvvvo.....
....ovlvvvvo....
...ovl.....vo...
...ol.......o...
...ol.......o...
...o........o...
...ov......vo...
....ov....vo....
.....oooooo.....
................""", vetro)
    # Il contenuto è grigio chiaro: il gioco lo tinge col colore del gas.
    da_disegno("ampolla_gas", """
................
................
................
................
................
................
................
................
.....abbab......
.....babbbab....
.....bbabbbb....
....abbbabbb....
.....bbabba.....
......abba......
................
................""", {"a": (255, 255, 255, 255), "b": (214, 214, 214, 255)})
    da_disegno("rilevatore", """
................
..........kk....
.........kyyk...
.........kyyk...
..........kk....
..........gg....
...cccccccccc...
..cCCCCCCCCCCc..
..cCddddddddCc..
..cCdeededddCc..
..cCddddeeedCc..
..cCddddddddCc..
..cCCCCCCCCCCc..
..cCrCCCCCCbCc..
...cccccccccc...
................""", {"c": (110, 58, 38, 255), "C": (196, 112, 78, 255), "d": (30, 42, 36, 255),
                      "e": (128, 230, 120, 255), "k": (70, 74, 82, 255), "y": (240, 206, 90, 255),
                      "g": (128, 132, 140, 255), "r": (206, 48, 40, 255), "b": (70, 110, 190, 255)})
    da_disegno("maschera_stoffa", """
................
................
.s............s.
..s..........s..
...s........s...
...wwwwwwwwww...
..wWWWWWWWWWWw..
..wWWWWWWWWWWw..
..wWWnnnnnnWWw..
..wWWnNNNNnWWw..
..wWWnNnnNnWWw..
...wWnNNNNnWw...
...wWWnnnnWWw...
....wWWWWWWw....
.....wwwwww.....
................""", {"s": (170, 160, 140, 255), "w": (150, 142, 126, 255), "W": (222, 214, 196, 255),
                      "n": (74, 72, 72, 255), "N": (38, 37, 38, 255)})


    da_disegno("scheggia_luminosa", """
................
............ww..
...........wYYw.
..........wYLYw.
.........wYLYYw.
........wYLYYw..
.......wYLYYw...
......wYLYYo....
.....wYLYYo.....
....wYLYYo......
....wLYYo.......
...wYYYo........
...wYYo.........
...woo..........
................
................""", {"w": (255, 250, 214, 255), "Y": (255, 214, 92, 255), "L": (255, 255, 255, 255),
                      "o": (206, 138, 44, 255)})


def texture_armatura():
    """Strato 64x32 dell'elmo: benda sulla parte bassa del viso e laccio intorno alla testa."""
    img = [[VUOTO] * 64 for _ in range(32)]
    caso = random.Random(3)
    for x in range(32):  # i quattro lati della testa: righe 8-15, il viso è x 8-15
        for y in range(8, 16):
            viso = 8 <= x < 16
            if (viso and y >= 12) or (not viso and y == 13):
                t = caso.randint(-8, 8)
                img[y][x] = (218 + t, 210 + t, 192 + t, 255)
    for x in range(10, 14):
        for y in range(13, 16):
            img[y][x] = (52, 50, 50, 255) if (x + y) % 2 else (74, 72, 72, 255)
    salva_png(ASSETS / "textures/models/armor/stoffa_layer_1.png", img)


def lamiera(seme, tinta=(150, 154, 160), bordo=(84, 88, 96)):
    """Piastra di metallo 16x16 con bordo e quattro bulloni."""
    caso = random.Random(seme)
    img = []
    for y in range(16):
        riga = []
        for x in range(16):
            t = caso.randint(-6, 6) + (8 if y == 1 or x == 1 else 0)
            base = bordo if x in (0, 15) or y in (0, 15) else tinta
            riga.append(tuple(max(0, min(255, c + t)) for c in base) + (255,))
        img.append(riga)
    for x in (2, 13):
        for y in (2, 13):
            img[y][x] = tuple(c // 2 for c in tinta) + (255,)
    return img


def riquadro(img, x1, y1, x2, y2, colore):
    for y in range(y1, y2 + 1):
        for x in range(x1, x2 + 1):
            img[y][x] = colore


RAME, RAME_SCURO, NERO = (196, 112, 78, 255), (126, 66, 44, 255), (34, 36, 40, 255)


def texture_macchine():
    def blocco(nome, img):
        salva_png(ASSETS / f"textures/block/{nome}.png", img)

    # Tubo: rame a fasce; la stessa immagine serve per centro e bracci.
    caso = random.Random(11)
    img = []
    for y in range(16):
        img.append([])
        for x in range(16):
            t = caso.randint(-7, 7) + (18 if x in (6, 7) else -22 if x in (5, 10) else 0) - (14 if y % 5 == 0 else 0)
            img[-1].append((196 + t, 112 + t, 78 + t, 255))
    blocco("tubo", img)

    for spia, colore in SPIE.items():
        img = lamiera(31)  # fianco della pompa: freccia verso l'alto = verso l'uscita
        for i in range(5):
            riquadro(img, 7 - i, 3 + i, 8 + i, 3 + i, RAME)
        riquadro(img, 6, 8, 9, 11, RAME)
        riquadro(img, 5, 13, 10, 14, NERO)
        riquadro(img, 6, 13, 9, 14, colore)
        blocco(f"pompa_lato_{spia}", img)
        img = lamiera(37, (128, 132, 140))  # aspiratore: griglia con spia al centro
        for y in range(3, 13, 2):
            riquadro(img, 3, y, 12, y, NERO)
        riquadro(img, 6, 6, 9, 9, (84, 88, 96, 255))
        riquadro(img, 7, 7, 8, 8, colore)
        blocco(f"aspiratore_{spia}", img)
    img = lamiera(33)
    riquadro(img, 4, 4, 11, 11, RAME)
    riquadro(img, 6, 6, 9, 9, NERO)
    blocco("pompa_uscita", img)
    img = lamiera(35)
    riquadro(img, 4, 4, 11, 11, RAME_SCURO)
    for y in (5, 7, 9):
        riquadro(img, 5, y, 10, y, NERO)
    blocco("pompa_ingresso", img)

    # Serbatoio: telaio di metallo e vetro quasi trasparente.
    img = lamiera(41)
    riquadro(img, 2, 2, 13, 13, (214, 232, 238, 34))
    for i in range(4):
        img[3 + i][6 - i] = img[4 + i][6 - i] = (255, 255, 255, 120)
    for y in (4, 7, 10):
        riquadro(img, 11, y, 13, y, (84, 88, 96, 255))  # tacche di livello
    blocco("serbatoio", img)
    img = lamiera(43)
    riquadro(img, 5, 5, 10, 10, RAME)
    riquadro(img, 7, 7, 8, 8, NERO)
    blocco("serbatoio_cima", img)

    # Forno.
    blocco("forno_gas_lato", lamiera(51, (120, 112, 108), (70, 64, 62)))
    img = lamiera(53, (120, 112, 108), (70, 64, 62))
    riquadro(img, 5, 5, 10, 10, RAME)
    riquadro(img, 6, 6, 9, 9, NERO)
    blocco("forno_gas_cima", img)
    for nome, acceso in (("forno_gas_davanti", False), ("forno_gas_davanti_acceso", True)):
        img = lamiera(55, (120, 112, 108), (70, 64, 62))
        riquadro(img, 3, 7, 12, 12, NERO)
        riquadro(img, 4, 3, 11, 4, RAME)
        for x in range(4, 12):
            alto = (3, 4, 2, 4, 3, 4, 2, 3)[x - 4]
            if acceso:
                riquadro(img, x, 13 - alto, x, 12, (84, 160, 255, 255))
                img[12][x] = (214, 240, 255, 255)
            else:
                img[12][x] = (84, 88, 96, 255)
        blocco(nome, img)

    # Cristallo sentinella: 16x16 divisa in cristallo (sinistra) e base di pietra levigata (destra).
    for nome, acceso in (("cristallo_sentinella", False), ("cristallo_sentinella_acceso", True)):
        caso = random.Random(61)
        img = []
        for y in range(16):
            img.append([])
            for x in range(16):
                t = caso.randint(-6, 6)
                if y >= 12:
                    c = (92 + t, 88 + t, 104 + t)
                else:
                    faccia = 34 if (x + y) % 6 < 2 else -20 if (x - y) % 7 == 0 else 0
                    base = (150, 255, 226) if acceso else (74, 112, 122)
                    c = tuple(max(0, min(255, b + faccia + t)) for b in base)
                img[-1].append(c + (255,))
        blocco(nome, img)

    # Lanterna: rispetta le zone usate dal modello di lanterna del gioco.
    for nome, luce in (("lanterna_gas_spenta", False), ("lanterna_gas", True)):
        img = [[VUOTO] * 16 for _ in range(16)]
        riquadro(img, 0, 2, 5, 8, RAME_SCURO)
        riquadro(img, 1, 3, 4, 7, (206, 240, 255, 255) if luce else (70, 84, 92, 255))
        riquadro(img, 2, 4, 3, 6, (255, 255, 255, 255) if luce else (52, 62, 70, 255))
        riquadro(img, 1, 0, 4, 1, RAME)
        riquadro(img, 0, 9, 5, 14, RAME_SCURO)
        riquadro(img, 1, 10, 4, 13, RAME)
        riquadro(img, 11, 1, 13, 11, (96, 100, 108, 255))
        blocco(nome, img)
    da_disegno("lanterna_gas", """
......kkkk......
.....k....k.....
.....k....k.....
......kkkk......
.....RRRRRR.....
....rrrrrrrr....
....rgggggGr....
....rgwwwgGr....
....rgwWwgGr....
....rgwWwgGr....
....rgwwwgGr....
....rgggggGr....
....rrrrrrrr....
.....RRRRRR.....
................""", {"k": (96, 100, 108, 255), "R": RAME, "r": RAME_SCURO, "g": (150, 206, 232, 255),
                      "G": (110, 166, 196, 255), "w": (214, 242, 255, 255), "W": (255, 255, 255, 255)})
    da_disegno("maschera_ferro", """
................
.s............s.
..s..........s..
...iiiiiiiiii...
..iIIIIIIIIIIi..
..iIvvIIIIvvIi..
..iIvvIIIIvvIi..
..iIIIIIIIIIIi..
..iIIInnnnIIIi..
..iIInNNNNnIIi..
...iInNnnNnIi...
...iInNNNNnIi...
....iInnnnIi....
.....iiiiii.....
................""", {"s": (120, 90, 60, 255), "i": (112, 116, 124, 255), "I": (206, 210, 216, 255),
                      "v": (120, 190, 214, 255), "n": (74, 72, 72, 255), "N": (38, 37, 38, 255)})
    img = [[VUOTO] * 64 for _ in range(32)]
    caso = random.Random(5)
    for x in range(32):
        for y in range(8, 16):
            if 8 <= x < 16 or y in (10, 13):
                t = caso.randint(-8, 8)
                img[y][x] = (200 + t, 204 + t, 210 + t, 255)
    for x in (9, 10, 13, 14):
        img[11][x] = img[12][x] = (120, 190, 214, 255)
    for x in range(10, 14):
        for y in range(13, 16):
            img[y][x] = (52, 50, 50, 255)
    salva_png(ASSETS / "textures/models/armor/ferro_layer_1.png", img)


def texture_schermata():
    """Schermata del forno, 176x166 in un foglio 256x256; a destra freccia piena e fiamma."""
    img = [[VUOTO] * 256 for _ in range(256)]
    fondo, chiaro, scuro, buio = (198, 198, 198, 255), (255, 255, 255, 255), (85, 85, 85, 255), (55, 55, 55, 255)
    riquadro(img, 0, 0, 175, 165, (0, 0, 0, 255))
    riquadro(img, 1, 1, 174, 164, chiaro)
    riquadro(img, 3, 3, 174, 164, scuro)
    riquadro(img, 3, 3, 172, 162, fondo)

    def casella(x, y, largo=16, alto=16):
        riquadro(img, x - 1, y - 1, x + largo, y + alto, chiaro)
        riquadro(img, x - 1, y - 1, x + largo - 1, y + alto - 1, buio)
        riquadro(img, x, y, x + largo - 1, y + alto - 1, (139, 139, 139, 255))
    casella(56, 35)
    casella(112, 31, 24, 24)
    casella(27, 19, 10, 48)
    for r in range(3):
        for c in range(9):
            casella(8 + 18 * c, 84 + 18 * r)
    for c in range(9):
        casella(8 + 18 * c, 142)
    for x0, y0, colore in ((80, 35, (139, 139, 139, 255)), (176, 0, (236, 130, 50, 255))):
        riquadro(img, x0, y0 + 6, x0 + 14, y0 + 9, colore)
        for i in range(8):
            riquadro(img, x0 + 15 + i, y0 + i, x0 + 15 + i, y0 + 15 - i, colore)
    for x0, y0, piena in ((57, 54, False), (176, 16, True)):
        for x in range(14):
            alto = (5, 9, 7, 11, 13, 9, 12, 14, 10, 12, 8, 11, 7, 4)[x]
            colore = (84, 160, 255, 255) if piena else (160, 160, 160, 255)
            riquadro(img, x0 + x, y0 + 14 - alto, x0 + x, y0 + 13, colore)
            if piena and alto > 7:
                riquadro(img, x0 + x, y0 + 17 - alto + 2, x0 + x, y0 + 13, (206, 236, 255, 255))
    salva_png(ASSETS / "textures/gui/forno_gas.png", img)


# --- JSON -------------------------------------------------------------------

def scrivi(percorso, dati):
    percorso.parent.mkdir(parents=True, exist_ok=True)
    percorso.write_text(json.dumps(dati, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def modello_fiamma():
    """Tre lamine incrociate invece di un cubo: niente spigoli, i blocchi vicini si sfumano."""
    def lamina(da, a, lati, asse=None, angolo=45):
        elemento = {"from": da, "to": a, "shade": False, "forge_data": {"block_light": 15, "sky_light": 15},
                    "faces": {l: {"texture": "#gas", "uv": [0, 0, 16, 16]} for l in lati}}
        if asse:
            elemento["rotation"] = {"origin": [8, 8, 8], "axis": asse, "angle": angolo, "rescale": False}
        return elemento
    return {"parent": "minecraft:block/block", "ambientocclusion": False, "render_type": "minecraft:translucent",
            "textures": {"particle": "#gas", "gas": "esalazioni:block/gas_ardente"}, "elements": [
                lamina([-3, -3, 8], [19, 19, 8], ("north", "south"), "y"),
                lamina([8, -3, -3], [8, 19, 19], ("east", "west"), "y"),
                lamina([-2, 7, -2], [18, 7, 18], ("up", "down"), "y", 22.5)]}


def modelli():
    facce = {l: {"texture": "#gas", "cullface": l, "tintindex": 0}
             for l in ("down", "up", "north", "south", "west", "east")}
    cubo = {"parent": "minecraft:block/block", "ambientocclusion": False,
            "render_type": "minecraft:translucent", "textures": {"particle": "#gas"},
            # Un filo di luce propria: nel buio il gas si intravede senza illuminare nulla.
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "shade": False, "faces": facce,
                          "forge_data": {"block_light": 5}}]}
    scrivi(ASSETS / "models/block/gas.json", cubo)
    scrivi(ASSETS / "models/block/gas_ardente.json", modello_fiamma())
    for c in range(1, 9):
        scrivi(ASSETS / f"models/block/gas_{c}.json",
               {"parent": "esalazioni:block/gas", "textures": {"gas": f"esalazioni:block/gas_{c}"}})
    for id_, _, _, bottiglia in GAS:
        fiamma = id_ == "gas_ardente"
        giri = [{"model": "esalazioni:block/gas_ardente", "y": y} for y in (0, 90, 180, 270)]
        scrivi(ASSETS / f"blockstates/{id_}.json", {"variants": {
            f"concentrazione={c}": giri if fiamma else
            # ruotato a caso in base al posto, così i fiocchi non si ripetono in fila
            [{"model": f"esalazioni:block/gas_{c}", "y": y} for y in (0, 90, 180, 270)]
            for c in range(1, 9)}})
        scrivi(ASSETS / f"models/item/{id_}.json",
               {"parent": "esalazioni:block/" + ("gas_ardente" if fiamma else "gas_8")})
        if bottiglia:
            scrivi(ASSETS / f"models/item/ampolla_{id_}.json",
                   {"parent": "minecraft:item/generated", "textures": {
                       "layer0": "esalazioni:item/ampolla_gas", "layer1": "esalazioni:item/ampolla"}})
    modelli_macchine()
    for nome in ("rilevatore", "maschera_stoffa", "maschera_ferro", "lanterna_gas", "scheggia_luminosa"):
        scrivi(ASSETS / f"models/item/{nome}.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": f"esalazioni:item/{nome}"}})
    scrivi(ASSETS / "sounds.json", {id_: {
        "subtitle": f"subtitles.esalazioni.{id_}",
        "sounds": [{"name": f"minecraft:{di_gioco}", "type": "event"}]}
        for id_, di_gioco in (("rilevatore.tic", "block.note_block.hat"),
                              ("scheggia.lancio", "entity.snowball.throw"),
                              ("scheggia.rottura", "block.amethyst_cluster.break"))})


def modelli_macchine():
    B = "esalazioni:block/"

    def modello(nome, dati_):
        scrivi(ASSETS / f"models/block/{nome}.json", dati_)

    def oggetto(nome, blocco):
        scrivi(ASSETS / f"models/item/{nome}.json", {"parent": B + blocco})

    # Tubo: un centro sempre presente e un braccio per ogni lato collegato.
    tex = {"tubo": B + "tubo", "particle": B + "tubo"}
    faccia = {"texture": "#tubo"}
    centro = {"from": [5, 5, 5], "to": [11, 11, 11],
              "faces": {l: faccia for l in ("down", "up", "north", "south", "west", "east")}}
    braccio = {"from": [5, 5, 0], "to": [11, 11, 5], "faces": {
        "north": dict(faccia, cullface="north"), "down": faccia, "up": faccia,
        "west": dict(faccia, rotation=90), "east": dict(faccia, rotation=90)}}
    opposto = {"from": [5, 5, 11], "to": [11, 11, 16], "faces": {
        "south": faccia, "down": faccia, "up": faccia,
        "west": dict(faccia, rotation=90), "east": dict(faccia, rotation=90)}}
    modello("tubo_centro", {"parent": "minecraft:block/block", "textures": tex, "elements": [centro]})
    modello("tubo_braccio", {"parent": "minecraft:block/block", "textures": tex, "elements": [braccio]})
    modello("tubo_oggetto", {"parent": "minecraft:block/block", "textures": tex,
                             "elements": [centro, braccio, opposto]})
    oggetto("tubo", "tubo_oggetto")
    giri = {"north": {}, "south": {"y": 180}, "west": {"y": 270}, "east": {"y": 90},
            "up": {"x": 270}, "down": {"x": 90}}
    scrivi(ASSETS / "blockstates/tubo.json", {"multipart": [{"apply": {"model": B + "tubo_centro"}}] + [
        {"when": {lato: "true"}, "apply": {"model": B + "tubo_braccio", **giro}} for lato, giro in giri.items()]})

    # Pompa: guarda a nord; la freccia dei fianchi punta verso l'uscita.
    modello("pompa", {"parent": "minecraft:block/block", "textures": {
        "particle": "#lato", "uscita": B + "pompa_uscita", "ingresso": B + "pompa_ingresso"}, "elements": [
        {"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
            "north": {"texture": "#uscita", "cullface": "north"},
            "south": {"texture": "#ingresso", "cullface": "south"},
            "up": {"texture": "#lato", "cullface": "up"},
            "down": {"texture": "#lato", "cullface": "down", "rotation": 180},
            "east": {"texture": "#lato", "cullface": "east", "rotation": 90},
            "west": {"texture": "#lato", "cullface": "west", "rotation": 270}}}]})
    for spia in SPIE:
        modello(f"pompa_{spia}", {"parent": B + "pompa", "textures": {"lato": B + f"pompa_lato_{spia}"}})
        modello(f"aspiratore_{spia}", {"parent": "minecraft:block/cube_all",
                                       "textures": {"all": B + f"aspiratore_{spia}"}})
    scrivi(ASSETS / "blockstates/pompa.json", {"variants": {
        f"facing={lato},spia={spia}": {"model": B + f"pompa_{spia}", **giro}
        for lato, giro in giri.items() for spia in SPIE}})
    scrivi(ASSETS / "blockstates/aspiratore.json", {"variants": {
        f"spia={spia}": {"model": B + f"aspiratore_{spia}"} for spia in SPIE}})
    oggetto("pompa", "pompa_ferma")
    oggetto("aspiratore", "aspiratore_ferma")

    # Serbatoio: il gas dentro cresce con il livello e prende il colore dal contenuto.
    lati = ("north", "south", "west", "east")
    for livello in range(9):
        elementi = []
        if livello:
            elementi.append({"from": [1, 1, 1], "to": [15, 1 + 14 * livello / 8, 15], "shade": False, "faces": {
                l: {"texture": "#gas", "uv": [1, 1, 15, 15], "tintindex": 0} for l in lati + ("up",)}})
        elementi.append({"from": [0, 0, 0], "to": [16, 16, 16], "faces": {
            **{l: {"texture": "#vetro", "cullface": l} for l in lati},
            **{l: {"texture": "#cima", "cullface": l} for l in ("up", "down")}}})
        modello(f"serbatoio_{livello}", {
            "parent": "minecraft:block/block", "render_type": "minecraft:translucent", "textures": {
                "vetro": B + "serbatoio", "cima": B + "serbatoio_cima", "gas": B + "gas_8",
                "particle": B + "serbatoio_cima"}, "elements": elementi})
    scrivi(ASSETS / "blockstates/serbatoio.json", {"variants": {
        f"livello={n}": {"model": B + f"serbatoio_{n}"} for n in range(9)}})
    oggetto("serbatoio", "serbatoio_0")

    for luce, coda in ((False, "_spenta"), (True, "")):
        for appesa, base in ((False, "template_lantern"), (True, "template_hanging_lantern")):
            modello(f"lanterna_gas{coda}" + ("_appesa" if appesa else ""), {
                "parent": f"minecraft:block/{base}", "render_type": "minecraft:cutout",
                "textures": {"lantern": B + f"lanterna_gas{coda}"}})
    scrivi(ASSETS / "blockstates/lanterna_gas.json", {"variants": {
        f"carica={c},hanging={str(h).lower()}": {
            "model": B + "lanterna_gas" + ("" if c else "_spenta") + ("_appesa" if h else "")}
        for c in range(5) for h in (False, True)}})

    for acceso in (False, True):
        coda = "_acceso" if acceso else ""
        modello(f"forno_gas{coda}", {"parent": "minecraft:block/orientable", "textures": {
            "front": B + f"forno_gas_davanti{coda}", "side": B + "forno_gas_lato", "top": B + "forno_gas_cima"}})
    scrivi(ASSETS / "blockstates/forno_gas.json", {"variants": {
        f"facing={lato},lit={str(acceso).lower()}": {
            "model": B + "forno_gas" + ("_acceso" if acceso else ""), **giri[lato]}
        for lato in lati for acceso in (False, True)}})
    oggetto("forno_gas", "forno_gas")

    # Cristallo sentinella: base bassa e larga, prisma, punta.
    def lati_di(uv, testa, taglio=()):
        return {l: {"texture": "#c", "uv": testa if l in ("up", "down") else uv,
                    **({"cullface": l} if l in taglio else {})} for l in lati + ("up", "down")}
    for acceso in (False, True):
        coda = "_acceso" if acceso else ""
        luce = {"shade": False} if acceso else {}
        modello(f"cristallo_sentinella{coda}", {"parent": "minecraft:block/block", "textures": {
            "c": B + f"cristallo_sentinella{coda}", "particle": "#c"}, "elements": [
            {"from": [3, 0, 3], "to": [13, 3, 13], "faces": lati_di([3, 13, 13, 16], [3, 12, 13, 16], ("down",))},
            {"from": [5, 3, 5], "to": [11, 11, 11], "faces": lati_di([5, 3, 11, 11], [5, 3, 11, 9]), **luce},
            {"from": [6.5, 11, 6.5], "to": [9.5, 14, 9.5], "faces": lati_di([6, 0, 9, 3], [6, 0, 9, 3]), **luce}]})
    scrivi(ASSETS / "blockstates/cristallo_sentinella.json", {"variants": {
        f"lit={str(a).lower()}": {"model": B + "cristallo_sentinella" + ("_acceso" if a else "")}
        for a in (False, True)}})
    oggetto("cristallo_sentinella", "cristallo_sentinella")


def testi():
    it, en = {}, {}

    def voce(chiave, italiano, inglese):
        it[chiave], en[chiave] = italiano, inglese
    voce("itemGroup.esalazioni", "Esalazioni", "Esalazioni")
    for id_, ita, ing, bottiglia in GAS:
        voce(f"block.esalazioni.{id_}", ita, ing)
        if bottiglia:
            voce(f"item.esalazioni.ampolla_{id_}", f"Ampolla di {ita[0].lower() + ita[1:]}", f"Flask of {ing}")
    voce("item.esalazioni.ampolla.aiuto", "Clic destro per liberare il gas", "Right-click to release the gas")
    voce("item.esalazioni.rilevatore", "Rilevatore di gas", "Gas Detector")
    voce("item.esalazioni.rilevatore.aiuto", "Tienilo in mano: ticchetta più in fretta vicino al gas",
         "Hold it: it ticks faster near gas")
    voce("item.esalazioni.rilevatore.lettura", "%1$s a circa %2$s m", "%1$s about %2$s m away")
    voce("item.esalazioni.maschera_stoffa", "Maschera di stoffa", "Cloth Mask")
    voce("item.esalazioni.maschera_stoffa.aiuto", "Evita il soffocamento da gas; si consuma mentre protegge",
         "Prevents gas suffocation; wears out while protecting")
    voce("subtitles.esalazioni.rilevatore.tic", "Il rilevatore ticchetta", "Gas detector ticks")
    voce("subtitles.esalazioni.scheggia.lancio", "Una scheggia vola", "Shard thrown")
    voce("subtitles.esalazioni.scheggia.rottura", "Una scheggia si rompe", "Shard shatters")
    voce("death.attack.esalazioni.soffocamento_gas", "%1$s ha respirato troppo gas",
         "%1$s breathed in too much gas")
    voce("death.attack.esalazioni.soffocamento_gas.player",
         "%1$s ha respirato troppo gas durante uno scontro con %2$s",
         "%1$s breathed in too much gas whilst fighting %2$s")
    for id_, ita, ing, ita2, ing2 in (
            ("ustione_vapore", "è finito lesso nel vapore", "was steamed",
             "è finito lesso nel vapore durante uno scontro con", "was steamed whilst fighting"),
            ("vapore_acido", "si è sciolto nel vapore acido", "dissolved in acid vapor",
             "si è sciolto nel vapore acido durante uno scontro con", "dissolved in acid vapor whilst fighting"),
            ("oscuria", "è svanito nell'oscuria", "faded into the murk",
             "è svanito nell'oscuria durante uno scontro con", "faded into the murk whilst fighting"),
            ("nebbia_corrosiva", "è stato consumato dalla nebbia corrosiva", "was eaten away by corrosive mist",
             "è stato consumato dalla nebbia corrosiva durante uno scontro con",
             "was eaten away by corrosive mist whilst fighting"),
            ("scarica", "ha preso la scossa da una nube elettrica", "was shocked by an electric cloud",
             "ha preso la scossa da una nube elettrica durante uno scontro con",
             "was shocked by an electric cloud whilst fighting")):
        voce(f"death.attack.esalazioni.{id_}", f"%1$s {ita}", f"%1$s {ing}")
        voce(f"death.attack.esalazioni.{id_}.player", f"%1$s {ita2} %2$s", f"%1$s {ing2} %2$s")
    voce("item.esalazioni.maschera_ferro", "Maschera di ferro", "Iron Mask")
    voce("item.esalazioni.maschera_ferro.aiuto",
         "Evita soffocamento, offuscamento e rallentamento; si consuma mentre protegge",
         "Prevents suffocation, blindness and slowness; wears out while protecting")
    for id_, ita, ing in (("tubo", "Tubo del gas", "Gas Pipe"), ("pompa", "Pompa del gas", "Gas Pump"),
                          ("aspiratore", "Aspiratore", "Gas Extractor"), ("serbatoio", "Serbatoio", "Gas Tank"),
                          ("lanterna_gas", "Lanterna a gas", "Gas Lantern"),
                          ("forno_gas", "Forno a gas", "Gas Furnace"),
                          ("cristallo_sentinella", "Cristallo sentinella", "Sentinel Crystal")):
        voce(f"block.esalazioni.{id_}", ita, ing)
    voce("item.esalazioni.scheggia_luminosa", "Scheggia luminosa", "Glowing Shard")
    voce("item.esalazioni.scheggia_luminosa.aiuto", "Da lanciare: accende i gas da lontano",
         "Throw it to ignite gases from a distance")
    voce("entity.esalazioni.scheggia_luminosa", "Scheggia luminosa", "Glowing Shard")
    for id_, _, _, ita, ing, ita2, ing2, _, _ in AVANZAMENTI:
        voce(f"advancements.esalazioni.{id_}.titolo", ita, ing)
        voce(f"advancements.esalazioni.{id_}.testo", ita2, ing2)
    M = "messaggio.esalazioni."
    voce(M + "vuoto", "Vuoto", "Empty")
    voce(M + "contenuto", "%1$s: %2$s/%3$s", "%1$s: %2$s/%3$s")
    voce(M + "macchina.ferma", "In attesa: niente gas da spostare", "Waiting: no gas to move")
    voce(M + "macchina.attiva", "In funzione", "Running")
    voce(M + "macchina.ostruita", "Ferma: l'uscita è bloccata", "Stopped: the output is blocked")
    voce(M + "macchina.spenta", "Spenta dalla redstone", "Turned off by redstone")
    voce(M + "aspiratore", "%1$s · Filtro: %2$s", "%1$s · Filter: %2$s")
    voce(M + "filtro.tutti", "tutti i gas", "all gases")
    voce(M + "lanterna.vuota", "Vuota: usa un'ampolla di grisù", "Empty: use a flask of firedamp")
    voce(M + "forno.velocita", "Velocità: cresce finché il forno resta acceso",
         "Speed: increases while the furnace stays lit")
    scrivi(ASSETS / "lang/it_it.json", it)
    scrivi(ASSETS / "lang/en_us.json", en)


def ricetta(nome, categoria, schema, chiavi, sblocco, quanti=1):
    oggetto = f"esalazioni:{nome}"
    scrivi(DATI / f"esalazioni/recipes/{nome}.json", {
        "type": "minecraft:crafting_shaped", "category": categoria, "pattern": schema,
        "key": chiavi, "result": {"item": oggetto, **({"count": quanti} if quanti > 1 else {})}})
    # Senza questo avanzamento la ricetta non comparirebbe nel libro.
    scrivi(DATI / f"esalazioni/advancements/recipes/{nome}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "ha_ingrediente": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [sblocco]}},
            "ha_ricetta": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": oggetto}}},
        "requirements": [["ha_ingrediente", "ha_ricetta"]],
        "rewards": {"recipes": [oggetto]}})


def avanzamenti():
    for id_, genitore, icona, _, _, _, _, (quali, oggetti), riquadro_ in AVANZAMENTI:
        def possiede(nomi):
            return {"trigger": "minecraft:inventory_changed",
                    "conditions": {"items": [{"items": [f"esalazioni:{n}" for n in nomi]}]}}
        # "tutti": un solo criterio con tutte le voci, cioè averli insieme nell'inventario.
        criterio = possiede(oggetti) if quali == "uno" else {
            "trigger": "minecraft:inventory_changed",
            "conditions": {"items": [{"items": [f"esalazioni:{n}"]} for n in oggetti]}}
        scrivi(DATI / f"esalazioni/advancements/{id_}.json", {
            **({"parent": f"esalazioni:{genitore}"} if genitore else {}),
            "display": {"icon": {"item": f"esalazioni:{icona}"},
                        "title": {"translate": f"advancements.esalazioni.{id_}.titolo"},
                        "description": {"translate": f"advancements.esalazioni.{id_}.testo"},
                        "frame": riquadro_,
                        **({} if genitore else {"background": "esalazioni:textures/block/forno_gas_lato.png",
                                                "show_toast": False, "announce_to_chat": False})},
            "criteria": {"oggetti": criterio}})


def dati():
    ricetta("rilevatore", "equipment", [" A ", "RCR", "RPR"], {
        "A": {"item": "minecraft:amethyst_shard"}, "R": {"tag": "forge:ingots/copper"},
        "C": {"item": "minecraft:glass_pane"}, "P": {"tag": "forge:dusts/redstone"}},
        {"tag": "forge:ingots/copper"})
    ricetta("maschera_stoffa", "equipment", ["F F", "LCL"], {
        "F": {"tag": "forge:string"}, "L": {"tag": "minecraft:wool"}, "C": {"tag": "minecraft:coals"}},
        {"tag": "minecraft:wool"})
    ferro, rame, pannello = ({"tag": "forge:ingots/iron"}, {"tag": "forge:ingots/copper"},
                             {"tag": "forge:glass_panes"})
    tubo, polvere = {"item": "esalazioni:tubo"}, {"tag": "forge:dusts/redstone"}
    ha_tubo = {"items": ["esalazioni:tubo"]}
    ricetta("tubo", "redstone", ["RVR"], {"R": rame, "V": pannello}, {"tag": "forge:ingots/copper"}, 4)
    ricetta("pompa", "redstone", [" F ", "TPT", "FRF"], {
        "F": ferro, "T": tubo, "P": {"item": "minecraft:piston"}, "R": polvere}, ha_tubo)
    ricetta("aspiratore", "redstone", ["SHS", "RTR"], {
        "S": {"item": "minecraft:iron_bars"}, "H": {"item": "minecraft:hopper"}, "R": polvere, "T": tubo}, ha_tubo)
    ricetta("serbatoio", "redstone", ["FVF", "V V", "FVF"], {
        "F": ferro, "V": {"tag": "forge:glass"}}, ha_tubo)
    ricetta("lanterna_gas", "building", [" P ", "VBV", " P "], {
        "P": {"tag": "forge:nuggets/iron"}, "V": pannello, "B": {"item": "minecraft:glass_bottle"}},
        {"items": ["esalazioni:ampolla_grisu"]})
    ricetta("maschera_ferro", "equipment", ["FVF", "FMF", " C "], {
        "F": ferro, "V": pannello, "M": {"item": "esalazioni:maschera_stoffa"}, "C": {"tag": "minecraft:coals"}},
        {"items": ["esalazioni:maschera_stoffa"]})
    ricetta("forno_gas", "misc", ["FFF", "FXF", "FTF"], {
        "F": ferro, "X": {"item": "minecraft:furnace"}, "T": tubo}, ha_tubo)
    ricetta("cristallo_sentinella", "redstone", [" A ", "AGA", "RPR"], {
        "A": {"item": "minecraft:amethyst_shard"}, "G": {"tag": "forge:dusts/glowstone"}, "R": rame,
        "P": polvere}, {"items": ["minecraft:amethyst_shard"]})
    ricetta("scheggia_luminosa", "equipment", ["G", "A", "F"], {
        "G": {"tag": "forge:dusts/glowstone"}, "A": {"item": "minecraft:amethyst_shard"},
        "F": {"item": "minecraft:flint"}}, {"items": ["minecraft:amethyst_shard"]}, 4)
    avanzamenti()
    macchine = ["tubo", "pompa", "aspiratore", "serbatoio", "lanterna_gas", "forno_gas", "cristallo_sentinella"]
    for nome in macchine:
        voce = {"type": "minecraft:item", "name": f"esalazioni:{nome}"}
        if nome == "serbatoio":  # il contenuto resta nell'oggetto
            voce["functions"] = [{"function": "minecraft:copy_nbt", "source": "block_entity", "ops": [
                {"source": c, "target": f"BlockEntityTag.{c}", "op": "replace"} for c in ("gas", "quantita")]}]
        scrivi(DATI / f"esalazioni/loot_tables/blocks/{nome}.json", {"type": "minecraft:block", "pools": [
            {"rolls": 1, "entries": [voce], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    scrivi(DATI / "minecraft/tags/blocks/mineable/pickaxe.json", {"values": [f"esalazioni:{n}" for n in macchine]})
    scrivi(DATI / "esalazioni/tags/blocks/spenti_dalla_mofeta.json", {"values": [
        "minecraft:torch", "minecraft:wall_torch", "minecraft:soul_torch", "minecraft:soul_wall_torch"]})
    # Il vetro e il metallo tengono: senza un contenitore la nebbia sarebbe ingestibile.
    scrivi(DATI / "esalazioni/tags/blocks/resiste_alla_corrosione.json", {"values": [
        "#forge:glass", "#forge:glass_panes", "#minecraft:beds", "#minecraft:doors", "#minecraft:shulker_boxes",
        "#minecraft:rails", "minecraft:redstone_wire", "minecraft:nether_wart", "esalazioni:cristallo_sentinella",
        "esalazioni:tubo"]})
    for danno in ("ustione_vapore", "vapore_acido", "oscuria", "nebbia_corrosiva", "scarica"):
        scrivi(DATI / f"esalazioni/damage_type/{danno}.json",
               {"message_id": f"esalazioni.{danno}", "scaling": "never", "exhaustion": 0.1})
    scrivi(DATI / "minecraft/tags/damage_type/is_fire.json", {"values": ["esalazioni:ustione_vapore"]})
    scrivi(DATI / "esalazioni/tags/blocks/inneschi.json", {"values": [
        "minecraft:torch", "minecraft:wall_torch", "minecraft:soul_torch", "minecraft:soul_wall_torch",
        "#minecraft:fire", "#minecraft:campfires", "minecraft:lava", "esalazioni:gas_ardente"]})
    scrivi(DATI / "esalazioni/tags/entity_types/immuni_al_gas.json", {"values": [
        "minecraft:armor_stand", "minecraft:iron_golem", "minecraft:snow_golem", "minecraft:shulker",
        "minecraft:blaze", "minecraft:magma_cube", "minecraft:slime", "minecraft:vex", "minecraft:allay",
        "minecraft:warden", "minecraft:ender_dragon"]})
    scrivi(DATI / "esalazioni/damage_type/soffocamento_gas.json",
           {"message_id": "esalazioni.soffocamento_gas", "scaling": "never", "exhaustion": 0.0})
    scrivi(DATI / "minecraft/tags/damage_type/bypasses_armor.json", {"values": ["esalazioni:soffocamento_gas"]})
    scrivi(DATI / "minecraft/tags/damage_type/no_impact.json", {"values": [
        "esalazioni:soffocamento_gas", "esalazioni:ustione_vapore", "esalazioni:vapore_acido",
        "esalazioni:oscuria", "esalazioni:nebbia_corrosiva", "esalazioni:scarica"]})
    scrivi(DATI / "minecraft/tags/damage_type/is_lightning.json", {"values": ["esalazioni:scarica"]})
    scrivi(DATI / "esalazioni/worldgen/configured_feature/sacca_gas.json",
           {"type": "esalazioni:sacca_gas", "config": {}})
    scrivi(DATI / "esalazioni/worldgen/placed_feature/sacca_gas.json",
           {"feature": "esalazioni:sacca_gas", "placement": []})
    for coda, dove in (("", "overworld"), ("_nether", "nether"), ("_end", "end")):
        scrivi(DATI / f"esalazioni/forge/biome_modifier/sacca_gas{coda}.json",
               {"type": "forge:add_features", "biomes": f"#minecraft:is_{dove}",
                "features": "esalazioni:sacca_gas", "step": "top_layer_modification"})
    (RADICE / "src/main/resources/pack.mcmeta").write_text(json.dumps(
        {"pack": {"description": "Esalazioni", "pack_format": 15}}, indent=2) + "\n")


# --- Struttura vuota per i GameTest -----------------------------------------

def struttura_vuota(nome, x, y, z):
    def stringa(s):
        b = s.encode()
        return struct.pack(">H", len(b)) + b

    def intero(n, v):
        return b"\x03" + stringa(n) + struct.pack(">i", v)

    def lista(n, tipo, valori):
        return b"\x09" + stringa(n) + bytes([tipo]) + struct.pack(">i", len(valori)) + b"".join(valori)
    # Un solo blocco d'aria: basta per dare la misura.
    aria = b"\x08" + stringa("Name") + stringa("minecraft:air") + b"\0"
    blocco = lista("pos", 3, [struct.pack(">i", 0)] * 3) + intero("state", 0) + b"\0"
    corpo = (intero("DataVersion", 3465) + lista("size", 3, [struct.pack(">i", v) for v in (x, y, z)])
             + lista("palette", 10, [aria]) + lista("blocks", 10, [blocco]) + lista("entities", 0, []))
    PROVE.mkdir(parents=True, exist_ok=True)
    (PROVE / f"{nome}.nbt").write_bytes(gzip.compress(b"\x0a" + stringa("") + corpo + b"\0", mtime=0))


if __name__ == "__main__":
    texture_gas()
    texture_oggetti()
    texture_armatura()
    texture_macchine()
    texture_schermata()
    modelli()
    testi()
    dati()
    struttura_vuota("vuota", 13, 13, 13)
    print("Risorse generate.")
