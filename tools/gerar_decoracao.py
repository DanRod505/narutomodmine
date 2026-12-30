"""Desenha os blocos de decoração: texturas 16x16, modelos, estados, receitas, saques e nomes.

Rode a partir da raiz do projeto: python3 tools/gerar_decoracao.py
Precisa do Pillow. O comportamento de cada bloco (forma, luz, se atravessa) está em registry/ModBlocks.java.
Nos modelos, a frente olha para o norte (z = 0) e o fundo encosta em z = 16.
"""
import gravuras
import moveis
import salas
import escola
import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw

RES = Path("src/main/resources")
ASSETS = RES / "assets/projetoshinobi"
DATA = RES / "data/projetoshinobi"
MOD = "projetoshinobi:"

PRETO, FERRO, LATAO, LATAO_CLARO = (38, 30, 32), (74, 80, 88), (190, 142, 58), (236, 198, 104)
COBRE, COBRE_CLARO, LACA, LACA_CLARA = (168, 92, 56), (214, 134, 88), (62, 34, 30), (94, 54, 42)
VERMELHO, VERMELHO_CLARO, INDIGO, INDIGO_CLARO = (166, 42, 36), (206, 72, 54), (34, 56, 100), (62, 92, 146)
PAPEL, TINTA, AMBAR, CIANO, NEON = (246, 228, 184), (52, 44, 50), (255, 186, 82), (112, 246, 236), (255, 98, 80)
PALHA, PALHA_ESCURA, FOLHA, FOLHA_CLARA = (190, 180, 112), (164, 152, 90), (62, 104, 52), (98, 146, 70)


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(a, b))


def dim(c, f):
    return tuple(max(0, min(255, round(v * f))) for v in c)


# ---------------------------------------------------------------- texturas

def canvas(color, noise=0.05, seed=0, h=16):
    rng = random.Random(seed)
    im = Image.new("RGB", (16, h))
    im.putdata([dim(color, 1 + rng.uniform(-noise, noise)) for _ in range(16 * h)])
    return im, ImageDraw.Draw(im)


def metal(base, light, seed):
    im, d = canvas(base, 0.04, seed)
    for x in range(16):
        t = max(0, 1 - abs(x - 4) / 4)
        for y in range(16):
            im.putpixel((x, y), mix(im.getpixel((x, y)), light, t * 0.6))
    d.line((0, 0, 15, 0), light)
    d.line((0, 15, 15, 15), dim(base, 0.7))
    for x, y in ((1, 2), (14, 2), (1, 13), (14, 13)):
        d.point((x, y), dim(base, 0.6))
        d.point((x, y - 1), light)
    return im


def wood(base, light, seed):
    im, _ = canvas(base, 0.05, seed)
    rng = random.Random(seed)
    for y in range(16):
        t = rng.choice((0, 0, 0.15, 0.35))
        for x in range(16):
            if rng.random() < 0.85:
                im.putpixel((x, y), mix(im.getpixel((x, y)), light, t))
    return im


def paper(seed, band=None):
    im, d = canvas(PAPEL, 0.02, seed)
    for y in range(1, 16, 3):
        d.line((0, y, 15, y), dim(PAPEL, 0.84))
    if band:
        for y in range(16):
            for x in range(16):
                if y % 3 != 1:
                    im.putpixel((x, y), mix(im.getpixel((x, y)), band, 0.82))
    return im


def gear(d, cx, cy, r, color, hole, teeth=8, turn=0.0):
    for i in range(teeth):
        a = turn + i * math.tau / teeth
        x, y = cx + math.cos(a) * r, cy + math.sin(a) * r
        d.rectangle((round(x - .5), round(y - .5), round(x + .5), round(y + .5)), color)
    d.ellipse((cx - r + 1, cy - r + 1, cx + r - 1, cy + r - 1), color)
    if hole:
        d.ellipse((cx - 1, cy - 1, cx + 1, cy + 1), hole)


def frame(im, color, light=None):
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, im.height - 1), outline=color)
    if light:
        d.line((0, 0, 15, 0), light)
        d.line((0, 0, 0, im.height - 1), light)
    return im


