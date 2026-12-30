"""Detalhes de escritório e lazer. As medidas usam dezesseis avos de bloco."""
from PIL import Image, ImageDraw
import math

IRON, RED, GOLD, PAPER = "#232028", "#b73926", "#e2ac58", "#ffedbe"


def textures(t):
    for key in ("disco", "manometro", "grade_ventilador"):
        fan = key == "grade_ventilador"
        im = Image.new("RGBA",(16,16),(0,0,0,0) if fan else IRON)
        d = ImageDraw.Draw(im)
        d.ellipse((0,0,15,15),fill=None if fan else PAPER,outline=GOLD)
        if fan:
            for i in range(3):
                d.pieslice((1,1,14,14),i*120,i*120+64,fill="#4a887b")
            d.ellipse((3,3,12,12),outline=IRON)
        for i in range(10):
            a = i*math.pi/5
            x, y = round(7.5+6*math.cos(a)),round(7.5+6*math.sin(a))
            if fan:
                d.line((8,8,x,y),IRON)
            else:
                d.rectangle((x-1,y-1,x,y),IRON)
        if key=="manometro":
            d.line((8,8,11,3),RED,2)
        else:
            d.ellipse((5,5,10,10),fill=GOLD,outline=IRON)
        t[key] = im
    im=Image.new("RGB",(16,16),"#e5b870")
    d=ImageDraw.Draw(im)
    for i in range(0,16,5):
        d.line((i,0,i,15),"#794526")
        d.line((0,i,15,i),"#794526")
    t["malha"] = im
    im=Image.new("RGBA",(16,16))
    d=ImageDraw.Draw(im)
    for x,y in [(2,2),(7,4),(13,1),(12,7),(5,8)]:
        d.line((8,15,x,y),"#4c2f28")
        for u,v in [(x-1,y+1),(x+1,y-1),(x,y)]:
            d.rectangle((u-1,v-1,u+1,v+1),"#f29b97")
            d.point((u,v),PAPER)
    t["ameixeira"] = im


def models(m,b):
    m["telefone"] = [
        b(1,0,2,15,2,14,"laca"), b(2,2,3,14,4,13,"ferro",up="disco"),
        b(2,4,10,5,7,13,"latao"), b(11,4,10,14,7,13,"latao"),
        b(1,7,10,15,9,13,"laca"), b(0,5,7,4,9,12,"ferro"), b(12,5,7,16,9,12,"ferro"),
        b(.5,4.5,6.5,3.5,5,11,"latao"), b(12.5,4.5,6.5,15.5,5,11,"latao")]
    m["datilografa"] = [
        b(1,0,1,15,2,15,"ferro"), b(1,2,8,15,5,15,"tecido_indigo"),
        b(0,5,10,16,7,13,"laca"), b(2,7,11,14,14,11.5,"papel",north="escrito"),
        b(1,5,9,15,6,10,"latao"), b(5,2,1,11,2.5,2,"latao")] + [
        b(x,2,3+2*j,x+1.4,2.6+j*.4,4.3+2*j,"papel") for j in range(3) for x in range(2,14,2)]
    m["ventilador"] = [b(3,0,3,13,1,14,"ferro"), b(4,1,4,12,2,12,"cobre"),
        b(7,2,8,9,10,10,"latao"), b(5,7,7,11,13,13,"tecido_indigo"),
        b(1,2,6,15,16,6.3,"ferro",north="grade_ventilador",south="grade_ventilador")]
    m["arquivo_missoes"] = [b(0,0,1,16,16,16,"cedro")]
    for i,clr in enumerate(["tecido_indigo","folhas","latao","cobre","tecido_vermelho"]):
        y = 1+i*3
        m["arquivo_missoes"] += [b(.5,y,.4,15.5,y+2,1,"laca"),
            b(2,y,0,5,y+2,.4,clr),b(7,y+.5,0,10,y+1.5,.4,"latao"),b(12,y,0,14,y+2,.4,"papel")]
    m["central_pressao"] = [b(0,0,1,16,2,15,"laca"), b(1,2,6,15,13,15,"ferro"),
        b(2,6,5,8,12,6,"latao",north="manometro"),b(9,7,5,14,12,6,"cobre",north="manometro"),
        b(3,2,2,5,6,4,"cobre"),b(4,4,3,13,6,5,"cobre"),b(11,2,2,13,6,4,"cobre"),
        b(6,3,1,10,7,2,"tecido_vermelho",north="mostradores")]
    for x in (2,6,10):
        m["central_pressao"] += [b(x,13,8,x+2,15.5,10,"ambar",glow=8),b(x,15.5,8,x+2,16,10,"latao")]
    m["vaso_ameixeira"] = [b(5,0,5,11,1,11,"latao"),b(4,1,4,12,5,12,"tecido_indigo"),
        b(5,5,5,11,6,11,"marfim"),b(6,6,6,10,7,10,"latao"),
        b(0,7,7,16,17,7.2,"folhas",north="ameixeira",south="ameixeira"),
        b(8,7,1,8.2,16,15,"folhas",east="ameixeira",west="ameixeira")]
    m["shogi"] = [b(0,0,0,16,1,16,"laca")]
    for i in range(3):
        for j in range(3):
            x,z=i*5+.5,j*5+.5
            m["shogi"].append(b(x,1,z,x+5,2,z+5,"cedro",up="malha"))
    for x,z in [(0,0),(2,0),(3,0),(5,0),(8,0),(2,1),(6,1),(0,2),(3,2),(6,2),(8,2),(4,3),(7,3),
                (2,4),(5,5),(1,6),(3,6),(7,6),(1,7),(6,7),(0,8),(2,8),(4,8),(6,8),(8,8)]:
        u,v=0.8+x*5/3,0.8+z*5/3
        m["shogi"].append(b(u,2,v,u+1.1,2.6,v+1.1,"papel" if z>3 else "cedro"))
        m["shogi"].append(b(u+.35,2.6,v+.25,u+.75,2.7,v+.85,"laca" if z>3 else "papel"))
