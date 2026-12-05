"""Original deterministic pixel sprites, mineral hides and cuboid lab instruments."""
import math, random
from PIL import Image, ImageDraw, ImageColor
from content import ASSET, write, hid, machines, items

INK='#132834'; IRON='#627d80'; FOAM='#def8e5'; GOLD='#ebad65'; AQUA='#54d8c6'
pal={'still':'#efa368','loom':'#58d8cb','scope':'#a9d6e4','incubator':'#e6bb69','prism':'#c198e9','vivarium':'#a2d987','chamber_frame':'#d2ab78'}
gems={'copper':'#f0a56e','emerald':'#62e3a0','diamond':'#66dff3'}
def tint(c,f):
    return tuple(max(0,min(255,round(v*f))) for v in ImageColor.getrgb(c))
def save(img,path):
    path.parent.mkdir(parents=True,exist_ok=True);img.save(path)
def sprite(name):
    img=Image.new('RGBA',(32,32));d=ImageDraw.Draw(img)
    def poly(points,color): d.polygon(points,fill=color,outline=INK,width=2)
    def jar(col,shape='flask'):
        shapes={'flask':[(11,7),(20,7),(20,13),(25,19),(25,26),(22,29),(8,29),(5,25),(6,19),(11,13)],
                'tube':[(9,6),(22,6),(22,23),(18,28),(13,28),(9,24)],
                'dish':[(3,17),(7,12),(24,12),(29,17),(28,23),(23,27),(8,27),(3,23)]}
        poly(shapes[shape],'#a2c8c3')
        if shape=='dish':
            d.ellipse((5,13,27,23),fill=tint(col,.65),outline=FOAM); d.arc((4,15,27,26),8,168,fill='#5d9296',width=2)
        else:
            d.rectangle((11,17,20,24),fill=col);d.line((11,12,11,19),fill=FOAM,width=2)
            d.rectangle((9,5,22,9),fill=INK); d.rectangle((10,5,20,7),fill=GOLD)
    if name=='protein':
        coords=[(6,21),(11,15),(16,17),(19,10),(25,8)]
        d.line(coords,fill=INK,width=5)
        for i,(x,y) in enumerate(coords):
            d.ellipse((x-4,y-4,x+4,y+4),fill=[GOLD,'#dc809a',AQUA][i%3],outline=INK,width=2);d.point((x-1,y-2),fill=FOAM)
    elif name=='field_dna':
        poly([(3,23),(5,13),(16,5),(27,3),(26,14),(18,23),(7,27)],'#66aa70')
        d.line([(4,28),(10,20),(16,16),(24,8)],fill='#eef3a9',width=2)
        for x,y in [(9,21),(14,15),(19,12)]:
            d.line((x,y,x-2,y-6),fill='#244d51',width=2)
            d.line((x+1,y+1,x+6,y),fill=AQUA,width=2)
    elif name=='crystal_roost':
        poly([(4,21),(9,14),(10,6),(15,11),(22,2),(24,15),(28,18),(24,25),(12,29)],'#7758a3')
        d.polygon([(15,23),(17,13),(21,6),(21,17)],fill='#caa9fc')
        d.line([(6,23),(13,24),(21,19),(26,18)],fill=AQUA,width=2)
        d.line([(10,27),(17,26),(24,22)],fill=GOLD,width=2)
    elif name=='dna':
        for y in range(3,29):
            a=round(15+7*math.sin(y*.29));b=30-a
            if y%4==0: d.line((a,y,b,y),fill=GOLD,width=2)
            d.rectangle((a-1,y,a+1,y+1),fill=AQUA);d.rectangle((b-1,y,b+1,y+1),fill='#bd93dc')
    elif name in ('pool','cell','colony'):
        c={'pool':'#7384dc','cell':'#79dcaf','colony':'#d49cef'}[name]
        jar(c,'dish')
        for x,y in {'pool':[(11,17),(19,18),(22,16)],'cell':[(16,17)],'colony':[(9,18),(15,15),(21,18),(16,20)]}[name]:
            d.ellipse((x-3,y-2,x+3,y+2),fill=c,outline=INK);d.point((x-1,y-1),fill='white')
    elif name in ('ovum','pollen','embryo','echo_virus','calf_capsule'):
        c={'ovum':'#faabb5','pollen':'#8ed4ed','embryo':'#efb176','echo_virus':'#be93ff','calf_capsule':'#78dbc7'}[name]
        jar(c,'tube' if name in ('ovum','pollen','calf_capsule') else 'flask')
        if name=='echo_virus':
            for dx,dy in [(0,5),(4,3),(4,-3),(0,-5),(-4,-3),(-4,3)]:d.line((16,20,16+dx,20+dy),fill=INK,width=2)
            d.ellipse((13,17,19,23),fill=c,outline=INK)
        elif name=='calf_capsule':
            d.rectangle((11,15,20,22),fill=INK);d.rectangle((12,20,19,23),fill=GOLD)
            for x in [12,19]:d.point((x,17),fill=FOAM)
        elif name=='pollen':d.line([(17,17),(14,20),(18,22),(14,24)],fill=INK,width=2)
        else:d.ellipse((13,18,19,23),fill=tint(c,.65),outline=FOAM)
    elif name.endswith('_genome') or name in ('hectagem','decagem'):
        c=gems.get(name.split('_')[0],gems['diamond'])
        if name.endswith('_genome'):
            poly([(3,16),(10,5),(22,5),(29,15),(21,27),(10,27)],'#526a72')
            d.line([(7,16),(12,8),(20,8),(25,15),(19,24),(12,24),(7,16)],fill=GOLD,width=2)
        for x,y,size in ([(11,20,5),(21,17,6),(14,11,5)] if name=='hectagem' else [(16,16,9)]):
            poly([(x,y-size),(x+size,y-1),(x+1,y+size),(x-size,y+1)],c)
            d.polygon([(x,y-size+2),(x,y+size-2),(x+size-2,y-1)],fill=tint(c,.63));d.line((x-5,y,x-1,y-5),fill=FOAM,width=2)
    elif name.endswith('_bucket'):
        c=gems[name.split('_')[0]]
        d.arc((5,2,26,21),180,360,fill=IRON,width=3)
        poly([(3,11),(28,11),(24,27),(21,29),(10,29),(7,26)],'#84999c')
        d.polygon([(18,14),(26,13),(23,25),(18,27)],fill='#4b6470');d.ellipse((4,8,27,15),fill=c,outline=INK,width=2);d.line((8,11,15,10),fill=FOAM,width=2)
        d.polygon([(16,16),(20,21),(16,25),(12,21)],fill=c)
    elif name=='field_notes':
        poly([(4,6),(21,2),(27,5),(27,26),(10,30),(4,26)],'#518684')
        d.polygon([(8,8),(25,5),(25,24),(8,28)],fill='#32676d');d.line((7,8,7,26),fill=GOLD,width=2)
        d.line([(12,12),(19,14),(13,19),(20,20)],fill=AQUA,width=2);d.line((10,27,25,24),fill='#e2d6af',width=2)
    elif name=='sampler':
        poly([(3,24),(7,28),(15,21),(18,22),(24,16),(20,12),(28,4),(26,3),(17,11),(14,8),(9,13),(11,16)],'#8da3a4')
        d.line((6,23,12,17),fill=GOLD,width=3);d.line((13,14,16,11),fill=AQUA,width=3)
    elif name=='charge_cell':
        poly([(9,6),(20,3),(24,7),(24,23),(13,29),(8,25)],'#c88955');d.polygon([(12,9),(21,6),(21,22),(12,26)],fill='#456969')
        d.polygon([(17,10),(12,18),(16,17),(15,23),(21,14),(17,15)],fill='#ffe290')
    return img