def textures():
    t = {"latao": metal(LATAO, LATAO_CLARO, 1), "cobre": metal(COBRE, COBRE_CLARO, 2),
         "ferro": metal(FERRO, (122, 130, 138), 3), "laca": wood(LACA, LACA_CLARA, 4),
         "papel": paper(5), "papel_vermelho": paper(6, VERMELHO_CLARO)}
    for name, c in (("papel", VERMELHO), ("papel_vermelho", LATAO_CLARO)):
        im = t[name].copy()
        gear(ImageDraw.Draw(im), 7.5, 7.5, 5, c, t[name].getpixel((8, 8)), 8)
        t[name + "_emblema"] = im
    for name, c in (("ambar", AMBAR), ("ciano", CIANO), ("neon", NEON)):
        im, d = canvas(c, 0.02, 7)
        for y in range(16):
            for x in range(16):
                im.putpixel((x, y), mix(c, (255, 255, 250), 0.75 if y in (7, 8) else 0.4 if y in (6, 9) else 0.1))
        t[name] = im
    for name, c, light in (("tecido_vermelho", VERMELHO, VERMELHO_CLARO), ("tecido_indigo", INDIGO, INDIGO_CLARO)):
        im, _ = canvas(c, 0.05, 8)
        for y in range(16):
            for x in range(16):
                if (x + y) % 4 == 0 and (x - y) % 4 == 0:
                    im.putpixel((x, y), light)
        t[name] = frame(im, dim(c, 0.72))

    # Treliça kumiko: madeira na frente do papel aceso.
    im = paper(9)
    d = ImageDraw.Draw(im)
    for a in range(-16, 32, 8):
        d.line((a, 0, a + 15, 15), LACA_CLARA)
        d.line((a, 15, a + 15, 0), LACA_CLARA)
    d.line((0, 8, 15, 8), LACA_CLARA)
    d.line((8, 0, 8, 15), LACA_CLARA)
    d.rectangle((7, 7, 9, 9), LATAO)
    t["kumiko"] = frame(im, LACA, LATAO)

    im, d = canvas(PALHA, 0.03, 10)
    for y in range(0, 16, 2):
        d.line((0, y, 15, y), PALHA_ESCURA)
    for x in range(0, 16, 4):
        for y in range(16):
            im.putpixel((x, y), dim(im.getpixel((x, y)), 0.93))
    t["tatame_lado"] = im.copy()
    for y in range(16):
        im.putpixel((0, y), INDIGO_CLARO if y % 8 == 3 else INDIGO)
    t["tatame"] = im

    # Monitor: três quadros, com as linhas andando.
    im = Image.new("RGB", (16, 64))
    rng = random.Random(11)
    lines = [[(x, x + rng.randint(1, 3)) for x in range(2, 12, 4)] if rng.random() < .8 else [(2, rng.randint(5, 13))]
             for _ in range(12)]
    for f in range(4):
        d = ImageDraw.Draw(im)
        d.rectangle((0, f * 16, 15, f * 16 + 15), (12, 34, 40))
        for i in range(6):
            for a, b in lines[(i + f) % 12]:
                d.line((a, f * 16 + 2 + i * 2, b, f * 16 + 2 + i * 2), CIANO if i % 3 else AMBAR)
        d.rectangle((0, f * 16, 15, f * 16 + 15), outline=(30, 70, 76))
    t["tela"] = im

    # Relógio: quatro quadros da engrenagem girando.
    im = Image.new("RGB", (16, 64))
    for f in range(4):
        face, d = canvas(PAPEL, 0.02, 12)
        d.rectangle((0, 0, 15, 15), outline=LATAO)
        for i in range(12):
            a = i * math.tau / 12
            d.point((round(7.5 + math.cos(a) * 6), round(7.5 + math.sin(a) * 6)), TINTA)
        gear(d, 7.5, 7.5, 4, LATAO, None, 8, f * math.tau / 32)
        d.line((7, 7, 7, 3), VERMELHO)
        d.line((8, 8, 11, 10), TINTA)
        im.paste(face, (0, f * 16))
    t["relogio"] = im

    im, d = canvas(LACA, 0.05, 13)
    for cx, cy, a, c in ((4, 4, 2.4, VERMELHO), (11, 4, -.6, VERMELHO), (4, 11, -2, TINTA), (11, 11, .5, VERMELHO)):
        d.ellipse((cx - 3, cy - 3, cx + 3, cy + 3), PAPEL, LATAO)
        d.line((cx, cy, round(cx + 2 * math.cos(a)), round(cy + 2 * math.sin(a))), c)
    t["mostradores"] = im

    # Rádio: tela de sintonia, grade e botões.
    im, d = canvas(LACA_CLARA, 0.05, 14)
    d.rectangle((1, 2, 14, 6), AMBAR, LATAO)
    d.line((9, 3, 9, 5), VERMELHO)
    for x in range(2, 14, 2):
        d.point((x, 5), TINTA)
    for x in range(1, 9, 2):
        d.line((x, 8, x, 14), dim(LACA, 0.7))
    for y in (9, 13):
        d.rectangle((11, y - 1, 13, y + 1), LATAO)
        d.point((12, y - 1), LATAO_CLARO)
    t["radio"] = im

    im, d = canvas(LACA, 0.05, 15)
    rng = random.Random(15)
    for y in range(3):
        for x in range(4):
            cx, cy = 2 + x * 4, 3 + y * 5
            if rng.random() < .86:
                c = rng.choice((VERMELHO, INDIGO, LATAO, FOLHA))
                d.rectangle((cx - 1, cy - 1, cx + 1, cy + 1), PAPEL)
                d.point((cx, cy), c)
        d.line((0, 5 + y * 5, 15, 5 + y * 5), LACA_CLARA)
    t["pergaminhos"] = frame(im, LACA_CLARA, LATAO)

    im = wood(LACA_CLARA, (126, 76, 54), 16)
    d = ImageDraw.Draw(im)
    for box in ((1, 1, 14, 4), (1, 6, 7, 9), (8, 6, 14, 9), (1, 11, 14, 14)):
        d.rectangle(box, outline=LACA)
        x, y = (box[0] + box[2]) // 2, (box[1] + box[3] + 1) // 2
        d.rectangle((x - 1, y, x + 1, y), LATAO_CLARO)
    for x, y in ((0, 0), (15, 0), (0, 15), (15, 15), (0, 5), (15, 5), (0, 10), (15, 10)):
        d.point((x, y), LATAO)
    t["tansu"] = im

    im, d = canvas(LACA, 0.05, 17)
    rng = random.Random(17)
    for y in (4, 9, 14):
        for x in range(2, 14, 3):
            c = rng.choice((CIANO, NEON, AMBAR, FOLHA_CLARA, PAPEL))
            d.rectangle((x, y - 2, x + 1, y), c)
            d.point((x, y - 3), LATAO)
        d.line((0, y + 1, 15, y + 1), LATAO)
    t["remedios"] = frame(im, LATAO)

    im, d = canvas(FOLHA, 0.12, 18)
    rng = random.Random(18)
    for _ in range(50):
        d.point((rng.randrange(16), rng.randrange(16)), rng.choice((FOLHA_CLARA, dim(FOLHA, .75))))
    t["folhas"] = im

    # Biombo: ondas, sol e chaminés, em dois blocos de altura.
    im, d = canvas((224, 196, 128), 0.03, 19, 32)
    d.ellipse((3, 4, 10, 11), VERMELHO_CLARO)
    d.rectangle((11, 9, 12, 20), TINTA)
    d.rectangle((13, 12, 14, 20), LACA_CLARA)
    d.line((12, 7, 14, 5), (200, 172, 116))
    for y in range(32):
        for x in range(16):
            for base, c in ((18, INDIGO_CLARO), (22, INDIGO), (27, dim(INDIGO, .7))):
                top = base + 2 * math.sin((x + base) * math.tau / 16)
                if y >= top:
                    im.putpixel((x, y), PAPEL if y - top < 1 else c)
    split(t, "biombo", frame(im, LACA, LATAO))

    im, d = canvas(PAPEL, 0.02, 20, 32)
    for x in range(16):
        for top, c in ((14 + abs(x - 6) * 1.3, 0.45), (20 + abs(x - 12) * 1.1, 0.8)):
            for y in range(32):
                if top <= y < 27 and (c > .5 or y < 24):
                    im.putpixel((x, y), mix(PAPEL, TINTA, c * (1 - (y - top) / 16)))
    d.ellipse((10, 5, 13, 8), VERMELHO_CLARO)
    split(t, "kakemono_montanha", scroll(im))
    im, d = canvas(PAPEL, 0.02, 21, 32)
    gear(d, 7.5, 11, 5, TINTA, PAPEL, 8)
    gear(d, 5.5, 20, 3, VERMELHO, PAPEL, 6)
    d.line((11, 18, 11, 26), TINTA)
    d.point((11, 28), VERMELHO)
    split(t, "kakemono_engrenagem", scroll(im))

    im, d = canvas((232, 224, 204), 0.03, 22)
    d.ellipse((2, 2, 8, 8), VERMELHO_CLARO)
    d.line((1, 12, 5, 8, 9, 12, 12, 9, 15, 12), INDIGO, 2)
    d.rectangle((1, 13, 14, 14), FOLHA_CLARA)
    t["pintura"] = frame(im, LACA_CLARA)

    for name, c in (("noren_indigo", INDIGO), ("noren_vermelho", VERMELHO)):
        im, d = canvas(c, 0.05, 23)
        gear(d, 7.5, 7.5, 4, PAPEL, c, 8)
        d.line((0, 13, 15, 13), mix(c, PAPEL, .5))
        t[name] = im
    im, d = canvas(PAPEL, 0.02, 24)
    for y in range(2, 15, 2):
        d.line((2, y, 13 - y % 3, y), mix(PAPEL, TINTA, .55))
    t["escrito"] = im
    t["cedro"] = wood((159, 77, 52), (196, 106, 72), 310)
    t["marfim"] = canvas((214, 231, 248), 0.028, 311)[0]
    # Vidro contínuo com reflexos esparsos, sem grade em cada bloco.
    glass = Image.new("RGBA", (16, 16))
    ImageDraw.Draw(glass).line((1, 5, 4, 2), fill=(213, 232, 246, 55))
    t["vidro_panoramico"] = glass
    escola.textures(t)
    salas.textures(t)
    moveis.textures(t)
    return t


def scroll(im):
    d = ImageDraw.Draw(im)
    d.rectangle((0, 0, 15, 3), INDIGO)
    d.rectangle((0, 28, 15, 31), INDIGO)
    d.line((0, 3, 15, 3), LATAO)
    d.line((0, 28, 15, 28), LATAO)
    d.line((0, 0, 0, 31), INDIGO)
    d.line((15, 0, 15, 31), INDIGO)
    return im


def split(t, name, im):
    t[name + "_alto"], t[name + "_baixo"] = im.crop((0, 0, 16, 16)), im.crop((0, 16, 16, 32))


# ---------------------------------------------------------------- modelos

def box(x0, y0, z0, x1, y1, z1, tex, glow=0, rot=None, **faces):
    """Caixa de um material. faces troca a textura de uma face, usando a imagem inteira nela."""
    e = {"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": {}}
    for side in ("north", "south", "east", "west", "up", "down"):
        name = faces.get(side)
        e["faces"][side] = {"texture": "#" + (name or tex)}
        w, h = {"n": (x1 - x0, y1 - y0), "s": (x1 - x0, y1 - y0), "e": (z1 - z0, y1 - y0),
                "w": (z1 - z0, y1 - y0)}.get(side[0], (x1 - x0, z1 - z0))
        # Sem uv o jogo usa a posição, que sai da imagem quando a peça passa do bloco.
        e["faces"][side]["uv"] = [0, 0, 16, 16] if name else [0, 0, min(16, w), min(16, h)]
        if not name and tex in FULL:
            e["faces"][side]["uv"] = [0, 0, 16, 16]
    if glow:
        e["light_emission"] = glow
        e["shade"] = False
    if rot:
        e["rotation"] = {"origin": rot[2], "axis": rot[0], "angle": rot[1]}
    return e


