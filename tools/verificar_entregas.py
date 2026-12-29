"""Confere as construções (.schem), as imagens entregues e os arquivos de nomes e falas.

Rode a partir da raiz do projeto: python3 tools/verificar_entregas.py
Para conferir só uma construção: python3 tools/verificar_entregas.py caminho/do/arquivo.schem
Só usa a biblioteca padrão. ERRO impede a entrega; AVISO é para olhar e decidir. Termina com código 1 se houver erro.
"""
import gzip
import json
import re
import struct
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DELIVERIES = ROOT / "entregas"
RESOURCES = ROOT / "src/main/resources"
LANG = RESOURCES / "assets/projetoshinobi/lang"
NAMES = RESOURCES / "assets/projetoshinobi_nomes/lang/en_us.json"
JAVA = ROOT / "src/main/java/com/projetoshinobi"
BLOCK_LIST = ROOT / "tools/blocos-26.1.2.txt"

# Dentro da muralha: lado do terreno, camadas acima do chão e camadas do chão para baixo.
MAX_SIDE = 80
MAX_ABOVE = 64
MAX_FLOOR = 6
MAX_BYTES = 200 * 1024 * 1024
FORBIDDEN = {"command_block", "chain_command_block", "repeating_command_block", "structure_block", "structure_void",
             "jigsaw", "barrier", "light", "bedrock", "tnt", "spawner", "trial_spawner", "nether_portal", "end_portal",
             "end_gateway", "test_block", "test_instance_block", "moving_piston"}
RENAMED = {"chain": "iron_chain", "grass": "short_grass"}
AIR = {"air", "cave_air", "void_air"}
SIDES = ("sul", "norte", "leste", "oeste")

errors = 0


def report(kind, path, text):
    global errors
    errors += kind == "ERRO"
    shown = path.relative_to(ROOT) if path.is_relative_to(ROOT) else path
    print(f"{kind}: {shown}: {text}")


# ---------------------------------------------------------------- NBT

class Reader:
    """Leitor de NBT. Listas de bytes voltam como bytes, sem copiar um a um."""

    def __init__(self, data):
        self.data = data
        self.at = 0

    def number(self, code):
        size = struct.calcsize(code)
        value = struct.unpack_from(">" + code, self.data, self.at)[0]
        self.at += size
        return value

    def take(self, size):
        if size < 0 or self.at + size > len(self.data):
            raise ValueError("arquivo cortado")
        self.at += size
        return self.data[self.at - size:self.at]

    def text(self):
        return self.take(self.number("H")).decode("utf-8", "replace")

    def value(self, tag, depth=0):
        if depth > 64:
            raise ValueError("dados aninhados demais")
        if tag in (1, 2, 3, 4, 5, 6):
            return self.number("bhiqfd"[tag - 1])
        if tag == 7:
            return self.take(self.number("i"))
        if tag == 8:
            return self.text()
        if tag == 9:
            inner, size = self.number("b"), self.number("i")
            return [self.value(inner, depth + 1) for _ in range(size)]
        if tag == 10:
            result = {}
            while (inner := self.number("b")) != 0:
                name = self.text()
                result[name] = self.value(inner, depth + 1)
            return result
        if tag in (11, 12):
            size = self.number("i")
            width = 4 if tag == 11 else 8
            return struct.unpack(f">{size}{'i' if tag == 11 else 'q'}", self.take(size * width))
        raise ValueError(f"tipo de dado desconhecido ({tag})")


def read_nbt(path):
    with gzip.open(path) as file:
        data = file.read(MAX_BYTES + 1)
    if len(data) > MAX_BYTES:
        raise ValueError("grande demais depois de descompactado")
    reader = Reader(data)
    if reader.number("b") != 10:
        raise ValueError("não é um arquivo NBT")
    reader.text()
    return reader.value(10)


# ---------------------------------------------------------------- construções

def load_blocks():
    blocks = {}
    for line in BLOCK_LIST.read_text(encoding="utf-8").splitlines():
        name, *states = line.split(" ")
        blocks[name] = {key: set(values.split(",")) for key, values in (s.split("=") for s in states)}
    return blocks


def split_state(text):
    match = re.fullmatch(r"(?:minecraft:)?([a-z0-9_]+)(?:\[(.*)\])?", text)
    if not match:
        return None, {}
    pairs = [p.split("=", 1) for p in (match[2] or "").split(",") if "=" in p]
    return match[1], dict(pairs)


