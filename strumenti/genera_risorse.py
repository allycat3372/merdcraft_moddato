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
]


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
    for c in range(1, 9):
        opacita = 22 + 17 * c  # più concentrato = più visibile
        salva_png(ASSETS / f"textures/block/gas_{c}.png",
                  [[(g := 200 + int(55 * q), g, g, int(opacita * (0.65 + 0.35 * q))) for q in riga]
                   for riga in nube])
    # Fiamma animata: 8 fotogrammi di nuvola che scorre verso l'alto, già a colori.
    nube = rumore(21)
    righe = []
    for f in range(8):
        for y in range(16):
            riga = []
            for x in range(16):
                q = nube[(y + 2 * f) % 16][(x + (1 if f % 4 > 1 else 0)) % 16]
                riga.append((255, 90 + int(150 * q), int(110 * q * q), 130 + int(90 * q)))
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


# --- JSON -------------------------------------------------------------------

def scrivi(percorso, dati):
    percorso.parent.mkdir(parents=True, exist_ok=True)
    percorso.write_text(json.dumps(dati, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def modelli():
    facce = {l: {"texture": "#gas", "cullface": l, "tintindex": 0}
             for l in ("down", "up", "north", "south", "west", "east")}
    cubo = {"parent": "minecraft:block/block", "ambientocclusion": False,
            "render_type": "minecraft:translucent", "textures": {"particle": "#gas"},
            "elements": [{"from": [0, 0, 0], "to": [16, 16, 16], "shade": False, "faces": facce}]}
    scrivi(ASSETS / "models/block/gas.json", cubo)
    senza_tinta = json.loads(json.dumps(cubo))
    for f in senza_tinta["elements"][0]["faces"].values():
        del f["tintindex"]
    senza_tinta["textures"]["gas"] = "esalazioni:block/gas_ardente"
    scrivi(ASSETS / "models/block/gas_ardente.json", senza_tinta)
    for c in range(1, 9):
        scrivi(ASSETS / f"models/block/gas_{c}.json",
               {"parent": "esalazioni:block/gas", "textures": {"gas": f"esalazioni:block/gas_{c}"}})
    for id_, _, _, bottiglia in GAS:
        fiamma = id_ == "gas_ardente"
        scrivi(ASSETS / f"blockstates/{id_}.json", {"variants": {
            f"concentrazione={c}": {"model": "esalazioni:block/" + ("gas_ardente" if fiamma else f"gas_{c}")}
            for c in range(1, 9)}})
        scrivi(ASSETS / f"models/item/{id_}.json",
               {"parent": "esalazioni:block/" + ("gas_ardente" if fiamma else "gas_8")})
        if bottiglia:
            scrivi(ASSETS / f"models/item/ampolla_{id_}.json",
                   {"parent": "minecraft:item/generated", "textures": {
                       "layer0": "esalazioni:item/ampolla_gas", "layer1": "esalazioni:item/ampolla"}})
    for nome in ("rilevatore", "maschera_stoffa"):
        scrivi(ASSETS / f"models/item/{nome}.json",
               {"parent": "minecraft:item/generated", "textures": {"layer0": f"esalazioni:item/{nome}"}})
    scrivi(ASSETS / "sounds.json", {"rilevatore.tic": {
        "subtitle": "subtitles.esalazioni.rilevatore.tic",
        "sounds": [{"name": "minecraft:block.note_block.hat", "type": "event"}]}})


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
    voce("death.attack.esalazioni.soffocamento_gas", "%1$s ha respirato troppo gas",
         "%1$s breathed in too much gas")
    voce("death.attack.esalazioni.soffocamento_gas.player",
         "%1$s ha respirato troppo gas durante uno scontro con %2$s",
         "%1$s breathed in too much gas whilst fighting %2$s")
    scrivi(ASSETS / "lang/it_it.json", it)
    scrivi(ASSETS / "lang/en_us.json", en)


def ricetta(nome, categoria, schema, chiavi, sblocco):
    oggetto = f"esalazioni:{nome}"
    scrivi(DATI / f"esalazioni/recipes/{nome}.json", {
        "type": "minecraft:crafting_shaped", "category": categoria, "pattern": schema,
        "key": chiavi, "result": {"item": oggetto}})
    # Senza questo avanzamento la ricetta non comparirebbe nel libro.
    scrivi(DATI / f"esalazioni/advancements/recipes/{nome}.json", {
        "parent": "minecraft:recipes/root",
        "criteria": {
            "ha_ingrediente": {"trigger": "minecraft:inventory_changed", "conditions": {"items": [sblocco]}},
            "ha_ricetta": {"trigger": "minecraft:recipe_unlocked", "conditions": {"recipe": oggetto}}},
        "requirements": [["ha_ingrediente", "ha_ricetta"]],
        "rewards": {"recipes": [oggetto]}})


def dati():
    ricetta("rilevatore", "equipment", [" A ", "RCR", "RPR"], {
        "A": {"item": "minecraft:amethyst_shard"}, "R": {"tag": "forge:ingots/copper"},
        "C": {"item": "minecraft:glass_pane"}, "P": {"tag": "forge:dusts/redstone"}},
        {"tag": "forge:ingots/copper"})
    ricetta("maschera_stoffa", "equipment", ["F F", "LCL"], {
        "F": {"tag": "forge:string"}, "L": {"tag": "minecraft:wool"}, "C": {"tag": "minecraft:coals"}},
        {"tag": "minecraft:wool"})
    scrivi(DATI / "esalazioni/tags/blocks/inneschi.json", {"values": [
        "minecraft:torch", "minecraft:wall_torch", "minecraft:soul_torch", "minecraft:soul_wall_torch",
        "#minecraft:fire", "#minecraft:campfires", "minecraft:lava", "esalazioni:gas_ardente"]})
    scrivi(DATI / "esalazioni/tags/entity_types/immuni_al_gas.json", {"values": [
        "minecraft:armor_stand", "minecraft:iron_golem", "minecraft:snow_golem", "minecraft:shulker",
        "minecraft:blaze", "minecraft:magma_cube", "minecraft:slime", "minecraft:vex", "minecraft:allay",
        "minecraft:warden", "minecraft:ender_dragon"]})
    scrivi(DATI / "esalazioni/damage_type/soffocamento_gas.json",
           {"message_id": "esalazioni.soffocamento_gas", "scaling": "never", "exhaustion": 0.0})
    for tag in ("bypasses_armor", "no_impact"):
        scrivi(DATI / f"minecraft/tags/damage_type/{tag}.json", {"values": ["esalazioni:soffocamento_gas"]})
    scrivi(DATI / "esalazioni/worldgen/configured_feature/sacca_gas.json",
           {"type": "esalazioni:sacca_gas", "config": {}})
    scrivi(DATI / "esalazioni/worldgen/placed_feature/sacca_gas.json",
           {"feature": "esalazioni:sacca_gas", "placement": []})
    scrivi(DATI / "esalazioni/forge/biome_modifier/sacca_gas.json",
           {"type": "forge:add_features", "biomes": "#minecraft:is_overworld",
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
    modelli()
    testi()
    dati()
    struttura_vuota("vuota", 13, 13, 13)
    print("Risorse generate.")
