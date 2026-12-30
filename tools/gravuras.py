"""Gravuras originais e cartas esquemáticas da planta V2 para o catálogo de pinturas."""
import csv
import json
import math
import random
from pathlib import Path

from PIL import Image, ImageDraw

DOC = Path("docs/mundo")
ART = Path("src/main/resources/assets/projetoshinobi/textures/painting")
GOLD, INK, RED, PAPER = "#edbd6d", "#273440", "#b63c28", "#f8e1ac"
TITLES = {
    "serra": ("Lua sobre os cedros", "Moon over the Cedars"),
    "poente": ("A ponte das caldeiras", "Boiler Bridge"),
    "planta": ("Planta da vila", "Village Plan"),
    "rotas": ("Carta das quinze regiões", "Chart of the Fifteen Regions"),
}


def finish(im):
    w, h = im.size
    d = ImageDraw.Draw(im)
    for i, color in enumerate(["#291e23", "#6f382a", "#482828", GOLD, "#37282b", "#f6d799"]):
        d.rectangle((i, i, w-i-1, h-i-1), outline=color)
    for x, dx in [(2, 1), (w-3, -1)]:
        for y, dy in [(2, 1), (h-3, -1)]:
            d.line([(x+9*dx,y), (x,y), (x,y+9*dy)], GOLD, 2)
            d.point((x,y), INK)
    rng = random.Random(91)
    im.putdata([tuple(max(0, min(255, c+n)) for c in rgb)
                for rgb in im.getdata() for n in [rng.randint(-5, 5)]])
    return im


def landscape(night):
    rng = random.Random(121 if night else 227)
    w, h = 224, 96
    im = Image.new("RGB", (w, h))
    d = ImageDraw.Draw(im)
    sky, mist = ((24,42,85), (128,202,201)) if night else ((181,68,60), (255,222,138))
    for y in range(h):
        f = min(1, y/65)
        d.line((0,y,w,y), tuple(round(a*(1-f)+b*f) for a,b in zip(sky, mist)))
    sun = 146 if night else 70
    d.ellipse((sun-16,13,sun+16,45), fill="#fff3c9")
    for i in range(26):
        x, y = rng.randrange(10,211), rng.randrange(10,46)
        d.line((x,y,x+rng.randint(4,31),y), "#85b7c4" if night else "#ffca88")
    for i, col in enumerate(["#547e99","#345573","#243951"] if night else ["#db8258","#a14a40","#653843"]):
        pts = [(x,round(48+i*9+9*math.sin(x/18+2*i)+4*math.sin(x/5)+rng.uniform(-2,2))) for x in range(w)]
        d.polygon(pts+[(w,h),(0,h)], col)
    d.rectangle((0,71,w,h), "#568aa0" if night else "#d57954")
    for i in range(100):
        x, y = rng.randrange(w), rng.randrange(72,91)
        d.line((x,y,x+rng.randint(2,12),y), PAPER if abs(x-sun)<17 else "#36546a" if night else "#ffb462")
    dark = "#141f34" if night else "#382633"
    if night:
        # Três beirais curvos sobre a encosta.
        d.line((63,10,63,72),dark,2)
        for i in range(3):
            y, r = 24+13*i, 15+5*i
            d.rectangle((63-r+7,y,63+r-7,y+18),dark)
            for x in range(63-r+9,63+r-7,4):
                d.rectangle((x,y+6,x+1,y+10),GOLD)
            d.polygon([(63-r,y),(63-r+3,y+5),(63+r-3,y+5),(63+r,y),(69,y-3),(63,y-8),(57,y-3)],dark)
            d.line([(63-r,y),(63-r+4,y+3),(63+r-4,y+3),(63+r,y)],"#759eb0")
        d.polygon([(0,62),(70,65),(102,88),(0,96)],dark)
    else:
        for x in range(9,220,22):
            d.rectangle((x,59,x+4,78),dark)
            d.line((x,58,x+21,70),dark,2)
            d.line((x,70,x+21,58),dark,2)
        d.rectangle((0,56,224,60),dark)
        for x,y,r in [(146,36,11),(170,22,5),(187,40,14),(134,31,3)]:
            d.rectangle((x-r,y,x+r,70),dark)
            d.ellipse((x-r,y-7,x+r,y+5),dark)
            d.line((x-r-2,y+2,x+r+2,y+2),GOLD)
            for j in range(x-r+1,x+r,4):
                d.line((j,y+7,j,y+9),GOLD)
        for x in range(20,125,25):
            d.line((x,46,x,56),dark,2)
            d.line((x,47,x+5,47),dark)
            d.rectangle((x+3,48,x+5,51),PAPER)
    for x in [9,16,25,33,192,205,212,219]:
        ht = rng.randrange(28,65) if night or x < 40 else rng.randrange(16,28)
        for y in range(92-ht,92,5):
            r = round((y-92+ht)*.25)+3
            d.polygon([(x,y-5),(x-r,y+6),(x,y+4),(x+r,y+6)],dark)
    for x,y in [(98,25),(110,20),(116,28)]:
        d.line([(x-3,y-1),(x,y+1),(x+3,y-2)],dark)
    d.rectangle((w-21,10,w-12,23),RED)
    d.line([(w-19,12),(w-14,12),(w-14,20),(w-17,20),(w-17,15)],PAPER)
    return finish(im)


