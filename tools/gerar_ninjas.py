"""Monta as skins dos ninjas da vila (64x64). Rode a partir da raiz do projeto: python3 tools/gerar_ninjas.py

As roupas vêm das skins iruka.png e izumo.png, feitas pelo Dalton, que são só lidas. O uniforme da vila não muda:
o colete verde e a espiral vermelha do braço ficam como nas skins de origem, e a bandana não tem símbolo. O script
troca só a cor da roupa por baixo e da pele, e desenha uma cabeça nova para cada ninja. Precisa do Pillow.
"""
import random
from pathlib import Path

from PIL import Image

DIR = Path("src/main/resources/assets/projetoshinobi/textures/entity/npc")
SKIN = {"palida": "f3d3ba", "clara": "e6b48e", "media": "c68f62", "morena": "9a6540", "escura": "6d452e"}
METAL = "b6bac0"
# Cor média de cada tecido nas skins de origem, para manter as sombras ao trocar de cor.
SOURCE = {"iruka": {"cloth": 51, "skin": 197}, "izumo": {"cloth": 60, "skin": 212}}
FACES = {"dir": 0, "frente": 8, "esq": 16, "tras": 24}


def rgb(value):
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4)) if isinstance(value, str) else value


def shade(color, factor):
    return tuple(max(0, min(255, round(c * factor))) for c in rgb(color))


def light(p):
    return 0.3 * p[0] + 0.59 * p[1] + 0.11 * p[2]


class Ninja:
    def __init__(self, name, clothes, skin, hair, *, cloth=None, back_symbol=True, band="26304a",
                 eyes="3a2a20", brow=None):
        self.name = name
        self.img = Image.open(DIR / f"{clothes}.png").convert("RGBA")
        self.rnd = random.Random(name)
        self.skin = rgb(SKIN[skin])
        self.hair = rgb(hair)
        self.band_color = band
        self.dress(SOURCE[clothes], cloth, back_symbol)
        self.head(eyes, brow or shade(hair, 0.7))

    def dress(self, source, cloth, back_symbol):
        for y in range(64):
            for x in range(64):
                r, g, b, a = p = self.img.getpixel((x, y))
                on_head = y < 16
                if not a:
                    continue
                if on_head and x < 32:
                    self.img.putpixel((x, y), (0, 0, 0, 0))
                elif r > 130 and g < 85 and b < 85:
                    if 32 <= x < 40 and not back_symbol:
                        # Sem a espiral nas costas: repete o verde de cima do colete.
                        self.img.putpixel((x, y), (0, 0, 0, 0) if y >= 32 else self.img.getpixel((x, y - 2)))
                elif g >= r and g > b + 5:
                    continue
                elif on_head:
                    # Cabelo e nó da bandana originais: cada ninja tem os seus. A gola fica.
                    self.img.putpixel((x, y), (0, 0, 0, 0))
                elif b > r + 6 and b > g:
                    if cloth:
                        self.img.putpixel((x, y), shade(cloth, light(p) / source["cloth"]) + (a,))
                elif r > 200 and r - b > 40 and not 16 <= x < 40:
                    self.img.putpixel((x, y), shade(self.skin, light(p) / source["skin"]) + (a,))
                elif r > 200 and r - b > 40 and y >= 48:
                    self.img.putpixel((x, y), shade(self.skin, light(p) / source["skin"]) + (a,))

    # ---- pintura da cabeça: x de 0 a 7 em cada face, y de 0 (topo) a 7 (queixo)

    def px(self, face, x, y, color, layer=0, noise=0.05):
        c = shade(color, 1 + self.rnd.uniform(-noise, noise))
        self.img.putpixel((FACES[face] + x + 32 * layer, 8 + y), c + (255,))

    def top(self, x, y, color, layer=0):
        self.img.putpixel((8 + x + 32 * layer, y), shade(color, 1 + self.rnd.uniform(-0.09, 0.09)) + (255,))

    def head(self, eyes, brow):
        for y in range(8):
            for face in FACES:
                for x in range(8):
                    self.px(face, x, y, self.skin, noise=0.015)
            for x in range(8):
                self.top(x, y, self.skin)
                self.img.putpixel((16 + x, y), shade(self.skin, 0.82) + (255,))
        for x, color in ((1, "f4f4f4"), (2, eyes), (5, eyes), (6, "f4f4f4")):
            self.px("frente", x, 4, color, noise=0)
        for x in (1, 2, 5, 6):
            self.px("frente", x, 3, brow, noise=0)
        for x in (3, 4):
            self.px("frente", x, 5, shade(self.skin, 0.9), noise=0)
            self.px("frente", x, 6, shade(self.skin, 0.68), noise=0)

    def crown(self, sides, back):
        """Cabelo no topo, nas laterais (altura por coluna, da nuca para o rosto) e atrás."""
        for y in range(8):
            for x in range(8):
                self.top(x, y, self.hair)
        for i, height in enumerate(sides):
            for y in range(height):
                self.px("dir", i, y, self.hair, noise=0.09)
                self.px("esq", 7 - i, y, self.hair, noise=0.09)
        for x in range(8):
            for y in range(back):
                self.px("tras", x, y, self.hair, noise=0.09)
        return self

    def fringe(self, heights, layer=0):
        for x, height in enumerate(heights):
            for y in range(height):
                self.px("frente", x, y, self.hair, layer, 0.09)
        return self

    def band(self, row=1):
        """Bandana lisa, com a placa de metal e o nó atrás."""
        for y in (row, row + 1):
            for face in FACES:
                for x in range(8):
                    self.px(face, x, y, self.band_color, noise=0.04)
            for x in range(2, 6):
                self.px("frente", x, y, METAL, noise=0.03)
        for x, y in ((3, row), (4, row), (2, row + 2), (5, row + 2), (2, row + 3)):
            self.px("tras", x, y, shade(self.band_color, 0.8), 1, 0)
        return self

    def beard(self, color, full=True):
        for x in range(8):
            for y in ((6, 7) if full else (7,)):
                if (x, y) not in ((3, 6), (4, 6)):
                    self.px("frente", x, y, color, noise=0.08)
        if full:
            for x in range(3):
                for y in range(5 if x == 0 else 6, 8):
                    self.px("dir", 7 - x, y, color, noise=0.08)
                    self.px("esq", x, y, color, noise=0.08)
        return self

    def outer(self, face, columns, rows, color=None):
        for x in columns:
            for y in rows:
                self.px(face, x, y, color or self.hair, 1, 0.1)
        return self

    def dots(self, points, color):
        for x, y in points:
            self.px("frente", x, y, color, noise=0)
        return self

    def save(self):
        self.img.save(DIR / f"{self.name}.png")


