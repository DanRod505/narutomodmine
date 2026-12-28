"""Leva os símbolos feitos pelo Dalton (clã da aurora e vila) para estandartes, painéis e costas dos moradores.

Rode a partir da raiz do projeto, depois de gerar_skins.py: python3 tools/aplicar_simbolo.py
O desenho não é refeito: cada pixel dele vira um pixel aqui, com a cor do original. Precisa do Pillow.
"""
from pathlib import Path
from statistics import median

from PIL import Image

ART = Path("tools/arte/simbolo_aurora.png")
TEXTURES = Path("src/main/resources/assets/projetoshinobi/textures")
# Limites de cada coluna e linha da pixel art dentro do arquivo grande.
COLUMNS = (176, 236, 286, 340, 395, 443, 492, 537, 582, 627, 669, 714, 758, 808, 857, 912, 966, 1017, 1078)
ROWS = (104, 155, 206, 259, 310, 362, 412, 465, 515, 566, 614, 660, 710, 759, 810, 862, 909, 955, 1002, 1050, 1101,
        1155, 1200)
VILLAGE_ART = Path("tools/arte/simbolo_vila.png")
VILLAGE_COLUMNS = (102, 137, 175, 212, 247, 283, 321, 359, 393, 427, 459, 490, 517, 549, 586, 619, 655, 695, 729, 764,
                   797, 830, 865, 899, 936, 965, 997, 1031, 1065, 1097, 1131, 1168)
VILLAGE_ROWS = (221, 259, 296, 333, 369, 404, 440, 473, 505, 540, 576, 611, 647, 682, 715, 747, 781, 815, 850, 882, 915,
                949, 985, 1020, 1054, 1088)
# As costas usam uma skin com o triplo da resolução, para o símbolo caber inteiro.
SKIN_SCALE = 3


def symbol(path, columns, rows, margin):
    art = Image.open(path).convert("RGBA")
    out = Image.new("RGBA", (len(columns) - 1, len(rows) - 1))
    for y in range(out.height):
        for x in range(out.width):
            # Miolo de cada quadrado, longe das bordas borradas.
            cell = art.crop((columns[x] + margin, rows[y] + margin, columns[x + 1] - margin, rows[y + 1] - margin))
            pixels = list(zip(*[iter(cell.tobytes())] * 4))
            if median(p[3] for p in pixels) >= 128:
                out.putpixel((x, y), tuple(round(median(p[i] for p in pixels)) for i in range(3)) + (255,))
    return out


def enlarge(image, factor):
    return image.resize((image.width * factor, image.height * factor), Image.NEAREST)


def save(image, path):
    path.parent.mkdir(parents=True, exist_ok=True)
    image.save(path)


def painting(art, blocks, factor, background, name):
    """Quadro quadrado de `blocks` blocos, com o símbolo no meio."""
    out = Image.new("RGBA", (blocks * 16, blocks * 16), background + (255,))
    big = enlarge(art, factor)
    out.alpha_composite(big, ((out.width - big.width) // 2, (out.height - big.height) // 2))
    save(out, TEXTURES / "painting" / f"{name}.png")


def back(art, name):
    path = TEXTURES / "entity/npc" / f"{name}.png"
    skin = Image.open(path).convert("RGBA")
    if skin.width != 128:
        raise SystemExit(f"{path} já tem o símbolo; rode tools/gerar_skins.py antes")
    skin = enlarge(skin, SKIN_SCALE)
    # Face de trás do tronco: 8x12 a partir de (32, 20).
    skin.alpha_composite(art, (32 * SKIN_SCALE + (8 * SKIN_SCALE - art.width) // 2, 20 * SKIN_SCALE + 4))
    save(skin, path)


art = symbol(ART, COLUMNS, ROWS, 14)
banner = Image.new("RGBA", (64, 64))
# A frente do pano ocupa 20x40 a partir de (1, 1).
banner.alpha_composite(art, (2, 9))
save(banner, TEXTURES / "entity/banner/simbolo_aurora.png")
painting(art, 9, 6, (213, 101, 142), "simbolo_aurora_mural")
painting(art, 3, 2, (213, 101, 142), "simbolo_aurora_portal")
for resident in ("dawn_a", "dawn_b"):
    back(art, resident)

village = symbol(VILLAGE_ART, VILLAGE_COLUMNS, VILLAGE_ROWS, 10)
# Dobro da resolução, para o símbolo caber inteiro nos 40 pixels de largura do pano.
banner = Image.new("RGBA", (128, 128))
banner.alpha_composite(village, (2 + (40 - village.width) // 2, 2 + (80 - village.height) // 2))
save(banner, TEXTURES / "entity/banner/simbolo_vila.png")
painting(village, 5, 2, (22, 88, 92), "simbolo_vila_fachada")
