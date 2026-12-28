"""Desenha as skins dos NPCs (128x64). Rode a partir da raiz do projeto: python3 tools/gerar_skins.py

A metade esquerda segue o formato comum de skin do Minecraft; a direita guarda as peças
extras do NinjaNpcModel. Precisa do Pillow.
"""
import random
from pathlib import Path

from PIL import Image

OUT = Path("src/main/resources/assets/projetoshinobi/textures/entity/npc")
SKIN = {"clara": (236, 190, 155), "media": (205, 150, 110), "escura": (130, 86, 60), "palida": (245, 212, 188)}


def rgb(value):
    return tuple(int(value[i:i + 2], 16) for i in (0, 2, 4)) if isinstance(value, str) else value


def shade(color, factor):
    return tuple(max(0, min(255, round(c * factor))) for c in color)


class Skin:
    def __init__(self, name):
        self.img = Image.new("RGBA", (128, 64), (0, 0, 0, 0))
        self.rnd = random.Random(name)

    def px(self, x, y, color, noise=0.05):
        self.img.putpixel((x, y), shade(rgb(color), 1 + self.rnd.uniform(-noise, noise)) + (255,))

    def rect(self, x, y, w, h, color, noise=0.05):
        for j in range(h):
            for i in range(w):
                # Leve sombra na parte de baixo de cada face.
                self.px(x + i, y + j, shade(rgb(color), 1.05 - 0.12 * j / max(1, h - 1)), noise)

    def box(self, u, v, w, h, d, color, noise=0.05):
        """Pinta as seis faces de uma caixa no desdobramento do Minecraft."""
        self.rect(u + d, v, w, d, shade(rgb(color), 1.06), noise)
        self.rect(u + d + w, v, w, d, shade(rgb(color), 0.75), noise)
        for x, width, light in ((u, d, 0.9), (u + d, w, 1), (u + d + w, d, 0.9), (u + 2 * d + w, w, 0.95)):
            self.rect(x, v + d, width, h, shade(rgb(color), light), noise)

    def band(self, u, v, w, d, row, rows, color):
        """Faixa horizontal em volta de uma caixa."""
        self.rect(u, v + d + row, 2 * (w + d), rows, color)


def draw(name, skin, hair, top, bottom, trim, *, eyes="3a2a20", hairstyle="curto", belt=None, sleeves=None,
         beard=None, collar=None, scarf=None, robe=None, plate="b8bec6", apron=None, boots="2b2b33", bald=False,
         stripes=None):
    s = Skin(name)
    face = SKIN[skin]
    # Cabeça.
    s.box(0, 0, 8, 8, 8, face, 0.02)
    if not bald:
        s.rect(8, 0, 8, 8, hair)
        s.rect(24, 8, 8, 7 if hairstyle == "longo" else 6, hair)
        for x in (0, 16):
            s.rect(x, 8, 8, 3, hair)
        for i in range(8):
            side = 7 if hairstyle == "longo" else 5
            s.rect(i if i > 2 else 0, 11, 1, 1, hair) if i < 3 else None
            if i < 4:
                s.rect(i, 8, 1, side, hair)
                s.rect(23 - i, 8, 1, side, hair)
        fringe = {"curto": [2, 2, 1, 2, 1, 2, 2, 2], "longo": [4, 3, 1, 1, 1, 1, 3, 4],
                  "espetado": [3, 1, 2, 3, 1, 3, 1, 3], "franja": [3, 3, 3, 2, 3, 3, 3, 3]}[hairstyle]
        for i, h in enumerate(fringe):
            s.rect(8 + i, 8, 1, h, hair)
        if hairstyle == "espetado":
            # Mechas na camada externa.
            for i in range(0, 8, 2):
                s.rect(40 + i, 8, 1, 2, hair)
                s.rect(56 + i, 8, 1, 4, hair)
                s.rect(32 + i, 8, 1, 3, hair)
                s.rect(48 + i, 8, 1, 3, hair)
            for i in range(8):
                for j in range(8):
                    if (i + j) % 2 == 0:
                        s.px(40 + i, j, hair)
        if hairstyle == "longo":
            s.rect(56, 8, 8, 8, shade(rgb(hair), 0.92))
    brow = shade(rgb(hair), 0.75)
    for x in (9, 13):
        s.rect(x, 11, 2, 1, brow, 0)
    s.px(9, 12, "f4f4f4", 0)
    s.px(10, 12, eyes, 0)
    s.px(13, 12, eyes, 0)
    s.px(14, 12, "f4f4f4", 0)
    s.px(11, 13, shade(face, 0.9), 0)
    s.px(12, 13, shade(face, 0.9), 0)
    s.rect(11, 14, 2, 1, shade(face, 0.72), 0)
    if beard:
        s.rect(9, 14, 6, 2, beard)
        s.rect(11, 14, 2, 1, shade(face, 0.65), 0)
    # Tronco: túnica cruzada.
    s.box(16, 16, 8, 12, 4, top)
    for i in range(5):
        s.px(20 + i, 20 + i, trim)
        s.px(27 - i, 20 + i, trim)
        if i < 3:
            s.rect(21 + i, 20 + i, 6 - 2 * i, 1, collar or shade(face, 0.97), 0.02)
    s.band(16, 16, 8, 4, 8, 2, belt or trim)
    s.rect(23, 28, 2, 3, shade(rgb(belt or trim), 0.8))
    if stripes:
        for x in (17, 21, 26, 30, 33, 37):
            s.rect(x, 26, 1, 2, stripes)
            s.rect(x, 30, 1, 2, stripes)
    if apron:
        s.rect(21, 23, 6, 9, apron)
        s.rect(5, 20, 2, 6, apron)
    # Braços: manga, faixa e mão.
    s.box(40, 16, 4, 12, 4, sleeves or top)
    s.band(40, 16, 4, 4, 6, 1, trim)
    s.band(40, 16, 4, 4, 7, 2, shade(rgb("d9d2c0"), 1))
    s.band(40, 16, 4, 4, 9, 3, face)
    s.rect(48, 16, 4, 4, face)
    # Pernas: calça, faixa na canela e sandália.
    s.box(0, 16, 4, 12, 4, bottom)
    s.band(0, 16, 4, 4, 7, 2, "d9d2c0")
    s.band(0, 16, 4, 4, 9, 3, boots)
    s.rect(4, 31, 4, 1, face)
    # Peças extras.
    straw = "d8b765"
    s.box(64, 0, 14, 1, 14, straw, 0.12)
    s.box(64, 15, 10, 1, 10, shade(rgb(straw), 0.94), 0.12)
    s.box(64, 26, 6, 2, 6, shade(rgb(straw), 0.88), 0.12)
    s.box(104, 15, 2, 8, 2, hair)
    s.band(104, 15, 2, 2, 0, 1, trim)
    s.box(104, 34, 6, 2, 1, plate, 0.03)
    # Marca da vila na placa: uma pequena lanterna.
    s.rect(107, 35, 2, 2, "e8932c", 0.02)
    s.box(64, 34, 9, 2, 5, scarf or trim)
    s.box(92, 34, 3, 9, 1, scarf or trim)
    s.rect(92, 43, 8, 1, shade(rgb(scarf or trim), 1.3))
    s.box(64, 44, 12, 4, 4, "e9dcb8", 0.04)
    s.band(64, 44, 12, 4, 1, 2, "2f7f7a")
    for x in (68, 79, 84, 95):
        s.rect(x, 48, 1, 4, "8a4b2a")
    s.box(100, 44, 9, 9, 5, robe or top)
    s.rect(100, 57, 28, 1, trim)
    s.rect(109, 49, 1, 8, shade(rgb(robe or top), 0.72))
    OUT.mkdir(parents=True, exist_ok=True)
    s.img.save(OUT / f"{name}.png")