# Noboru: veterano de barba cheia.
(Ninja("noboru", "iruka", "escura", "1c1716", band="7a3226")
 .crown([4, 4, 4, 4, 3, 3, 4, 5], 5).fringe([1] * 8).beard("1c1716").band().save())

# Fumika: cabelo ruivo-escuro comprido e sardas.
(Ninja("fumika", "izumo", "palida", "7c3420", cloth="2c4f55", back_symbol=False, eyes="4d7a4a")
 .crown([8, 8, 8, 8, 8, 7, 7, 8], 8).fringe([5, 2, 1, 1, 1, 1, 2, 5]).dots([(1, 5), (6, 5), (2, 6), (5, 6)], "d9a07c")
 .band().outer("tras", range(8), range(3, 8)).save())

# Renzo: grisalho, bigode e colete marrom.
(Ninja("renzo", "izumo", "clara", "8d9096", cloth="3d3a44", band="2c2c34")
 .crown([5, 5, 4, 4, 3, 3, 3, 4], 5).fringe([1] * 8)
 .dots([(1, 6), (2, 6), (3, 6), (4, 6), (5, 6), (6, 6)], "9ea1a6").dots([(3, 7), (4, 7)], "a8705a").band().save())

# Orie: cabelo crespo e volumoso.
orie = (Ninja("orie", "iruka", "morena", "2a1a16", cloth="2f4a7a", back_symbol=False, band="c8752c", eyes="5a3a1e")
        .crown([8, 8, 8, 8, 7, 7, 6, 6], 8).fringe([3, 1, 1, 1, 1, 1, 1, 3]).band())
for face in ("dir", "esq", "tras"):
    orie.outer(face, range(8), [0] + list(range(3, 7)))
for i in range(8):
    for j in range(8):
        orie.top(i, j, orie.hair, 1)
orie.outer("frente", range(8), [0]).outer("frente", (0, 7), (3, 4, 5)).save()

# Yasuo: cabelo cor de areia, repartido, e óculos.
(Ninja("yasuo", "iruka", "clara", "b08a52", cloth="3d5168", band="33475e", eyes="37577a")
 .crown([6, 6, 5, 5, 4, 4, 4, 5], 6).fringe([4, 3, 1, 1, 1, 1, 1, 3]).band()
 .outer("frente", (0, 3, 4, 7), (4,), "2b2b33").outer("frente", (1, 2, 5, 6), (5,), "2b2b33")
 .outer("dir", (5, 6, 7), (4,), "2b2b33").outer("esq", (0, 1, 2), (4,), "2b2b33").save())

# Sayuri: trança cor de mel sobre o ombro.
sayuri = (Ninja("sayuri", "izumo", "media", "c99a4a", cloth="4a3a5e", back_symbol=False, band="4a2f4e", eyes="6b4a2a")
          .crown([7, 7, 7, 7, 6, 6, 6, 7], 7).fringe([4, 4, 3, 1, 1, 1, 2, 3]).band())
for j in range(8):
    for i in range(2):
        tone = 1.08 if (i + j) % 2 else 0.8
        sayuri.img.putpixel((26 + i, 36 + j), shade(sayuri.hair, tone) + (255,))
for i in range(2):
    sayuri.img.putpixel((26 + i, 44), rgb("4a2f4e") + (255,))
sayuri.save()

# Masaru: careca, sobrancelhas grossas e cavanhaque.
(Ninja("masaru", "izumo", "morena", "3a241a", cloth="2b2b30", back_symbol=False, band="2f7f7a", brow="24150f")
 .dots([(0, 3), (7, 3)], "24150f").dots([(2, 7), (3, 7), (4, 7), (5, 7), (2, 6), (5, 6)], "3a241a").band().save())

# Chisato: coque alto e uma mecha branca.
chisato = (Ninja("chisato", "iruka", "palida", "23212c", cloth="5a2a34", band="8a2f45", eyes="4a4a5a")
           .crown([5, 5, 5, 5, 5, 4, 4, 6], 5).fringe([5, 3, 1, 1, 1, 1, 1, 4]).band())
for i in range(2, 6):
    for j in range(3, 7):
        chisato.top(i, j, chisato.hair, 1)
chisato.dots([(0, 0), (0, 3), (0, 4), (1, 0)], "e9e6ea").save()

# Guarda de elite da sede: capuz e meia máscara lisos, com o mesmo colete.
(Ninja("elite_guard", "izumo", "media", "1d2026", cloth="1d2026", back_symbol=False, band="1d2026", eyes="5a4a3a")
 .crown([8] * 8, 8).fringe([3, 1, 1, 1, 1, 1, 1, 3]).beard("262a32").dots([(x, 5) for x in range(8)], "262a32")
 .dots([(3, 6), (4, 6)], "262a32").band().save())