FULL = {"ambar", "ciano", "neon", "papel", "papel_vermelho"}


def chochin(kind, hang):
    """Lanterna redonda em camadas, com aros de latão e uma engrenagem pintada."""
    y, paper_tex, sign = 1 if hang else 0, kind, kind + "_emblema"
    parts = [box(5, y, 5, 11, y + 1, 11, "latao"), box(4, y + 1, 4, 12, y + 2, 12, paper_tex, 15)]
    parts += [box(2, y + 3, 4, 14, y + 9, 12, paper_tex, 15, east=sign, west=sign),
              box(4, y + 3, 2, 12, y + 9, 14, paper_tex, 15, north=sign, south=sign),
              box(3, y + 2, 3, 13, y + 10, 13, paper_tex, 15), box(4, y + 10, 4, 12, y + 11, 12, paper_tex, 15),
              box(5, y + 11, 5, 11, y + 12, 11, "latao")]
    return parts + ([box(7, 13, 7, 9, 16, 9, "ferro")] if hang else [box(7, 12, 7, 9, 13, 9, "ferro")])


def tubes(y0, y1, points, r=1):
    return [box(x - r, y0, z - r, x + r, y1, z + r, "ambar", 15) for x, z in points]


def legs(x0, z0, x1, z1, h, w=2, tex="laca"):
    return [box(x, 0, z, x + w, h, z + w, tex) for x in (x0, x1 - w) for z in (z0, z1 - w)]


def seat(cloth):
    return [box(1, 0, 1, 15, 3, 15, cloth, up=cloth), box(7, 3, 7, 9, 3.5, 9, "latao")]


def neon(tex):
    return [box(0, 7, 13.5, 16, 9, 15.5, tex, 15), box(1, 6, 13, 3, 10, 16, "latao"), box(13, 6, 13, 15, 10, 16, "latao")]


def wall_scroll(name):
    return {"lower": [box(1, 2, 15, 15, 16, 15.5, "laca", north=name + "_baixo"), box(0, 1, 14, 16, 3, 16, "latao")],
            "upper": [box(1, 0, 15, 15, 14, 15.5, "laca", north=name + "_alto"), box(0, 13, 14, 16, 15, 16, "latao")]}


def noren(name):
    return [box(0, 14, 7, 16, 16, 9, "laca"), box(0.3, 1, 7.6, 7.7, 14, 8.4, name, north=name + "_e", south=name + "_d"),
            box(8.3, 1, 7.6, 15.7, 14, 8.4, name, north=name + "_d", south=name + "_e")]


def screen(side, angle):
    """Folha do biombo, inclinada. Passa um pouco do bloco para encontrar a folha vizinha, inclinada ao contrário."""
    rot = ("y", angle, [8, 8, 8])
    return [box(-.6, 0, 7.5, 16.6, 16, 8.5, "laca", rot=rot, north="biombo_" + side, south="biombo_" + side)] + [
        box(x, 0, 7.2, x + .8, 16, 8.8, "latao", rot=rot) for x in (-.6, 15.8)]


def gabinete(m):
    # Frente em três módulos retos. As pontas recuam em quatro segmentos.
    for name, side in (("mesa_selo", 0), ("mesa_cedro", 0), ("mesa_curva_e", -1), ("mesa_curva_d", 1)):
        pieces = []
        for i, offset in enumerate([1, 2, 4, 8] if side else [0]):
            x = (3 - i if side > 0 else i) * 4 if side else 0
            end = x + (4 if side else 16)
            pieces.extend([box(x, 0, offset + 2, end, 1, 15, "laca"),
                           box(x, 1, offset + 1, end, 14, 15, "cedro"),
                           box(x, 14, offset, end, 14.5, 16, "latao"),
                           box(x, 14.5, offset, end, 16, 16, "laca")])
        if name == "mesa_selo":
            # A metade inferior do atlas da mansão é o letreiro panorâmico.
            plate = box(-6, 2, 0, 22, 13, 1, "latao", glow=7, north="insignia")
            plate["faces"]["north"]["uv"] = [0, 8, 16, 16]
            pieces.append(plate)
        m[name] = pieces

    m["cadeira_marfim"] = {
        "lower": legs(1, 1, 15, 15, 6) + [
            box(0, 6, 0, 16, 8, 16, "cedro"), box(1, 8, 0, 15, 10, 13, "marfim"),
            box(1, 8, 13, 15, 16, 16, "marfim")] + [
            box(x, 8, 2, x+2, 13, 13, "marfim") for x in (0, 14)],
        "upper": [box(-1, 0, 12, 17, 9, 16, "marfim"), box(0, 9, 12, 16, 11, 16, "marfim"),
                  box(2, 11, 12, 14, 12, 16, "marfim")]}
    # Alternar capa, folhas e cordão deixa visível a espessura das pastas.
    glass = box(0, 0, 0, 16, 16, 16, "vidro_panoramico")
    for side, face in glass["faces"].items():
        face["cullface"] = side
    m["vidro_panoramico"] = [glass]
    m["pastas"] = [box(1, 0, 3, 15, 1, 13, "laca"), box(1, 1, 3, 15, 2.5, 13, "papel"),
                   box(2, 2.5, 2, 15, 3, 12, "tecido_indigo"), box(2, 3, 2, 15, 4, 12, "papel"),
                   box(2, 4, 2, 15, 4.5, 12, "cedro")]
    m["classificadores"] = []
    for i, tex in enumerate(["laca", "tecido_indigo", "cedro", "laca"]):
        x = 1 + i * 3.5
        h = 7 + i % 2
        m["classificadores"].extend([box(x, 0, 5, x+3, h, 13, tex),
                                     box(x+.5, 3, 4.75, x+2.5, 6, 5, "papel"),
                                     box(x+1, 1, 4.75, x+2, 2, 5, "latao")])
    folders = []
    for i, tex in enumerate(["tecido_indigo", "cedro", "laca", "tecido_vermelho", "tecido_indigo"]):
        x, y, z = 1 + i % 2, i * 2, 2 + (i * 2) % 3
        folders.extend([box(x, y, z, x+13, y+.5, z+10, tex),
                        box(x+.5, y+.5, z+.5, x+12.5, y+2, z+9.5, "papel")])
    m["processos"] = folders + [box(2, 10, 4, 15, 10.5, 14, "tecido_indigo"),
                                box(7, 0, 1.75, 8, 10.75, 14.25, "marfim")]
    m["carimbo"] = [box(1, 0, 3, 9, .5, 14, "papel", up="escrito"),
                    box(3, .5, 4, 6, .75, 7, "tecido_vermelho"),
                    box(10, 0, 3, 15, 1, 8, "laca"), box(11, 1, 4, 14, 1.5, 7, "tecido_vermelho"),
                    box(10, 0, 10, 14, 1, 14, "latao"), box(11, 1, 11, 13, 4, 13, "cedro"),
                    box(10.5, 4, 10.5, 13.5, 5, 13.5, "laca")]


