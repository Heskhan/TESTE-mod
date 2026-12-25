"""Modelos 3D das armas e aparencias dos NPCs. Rodar na raiz do repositorio."""
import json, pathlib, random
from PIL import Image

A = pathlib.Path('src/main/resources/assets/vharok')
def dump(p, d):
    p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(d, indent=1) + '\n')

# ---------------- armas 3D ----------------
GRIP, GRIP2, IRON, EDGE, DARK, GOLD, RED, PURPLE, GREEN, BLUE, LEATHER, CLOTH, BONE, LAV = range(14)
PALETTE = [(110,75,45),(70,48,30),(165,170,182),(228,233,242),(70,72,82),(222,180,70),(196,52,62),
           (150,66,205),(84,180,92),(90,160,245),(176,138,96),(235,222,196),(214,205,180),(190,110,240)]

def b(x, y, z, w, h, d, c):
    """caixa centrada em x,z = 8 quando x/z sao os centros"""
    return (8+x-w/2, y, 8+z-d/2, 8+x+w/2, y+h, 8+z+d/2, c)

def grip(length=6.0, wrap=GRIP, pommel=DARK, y=-1.0):
    out = [b(0, y, 0, 1.2, length, 1.2, wrap), b(0, y-1.2, 0, 2, 1.4, 2, pommel)]
    out += [b(0, y+1+i*1.6, 0, 1.4, 0.5, 1.4, GRIP2) for i in range(int((length-1)//1.6))]
    return out

def blade(y, length, width, face=IRON, edge=EDGE, thick=0.7):
    return [b(0, y, 0, width, length, thick, face), b(-width/2-0.25, y, 0, 0.5, length-0.6, 0.35, edge),
            b(width/2+0.25, y, 0, 0.5, length-0.6, 0.35, edge), b(0, y, 0, 0.5, length-1, thick+0.25, DARK),
            b(0, y+length, 0, width*0.65, 1.2, thick, face), b(0, y+length+1.2, 0, width*0.3, 1.1, thick, edge)]

def weapon(i):
    if i == 'longsword':
        return grip() + [b(0,5,0,6,1.1,1.6,DARK)] + blade(6.1, 14, 2.2)
    if i == 'greatsword':
        return grip(8, pommel=IRON, y=-3) + [b(0,5,0,9,1.4,1.8,DARK), b(-4.5,6.4,0,1,2,1.2,DARK), b(4.5,6.4,0,1,2,1.2,DARK)] + blade(6.4, 18, 3.4, thick=0.9)
    if i == 'rapier':
        return grip(5, pommel=GOLD) + [b(0,4,0,4.5,0.6,4.5,GOLD), b(-2,0,0,0.5,4,0.5,GOLD), b(-1,0,0,2,0.5,0.5,GOLD), b(0,4.6,0,0.8,17,0.8,EDGE), b(0,21.6,0,0.4,2,0.4,EDGE)]
    if i == 'dagger':
        return grip(5, wrap=GRIP2, pommel=PURPLE) + [b(0,4,0,4,1,1.4,DARK)] + blade(5, 6.5, 1.8, face=PURPLE, edge=LAV)
    if i == 'oath_blade':
        return grip(wrap=CLOTH, pommel=GOLD) + [b(0,5,0,7,1.3,1.6,GOLD), b(-3.5,6.3,0,1,1.6,1,GOLD), b(3.5,6.3,0,1,1.6,1,GOLD), b(0,5.2,0,1.6,0.9,2.2,BLUE)] + blade(6.3, 15, 2.6, face=CLOTH, edge=GOLD)
    if i == 'pact_blade':
        out = grip(wrap=DARK, pommel=RED) + [b(-1.6,5,0,3,1,1.4,DARK), b(1.6,5,0,3,1,1.4,DARK), b(0,4.8,0,1.4,1.4,2,RED)]
        for n, x in enumerate((0, 0.2, 0.6, 1.1, 1.7, 2.3, 3.0)):
            out += [b(x, 6+n*2.2, 0, 2.6-n*0.25, 2.3, 0.7, PURPLE), b(x-1.4+n*0.12, 6+n*2.2, 0, 0.5, 2.3, 0.35, LAV)]
        return out
    if i == 'greataxe':
        out = [b(0,-4,0,1.4,23,1.4,GRIP), b(0,-5.2,0,2,1.4,2,DARK), b(0,12,0,2,6,2,DARK), b(0,19,0,1,3,1,EDGE)]
        for s in (-1, 1):
            out += [b(s*2, 13, 0, 2.4, 4, 0.9, IRON), b(s*3.8, 12, 0, 1.4, 6, 0.8, IRON), b(s*5, 11, 0, 1.2, 8, 0.6, RED), b(s*5.9, 11.8, 0, 0.6, 6.4, 0.35, EDGE)]
        return out
    if i == 'war_mace':
        out = [b(0,-2,0,1.4,15,1.4,GRIP), b(0,-3.2,0,2,1.4,2,GOLD), b(0,11,0,2,1,2,GOLD), b(0,12,0,4,5,4,GOLD), b(0,17,0,2,1,2,CLOTH), b(0,18,0,1,2,1,EDGE)]
        for x, z in ((2.6,0),(-2.6,0),(0,2.6),(0,-2.6)):
            out += [b(x, 12.8, z, 1.4 if x else 1, 3.4, 1.4 if z else 1, EDGE)]
        return out
    if i == 'hunting_spear':
        return [b(0,-6,0,1,26,1,GRIP), b(0,17,0,1.8,1,1.8,LEATHER), b(0,18,0,2.6,3,0.8,IRON), b(0,21,0,1.6,2,0.6,IRON), b(0,23,0,0.7,1.5,0.5,EDGE),
                b(1.1,14.5,0,0.5,2.8,0.5,RED), b(-1.1,15.3,0,0.5,2,0.5,GREEN)]
    if i == 'druid_staff':
        return [b(0,-6,0,1.3,23,1.3,GRIP), b(-1.4,16,0,1,5,1,GRIP2), b(1.4,16,0,1,6,1,GRIP2), b(0,16,0,3.6,1,1.2,GRIP2), b(1,22,0,1.6,0.9,0.9,GRIP2),
                b(0,18,0,1.8,2.2,1.8,GREEN), b(-2.4,20,0,2,1.2,0.3,GREEN), b(2.6,19,0,1.6,1,0.3,GREEN), b(-0.8,6,0.9,1.6,1,0.3,GREEN), b(0.9,10,-0.9,1.6,1,0.3,GREEN)]
    if i == 'wizard_staff':
        return [b(0,-6,0,1.2,23,1.2,GRIP2), b(0,-6.8,0,1.8,1,1.8,GOLD), b(0,16,0,3.4,1,3.4,GOLD), b(-1.6,17,0,0.7,4,0.7,GOLD), b(1.6,17,0,0.7,4,0.7,GOLD),
                b(0,18,0,2.2,3,2.2,BLUE), b(0,21,0,1.2,1.2,1.2,EDGE), b(0,8,0,1.6,0.6,1.6,GOLD)]
    if i == 'sorcerer_focus':
        return [b(0,-2,0,1.2,8,1.2,GRIP2), b(0,-3,0,2,1.2,2,GOLD), b(0,6,0,3,1,3,GOLD), b(0,7,0,4,4,4,RED), b(0,11,0,2.2,1.4,2.2,RED), b(0,7.8,0,5,2.4,2.4,RED),
                b(-2.4,6.5,2.4,0.6,4,0.6,GOLD), b(2.4,6.5,-2.4,0.6,4,0.6,GOLD), b(0,12.4,0,0.8,1.6,0.8,GOLD)]
    if i == 'katana':
        out = grip(7, wrap=DARK, pommel=GOLD, y=-2) + [b(0,5,0,3.2,0.7,2.6,GOLD)]
        for n in range(8):  # lamina curva
            x = 0.012 * n * n
            out += [b(x, 5.7+n*2.2, 0, 1.3, 2.3, 0.6, IRON), b(x-0.85, 5.7+n*2.2, 0, 0.45, 2.3, 0.3, EDGE)]
        return out + [b(0.75, 23.3, 0, 0.8, 1.2, 0.5, EDGE)]
    if i == 'wakizashi':
        out = grip(5, wrap=DARK, pommel=GOLD) + [b(0,4,0,2.8,0.6,2.2,GOLD)]
        for n in range(5):
            out += [b(0.02*n*n, 4.6+n*2, 0, 1.3, 2.1, 0.6, IRON), b(0.02*n*n-0.85, 4.6+n*2, 0, 0.45, 2.1, 0.3, EDGE)]
        return out
    if i == 'nunchaku':
        out = [b(0,-3,0,1.6,10,1.6,GRIP), b(0,-3.4,0,2,0.8,2,GOLD), b(0,6.6,0,2,0.8,2,DARK)]
        out += [b(0.5+n*0.8, 7.6+(1.6 if n in (1,2) else 0.6 if n in (0,3) else 0), 0, 0.7, 0.9, 0.7, IRON) for n in range(5)]
        return out + [b(4.6,-1,0,1.6,9,1.6,GRIP), b(4.6,-1.4,0,2,0.8,2,GOLD), b(4.6,7.6,0,2,0.8,2,DARK)]
    if i == 'bo_staff':
        return [b(0,-12,0,1.3,36,1.3,GRIP), b(0,-12,0,1.6,2,1.6,DARK), b(0,22,0,1.6,2,1.6,DARK), b(0,1,0,1.7,6,1.7,RED), b(0,-0.2,0,1.9,0.8,1.9,GOLD), b(0,7.4,0,1.9,0.8,1.9,GOLD)]
    if i == 'sai':
        return grip(5, wrap=RED, pommel=IRON) + [b(0,4,0,7,0.9,1,IRON), b(-3.2,4.9,0,0.8,5,0.8,IRON), b(3.2,4.9,0,0.8,5,0.8,IRON),
                b(0,4.9,0,1,12,1,IRON), b(0,16.9,0,0.6,1.6,0.6,EDGE)]
    if i == 'naginata':
        out = [b(0,-10,0,1.2,26,1.2,GRIP2), b(0,-11,0,1.8,1.2,1.8,GOLD), b(0,15,0,2.4,1.2,2.4,GOLD), b(0,11,0,1.5,3,1.5,RED)]
        for n in range(6):
            x = 0.05 * n * n
            out += [b(x, 16.2+n*2, 0, 2.4-n*0.2, 2.1, 0.6, IRON), b(x-1.4+n*0.1, 16.2+n*2, 0, 0.45, 2.1, 0.3, EDGE)]
        return out
    if i == 'war_fan':
        out = [b(0,-2,0,1.2,6,1.2,GRIP2), b(0,-2.6,0,1.8,0.8,1.8,GOLD), b(0,4,0,2.6,1.4,1,DARK)]
        for n, (x, h) in enumerate(((-6,4),(-4,6.5),(-2,8),(0,8.5),(2,8),(4,6.5),(6,4))):
            out += [b(x*0.55, 5, 0, 1.3, h*0.6, 0.6, DARK), b(x, 5+h*0.5, 0, 2.1, h, 0.45, RED), b(x, 5+h*1.5, 0, 2.1, 0.8, 0.55, GOLD)]
        return out
    # manoplas
    out = [b(0,-1,0,4.4,5,4.4,LEATHER), b(0,4,0,5,3,5,CLOTH), b(0,0.4,0,4.6,0.7,4.6,GRIP2), b(0,2.4,0,4.6,0.7,4.6,GRIP2)]
    out += [b(x,7,-1.2,0.9,1.2,1.4,IRON) for x in (-1.8,-0.6,0.6,1.8)]
    return out

DISPLAY = {
 'thirdperson_righthand': {'rotation':[0,-90,10],'translation':[0,4,0.5],'scale':[0.85,0.85,0.85]},
 'thirdperson_lefthand':  {'rotation':[0,90,-10],'translation':[0,4,0.5],'scale':[0.85,0.85,0.85]},
 'firstperson_righthand': {'rotation':[0,-90,-20],'translation':[1.13,1.8,1.13],'scale':[0.5,0.5,0.5]},
 'firstperson_lefthand':  {'rotation':[0,90,20],'translation':[1.13,1.8,1.13],'scale':[0.5,0.5,0.5]},
}
WEAPONS = 'greataxe greatsword longsword rapier dagger handwraps war_mace oath_blade hunting_spear druid_staff sorcerer_focus wizard_staff pact_blade katana wakizashi nunchaku bo_staff sai naginata war_fan'.split()

def weapons():
    tex = Image.new('RGBA', (16, 16))
    for n, c in enumerate(PALETTE): tex.putpixel((n, 0), c + (255,))
    (A/'textures/item').mkdir(parents=True, exist_ok=True); tex.save(A/'textures/item/weapon_palette.png')
    shade = {'down':1,'up':0,'north':0,'south':0,'west':0,'east':0}
    for i in WEAPONS:
        els = []
        for x0,y0,z0,x1,y1,z1,c in weapon(i):
            assert -16 <= min(x0,y0,z0) and max(x1,y1,z1) <= 32, (i, y0, y1)
            face = {'uv':[c+0.25,0.25,c+0.75,0.75],'texture':'#p'}
            els.append({'from':[round(x0,3),round(y0,3),round(z0,3)],'to':[round(x1,3),round(y1,3),round(z1,3)],
                        'faces':{f:face for f in shade}})
        dump(A/f'models/item/{i}_3d.json', {'textures':{'p':'vharok:item/weapon_palette','particle':'vharok:item/weapon_palette'},
             'elements':els, 'display':DISPLAY})
        # icone plano no inventario, no chao e em molduras; 3D na mao
        dump(A/f'items/{i}.json', {'model':{'type':'minecraft:select','property':'minecraft:display_context',
             'cases':[{'when':['gui','ground','fixed'],'model':{'type':'minecraft:model','model':f'vharok:item/{i}'}}],
             'fallback':{'type':'minecraft:model','model':f'vharok:item/{i}_3d'}}})

# ---------------- NPCs ----------------
JOBS = {  # tunica, detalhe, calca, chapeu
 'arauto':((120,30,40),(225,185,70),(45,35,50),'capuz'), 'guarda':((95,100,115),(160,40,45),(55,55,65),'elmo'),
 'ferreiro':((70,55,48),(150,110,70),(50,42,38),'faixa'), 'armeiro':((110,112,120),(70,50,35),(60,55,50),'faixa'),
 'taverneiro':((150,90,55),(235,225,200),(70,50,35),''), 'sacerdote':((225,220,205),(200,165,70),(200,195,180),'capuz'),
 'escriba':((45,60,110),(215,200,160),(35,40,65),'gorro'), 'fazendeiro':((95,120,60),(170,135,80),(85,65,45),'palha'),
 'cacador':((60,85,55),(100,70,45),(75,60,45),'capuz'), 'pescador':((60,100,120),(220,210,180),(65,70,80),'gorro'),
}
RACES = [((232,190,160),(90,55,30),(70,110,170),''), ((190,135,100),(35,25,20),(80,50,30),''),
         ((225,200,175),(225,205,130),(60,140,90),'elfo'), ((88,128,70),(60,90,50),(240,190,40),'saurino')]

def shade(c, f): return tuple(max(0, min(255, int(v*f))) for v in c)

def skin(job, variant):
    tunic, trim, legs, hat = JOBS[job]; flesh, hair, eye, race = RACES[variant]
    rnd = random.Random(f'{job}{variant}')
    im = Image.new('RGBA', (64, 64))
    def rect(x, y, w, h, c, noise=0.07):
        for i in range(x, x+w):
            for j in range(y, y+h): im.putpixel((i, j), shade(c, 1 + rnd.uniform(-noise, noise)) + (255,))
    def part(u, v, w, h, d, c):  # as seis faces de uma caixa
        rect(u+d, v, w*2, d, c); rect(u, v+d, 2*d+2*w, h, c)
    part(0, 0, 8, 8, 8, flesh); part(16, 16, 8, 12, 4, tunic); part(40, 16, 4, 12, 4, tunic); part(0, 16, 4, 12, 4, legs)
    rect(40, 28, 16, 4, flesh); rect(48, 16, 4, 4, tunic)           # maos
    rect(0, 28, 16, 4, shade(legs, 0.55))                           # botas
    rect(16, 28, 24, 2, shade(trim, 0.65)); rect(23, 20, 2, 8, trim) # cinto e gola
    # rosto: frente em (8,8)-(16,16)
    if race != 'saurino':
        rect(8, 0, 8, 8, hair); rect(0, 8, 8, 3, hair); rect(16, 8, 16, 3, hair); rect(24, 11, 8, 3, hair); rect(8, 8, 8, 1, hair)
    else:
        for _ in range(60): rect(rnd.randrange(8, 24), rnd.randrange(0, 8), 1, 1, shade(flesh, 0.7))
        rect(9, 14, 6, 2, shade(flesh, 1.3)); rect(10, 13, 1, 1, (20,30,15)); rect(13, 13, 1, 1, (20,30,15))
    for x in (9, 13):
        rect(x, 11, 2, 1, (240,240,235), 0); rect(x+(1 if x == 9 else 0), 11, 1, 1, eye, 0); rect(x, 10, 2, 1, shade(hair, 0.8))
    if race != 'saurino':
        rect(11, 12, 2, 1, shade(flesh, 0.85)); rect(10, 14, 4, 1, shade(flesh, 0.65))
        if job in ('ferreiro', 'taverneiro', 'escriba') and variant < 2: rect(9, 13, 6, 3, hair); rect(11, 14, 2, 1, shade(flesh, 0.6))
    if race == 'elfo': rect(7, 10, 1, 3, shade(flesh, 0.9)); rect(16, 10, 1, 3, shade(flesh, 0.9))
    # chapeu: camada externa da cabeca, em (32,0)
    if hat:
        c = {'capuz':tunic,'elmo':(150,155,170),'faixa':trim,'palha':(205,175,85),'gorro':shade(trim, 0.9)}[hat]
        rect(40, 0, 8, 8, c)
        h = {'capuz':8,'elmo':4,'faixa':2,'palha':3,'gorro':3}[hat]
        rect(32, 8, 8, h, c); rect(48, 8, 16, h, c); rect(40, 8, 8, 2, c)
        if hat == 'capuz': rect(40, 8, 1, 7, c); rect(47, 8, 1, 7, c)
        if hat == 'elmo': rect(43, 8, 2, 4, shade(c, 0.7))
        if hat == 'palha': rect(32, 10, 32, 1, (150,60,40))
    return im

def npcs():
    d = A/'textures/entity/npc'; d.mkdir(parents=True, exist_ok=True)
    for job in JOBS:
        for v in range(len(RACES)): skin(job, v).save(d/f'{job}_{v}.png')

if __name__ == '__main__':
    weapons(); npcs()