def texture(name,color,kind):
    im=Image.new('RGB',(16,16));d=ImageDraw.Draw(im);r=random.Random(name+kind)
    base={'shell':'#586d70','brass':'#b4865d','dark':'#31464f','glass':color,'screen':color,'light':color}[kind]
    for y in range(16):
        for x in range(16):im.putpixel((x,y),tint(base,.92+r.random()*.13))
    if kind in ('shell','dark','brass'):
        d.line((0,0,15,0),fill=tint(base,1.35));d.line((0,1,0,15),fill=tint(base,1.13))
        d.line((1,15,15,15),fill=tint(base,.62));d.line((15,1,15,15),fill=tint(base,.74))
        for x,y in [(2,2),(13,13)]: d.point((x,y),fill=tint(base,.6));d.point((x+1,y),fill=tint(base,1.3))
    elif kind=='screen':
        d.rectangle((0,0,15,15),fill=INK);d.rectangle((1,1,14,14),outline='#467271')
        for y in [4,8,12]: d.line((2,y,13,y),fill='#254449')
        d.line([(2,10),(4,10),(6,6),(8,11),(10,4),(12,7),(14,7)],fill=color,width=1)
        d.line((2,2,6,2),fill=FOAM)
    elif kind=='glass':
        d.rectangle((0,0,15,15),fill=tint(color,.43),outline=tint(color,.84))
        d.polygon([(1,11),(1,7),(7,1),(11,1)],fill=tint(color,.68));d.line((12,1,2,11),fill=tint(color,.86))
        for x,y in [(5,12),(11,9),(9,5)]:d.point((x,y),fill=color)
    return im