def models():
    m = {}
    for color, tex in (("chochin", "papel"), ("chochin_vermelho", "papel_vermelho")):
        m[color] = {"pendurado": chochin(tex, True), "de_pe": chochin(tex, False)}
    m["andon_valvula"] = [box(3, 0, 3, 13, 2, 13, "latao")] + legs(3, 3, 13, 13, 14, 1.5) + [
        box(4, 3, 4, 12, 13, 12, "papel", 15, north="kumiko", south="kumiko", east="kumiko", west="kumiko"),
        box(3, 13, 3, 13, 14.5, 13, "laca"), box(6, 14.5, 6, 10, 15.5, 10, "latao")]
    m["painel_kumiko"] = [box(0, 13, 0, 16, 16, 16, "laca", 15, down="kumiko")]
    m["arandela_valvula"] = [box(5, 3, 14, 11, 13, 16, "latao"), box(6, 4, 10, 10, 5.5, 14, "cobre"),
                             box(6, 5.5, 9, 10, 12, 13, "ambar", 15), box(5.5, 12, 8.5, 10.5, 13.5, 13.5, "cobre")]
    ring = []
    for i, (axis, angle) in enumerate(((None, 0), ("y", 45))):
        rot = (axis, angle, [8, 8, 8]) if axis else None
        for a in ((-7, 6, 2, -4, 9, 14), (20, 6, 2, 23, 9, 14), (2, 6, -7, 14, 9, -4), (2, 6, 20, 14, 9, 23)):
            ring.append(box(*a, "latao", rot=rot))
        for a in ((-9, 6.5, 6, -7, 8.5, 10), (23, 6.5, 6, 25, 8.5, 10), (6, 6.5, -9, 10, 8.5, -7), (6, 6.5, 23, 10, 8.5, 25)):
            ring.append(box(*a, "cobre", rot=rot))
    m["lustre_engrenagem"] = ring + [box(-4, 7, 7, 20, 8.5, 9, "laca"), box(7, 7, -4, 9, 8.5, 20, "laca"),
        box(5, 5, 5, 11, 11, 11, "cobre"), box(7, 11, 7, 9, 16, 9, "ferro"), box(6, 1, 6, 10, 5, 10, "ambar", 15)
        ] + tubes(9, 14, ((-5.5, 8), (21.5, 8), (8, -5.5), (8, 21.5)), 1.5) + [
        box(x - 2, 14, z - 2, x + 2, 15, z + 2, "latao") for x, z in ((-5.5, 8), (21.5, 8), (8, -5.5), (8, 21.5))]
    for color, tex in (("ciano", "ciano"), ("vermelho", "neon"), ("ambar", "ambar")):
        m["neon_" + color] = neon(tex)
    m["radio_valvulas"] = [box(1, 1, 4, 15, 11, 13, "laca", north="radio"), box(2, 0, 5, 14, 1, 12, "latao"),
                           box(3, 11, 7, 5, 14, 9, "ambar", 12), box(7, 11, 7, 9, 14, 9, "ambar", 12),
                           box(12, 11, 9, 13, 16, 10, "latao")]
    m["terminal"] = [box(2, 0, 3, 14, 2, 14, "latao"), box(1, 2, 5, 15, 14, 15, "laca"),
                     box(2, 3, 4, 14, 13, 5, "latao"), box(3, 4, 3.8, 13, 12, 4, "tela", 13, north="tela"),
                     box(3, 14, 8, 6, 15.5, 12, "cobre"), box(3, 0, 0, 13, 1, 3, "ferro", up="escrito")]
    m["relogio_engrenagem"] = [box(1, 1, 14, 15, 15, 16, "latao", north="relogio"), box(0, 5, 14.5, 16, 11, 16, "cobre"),
                               box(5, 0, 14.5, 11, 16, 16, "cobre"), box(7, -4, 14.8, 9, 0, 15.6, "latao")]
    m["painel_manometros"] = [box(1, 2, 14, 15, 14, 16, "laca", north="mostradores"), box(3, 14, 14, 5, 16, 16, "cobre"),
                              box(11, 0, 14, 13, 2, 16, "cobre"), box(7, 0, 13.5, 9, 2, 16, "latao")]
    m["chabudai"] = legs(1, 1, 15, 15, 7) + [box(0, 7, 0, 16, 9, 16, "laca")] + [
        box(*a, "latao") for a in ((1.5, 9, 1.5, 14.5, 9.2, 2.5), (1.5, 9, 13.5, 14.5, 9.2, 14.5),
                                   (1.5, 9, 2.5, 2.5, 9.2, 13.5), (13.5, 9, 2.5, 14.5, 9.2, 13.5))]
    m["zabuton_vermelho"], m["zabuton_indigo"] = seat("tecido_vermelho"), seat("tecido_indigo")
    m["escrivaninha"] = [box(0, 13, 0, 16, 16, 16, "laca"), box(0, 0, 2, 16, 13, 4, "laca"),
                         box(0, 12, 1, 16, 13, 2, "latao"), box(0, 0, 1, 16, 2, 2, "latao"),
                         box(5, 4, 1.5, 11, 10, 2, "laca", north="mostradores"),
                         box(0, 0, 4, 2, 13, 15, "laca"), box(14, 0, 4, 16, 13, 15, "laca")]
    m["cadeira"] = legs(2, 2, 14, 14, 7) + [box(2, 7, 2, 14, 9, 14, "tecido_vermelho"), box(2, 9, 12, 4, 20, 14, "laca"),
                                           box(12, 9, 12, 14, 20, 14, "laca"), box(4, 12, 12.5, 12, 19, 13.5, "tecido_vermelho"),
                                           box(2, 20, 12, 14, 21, 14, "latao")]
    m["poltrona"] = [box(0, 0, 1, 16, 3, 16, "laca"), box(0, 3, 0, 16, 8, 12, "tecido_vermelho", up="tecido_vermelho"),
                     box(0, 3, 12, 16, 17, 16, "tecido_vermelho", north="tecido_vermelho"), box(0, 17, 12, 16, 18, 16, "latao")]
    m["bonsai"] = [box(3, 0, 4, 13, 4, 12, "cobre"), box(4, 4, 5, 12, 4.5, 11, "folhas"), box(7, 4, 7, 9, 9, 9, "laca"),
                   box(8, 8, 7.5, 12, 9.5, 9, "laca"), box(3, 9, 4, 10, 12, 11, "folhas"), box(5, 12, 5, 9, 14, 10, "folhas"),
                   box(9, 9.5, 5, 14, 12, 11, "folhas")]
    m["jogo_de_cha"] = [box(1, 0, 3, 15, 1, 13, "laca"), box(5, 1, 5, 10, 5, 10, "ferro"), box(6.5, 5, 6.5, 8.5, 6, 8.5, "latao"),
                        box(10, 3, 7, 12, 4, 8, "ferro"), box(12, 1, 4, 14, 3, 6, "cobre"), box(12, 1, 9, 14, 3, 11, "cobre"),
                        box(2, 1, 6, 4, 3, 8, "cobre")]
    m["material_escolar"] = [box(2, 0, 3, 9, 0.5, 12, "papel", up="escrito"), box(10, 0, 8, 15, 1.5, 14, "tecido_vermelho"),
                             box(10.5, 1.5, 8.5, 14.5, 3, 13.5, "tecido_indigo"), box(11, 0, 3, 13, 2, 5, "ferro"),
                             box(11.7, 2, 3.7, 12.3, 6, 4.3, "latao")]
    m["estante_pergaminhos"] = [box(0, 0, 0, 16, 16, 16, "laca", north="pergaminhos", south="pergaminhos")]
    m["tansu"] = [box(0, 0, 0, 16, 16, 16, "laca", north="tansu")]
    m["armario_remedios"] = [box(0, 0, 0, 16, 16, 16, "laca", north="remedios")]
    m["tatame"] = [box(0, 0, 0, 16, 16, 16, "tatame_lado", up="tatame", down="tatame_lado")]
    m["suporte_de_armas"] = [box(1, 2, 14, 3, 15, 16, "laca"), box(13, 2, 14, 15, 15, 16, "laca")] + [
        p for y, t in ((4, "tecido_vermelho"), (8, "tecido_indigo"), (12, "laca")) for p in (
            box(0, y, 12.5, 11, y + 1, 13.5, t), box(11, y - .5, 12, 11.7, y + 1.5, 14, "latao"),
            box(11.7, y, 12.5, 16, y + 1, 13.5, "ferro"))]
    m["noren_indigo"], m["noren_vermelho"] = noren("noren_indigo"), noren("noren_vermelho")
    m["biombo"] = {half + fold: screen(side, angle) for half, side in (("lower", "baixo"), ("upper", "alto"))
                   for fold, angle in (("", 22.5), ("_dobra", -22.5))}
    m["kakemono_montanha"], m["kakemono_engrenagem"] = wall_scroll("kakemono_montanha"), wall_scroll("kakemono_engrenagem")
    m["boneco_de_treino"] = {
        "lower": [box(4, 0, 4, 12, 2, 12, "ferro"), box(6.5, 2, 6.5, 9.5, 8, 9.5, "laca"), box(4, 8, 5, 12, 16, 11, "tatame_lado")],
        "upper": [box(4, 0, 5, 12, 5, 11, "tatame_lado"), box(-1, 1, 7, 17, 3, 9, "laca"), box(3.8, 3, 4.8, 12.2, 4.2, 11.2, "tecido_vermelho"),
                  box(5, 6, 5, 11, 12, 11, "tatame_lado"), box(4.8, 9.5, 4.8, 11.2, 11, 11.2, "tecido_indigo"),
                  box(6.5, 5, 6.5, 9.5, 6, 9.5, "laca")]}
    m["cavalete"] = {
        "lower": [box(2, 0, 6, 3.5, 16, 7.5, "laca"), box(12.5, 0, 6, 14, 16, 7.5, "laca"), box(7, 0, 11, 9, 16, 12.5, "laca"),
                  box(1, 10, 4, 15, 11.5, 8, "latao"), box(1, 11.5, 5, 15, 16, 6, "papel_tela", north="pintura_baixo")],
        "upper": [box(1, 0, 5, 15, 9, 6, "papel_tela", north="pintura_alto"), box(7, 0, 7, 9, 12, 8.5, "laca")]}
    gabinete(m)
    escola.models(m, box)
    salas.models(m, box)
    moveis.models(m, box)
    return m