draw("leader", "media", "e6e6ee", "1f5f68", "20343c", "e0a93a", eyes="2f7f7a", hairstyle="longo", scarf="e8932c", robe="174a52")
draw("guard_a", "clara", "3b2a20", "3a4a5a", "26313d", "e8932c", scarf="2f7f7a", sleeves="26313d")
draw("guard_b", "escura", "1d1a1c", "3a4a5a", "26313d", "e8932c", hairstyle="longo", sleeves="26313d")
draw("sensei", "clara", "7b7f88", "4f6b4a", "2f3a30", "d9d2c0", beard="8b8f98", belt="6b4a2c")
draw("merchant", "clara", "8a5a30", "7a4a86", "3c2c4a", "e6c25a", robe="693e74", beard="8a5a30")
draw("bath_keeper", "palida", "6a3a2a", "7fc4c0", "f0ece2", "ffffff", hairstyle="franja", robe="6db3b0")
draw("monk", "escura", "3a3030", "c98a3a", "7a4a22", "5a3a22", bald=True, robe="b87c32")
draw("civilian_a", "clara", "5a3422", "b5566a", "6a3040", "f2d6a0", hairstyle="franja", robe="a34a5e")
draw("civilian_b", "media", "23202a", "6f8f5a", "4a4032", "e9dcb8", hairstyle="longo")
draw("civilian_c", "escura", "2a201c", "a08a5a", "5a4a34", "6b4a2c", boots="6b4a2c")
draw("child_a", "clara", "a8642c", "4a90b8", "3a3a44", "f4f0e0", hairstyle="espetado", scarf="d8574a")
draw("child_b", "media", "2c2430", "e0a040", "4a5a7a", "f4f0e0", hairstyle="franja")
draw("forge_a", "escura", "201c1e", "4a4a50", "2a2a2e", "c0392b", beard="201c1e", sleeves=SKIN["escura"], apron="5a3a26")
draw("forge_b", "clara", "8c2f22", "55555c", "2a2a2e", "c0392b", hairstyle="longo", apron="5a3a26", sleeves="3a3a40")
draw("heron_a", "palida", "c9d3dc", "f2f5f8", "c4d8e6", "6fb0dc", eyes="4a80b0", hairstyle="longo", robe="e6eef4")
draw("heron_b", "media", "39424e", "f2f5f8", "c4d8e6", "6fb0dc", eyes="4a80b0", robe="dbe8f2")
draw("bamboo_a", "media", "3a2f22", "4f7f3a", "34452a", "d8c65a", scarf="d8c65a", stripes="3f682e")
draw("bamboo_b", "clara", "4a3a1e", "5f9446", "34452a", "d8c65a", hairstyle="franja", stripes="4a7a38")
draw("dawn_a", "clara", "c8582c", "f08a4a", "7a3a3a", "f7d060", hairstyle="espetado", scarf="f2a0b0")
draw("dawn_b", "escura", "3a1f22", "f2a0b0", "7a3a3a", "f7d060", hairstyle="longo", robe="e88a5a")
draw("clerk", "clara", "4a2f28", "2f6f73", "20343c", "e6c25a", hairstyle="franja", robe="28595d")
draw("archivist", "media", "9a9ca6", "8a6a4a", "3c3230", "d9d2c0", beard="9a9ca6", robe="74563a")