# Each part is a cuboid in Minecraft's 16-unit grid. The first face faces the operator.
def parts(machine):
    base=[((0,0,0),(16,3,16),'dark'),((1,3,1),(15,5,15),'brass')]
    box=lambda a,b,t:(a,b,t)
    if machine=='scope':return base+[box((3,5,3),(13,6,12),'shell'),box((9,6,9),(12,13,12),'brass'),box((5,12,8),(12,14,12),'shell'),box((5,10,8),(8,12,11),'dark'),box((4,14,8),(8,16,12),'dark'),box((4,6,5),(10,7,10),'glass')]
    if machine=='chamber_frame':return [box((0,0,0),(16,3,16),'dark'),box((0,13,0),(16,16,16),'shell')]+[box((x,3,z),(x+3,13,z+3),'brass') for x in (0,13) for z in (0,13)]+[box((2,6,2),(14,8,14),'dark')]
    if machine=='still':return base+[box((2,5,2),(10,12,11),'brass'),box((3,12,3),(9,14,10),'shell'),box((6,14,6),(14,16,8),'brass'),box((12,9,6),(14,14,8),'brass'),box((11,5,4),(15,10,10),'glass'),box((3,6,1),(8,9,3),'screen')]
    if machine=='loom':return base+[box((1,5,1),(15,10,15),'shell'),box((2,6,0),(10,10,2),'screen'),box((2,10,4),(5,15,13),'dark'),box((11,10,4),(14,15,13),'dark'),box((4,11,6),(12,13,10),'glass'),box((5,14,5),(11,15,11),'brass')]
    if machine=='incubator':return base+[box((2,5,2),(14,13,14),'glass'),box((0,13,0),(16,16,16),'shell'),box((4,7,0),(12,11,2),'screen')]+[box((x,5,z),(x+2,13,z+2),'brass') for x in (1,13) for z in (1,13)]
    if machine=='vivarium':return base+[box((2,5,2),(14,13,14),'glass'),box((1,13,1),(15,15,15),'brass'),box((3,15,3),(13,16,13),'dark'),box((4,2,0),(12,5,2),'screen')]
    return base+[box((2,5,2),(14,8,14),'shell'),box((5,8,5),(11,10,11),'brass'),box((6,10,6),(10,16,10),'glass'),box((4,11,4),(12,14,12),'glass'),box((2,5,1),(8,8,2),'screen')]
def cow(name,baby):
    c=gems[name]; img=Image.new('RGB',(64,64));d=ImageDraw.Draw(img);r=random.Random(name+str(baby))
    for y in range(64):
        for x in range(64):
            v=math.sin(x*.44+math.sin(y*.41)*1.9)+math.sin(y*.53+x*.12)+math.cos(x*.23-y*.24)
            shade=.37 if v<-.6 else .64 if v<.5 else .93 if v<1.5 else 1.13
            img.putpixel((x,y),tint(c,shade+r.random()*.045))
    for _ in range(75):
        x=r.randrange(62);y=r.randrange(62);d.line([(x,y+1),(x+1,y),(x+2,y)],fill=tint(c,1.18))
    if baby:
        d.rectangle((5,23,10,28),fill=tint(c,.76))
        for x in [5,10]: d.rectangle((x,24,x,25),fill=INK)
        d.rectangle((13,30,16,32),fill='#b79891')
        for x in [13,16]:d.point((x,31),fill=INK)
    else:
        d.rectangle((6,6,13,13),fill=tint(c,.85))
        for x in [6,12]: d.rectangle((x,8,x+1,9),fill=FOAM);d.point((x,9),fill=INK)
        d.rectangle((2,34,7,36),fill='#b79891')
        for x in [3,6]:d.point((x,35),fill=INK)
        d.rectangle((22,0,25,3),fill=GOLD)
    return img