ALIAS = {"noren_indigo_e": "noren_indigo", "noren_indigo_d": "noren_indigo", "noren_vermelho_e": "noren_vermelho",
         "noren_vermelho_d": "noren_vermelho", "papel_tela": "papel", "pintura_alto": "pintura", "pintura_baixo": "pintura"}
UV = {"_e": [8, 0, 16, 16], "_d": [0, 0, 8, 16], "pintura_alto": [0, 0, 16, 11], "pintura_baixo": [0, 11, 16, 16]}
TALL = {"soro", "cortina_leito", "cavalete_pinheiro", "cavalete_estudo", "cavalete_branco",
            "cadeira_marfim", "biombo", "kakemono_montanha", "kakemono_engrenagem", "boneco_de_treino", "cavalete"}
HANG = {"chochin", "chochin_vermelho"}
# Sem frente: o mesmo desenho dos quatro lados.
ROUND = {"janela_escola",
            "vidro_panoramico", "painel_kumiko", "lustre_engrenagem"}


# Peças que ficam em pé (StandingBlock, TallStandingBlock e ChochinBlock), e quanto descem em cada apoio (Support.java).
STANDING = {"bancada_escolar", "banco_escolar", "caderno", "prova", "giz", "avisos", "diploma", "turmas", "escaninho",
            "mostruario", "bolsa", "esteiras", "protetores", "pigmentos", "bandeja", "soro", "cortina_leito",
            "cavalete_pinheiro", "cavalete_estudo", "cavalete_branco", "varal", "mapa_aula", "forro_escola", "andar_1", "andar_2", "andar_3",
            "missao_d", "missao_c", "missao_b", "missao_a", "missao_s", "formacao_0", "formacao_1", "formacao_2",
            "nicho_rolos", "cofre_selado", "rolo_aberto", "monitor_pulso", "chaleira", "tinteiro", "campo_tatico",
            "telefone", "datilografa", "ventilador", "arquivo_missoes", "central_pressao", "vaso_ameixeira", "shogi",
            "pastas", "classificadores", "mesa_selo", "mesa_cedro", "mesa_curva_e", "mesa_curva_d", "cadeira_marfim", "processos", "carimbo",
            "chochin", "chochin_vermelho", "andon_valvula", "radio_valvulas", "terminal", "bonsai", "jogo_de_cha",
            "material_escolar", "zabuton_vermelho", "zabuton_indigo", "escrivaninha", "cadeira", "poltrona",
            "estante_pergaminhos", "tansu", "armario_remedios", "biombo", "boneco_de_treino", "cavalete"}
DROPS = {"cheio": 0, "mesa": -7, "laje": -8}
INSET = 0.1


def corners(e):
    """Caixa no plano xz já girada em torno de y, como quatro pontos."""
    (x0, _, z0), (x1, _, z1) = e["from"], e["to"]
    points = [(x0, z0), (x1, z0), (x1, z1), (x0, z1)]
    if "rotation" not in e:
        return points
    a, (ox, _, oz) = math.radians(e["rotation"]["angle"]), e["rotation"]["origin"]
    return [(ox + (x - ox) * math.cos(a) + (z - oz) * math.sin(a), oz - (x - ox) * math.sin(a) + (z - oz) * math.cos(a))
            for x, z in points]


def overlap(p, q):
    """Se dois retângulos do plano xz se cruzam com folga."""
    for poly in (p, q):
        for i in range(4):
            (x0, z0), (x1, z1) = poly[i], poly[(i + 1) % 4]
            nx, nz = z0 - z1, x1 - x0
            a, b = [nx * x + nz * z for x, z in p], [nx * x + nz * z for x, z in q]
            if max(a) <= min(b) + 1e-3 or max(b) <= min(a) + 1e-3:
                return False
    return True


def clash(a, b):
    """Lado em que duas peças têm a face no mesmo plano, uma por cima da outra: na tela, elas piscam."""
    turned_alike = a.get("rotation") == b.get("rotation")
    for axis in range(3):
        if axis != 1 and not turned_alike:
            continue
        for end in ("from", "to"):
            if abs(a[end][axis] - b[end][axis]) > INSET / 2 or (axis, end, a[end][axis]) == (1, "from", 0):
                continue  # A face apoiada no chão nunca aparece.
            if turned_alike:
                hit = all(min(a["to"][i], b["to"][i]) - max(a["from"][i], b["from"][i]) > 1e-3 for i in range(3) if i != axis)
            else:
                hit = overlap(corners(a), corners(b))
            if hit:
                return axis, end
    return None


def separate(elements):
    """Recua um pouco a face menor de cada par que divide o mesmo plano."""
    def area(e, axis):
        return math.prod(e["to"][i] - e["from"][i] for i in range(3) if i != axis)

    for _ in range(300):
        pair = next(((a, b, c) for i, a in enumerate(elements) for b in elements[:i] if (c := clash(a, b))), None)
        if not pair:
            return elements
        a, b, (axis, end) = pair
        thin = a if area(a, axis) <= area(b, axis) else b
        thin[end][axis] = round(thin[end][axis] + (INSET if end == "from" else -INSET), 3)
    raise ValueError("faces sobrepostas demais")


def lowered(elements, drop):
    elements = json.loads(json.dumps(elements))
    for e in elements:
        for end in ("from", "to"):
            e[end][1] += drop
    return elements


def model(elements):
    elements = separate(elements)
    used = set()
    for e in elements:
        for face in e["faces"].values():
            key = face["texture"][1:]
            for end, uv in UV.items():
                if key.endswith(end) and key in ALIAS:
                    face["uv"] = uv
            key = ALIAS.get(key, key)
            face["texture"] = "#" + key
            used.add(key)
    first = elements[0]["faces"]["up"]["texture"][1:]
    # Em peça acesa, a sombra de canto do jogo vira mancha na própria luz.
    lamp = {"ambientocclusion": False} if any("light_emission" in e for e in elements) else {}
    return {"parent": "minecraft:block/block", **lamp,
            "textures": {"particle": MOD + "block/" + first, **{k: MOD + "block/" + k for k in sorted(used)}},
            "elements": elements}


