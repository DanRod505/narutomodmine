"""Blocos da Academia. Frente norte, medidas em dezesseis avos de bloco."""
from copy import deepcopy
from random import Random
from PIL import Image, ImageDraw

INK, RED, GOLD, PAPER = "#392930", "#a83429", "#c99448", "#fff0cd"


def textures(t):
    # Faixa de dez algarismos, recortados por UV nos modelos da prova.
    im = Image.new("RGB",(80, 80), PAPER)
    d = ImageDraw.Draw(im)
    for i, bits in enumerate(("111101101101111", "010110010010111", "111001111100111",
                              "111001111001111", "101101111001001", "111100111001111",
                              "111100111101111", "111001010010010", "111101111101111",
                              "111101111001111")):
        for j, val in enumerate(bits):
            if val == "1":
                x, y = 8*i + 1 + 2*(j%3), 1 + 2*(j//3)
                d.rectangle((x,y,x+1,y+1), RED)
    t["numerais"] = im
    rng = Random(260190)
    for name, base in [("faia", (205,158,105)), ("bordo", (235,196,138))]:
        im = Image.new("RGB", (32,32))
        for y in range(32):
            delta = rng.randint(-7,7)
            for x in range(32):
                if rng.random() < .12:
                    delta = rng.randint(-10,8)
                im.putpixel((x,y), tuple(v+delta for v in base))
        t[name] = im
    im = t["bordo"].copy()
    d = ImageDraw.Draw(im)
    d.rectangle((0,0,31,31), outline="#81614c")
    t["forro"] = im
    im = Image.new("RGBA", (32,32), (0,0,0,0))
    d = ImageDraw.Draw(im)
    d.rectangle((0,0,31,31), outline="#443934")
    d.line((1,1,30,1), "#83716a")
    t["caixilho"] = im
    for name in ("avisos","diploma","turmas","prova","mapa_aula","varal","mostruario",
                 "pinheiro","estudo","branco","andar_1","andar_2","andar_3"):
        im = Image.new("RGB", (32,32), PAPER)
        d = ImageDraw.Draw(im)
        line, rect = d.line, d.rectangle
        if name.startswith("andar"):
            i = int(name[-1])
            rect((0,0,31,31), ["#983129","#245759","#34456b"][i-1], GOLD, 2)
            for y in range(15-4*(i-1),16+4*(i-1),8):
                rect((7,y-1,24,y+1), PAPER)
            line((3,15,5,13,5,17,3,15), GOLD)
            line((28,15,26,13,26,17,28,15), GOLD)
        elif name in ("pinheiro","estudo","branco"):
            if name != "branco":
                full = name == "pinheiro"
                if full:
                    im.paste("#bcd8df",(0,0,32,22))
                    d.ellipse((18,3,27,12),fill=RED)
                for y, color in [(18,"#798f9b"),(23,"#425d6b")]:
                    pts = [(0,y),(8,y-7),(16,y),(24,y-4),(31,y)]
                    if full:
                        d.polygon(pts+[(31,30),(0,30)],color)
                    else:
                        line(pts,"#706362")
                line((0,29,7,26,13,26,25,31),INK,2)
                line((8,26,10,19,7,14,10,7),INK,2)
                for x,y in [(9,7),(6,13),(13,16),(6,21)]:
                    d.ellipse((x-5,y-2,x+5,y+1), "#244d45" if full else None, INK)
                rect((26,24,28,28),RED)
        elif name == "mostruario":
            rect((0,0,31,31),"#463034",GOLD)
            for x in (6,14):
                d.ellipse((x-2,3,x+2,7),outline="#c4beb4")
                line((x,8,x,15),"#a52f26",3)
                line((x-3,15,x+3,15),GOLD)
                d.polygon([(x,16),(x+3,19),(x,29),(x-3,19)],"#8e9ca5")
                line((x,17,x,26),PAPER)
            for y in (9,23):
                d.polygon([(24,y-6),(26,y-2),(30,y),(26,y+2),(24,y+6),(22,y+2),(18,y),(22,y-2)],"#ced9da")
                rect((23,y-1,25,y+1),INK)
        elif name == "mapa_aula":
            rect((0,0,31,31),"#c8c59c",INK)
            for _ in range(45):
                x,y = rng.randrange(30),rng.randrange(30)
                d.ellipse((x,y,x+3,y+3),"#7c996a")
            line((0,9,9,11,14,17,23,15,31,25),"#468ba4",3)
            line((3,25,13,20,17,7,27,4),RED,2)
            for x,y in [(3,25),(13,20),(17,7),(27,4)]:
                d.ellipse((x-2,y-2,x+2,y+2),PAPER,INK)
        elif name in ("avisos","varal"):
            rect((0,0,31,31),"#345358",GOLD)
            for x,y in [(3,6),(13,5),(22,7)]:
                rect((x,y,x+7,y+18),PAPER)
                if name == "varal":
                    d.ellipse((x+1,y+3,x+4,y+6),RED)
                    line((x,y+14,x+3,y+8,x+7,y+14),INK)
                else:
                    for j in range(4,16,3):
                        line((x+1,y+j,x+rng.randint(3,6),y+j),INK)
                rect((x+2,y-1,x+4,y+1),RED)
            line((1,4,30,4),GOLD)
        elif name == "turmas":
            rect((0,0,31,31),"#214841",GOLD)
            for x in range(4,30,5):
                line((x,4,x,27),PAPER)
            for y in range(4,30,5):
                line((4,y,29,y),PAPER)
            for x,y in [(5,5),(10,10),(20,15),(15,20),(25,5)]:
                rect((x,y,x+3,y+3),GOLD)
        else:
            rect((1,1,30,30),outline=GOLD)
            rect((8,4,23,6),INK)
            for x in range(6,28,4):
                for y in range(10,rng.randrange(18,28),3):
                    rect((x,y,x+1,y+1),INK)
            rect((20,22,26,28),RED)
            rect((22,24,24,26),PAPER)
        t["escola_"+name] = im
    for name in ("pinheiro","estudo","branco"):
        im = t["escola_"+name]
        t[name+"_alto"] = im.crop((0,0,32,21)).resize((32,32), Image.Resampling.NEAREST)
        t[name+"_baixo"] = im.crop((0,21,32,32)).resize((32,32), Image.Resampling.NEAREST)
        del t["escola_"+name]

def models(m,b):
    m["bancada_escolar"] = [b(0,14,0,16,16,16,"bordo"), b(0,0,2,16,14,4,"faia"),
        b(0,0,1,16,1,5,"cedro"), b(1,1,12,3,14,14,"faia"), b(13,1,12,15,14,14,"faia"),
        b(0,0,12,16,1,14,"cedro"), b(0,10,4,16,11,12,"faia")]
    m["banco_escolar"] = [b(0,6,3,16,8,14,"bordo"), b(1,0,4,3,6,13,"faia"),
        b(13,0,4,15,6,13,"faia"), b(3,2,8,13,4,10,"cedro")]
    m["janela_escola"] = [b(0,0,0,16,16,16,"caixilho")]
    m["forro_escola"] = [b(0,0,0,16,16,16,"faia",down="forro")]
    for name in ("avisos","turmas","diploma","mostruario","mapa_aula","varal","andar_1","andar_2","andar_3"):
        m[name] = [b(0,0,0,16,16,16,"laca",north="escola_"+name)]
    m["escaninho"] = [b(0,0,2,16,16,16,"laca")]
    for y in (0,8):
        for x in (0,8):
            m["escaninho"] += [b(x+.4,y+.4,1,x+7.6,y+7.6,2,"faia"),
                b(x+2,y+4,.5,x+6,y+6,1,"papel"), b(x+3,y+2,0,x+5,y+3,1,"ferro")]
    for name in ("caderno","prova"):
        m[name] = [b(2,0,2,12,.6,14,"papel",up="escola_prova" if name=="prova" else "escrito"),
                   b(13,0,3,14,.8,11,"latao"), b(13,0,11,14,.8,12,"ferro")]
        if name == "caderno":
            m[name].append(b(1,0,2,2,1,14,"tecido_indigo"))
    m["giz"] = [b(1,0,6,8,1,10,"ferro"),b(1,1,6,8,3,10,"cedro"),
                b(10,0,6,15,1,7,"marfim"),b(9,0,9,13,1,10,"papel")]
    m["bolsa"] = [b(1,0,4,10,8,13,"tecido_indigo"), b(1,5,3,10,9,4,"laca"),
                  b(4,4,2,7,6,3,"latao"),b(10,0,4,16,1,10,"cedro"),
                  b(11,1,5,15,7,9,"papel"),b(10,7,4,16,8,10,"cedro")]
    m["esteiras"] = []
    for x,y in [(1,0),(9,0),(5,6)]:
        m["esteiras"] += [b(x,y,1,x+6,y+6,15,"tatame",north="malha"),
            b(x-.2,y,5,x+6.2,y+6.2,7,"laca"),b(x-.2,y,10,x+6.2,y+6.2,12,"cobre")]
    m["protetores"] = [b(1,y,3,15,y+3,13,c) for y,c in [(0,"tecido_indigo"),(3,"laca"),(6,"tecido_vermelho")]]
    m["pigmentos"] = [b(1,0,1,15,1,15,"faia"),b(10,1,9,14,6,13,"tecido_indigo"),
                      b(11,6,10,12,10,11,"cedro"),b(12,6,11,13,9,12,"laca")]
    for i,c in enumerate(("tecido_vermelho","latao","folhas","tecido_indigo","marfim","ferro")):
        x,z = 2+4*(i%3),2+4*(i//3)
        m["pigmentos"].append(b(x,1,z,x+3,3,z+3,c))
    m["bandeja"] = [b(1,0,2,15,1,14,"ferro"),b(2,1,4,8,3,12,"marfim"),b(4,3,5,6,3.2,11,"papel_vermelho"),
                    b(2,3.2,7,8,3.4,9,"papel_vermelho")]
    for x,z in [(9,4),(11,9)]:
        m["bandeja"] += [b(x,1,z,x+3,5,z+3,"cobre"),b(x+.5,5,z+.5,x+2.5,6,z+2.5,"papel")]
    m["soro"] = {"lower":[b(2,0,3,14,1,13,"ferro"), b(7,1,7,9,16,9,"ferro"),b(4,9,7,4.5,16,7.5,"papel")],
        "upper":[b(7,0,7,9,15,9,"ferro"), b(3,14,6,13,15,7,"ferro"),
                 b(3,6,6,7,14,8,"marfim"), b(3,6,5.8,7,10,6,"ciano"), b(4,0,7,4.5,6,7.5,"papel")]}
    m["cortina_leito"] = {}
    for part in ("lower","upper"):
        strips = [b(x,1 if part=="lower" else 0,7+(x//2)%2,x+2,16 if part=="lower" else 15,
                    9+(x//2)%2,"marfim") for x in range(0,16,2)]
        strips.append(b(0,15,6,16,16,11,"ferro") if part=="upper" else b(0,0,6,16,1,11,"tecido_indigo"))
        m["cortina_leito"][part] = strips
    for name in ("pinheiro","estudo","branco"):
        parts = deepcopy(m["cavalete"])
        for half, end in [("lower","baixo"),("upper","alto")]:
            for e in parts[half]:
                face = e["faces"]["north"]
                if face["texture"] == "#pintura_"+end:
                    face["texture"] = "#"+name+"_"+end
        m["cavalete_"+name] = parts