def generate():
    skin=Image.new('RGBA',(32,32))
    pen=ImageDraw.Draw(skin)
    # UV islands follow the animated bat skeleton. Cutouts shape the wing tips and ears.
    pen.rectangle((0,0,11,13),fill='#484268')
    for y in (2,4,6): pen.line((2,y,4,y-1),fill='#b5a0ed')
    pen.rectangle((2,10,5,11),fill='#312c48')
    for x in (2,5): pen.point((x,10),fill='#8ff9de')
    for x in (1,8): pen.polygon([(x,15),(x+2,18),(x+2,19),(x+1,19)],fill='#c5a0f7')
    for y in (0,8):
        pen.rectangle((12,y,15,y+6),fill='#826da8')
        for x in (16,22):
            pen.polygon([(x,y+1),(x+5,y),(x+5,y+6),(x+3,y+4),(x+1,y+7)],fill='#8270b2')
            pen.line((x,y+1,x+4,y+4),fill='#8fead2')
            pen.point((x+3,y+2),fill='#f2c77b')
    pen.rectangle((16,16,21,17),fill='#8d779c')
    save(skin,ASSET/'textures/entity/crystal_bat.png')
    for n in items:
        save(sprite(n),ASSET/'textures/item'/f'{n}.png')
        write(ASSET/'models/item'/f'{n}.json',{'parent':'minecraft:item/generated','textures':{'layer0':hid('item/'+n)}})
        write(ASSET/'items'/f'{n}.json',{'model':{'type':'minecraft:model','model':hid('item/'+n)}})
    sides=['north','south','west','east','up','down']
    for n in machines:
        colors={k:hid('block/'+n+'_'+k) for k in ['shell','brass','dark','glass','screen']}
        for k,v in colors.items():save(texture(n,pal[n],k),ASSET/'textures/block'/(v.split('/')[-1]+'.png'))
        elements=[{'from':a,'to':b,'faces':{f:{'texture':'#'+t,'uv':[0,0,16,16]} for f in sides}} for a,b,t in parts(n)]
        write(ASSET/'models/block'/f'{n}.json',{'parent':'minecraft:block/block','textures':{**colors,'particle':'#shell'},'elements':elements})
        model=hid('block/'+n)
        variants={'facing='+d:{'model':model,'y':i*90} for i,d in enumerate(['north','east','south','west'])} if n!='chamber_frame' else {'':{'model':model}}
        write(ASSET/'blockstates'/f'{n}.json',{'variants':variants})
        write(ASSET/'items'/f'{n}.json',{'model':{'type':'minecraft:model','model':model}})
    for m,c in gems.items():
        for baby in [False,True]:
            name=m+('_baby' if baby else '')
            save(cow(m,baby),ASSET/'textures/entity/cow'/f'{name}.png')
        n=m+'_nectar'; tex=ASSET/'textures/block'/f'{n}.png'
        im=Image.new('RGB',(16,128))
        for f in range(8):
            for y in range(16):
                for x in range(16):
                    wave=math.sin(2*math.pi*(x+f)/16+math.sin(2*math.pi*y/16))+math.cos(2*math.pi*(y-f*2)/16)
                    im.putpixel((x,y+16*f),tint(c,.8+.1*wave+(.15 if wave>1.4 else 0)))
        save(im,tex);write(tex.with_suffix('.png.mcmeta'),{'animation':{'frametime':3,'interpolate':True}})
        write(ASSET/'models/block'/f'{n}.json',{'textures':{'particle':hid('block/'+n)}})
        write(ASSET/'blockstates'/f'{n}.json',{'variants':{'':{'model':hid('block/'+n)}}})
if __name__=='__main__':generate()