def standing(name, elements):
    """Grava o modelo de uma peça em cada apoio e devolve o fim do nome de cada um."""
    ends = {}
    for support, drop in DROPS.items():
        ends[support] = f"_{support}" if drop else ""
        write(ASSETS / f"models/block/{name}{ends[support]}.json", model(lowered(elements, drop)))
    return ends


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


ROTATION = {"north": 0, "east": 90, "south": 180, "west": 270}


def turned(name, facing):
    return {"model": f"{MOD}block/{name}", **({"y": ROTATION[facing]} if ROTATION[facing] else {})}


def pipes():
    """Tubo de cobre: um miolo e um braço para cada lado ligado."""
    core = [box(5, 5, 5, 11, 11, 11, "latao")]
    arm = [box(6, 6, 0, 10, 10, 5, "cobre"), box(5.5, 5.5, 0, 10.5, 10.5, 1, "latao")]
    write(ASSETS / "models/block/tubo_de_cobre.json", model(core))
    write(ASSETS / "models/block/tubo_de_cobre_braco.json", model(arm))
    whole = core + [box(6, 6, 0, 10, 10, 5, "cobre"), box(6, 6, 11, 10, 10, 16, "cobre")]
    write(ASSETS / "models/item/tubo_de_cobre.json", model(whole))
    parts = [{"apply": {"model": MOD + "block/tubo_de_cobre"}}]
    for side, turn in {**{k: {"y": v} for k, v in ROTATION.items()}, "up": {"x": 270}, "down": {"x": 90}}.items():
        parts.append({"when": {side: "true"}, "apply": {"model": MOD + "block/tubo_de_cobre_braco", **{k: v for k, v in turn.items() if v}}})
    write(ASSETS / "blockstates/tubo_de_cobre.json", {"multipart": parts})


def tables():
    """Mesa baixa que emenda nas vizinhas: tampo, um filete por lado livre e um canto conforme os dois lados dele."""
    pieces = {"tampo": [box(0, 7, 0, 16, 9, 16, "laca")], "lado": [box(2.5, 9, 1.5, 13.5, 9.2, 2.5, "latao")],
              "ponta": [box(1, 0, 1, 3, 7, 3, "laca"), box(1.5, 9, 1.5, 2.5, 9.2, 2.5, "latao")],
              "segue": [box(0, 9, 1.5, 2.5, 9.2, 2.5, "latao")], "desce": [box(1.5, 9, 0, 2.5, 9.2, 2.5, "latao")]}
    for name, parts in pieces.items():
        write(ASSETS / f"models/block/chabudai_{name}.json", model(parts))
    rules = [{"apply": {"model": MOD + "block/chabudai_tampo"}}]
    sides = list(ROTATION)
    for i, side in enumerate(sides):
        left = sides[i - 1]
        for name, when in (("lado", {side: "false"}), ("ponta", {side: "false", left: "false"}),
                           ("segue", {side: "false", left: "true"}), ("desce", {side: "true", left: "false"})):
            rules.append({"when": when, "apply": turned("chabudai_" + name, side)})
    write(ASSETS / "blockstates/chabudai.json", {"multipart": rules})


# id: nome, nome em inglês, receita (linhas, ingredientes, quantidade)
B, C, G, P, R, S, W = ("minecraft:gold_nugget", "minecraft:copper_ingot", "minecraft:glowstone_dust", "minecraft:paper",
                       "minecraft:redstone", "minecraft:stick", "#minecraft:planks")
