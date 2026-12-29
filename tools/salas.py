"""Peças de cada setor da mansão, com frente ao norte."""
from PIL import Image, ImageDraw

RANKS = {
    "d": ("#40816e", (14, 9, 9, 9, 14), "green"),
    "c": ("#356692", (15, 8, 8, 8, 15), "blue"),
    "b": ("#b57a2a", (14, 9, 14, 9, 14), "yellow"),
    "a": ("#ad3830", (6, 9, 15, 9, 9), "red"),
    "s": ("#69385d", (15, 8, 15, 1, 15), "purple"),
}
INK, RICE, GOLD = "#31212a", "#fff0c0", "#eaba67"


def textures(t):
    for rank, (color, glyph, _) in RANKS.items():
        im = Image.new("RGB", (32, 32), INK)
        d = ImageDraw.Draw(im)
        d.rectangle((1, 1, 30, 30), color, GOLD)
        d.rectangle((4, 2, 27, 28), outline=INK)
        for j, bits in enumerate(glyph):
            for i in range(4):
                if bits & (8 >> i):
                    x, y = 8 + 4*i, 5 + 4*j
                    d.rectangle((x+1, y+1, x+4, y+4), INK)
                    d.rectangle((x, y, x+3, y+3), RICE)
        for x in (2, 28):
            for y in (3, 26):
                d.rectangle((x, y, x+1, y+1), GOLD)
        t["classe_" + rank] = im

    im = Image.new("RGB", (32, 32), "#122b33")
    d = ImageDraw.Draw(im)
    for i in range(0, 32, 4):
        d.line((i, 0, i, 31), "#235151")
        d.line((0, i, 31, i), "#235151")
    d.line([(0,17),(6,17),(8,14),(10,19),(13,4),(16,26),(18,17),(22,17),(25,13),(27,17),(31,17)], "#82ffbe", 2)
    d.rectangle((2, 2, 6, 4), "#ff965d")
    t["pulso"] = im

    im = Image.new("RGB", (32, 32), "#e5cca1")
    d = ImageDraw.Draw(im)
    for x in (2, 5, 8, 23, 26, 29):
        for y in range(4, 27, 4):
            d.rectangle((x, y, x+1, y+1+(x+y)%2), "#614532")
    for r in (6, 4):
        d.ellipse((15-r, 15-r, 15+r, 15+r), outline="#9d3927")
    d.polygon([(15,10),(17,15),(15,20),(13,15)], INK)
    d.rectangle((22, 24, 27, 29), outline="#b73222", width=2)
    t["selo_tinta"] = im

    # Mapa de exercício em três seções, com curso de água e formação de três equipes.
    im = Image.new("RGB", (96, 32), "#1d413b")
    d = ImageDraw.Draw(im)
    for x in (2, 6, 11, 20, 24, 73, 88):
        d.line((x, 4, x+2, 1, x+4, 4), RICE)
    d.line((0,24,18,18,39,23,56,10,77,15,95,8), "#83bfc7", 2)
    for x, y in [(16,10),(46,24),(81,21)]:
        d.line((x,y,46,8), GOLD)
        for u,v in [(0,0),(-4,4),(4,4)]:
            d.ellipse((x+u-1,y+v-1,x+u+1,y+v+1), RICE)
    d.ellipse((43,5,49,11), outline="#ff937a", width=2)
    for i in range(3):
        t["formacao_" + str(i)] = im.crop((32*i, 0, 32*i+32, 32))


def models(m, b):
    for rank in RANKS:
        m["missao_" + rank] = [
            b(0,0,3,16,16,16,"laca"), b(0,0,2,16,16,3,"cedro",north="classe_"+rank),
            b(0,0,1,16,1,3,"latao"), b(0,15,1,16,16,3,"latao")]
    for i in range(3):
        m["formacao_"+str(i)] = [b(0,0,0,16,16,16,"laca",north="formacao_"+str(i))]
    rack = [b(0,0,14,16,16,16,"laca")]
    for x in (0, 15):
        rack.append(b(x,0,1,x+1,16,14,"cedro"))
    for y in (0, 5, 10, 15):
        rack.append(b(1,y,1,15,y+1,14,"cedro"))
    for j, band in enumerate(("tecido_indigo","tecido_vermelho","folhas")):
        y = 1+5*j
        for x in (2, 6, 10):
            z = 1+(x+j)%3
            rack.extend([b(x,y,z+1,x+3,y+3,14,"papel"),
                         b(x,y,z,x+3,y+3,z+1,band), b(x+1,y+1,z-.2,x+2,y+2,z,"latao")])
    m["nicho_rolos"] = rack
    m["cofre_selado"] = [b(0,0,2,16,16,16,"ferro"), b(1,1,1,15,15,2,"tecido_indigo"),
        b(4,4,0,12,12,1,"cobre",north="disco"), b(12,1,0,14,7,1,"papel_vermelho",north="papel_vermelho_emblema")
    ] + [b(0,y,0,3,y+2,2,"latao") for y in (2,12)]
    m["rolo_aberto"] = [b(2,0,2,14,.5,14,"papel",up="selo_tinta")]
    for x in (1,13):
        m["rolo_aberto"].extend([b(x,0,1,x+2,2,2,"laca"), b(x,0,14,x+2,2,15,"laca"), b(x,0,3,x+2,2,13,"papel"),
                                  b(x,0,2,x+2,2,3,"cobre"), b(x,0,13,x+2,2,14,"cobre")])
    m["monitor_pulso"] = [b(1,0,2,15,12,14,"marfim"), b(2,3,1,14,11,2,"ferro"),
        b(3,4,.8,13,10,1,"ferro",8,north="pulso"), b(2,1,1,7,2,2,"ferro"),
        b(10,1,1,11,2,2,"neon",6), b(12,1,1,14,2,2,"folhas")]
    m["chaleira"] = [b(2,0,2,14,2,14,"laca"), b(4,2,4,12,3,12,"ambar",9),
        b(3,3,3,13,8,13,"ferro"), b(4,8,4,12,9,12,"cobre"), b(7,9,7,9,10,9,"latao"),
        b(1,5,6,3,9,10,"ferro"), b(0,8,7,2,10,9,"latao"), b(7,12,2,9,13,14,"laca"),
        b(7,7,2,9,12,3,"cobre"), b(7,7,13,9,12,14,"cobre")]
    m["tinteiro"] = [b(1,0,2,15,1,13,"cedro"), b(3,1,4,8,2,11,"ferro"),
        b(4,2,5,7,2.2,10,"laca"), b(10,1,6,14,6,10,"tecido_indigo"),
        b(10,6,6,14,7,10,"latao"), b(11,7,7,12,14,8,"cedro"), b(12,7,8,13,12,9,"laca"),
        b(2,1,2,10,1.7,3,"latao"), b(10,1,2,13,1.7,3,"ferro")]
    m["campo_tatico"] = [b(0,0,0,16,2,16,"cedro",up="malha"), b(7,2,0,9,2.2,16,"ciano"),
        b(5,2.2,7,11,3,9,"laca"), b(3,2,10,6,4,15,"folhas"), b(1,2,12,5,5,14,"folhas")]
    for x,z,color in [(2,3,"tecido_indigo"),(4,5,"tecido_indigo"),(12,10,"tecido_vermelho"),(13,13,"tecido_vermelho")]:
        m["campo_tatico"].extend([b(x,2,z,x+1,7,z+1,"latao"), b(x+1,5,z,x+3,7,z+.5,color)])
