"""Gera as animações do Heropedia em Lottie. Desenho próprio, sem material de terceiros."""
import json, math, random, sys, os
OUT=sys.argv[1]
def rgb(h): return [int(h[i:i+2],16)/255 for i in (1,3,5)]+[1]
CYAN,PINK,AMBER,WHITE,MUTED='#4FD1FF','#FF4D7D','#FFC857','#F4F5FB','#454B70'
def st(v): return {"a":0,"k":v}
def an(*kf):
    """kf: (quadro, valor). Curva suave de saída."""
    ks=[]
    for i,(t,v) in enumerate(kf):
        v=v if isinstance(v,list) else [v]
        k={"t":t,"s":v}
        if i<len(kf)-1:
            n=len(v); k["i"]={"x":[.3]*n,"y":[1]*n}; k["o"]={"x":[.3]*n,"y":[0]*n}
        ks.append(k)
    return {"a":1,"k":ks}
def tr(p=(0,0),s=st([100,100]),r=st(0),o=st(100),a=(0,0)):
    return {"ty":"tr","p":p if isinstance(p,dict) else st(list(p)),"a":st(list(a)),"s":s,"r":r,"o":o}
def ell(d): return {"ty":"el","p":st([0,0]),"s":d if isinstance(d,dict) else st([d,d])}
def fill(c,o=100): return {"ty":"fl","c":st(rgb(c)),"o":st(o),"r":1}
def stroke(c,w,o=st(100)): return {"ty":"st","c":st(rgb(c)),"o":o,"w":w if isinstance(w,dict) else st(w),"lc":2,"lj":2}
def path(pts,closed=True): return {"ty":"sh","ks":st({"c":closed,"v":[list(p) for p in pts],"i":[[0,0]]*len(pts),"o":[[0,0]]*len(pts)})}
def group(*items,**t): return {"ty":"gr","it":[*items,tr(**t)]}
def layer(i,shapes,op,p=(200,200),s=st([100,100,100]),r=st(0),o=st(100)):
    return {"ddd":0,"ind":i,"ty":4,"nm":f"l{i}","sr":1,"ks":{"o":o,"r":r,"p":st([*p,0]),"a":st([0,0,0]),"s":s},"ao":0,"shapes":shapes,"ip":0,"op":op,"st":0,"bm":0}
def save(name,op,layers,size=400):
    d={"v":"5.9.0","fr":60,"ip":0,"op":op,"w":size,"h":size,"nm":name,"ddd":0,"assets":[],"layers":layers}
    json.dump(d,open(os.path.join(OUT,name+'.json'),'w'),separators=(',',':'))

# Carregando: três órbitas em volta de um núcleo, como um átomo de herói
L=[]
for n,(c,rot,dirc) in enumerate([(CYAN,0,1),(PINK,60,-1),(AMBER,120,1)]):
    orbit=[]
    N=24; kf=[]
    for k in range(N+1):
        a=dirc*2*math.pi*k/N+n*2
        kf.append({"t":k*120/N,"s":[130*math.cos(a),46*math.sin(a)],"i":{"x":.67,"y":.67},"o":{"x":.33,"y":.33}})
    kf[-1]={"t":120,"s":kf[-1]["s"]}
    orbit=[group(ell(30),fill(c),p={"a":1,"k":kf}),group(ell(st([260,92])),stroke(c,4,st(35)))]
    L.append(layer(n+1,orbit,120,r=st(rot)))
L.append(layer(4,[group(ell(46),fill(WHITE))],120,s=an((0,[80,80,100]),(60,[110,110,100]),(120,[80,80,100]))))
save('loading',120,L)

# Favoritar: anel que abre e faíscas
L=[]; random.seed(4)
ring=group(ell(an((0,[60,60]),(28,[330,330]))),stroke(PINK,an((0,26),(28,0))))
L.append(layer(1,[ring],50,o=an((0,100),(30,0))))
sparks=[]
for k in range(12):
    a=2*math.pi*k/12; d=165 if k%2 else 125; c=[PINK,AMBER,CYAN][k%3]
    sparks.append(group(ell(20 if k%2 else 14),fill(c),p=an((4,[40*math.cos(a),40*math.sin(a)]),(40,[d*math.cos(a),d*math.sin(a)])),s=an((4,[100,100]),(24,[100,100]),(46,[0,0]))))
L.append(layer(2,sparks,50))
save('favorite_burst',50,L)

# Impacto do duelo: clarão, raios e anel duplo
def star(n,r1,r2,j=0):
    random.seed(j); return [((r1 if k%2==0 else r2)*random.uniform(.82,1.1)*math.cos(math.pi*k/n),(r1 if k%2==0 else r2)*random.uniform(.82,1.1)*math.sin(math.pi*k/n)) for k in range(2*n)]
L=[layer(1,[group(path(star(11,120,58,2)),fill(WHITE))],70,s=an((6,[0,0,100]),(18,[125,125,100]),(44,[105,105,100])),r=an((6,-25),(44,8)),o=an((0,100),(36,100),(58,0))),
   layer(2,[group(path(star(13,178,92,7)),fill(AMBER))],70,s=an((8,[0,0,100]),(22,[108,108,100]),(50,[96,96,100])),r=an((8,20),(50,-10)),o=an((0,100),(38,100),(62,0)))]
rays=[]
for k in range(16):
    a=2*math.pi*k/16+.1; c=CYAN if math.cos(a)<0 else PINK
    p1=[60*math.cos(a),60*math.sin(a)]; p2=[195*math.cos(a),195*math.sin(a)]
    rays.append(group(path([p1,p2],False),{"ty":"tm","s":an((14,0),(44,100)),"e":an((6,0),(30,100)),"o":st(0),"m":1},stroke(c,9)))
L.append(layer(3,rays,70))
L.append(layer(4,[group(ell(an((8,[40,40]),(46,[390,390]))),stroke(WHITE,an((8,22),(46,0))))],70))
save('versus_impact',70,L)

# Busca vazia: lupa procurando entre estrelas
stars=[]; random.seed(9)
for k in range(9):
    x,y=random.randint(-170,170),random.randint(-150,150); t=random.randint(0,60)
    stars.append(group(path([(0,-12),(3,-3),(12,0),(3,3),(0,12),(-3,3),(-12,0),(-3,-3)]),fill([CYAN,AMBER,PINK][k%3]),p=(x,y),o=an((0,20),(t+20,100),(150,20))))
lens=group(group(ell(120),stroke(WHITE,16),fill(CYAN,14)),group(path([(44,44),(96,96)],False),stroke(WHITE,22)))
mv={"a":1,"k":[{"t":t,"s":v,**({"i":{"x":.4,"y":1},"o":{"x":.6,"y":0}} if t<150 else {})} for t,v in ((0,[-60,-30]),(50,[55,-45]),(100,[10,45]),(150,[-60,-30]))]}
lens["it"][-1]["p"]=mv
L=[layer(1,[lens],150),layer(2,stars,150)]
save('empty_search',150,L)