RED, BLUE = "minecraft:red_wool", "minecraft:blue_wool"
BLOCKS = {
    "bancada_escolar": ("Bancada escolar", "School Desk", (" X ", "SWS"), dict(X="minecraft:birch_planks", S=S, W=W), 4),
    "banco_escolar": ("Banco escolar", "School Bench", (" X ", "SWS"), dict(X="minecraft:birch_slab", S=S, W=W), 4),
    "caderno": ("Caderno e lápis", "Notebook and Pencil", (" X ", "SWS"), dict(X="minecraft:feather", S=S, W=W), 1),
    "prova": ("Prova escrita", "Written Test", (" X ", "SWS"), dict(X="minecraft:ink_sac", S=S, W=W), 1),
    "giz": ("Giz e apagador", "Chalk and Eraser", (" X ", "SWS"), dict(X="minecraft:calcite", S=S, W=W), 1),
    "avisos": ("Mural de avisos", "Notice Board", (" X ", "SWS"), dict(X="minecraft:paper", S=S, W=W), 1),
    "diploma": ("Diploma emoldurado", "Framed Diploma", (" X ", "SWS"), dict(X="minecraft:gold_nugget", S=S, W=W), 1),
    "turmas": ("Horário das turmas", "Class Schedule", (" X ", "SWS"), dict(X="minecraft:clock", S=S, W=W), 1),
    "escaninho": ("Escaninho escolar", "School Cubby", (" X ", "SWS"), dict(X="minecraft:barrel", S=S, W=W), 1),
    "mostruario": ("Painel de kunais e shurikens", "Training Tools Display", (" X ", "SWS"), dict(X="minecraft:iron_nugget", S=S, W=W), 1),
    "bolsa": ("Bolsa e carretel", "Pouch and Spool", (" X ", "SWS"), dict(X="minecraft:string", S=S, W=W), 1),
    "esteiras": ("Esteiras e cordas", "Rolled Mats and Rope", (" X ", "SWS"), dict(X="minecraft:bamboo", S=S, W=W), 1),
    "protetores": ("Protetores de treino", "Sparring Pads", (" X ", "SWS"), dict(X="minecraft:leather", S=S, W=W), 1),
    "pigmentos": ("Paleta e pigmentos", "Palette and Pigments", (" X ", "SWS"), dict(X="minecraft:blue_dye", S=S, W=W), 1),
    "bandeja": ("Bandeja de curativos", "Dressing Tray", (" X ", "SWS"), dict(X="minecraft:glass_bottle", S=S, W=W), 1),
    "soro": ("Suporte de soro", "IV Stand", (" X ", "SWS"), dict(X="minecraft:iron_bars", S=S, W=W), 1),
    "cortina_leito": ("Cortina hospitalar", "Bed Curtain", (" X ", "SWS"), dict(X="minecraft:cyan_wool", S=S, W=W), 1),
    "cavalete_pinheiro": ("Cavalete com pinheiro", "Pine Easel", (" X ", "SWS"), dict(X="minecraft:spruce_sapling", S=S, W=W), 1),
    "cavalete_estudo": ("Cavalete com esboço", "Sketch Easel", (" X ", "SWS"), dict(X="minecraft:charcoal", S=S, W=W), 1),
    "cavalete_branco": ("Cavalete com tela branca", "Blank Easel", (" X ", "SWS"), dict(X="minecraft:white_wool", S=S, W=W), 1),
    "varal": ("Varal de desenhos", "Drawing Rack", (" X ", "SWS"), dict(X="minecraft:painting", S=S, W=W), 1),
    "mapa_aula": ("Mapa de exercícios", "Exercise Map", (" X ", "SWS"), dict(X="minecraft:compass", S=S, W=W), 1),
    "janela_escola": ("Janela quadriculada", "Lattice Window", (" X ", "SWS"), dict(X="minecraft:glass", S=S, W=W), 4),
    "forro_escola": ("Forro de madeira clara", "Light Wood Ceiling", (" X ", "SWS"), dict(X="minecraft:oak_slab", S=S, W=W), 4),
    "andar_1": ("Indicador do térreo", "Ground Floor Marker", (" X ", "SWS"), dict(X="minecraft:red_dye", S=S, W=W), 1),
    "andar_2": ("Indicador do segundo piso", "Second Floor Marker", (" X ", "SWS"), dict(X="minecraft:green_dye", S=S, W=W), 1),
    "andar_3": ("Indicador do terceiro piso", "Third Floor Marker", (" X ", "SWS"), dict(X="minecraft:yellow_dye", S=S, W=W), 1),
    **{"missao_"+k: ("Missões de rank "+k.upper(), "Rank "+k.upper()+" Missions",
        ("WDW", "WPW"), dict(W=W, D="minecraft:"+dye+"_dye", P=P), 1)
       for k, (_, _, dye) in salas.RANKS.items()},
    **{"formacao_"+str(i): ("Formação tática "+str(i+1), "Tactical Formation "+str(i+1),
        ("P"*(i+1)+" "*(2-i), "WWW", " G "), dict(P=P, W=W, G="minecraft:green_dye"), 1)
       for i in range(3)},
    "nicho_rolos": ("Nicho de pergaminhos", "Scroll Pigeonholes", ("WBW","PPP","WWW"), dict(W=W,B=B,P=P), 2),
    "cofre_selado": ("Cofre selado", "Sealed Safe", ("III","IBI","IPI"), dict(I="minecraft:iron_ingot",B=B,P=P), 1),
    "rolo_aberto": ("Pergaminho aberto", "Open Scroll", ("SPS"," R "), dict(S=S,P=P,R=R), 1),
    "monitor_pulso": ("Monitor de pulso", "Pulse Monitor", ("IGI","CRC"), dict(I="minecraft:iron_ingot",G=G,C=C,R=R), 1),
    "chaleira": ("Chaleira de ferro", "Iron Kettle", (" C ","III"," G "), dict(C=C,I="minecraft:iron_ingot",G=G), 1),
    "tinteiro": ("Estojo de caligrafia", "Calligraphy Set", ("IS","WW"), dict(I="minecraft:ink_sac",S=S,W=W), 1),
    "campo_tatico": ("Maquete tática", "Tactical Model", ("R B","WPW"), dict(R=RED,B=BLUE,W=W,P=P), 1),
    "telefone": ("Telefone de disco", "Rotary Phone", ("III", "CRC"), dict(I="minecraft:iron_ingot", C=C, R=R), 1),
    "datilografa": ("Máquina de escrever", "Typewriter", (" P ", "III", "WWW"), dict(P=P, I="minecraft:iron_ingot", W=W), 1),
    "ventilador": ("Ventilador de mesa", "Desk Fan", ("ICI", " R ", " W "), dict(I="minecraft:iron_ingot", C=C, R=R, W=W), 1),
    "arquivo_missoes": ("Fichário de missões", "Mission Cabinet", ("WPW", "WBW", "WPW"), dict(W=W, B=B, P=P), 1),
    "central_pressao": ("Central de pressão", "Pressure Console", (" B ", "CRC", "WWW"), dict(B=B, C=C, R=R, W=W), 1),
    "vaso_ameixeira": ("Vaso de ameixeira", "Plum Blossom Vase", (" F ", " B ", " P "), dict(F="minecraft:pink_petals",B=B,P="minecraft:flower_pot"),1),
    "shogi": ("Tabuleiro de shogi", "Shogi Board", ("PPP", "WWW"), dict(P=P, W=W), 1),
    "pastas": ("Pastas de relatórios", "Report Folders", ("PKP",), dict(P=P, K="minecraft:book"), 1),
    "classificadores": ("Classificadores", "Office Binders", ("KKK", "WWW"), dict(K="minecraft:book", W=W), 1),
    "vidro_panoramico": ("Vidro panorâmico", "Panoramic Glass", ("GGG", "GGG"), dict(G="minecraft:glass"), 6),
    "mesa_selo": ("Mesa com insígnia", "Insignia Desk", (" B ", "WDW"), dict(B=B, W=W, D=MOD+"mesa_cedro"), 1),
    "mesa_cedro": ("Mesa de cedro", "Cedar Desk", ("WWW", "WRW"), dict(W=W, R=RED), 2),
    "mesa_curva_e": ("Mesa curva esquerda", "Left Desk Curve", ("DW",), dict(W=W, D=MOD+"mesa_cedro"), 1),
    "mesa_curva_d": ("Mesa curva direita", "Right Desk Curve", ("WD",), dict(W=W, D=MOD+"mesa_cedro"), 1),
    "cadeira_marfim": ("Cadeira de marfim", "Ivory Office Chair", ("L", "D"), dict(L="minecraft:white_wool", D=MOD+"cadeira"), 1),
    "processos": ("Pilha de processos", "Stack of Files", ("PSP", "PPP"), dict(P=P, S="minecraft:string"), 1),
    "carimbo": ("Carimbo e documento", "Stamp and Document", ("BR", "PP"), dict(B=B, R=RED, P=P), 1),
    "chochin": ("Lanterna chochin", "Chochin Lantern", ("BPB", "PGP", "BPB"), dict(B=B, P=P, G=G), 2),
    "chochin_vermelho": ("Lanterna chochin vermelha", "Red Chochin Lantern", ("LD",), dict(L=MOD + "chochin", D="minecraft:red_dye"), 1),
    "andon_valvula": ("Andon de válvula", "Valve Andon Lamp", ("WPW", "PGP", "WCW"), dict(W=W, P=P, G=G, C=C), 2),
    "painel_kumiko": ("Painel de luz kumiko", "Kumiko Light Panel", ("SPS", "PGP", "SPS"), dict(S=S, P=P, G=G), 4),
    "arandela_valvula": ("Arandela de válvula", "Valve Wall Lamp", ("C", "G", "C"), dict(C=C, G=G), 2),
    "lustre_engrenagem": ("Lustre de engrenagem", "Gear Chandelier", ("BCB", "GRG", "BCB"), dict(B=B, C=C, G=G, R=R), 1),
    "neon_ciano": ("Neon ciano", "Cyan Neon Tube", ("BDB", "GGG"), dict(B=B, D="minecraft:cyan_dye", G=G), 6),
    "neon_vermelho": ("Neon vermelho", "Red Neon Tube", ("BDB", "GGG"), dict(B=B, D="minecraft:red_dye", G=G), 6),
    "neon_ambar": ("Neon âmbar", "Amber Neon Tube", ("BDB", "GGG"), dict(B=B, D="minecraft:orange_dye", G=G), 6),
    "radio_valvulas": ("Rádio de válvulas", "Valve Radio", ("CGC", "WRW"), dict(C=C, G=G, W=W, R=R), 1),
    "terminal": ("Terminal de fósforo", "Phosphor Terminal", ("CCC", "CLC", "WRW"), dict(C=C, L="minecraft:glass", W=W, R=R), 1),
    "relogio_engrenagem": ("Relógio de engrenagem", "Gear Clock", ("BCB", "CRC", "BCB"), dict(B=B, C=C, R=R), 1),
    "painel_manometros": ("Painel de manômetros", "Gauge Panel", ("CLC", "WWW"), dict(C=C, L="minecraft:glass", W=W), 2),
    "tubo_de_cobre": ("Tubo de cobre", "Copper Pipe", ("CC", "CC"), dict(C=C), 16),
    "chabudai": ("Mesa baixa chabudai", "Chabudai Table", ("WWW", "S S"), dict(W=W, S=S), 2),
    "zabuton_vermelho": ("Almofada zabuton vermelha", "Red Zabuton", ("RB",), dict(R=RED, B=B), 2),
    "zabuton_indigo": ("Almofada zabuton índigo", "Indigo Zabuton", ("RB",), dict(R=BLUE, B=B), 2),
    "escrivaninha": ("Escrivaninha com manômetros", "Gauge Desk", ("WWW", "BCB", "W W"), dict(W=W, B=B, C=C), 2),
    "cadeira": ("Cadeira laqueada", "Lacquered Chair", ("W ", "RW", "SS"), dict(W=W, R=RED, S=S), 2),
    "poltrona": ("Poltrona vermelha", "Red Armchair", ("R ", "RR", "WW"), dict(W=W, R=RED), 2),
    "bonsai": ("Bonsai em vaso de cobre", "Bonsai in Copper Pot", (" L ", "CDC", " C "), dict(L="#minecraft:saplings", C=C, D="minecraft:dirt"), 1),
    "jogo_de_cha": ("Jogo de chá", "Tea Set", ("I C", "WWW"), dict(I="minecraft:iron_ingot", C=C, W=W), 1),
    "material_escolar": ("Material de estudo", "Study Set", ("KPF",), dict(K="minecraft:book", P=P, F="minecraft:feather"), 1),
    "estante_pergaminhos": ("Estante de pergaminhos", "Scroll Shelf", ("WWW", "PPP", "WWW"), dict(W=W, P=P), 2),
    "tansu": ("Gaveteiro tansu", "Tansu Drawers", ("WWW", "BWB", "WWW"), dict(W=W, B=B), 2),
    "armario_remedios": ("Armário de remédios", "Medicine Cabinet", ("WLW", "LBL", "WLW"), dict(W=W, L="minecraft:glass_bottle", B=B), 2),
    "tatame": ("Tatame", "Tatami", ("HH",), dict(H="minecraft:hay_block"), 8),
    "suporte_de_armas": ("Suporte de espadas de treino", "Training Sword Rack", ("SSS", "WIW", "SSS"), dict(S=S, W=W, I="minecraft:iron_ingot"), 1),
    "noren_indigo": ("Noren índigo", "Indigo Noren", ("SSS", "RRR"), dict(S=S, R=BLUE), 4),
    "noren_vermelho": ("Noren vermelho", "Red Noren", ("SSS", "RRR"), dict(S=S, R=RED), 4),
    "biombo": ("Biombo das ondas", "Wave Folding Screen", ("WPW", "BPB", "WPW"), dict(W=W, P=P, B=B), 2),
    "kakemono_montanha": ("Kakemono da montanha", "Mountain Scroll", ("B", "P", "B"), dict(B=B, P=P), 1),
    "kakemono_engrenagem": ("Kakemono das engrenagens", "Gear Scroll", ("C", "P", "C"), dict(C=C, P=P), 1),
    "boneco_de_treino": ("Boneco de treino", "Training Dummy", (" H ", "SHS", " S "), dict(H="minecraft:hay_block", S=S), 1),
    "cavalete": ("Cavalete de pintura", "Painting Easel", ("SPS", "S S"), dict(S=S, P=P), 1),
}