def rows(name):
    with (DOC / name).open(encoding="utf-8-sig") as f:
        return list(csv.DictReader(f, delimiter=";"))


def chart(city):
    w, h = (224,160) if city else (288,160)
    im = Image.new("RGB",(w,h),PAPER)
    d = ImageDraw.Draw(im)
    for y in range(8,h,12):
        d.line((0,y,w,y),"#dec28e")
    for x in range(8,w,12):
        d.line((x,0,x,h),"#dec28e")
    rng = random.Random(260190)
    if city:
        def project(x,z):
            return round(112+x*.18),round(66+z*.19)
        for i in range(800):
            x,z = rng.randint(-470,470),rng.randint(-250,418)
            u,v = project(x,z)
            if math.hypot(x,z) > 390 or z < -95:
                d.polygon([(u-2,v),(u,v-3),(u+2,v)],"#829362")
            elif z>0:
                d.rectangle((u,v,u+1,v+1),rng.choice(["#cf9e66","#b77d50","#dfac75"]))
        for x in range(55,175,10):
            d.polygon([(x-9,48),(x,24+rng.randint(-4,9)),(x+8,48)],"#82644c")
            d.line([(x-9,48),(x,26),(x+3,39)],"#ba9061",2)
        roads = json.loads((DOC/"vias.json").read_text())[0]
        for col,extra in [(INK,2),("#fff0bc",0)]:
            for points,width in roads:
                d.line([project(x,z) for x,z in points],col,max(1,round(width*.18))+extra)
        for p in rows("konoha.csv"):
            if int(p["ID"]) <= 30:
                u,v = project(int(p["X"])-464,int(p["Z"])-416)
                d.rectangle((u-1,v-1,u+1,v+1),RED)
        d.ellipse((105,63,119,77),RED,INK)
        d.ellipse((109,67,115,73),GOLD)
        title = "KONOHA"
    else:
        # Projeção esquemática dos pontos de planejamento. O relevo é ilustrativo.
        pts = [(int(20+(int(p["X"])+5536)*.028),int(15+(int(p["Z"])+3200)*.012)) for p in rows("regioes.csv")]
        for i,(x,y) in enumerate(pts):
            color = ["#adb27a","#e2b86d","#b88a69","#82a896","#7bb2ae"][i%5]
            for j in range(26):
                u,v = x+rng.randrange(-18,18),y+rng.randrange(-10,10)
                d.ellipse((u-6,v-3,u+6,v+3),color)
        for i,j in [(1,6),(6,5),(6,2),(2,7),(7,0),(5,0),(0,12),(12,3),(0,11),(11,4),(3,9),(9,10),(8,9),(8,0),(13,6),(14,7)]:
            d.line((pts[i],pts[j]),INK,2)
            d.line((pts[i],pts[j]),RED)
        for i,(x,y) in enumerate(pts):
            r=5 if i<5 else 3
            d.ellipse((x-r,y-r,x+r,y+r),RED if i<5 else INK,PAPER)
            d.point((x,y),GOLD)
        for (x,y),s in zip(pts,["KONOHA","SUNA","IWA","KUMO","KIRI"]):
            d.text((x-13,y-18 if s!="KUMO" else y+6),s,INK,stroke_width=1,stroke_fill=PAPER)
        # Cartucho de navegação e ondas no espaço abaixo das rotas.
        for y in range(94,149,8):
            for x in range(11 + (y//8 % 2)*6, 205, 12):
                if y < 120 - x*.10 + 6*math.sin(x/26):
                    continue
                for radius in (6,4,2):
                    d.arc((x-radius, y-radius, x+radius, y+radius),180,360,"#9caa8b")
        d.rounded_rectangle((16,91,139,114),radius=3,fill=INK,outline="#af7140",width=2)
        for x,color,title in [(27,RED,"VILA"),(80,INK,"REGIAO")]:
            d.ellipse((x-4,99,x+4,107),color,PAPER)
            d.text((x+8,96), title, PAPER)
        for x in range(62,95,9):
            y = 24+int(7*math.sin(x*.15))
            d.polygon([(x-7,y+7),(x,y-5),(x+7,y+7)],"#bb8553")
            d.polygon([(x-3,y),(x,y-5),(x+3,y)],"#fff9ce")
        title="260190"
    d.rectangle((10,10,57,26),INK)
    d.text((14,12),title,PAPER)
    x,y=w-21,29
    d.ellipse((x-9,y-9,x+9,y+9),PAPER,INK)
    d.polygon([(x,y-12),(x-4,y+6),(x,y+2),(x+4,y+6)],RED)
    d.text((x-4,y-21),"N",INK)
    return finish(im)


def generate(data, write):
    ART.mkdir(parents=True, exist_ok=True)
    for name in TITLES:
        image = landscape(name=="serra") if name in ("serra","poente") else chart(name=="planta")
        image.save(ART/f"{name}.png", optimize=True)
        write(data/f"painting_variant/{name}.json", {"asset_id":"projetoshinobi:"+name,
              "width":image.width//32, "height":image.height//32,
              "title":{"translate":"painting.projetoshinobi."+name+".title","color":"yellow"}})