def check_palette(path, palette, known):
    for text in palette:
        name, states = split_state(text)
        if name is None:
            report("ERRO", path, f"bloco fora do Minecraft comum: {text}")
        elif name not in known:
            hint = f" (o nome atual é {RENAMED[name]})" if name in RENAMED else ""
            report("ERRO", path, f"o bloco {name} não existe na 26.1.2{hint}")
        elif name in FORBIDDEN:
            report("ERRO", path, f"o bloco {name} não pode ser usado")
        else:
            for key, value in states.items():
                if value not in known[name].get(key, ()):
                    report("ERRO", path, f"{name} não aceita {key}={value}")


def decode(data, total, palette_size):
    cells = []
    at = 0
    for _ in range(total):
        value = shift = 0
        while True:
            if at >= len(data):
                raise ValueError("BlockData tem menos blocos do que o tamanho informado")
            part = data[at]
            at += 1
            value |= (part & 127) << shift
            if part < 128:
                break
            shift += 7
        if value >= palette_size:
            raise ValueError("BlockData usa um bloco que não está na paleta")
        cells.append(value)
    if at != len(data):
        raise ValueError("BlockData tem mais blocos do que o tamanho informado")
    return cells


def loose_groups(solid, width, length):
    """Grupos de blocos que não se ligam ao chão, nem pela diagonal."""
    total = len(solid)
    layer = width * length
    seen = bytearray(total)
    groups = []
    for start in range(total):
        if not solid[start] or seen[start]:
            continue
        seen[start] = 1
        stack = [start]
        size = 0
        grounded = False
        while stack:
            i = stack.pop()
            size += 1
            y, rest = divmod(i, layer)
            z, x = divmod(rest, width)
            grounded |= y == 0
            for ny in range(max(y - 1, 0), min(y + 2, total // layer)):
                for nz in range(max(z - 1, 0), min(z + 2, length)):
                    base = ny * layer + nz * width
                    for n in range(base + max(x - 1, 0), base + min(x + 2, width)):
                        if solid[n] and not seen[n]:
                            seen[n] = 1
                            stack.append(n)
        if not grounded:
            y, rest = divmod(start, layer)
            groups.append((size, (rest % width, y, rest // width)))
    return sorted(groups, reverse=True)


def check_sheet(path, size):
    """Lê a ficha ao lado do arquivo. Devolve a camada do chão, ou None se ela não puder ser usada."""
    sheet_path = path.with_suffix(".json")
    if not sheet_path.exists():
        report("ERRO", path, f"falta a ficha {sheet_path.name} (modelo em entregas/construcoes/LEIA-ME.md)")
        return None, {}
    sheet = read_json(sheet_path)
    if not isinstance(sheet, dict):
        return None, {}
    width, height, length = size
    for key in ("nome", "autor", "lugar"):
        if not isinstance(sheet.get(key), str) or not sheet[key].strip():
            report("ERRO", sheet_path, f'preencha "{key}"')
    if sheet.get("tamanho") != [width, height, length]:
        report("ERRO", sheet_path, f'"tamanho" deve ser [{width}, {height}, {length}] (largura, altura, comprimento)')
    if sheet.get("frente") not in SIDES:
        report("ERRO", sheet_path, '"frente" deve ser sul, norte, leste ou oeste')
    elif sheet["frente"] != "sul":
        report("AVISO", sheet_path, "o padrão é a frente para o sul; quem integrar terá de girar a construção")
    floor = sheet.get("camada_do_chao")
    if type(floor) is not int or not 0 <= floor < height:
        report("ERRO", sheet_path, '"camada_do_chao" deve ser o número da camada que fica no nível da rua')
        floor = None
    door = sheet.get("entrada")
    if (not isinstance(door, list) or len(door) != 3 or any(type(v) is not int for v in door)
            or not all(0 <= v < limit for v, limit in zip(door, size))):
        report("ERRO", sheet_path, '"entrada" deve ser [x, y, z] do bloco onde o jogador pisa, dentro do arquivo')
        door = None
    return floor, {"door": door, "outside": sheet.get("fora_da_muralha") is True, "path": sheet_path}


def check_building(path, known):
    try:
        root = read_nbt(path)
        if "Schematic" in root:
            report("ERRO", path, "é Sponge versão 3; o mod lê a versão 2")
            return
        if root.get("Version") != 2 or not isinstance(root.get("Palette"), dict) or "BlockData" not in root:
            report("ERRO", path, "não é um .schem no formato Sponge versão 2")
            return
        width, height, length = size = tuple(root.get(k, 0) & 0xFFFF for k in ("Width", "Height", "Length"))
        palette = root["Palette"]
        by_id = {number: text for text, number in palette.items()}
        if sorted(by_id) != list(range(len(palette))):
            raise ValueError("a paleta deve ser numerada de 0 em diante, sem buracos")
        cells = decode(root["BlockData"], width * height * length, len(palette))
    except (OSError, EOFError, ValueError, TypeError, struct.error) as error:
        report("ERRO", path, f"não foi possível ler: {error}")
        return
    print(f"{path.name}: {width} x {height} x {length} (largura x altura x comprimento), {len(palette)} tipos de bloco")
    check_palette(path, palette, known)

    floor, sheet = check_sheet(path, size)
    names = [split_state(by_id[i])[0] for i in range(len(palette))]
    if not sheet.get("outside"):
        if max(width, length) > MAX_SIDE:
            report("ERRO", path, f"passa de {MAX_SIDE} blocos de lado e não cabe na muralha; se o Dalton aprovou um lugar "
                                 'do lado de fora, ponha "fora_da_muralha": true na ficha')
        if floor is not None and (height - 1 - floor > MAX_ABOVE or floor > MAX_FLOOR):
            report("ERRO", path, f"passa do limite de {MAX_ABOVE} camadas acima do chão ou {MAX_FLOOR} abaixo dele")

    used = Counter(cells)
    if root.get("Entities"):
        report("AVISO", path, f"tem {len(root['Entities'])} entidades (quadros, suportes, animais), que o mod não copia")
    tiles = root.get("BlockEntities") or []
    filled = [t for t in tiles if isinstance(t, dict) and set(t) - {"Id", "id", "Pos", "x", "y", "z", "keepPacked"}]
    if filled:
        report("AVISO", path, f"{len(filled)} blocos têm conteúdo (texto de placa, itens de baú), que o mod não copia")
    if not any(name and name.endswith("_door") and used[i] for i, name in enumerate(names)):
        report("AVISO", path, "não tem nenhuma porta")

    is_air = [name in AIR for name in names]
    solid = bytearray(not is_air[c] for c in cells)
    if not any(solid):
        report("ERRO", path, "está vazio")
        return
    groups = loose_groups(solid, width, length)
    if groups:
        listed = "; ".join(f"{count} bloco(s) perto de {list(where)}" for count, where in groups[:5])
        report("AVISO", path, f"{len(groups)} grupo(s) soltos no ar: {listed}")
    if sheet.get("door"):
        x, y, z = sheet["door"]
        at = (y * length + z) * width + x
        layer = width * length
        above = [cells[at + layer * i] for i in (1, 2) if at + layer * i < len(cells)]
        blocked = [names[c] for c in above if not is_air[c] and not re.search("_door|_carpet|_gate$", names[c] or "")]
        if not solid[at]:
            report("ERRO", sheet["path"], f'"entrada" {sheet["door"]} é ar; indique o bloco de chão onde se pisa')
        if blocked:
            report("ERRO", sheet["path"], f'há {blocked[0]} em cima da "entrada" {sheet["door"]}')


# ---------------------------------------------------------------- imagens e textos

def read_json(path):
    def unique(pairs):
        keys = [k for k, _ in pairs]
        for key in {k for k in keys if keys.count(k) > 1}:
            report("ERRO", path, f"a chave {key} aparece duas vezes")
        return dict(pairs)

    try:
        return json.loads(path.read_text(encoding="utf-8"), object_pairs_hook=unique)
    except (OSError, ValueError) as error:
        report("ERRO", path, f"JSON inválido: {error}")
        return None


def png_size(path):
    with open(path, "rb") as file:
        head = file.read(24)
    if head[:8] != b"\x89PNG\r\n\x1a\n" or head[12:16] != b"IHDR":
        return None
    return struct.unpack(">II", head[16:24])


def check_images():
    for path in sorted((DELIVERIES / "imagens").rglob("*")):
        if path.is_dir() or path.suffix.lower() == ".md" or path.name == ".gitkeep":
            continue
        size = png_size(path) if path.suffix.lower() == ".png" else None
        if size is None:
            report("ERRO", path, "deve ser um arquivo PNG de verdade")
        elif "skins" in path.parts and size not in ((64, 64), (128, 128), (192, 192)):
            report("ERRO", path, f"skin de {size[0]}x{size[1]}; use 64x64")


def placeholders(text):
    return Counter(re.findall(r"%(?:\d+\$)?[sd]", text))


def check_language():
    names = read_json(NAMES)
    portuguese = read_json(LANG / "pt_br.json")
    english = read_json(LANG / "en_us.json")
    for path, table in ((NAMES, names), (LANG / "pt_br.json", portuguese), (LANG / "en_us.json", english)):
        if table is None:
            return
        for key, value in table.items():
            if not isinstance(value, str) or not value.strip():
                report("ERRO", path, f"{key} está vazio ou não é um texto")
                return

    source = (JAVA / "village/Names.java").read_text(encoding="utf-8")
    root = "nome.projetoshinobi."
    code_names = {const: root + key for const, key in re.findall(r'\b([A-Z_]+) = ROOT \+ "([^"]+)"', source)
                  if not const.startswith("OLD_")}
    looks = (JAVA / "npc/NpcLook.java").read_text(encoding="utf-8")
    ninjas = re.search(r"NINJAS = java\.util\.List\.of\(([^)]*)\)", looks)[1]
    wanted = set(code_names.values()) | {f"{root}npc.{n.strip().lower()}" for n in ninjas.split(",")}
    for key in sorted(wanted - names.keys()):
        report("ERRO", NAMES, f"falta a chave {key}, usada pelo código")
    for key in sorted(names.keys() - wanted):
        report("AVISO", NAMES, f"a chave {key} não é usada pelo código")

    arguments = len(re.findall(r"\w+", re.search(r"DIALOGUE_ARGS = \{([^}]*)\}", source)[1]))
    for key in sorted(portuguese.keys() ^ english.keys()):
        missing = "en_us.json" if key in portuguese else "pt_br.json"
        report("ERRO", LANG / missing, f"falta a chave {key}")
    for key in sorted(portuguese.keys() & english.keys()):
        if ".fala" not in key and placeholders(portuguese[key]) != placeholders(english[key]):
            report("ERRO", LANG / "pt_br.json", f"{key} usa marcadores (%s) diferentes do en_us.json")
        if ".fala" not in key:
            continue
        for path, table in ((LANG / "pt_br.json", portuguese), (LANG / "en_us.json", english)):
            for number in re.findall(r"%(\d+)\$s", table[key]):
                if not 1 <= int(number) <= arguments:
                    report("ERRO", path, f"{key} usa %{number}$s, mas só existem de 1 a {arguments}")
            if re.search(r"%(?!\d+\$s|%)", table[key]):
                report("ERRO", path, f"{key} tem um % solto; use %1$s a %{arguments}$s, ou %% para o sinal")
    for look, lines in re.findall(r"^    ([A-Z_]+)\((\d+)", looks, re.M):
        role = f"npc.projetoshinobi.{look.lower()}"
        for key in [role] + [f"{role}.fala{i + 1}" for i in range(int(lines))]:
            if key not in portuguese:
                report("ERRO", LANG / "pt_br.json", f"falta a chave {key}")


def check_supports():
    """Cada peça em pé tem de descer de verdade: a base do modelo fica na altura do apoio que o estado diz."""
    assets = ROOT / "src/main/resources/assets/projetoshinobi"
    drops = {"cheio": 0, "mesa": -7, "laje": -8}
    code = (ROOT / "src/main/java/com/projetoshinobi/registry/ModBlocks.java").read_text(encoding="utf-8")
    names = re.findall(r'(?:standing|lantern)\("(\w+)"', code) + re.findall(r'"(\w+)",\s*p -> new (?:Standing|Screen)Block', code)
    for name in names + re.findall(r'tall\("(\w+)", false', code):
        path = assets / f"blockstates/{name}.json"
        found = set()
        for key, value in json.loads(path.read_text(encoding="utf-8"))["variants"].items():
            state = dict(part.split("=") for part in key.split(",") if part)
            if state.get("hanging") == "true":
                continue
            support = state.get("apoio")
            found.add(support)
            if support not in drops or state.get("half") == "upper":
                continue
            model = json.loads((assets / "models/block" / (value["model"].split("/")[1] + ".json")).read_text(encoding="utf-8"))
            base = min(element["from"][1] for element in model["elements"])
            if abs(base - drops[support]) > 0.01:
                report("ERRO", path, f"{key}: a base do modelo está em {base}, e devia estar em {drops[support]}")
        if found != set(drops):
            report("ERRO", path, "faltam os modelos de apoio; rode tools/gerar_decoracao.py")


def main():
    if len(sys.argv) > 1:
        buildings = [Path(a).resolve() for a in sys.argv[1:]]
    else:
        # As que já estão no jogo foram conferidas na entrega e são tratadas pelo código que as lê.
        buildings = sorted((DELIVERIES / "construcoes").rglob("*.schem"))
        for path in sorted((DELIVERIES / "construcoes").rglob("*")):
            if path.suffix.lower() in (".schematic", ".litematic", ".nbt"):
                report("ERRO", path, "formato não aceito; entregue em .schem (Sponge versão 2)")
        check_images()
        check_language()
        check_supports()
    known = load_blocks()
    for path in buildings:
        check_building(path, known)
    print("Encontrei erros." if errors else "Sem erros.")
    return 1 if errors else 0


if __name__ == "__main__":
    sys.exit(main())