def exam_numbers():
    """Uma base e dois algarismos independentes. As três peças acompanham o apoio da folha."""
    parts = []
    for support, drop in DROPS.items():
        end = "" if not drop else "_"+support
        for facing in ROTATION:
            when = {"apoio": support, "facing": facing}
            parts.append({"when": when, "apply": turned("prova"+end, facing)})
        for place, x in [(10, 4), (1, 7)]:
            for digit in range(8 if place == 10 else 10):
                ids = [str(i) for i in range(1, 73) if i // place % 10 == digit]
                name = f"numero_{place}_{digit}{end}"
                e = box(x,drop+.6,3,x+3,drop+.68,7,"papel",up="numerais")
                e["faces"]["up"]["uv"] = [digit*1.6,0,(digit+1)*1.6,2.4]
                write(ASSETS / f"models/block/{name}.json", model([e]))
                for facing in ROTATION:
                    when = {"apoio":support, "facing":facing, "lugar":"|".join(ids)}
                    parts.append({"when":when, "apply":turned(name, facing)})
    write(ASSETS / "blockstates/prova.json", {"multipart":parts})


def main():
    gravuras.generate(DATA, write)
    for name, im in textures().items():
        path = ASSETS / f"textures/block/{name}.png"
        path.parent.mkdir(parents=True, exist_ok=True)
        im.save(path, optimize=True)
        if im.height > 16:
            write(path.with_suffix(".png.mcmeta"), {"animation": {"frametime": 12 if name == "tela" else 5}})
    pipes()
    for name, parts in models().items():
        variants = {}
        if name in HANG:
            write(ASSETS / f"models/block/{name}_pendurado.json", model(parts["pendurado"]))
            variants["hanging=true"] = {"model": f"{MOD}block/{name}_pendurado"}
            for support, end in standing(name + "_de_pe", parts["de_pe"]).items():
                variants[f"apoio={support},hanging=false"] = {"model": f"{MOD}block/{name}_de_pe{end}"}
            item = name + "_de_pe"
        elif name in TALL:
            for half, piece in parts.items():
                if name in STANDING:
                    ends = {f"apoio={k},": end for k, end in standing(f"{name}_{half}", piece).items()}
                else:
                    ends = {"": ""}
                    write(ASSETS / f"models/block/{name}_{half}.json", model(piece))
                fold = f"dobra={str(half.endswith('_dobra')).lower()}," if name == "biombo" else ""
                for facing in ROTATION:
                    for support, end in ends.items():
                        key = f"{support}{fold}facing={facing},half={half.removesuffix('_dobra')}"
                        variants[key] = turned(f"{name}_{half}{end}", facing)
            both = json.loads(json.dumps(parts["lower"])) + [
                {**e, "from": [e["from"][0], e["from"][1] + 16, e["from"][2]], "to": [e["to"][0], e["to"][1] + 16, e["to"][2]]}
                for e in json.loads(json.dumps(parts["upper"]))]
            whole = model(both)
            whole["display"] = {"gui": {"rotation": [20, 215, 0], "translation": [0, -3.5, 0], "scale": [.42, .42, .42]}}
            write(ASSETS / f"models/item/{name}.json", whole)
            item = None
        else:
            if name in STANDING:
                for support, end in standing(name, parts).items():
                    for facing in ROTATION:
                        variants[f"apoio={support},facing={facing}"] = turned(name + end, facing)
            elif name in ROUND:
                write(ASSETS / f"models/block/{name}.json", model(parts))
                variants[""] = {"model": f"{MOD}block/{name}"}
            else:
                write(ASSETS / f"models/block/{name}.json", model(parts))
                for facing in ROTATION:
                    variants[f"facing={facing}"] = turned(name, facing)
            item = name
        if name == "chabudai":
            tables()
        else:
            write(ASSETS / f"blockstates/{name}.json", {"variants": variants})
        write(ASSETS / f"items/{name}.json", {"model": {"type": "minecraft:model",
              "model": f"{MOD}block/{item}" if item else f"{MOD}item/{name}"}})
    write(ASSETS / "items/tubo_de_cobre.json", {"model": {"type": "minecraft:model", "model": MOD + "item/tubo_de_cobre"}})

    exam_numbers()
    for name, (_, _, rows, keys, count) in BLOCKS.items():
        write(DATA / f"recipe/{name}.json", {"type": "minecraft:crafting_shaped", "category": "misc", "key": keys,
                                            "pattern": list(rows), "result": {"id": MOD + name, "count": count}})
        entry = {"type": "minecraft:item", "name": MOD + name}
        if name in TALL:
            entry["conditions"] = [{"condition": "minecraft:block_state_property", "block": MOD + name,
                                    "properties": {"half": "lower"}}]
        write(DATA / f"loot_table/blocks/{name}.json", {"type": "minecraft:block", "pools": [
            {"rolls": 1, "entries": [entry], "conditions": [{"condition": "minecraft:survives_explosion"}]}]})
    for code, column in (("pt_br", 0), ("en_us", 1)):
        path = ASSETS / f"lang/{code}.json"
        table = json.loads(path.read_text(encoding="utf-8"))
        table["aba.projetoshinobi.decoracao"] = ("Projeto Shinobi: decoração", "Projeto Shinobi: Decoration")[column]
        table.update({f"painting.projetoshinobi.{k}.title": v[column] for k,v in gravuras.TITLES.items()})
        table.update({f"block.projetoshinobi.{name}": info[column] for name, info in BLOCKS.items()})
        path.write_text(json.dumps(table, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
