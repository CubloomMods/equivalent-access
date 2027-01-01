"""Draws the Chronicle's animated generator scenes (original pixel art). Run: python make_scenes.py

Each story has a picture at 1, 10 and 20 owned, each one the same place rebuilt and moving faster.
"""
import math
import os
import shutil
import struct
import zlib

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/equivalent_access/textures/gui/sprites/chronicle")
W, H, N = 152, 52, 24
C = dict(sky='#8ec9f0', sky2='#b9e0f7', sun='#ffe15a', cloud='#ffffff', hill='#558a35', grass='#6fae4a', dg='#3f7a2c', soil='#7a5230', soil2='#5a3b22', wheat='#e6c34a', wheat2='#b8922c', water='#2f86c8', water2='#62b0e2', sand='#e3cd8f', wood='#a9743f', trunk='#6b4426', cut='#e0b87a', wall='#c48a4f', red='#a83a2a', red2='#7d2a1f', dark='#33231a', metal='#c9ced3', stone='#b4b8bd', stone2='#8f9499', skin='#f0c9a0', blue='#2f6fb0', hat='#e8892c', glow='#ffd34d', fish='#f08a5a', white='#f4f4f4', leaf='#2f7d3a', leaf2='#3f9a48', green='#2fbf71', emerald='#178a4c', path='#c9a96a', black='#000000', ground='#558a35', rock='#8f9499', rock2='#72777c', cave='#2a221e', cave2='#3b302a', iron='#eef1f4', steel='#4f5a66', ore='#d8a27a', brick='#a83a2a', brick2='#7d2a1f')
TABLE = [bytes.fromhex(v[1:]) for v in C.values()]
K = {name: i for i, name in enumerate(C)}


def surface(kind, stage, t):
    """One frame of the farm, lumber camp, fishery or trading post, as rows of palette indexes."""
    p=[[K['sky']]*W for _ in range(H)]
    # Fills a rectangle, clipped to the picture.
    def r(x,y,w,h,c):
        x,y,w,h=round(x),round(y),round(w),round(h)
        for j in range(max(0,y),min(H,y+h)):
            for i in range(max(0,x),min(W,x+w)): p[j][i]=K[c]
    a=(t*stage)%N/N; wave=lambda o=0: math.sin(2*math.pi*(a+o))
    walk=lambda lo,hi,o=0: lo+(hi-lo)*(1-abs(1-2*((a+o)%1)))
    r(0,18,W,34,'sky2'); r(139,2,7,7,'sun')
    for base,y in ((12,3),(90,7)):
        x=(base+int(t*W/N))%W
        for s in (0,-W): r(x+s,y+2,15,3,'cloud'); r(x+s+4,y,7,2,'cloud')
    # The line of hills behind the place.
    def hills(y0):
        for x in range(W): r(x,y0+3*math.sin(x/17+1),1,H,'hill')
    # A worker standing with their feet on a row.
    def man(x,feet,shirt,hat='hat'):
        y=feet-10
        r(x,y,4,2,hat); r(x,y+2,4,2,'skin'); r(x,y+4,4,3,shirt)
        s=int(a*8)%2; r(x+s,y+7,1,3,'dark'); r(x+3-s,y+7,1,3,'dark')
    # A stepped roof.
    def roof(x,y,w,n,c1='red',c2='red2'):
        for k in range(n): r(x+k*2,y-k-1,w-k*4,1,c1 if k%2==0 else c2)
    # A swinging axe or hoe.
    def tool(x,y,head):
        if (a*2)%1<.5: r(x,y-3,1,6,'trunk'); r(x-1,y-4,4,2,head)
        else: r(x,y+2,5,1,'trunk'); r(x+4,y+1,2,4,head)
    # A pine.
    def tree(x,base,h):
        r(x-1,base-h//2,3,h//2,'trunk')
        for k in range(h//3):
            w=3+k*2+k//2; r(x-w//2,base-h+k*3-2,w+1,3,'leaf' if k%2 else 'leaf2')
    # One log seen from its end.
    def log(x,y): r(x,y,5,5,'wood'); r(x+1,y+1,3,3,'cut'); r(x+2,y+2,1,1,'trunk')
    # Logs stacked in a triangle.
    def pile(x,base,n):
        for row in range(n):
            for i in range(n-row): log(x+i*6+row*3,base-5-row*5)
    # A sailing boat that bobs.
    def boat(x,y,size):
        y+=round(wave(x/97))
        r(x,y,size,3,'trunk'); r(x+2,y+3,size-4,2,'dark'); r(x+size//2,y-size//2-4,1,size//2+4,'trunk')
        for k in range(size//2+1): r(x+size//2+1,y-size//2-3+k,1+k*.7,1,'white')
    # A fish that jumps out of the water.
    def fish(x,phase,water):
        u=(a+phase)%1
        if u<.5:
            fx=x+u*22; fy=water-math.sin(u*2*math.pi)*10
            r(fx,fy,5,3,'fish'); r(fx-2,fy-1,2,5,'fish'); r(fx+3,fy,1,1,'dark')
    # Swaying rows of wheat.
    def wheat(x,y,cols,rows):
        r(x-2,y-2,cols*4+3,rows*6+2,'soil')
        for j in range(rows):
            r(x-2,y+j*6+3,cols*4+3,1,'soil2')
            for i in range(cols):
                sw=round(math.sin(2*math.pi*a+i*.7+j))
                r(x+i*4,y+j*6+1,1,2,'wheat2'); r(x+i*4+sw,y+j*6-1,1,3,'wheat'); r(x+i*4+sw-1,y+j*6,1,1,'wheat')
    if kind=='farm':
        hills(27); r(0,32,W,20,'grass')
        if stage==1:
            # a lean-to and a patch turned by hand
            r(20,34,2,10,'trunk'); r(36,37,2,7,'trunk')
            for k in range(18): r(20+k,35+k//4,1,9-k//4,'wall'); r(20+k,33+k//4,1,2,'trunk')
            r(24,39,7,5,'dark')
            r(66,38,44,10,'soil')
            for x in range(70,108,6): r(x,40,2,6,'soil2')
            for x in (72,80,88): r(x,39,1,3,'leaf2'); r(x-1,39,3,1,'leaf2')
            man(56,46,'blue'); tool(61,39,'metal')
        if stage==2:
            r(8,27,30,17,'red'); roof(6,27,34,7,'dark','soil2'); r(18,32,10,12,'dark'); r(22,32,2,12,'trunk')
            for y in (34,42): wheat(52,y,22,1)
            r(52,48,90,3,'soil'); 
            for x in range(54,140,6): r(x,49,4,1,'soil2')
            # an ox with horns and patches, turning with its plough at each end
            x=walk(66,118); right=a<.5
            # A part of the ox, mirrored when it walks left.
            def side(dx,y,w,h,c): r(x+dx if right else x+14-dx-w,y,w,h,c)
            s=int(a*16)%2
            side(0,39,14,7,'white'); side(3,39,4,3,'dark'); side(9,43,3,3,'dark')
            for k,o in ((1,s),(4,1-s),(9,s),(12,1-s)): side(k,46,2,5-o,'trunk')
            side(13,37,6,6,'white'); side(16,41,3,2,'skin'); side(16,39,1,1,'black')
            side(13,35,1,2,'metal'); side(18,35,1,2,'metal'); side(-2,39,2,1,'trunk')
            side(-5,44,6,1,'trunk'); side(-5,44,1,5,'trunk'); side(-6,48,4,2,'metal')
            man(x-11 if right else x+21,51,'blue')
            r(132,24,1,14,'trunk'); r(128,28,9,1,'trunk'); r(130,26,5,6,'red'); r(130,23,5,3,'wheat2')
        if stage==3:
            r(4,24,30,20,'red'); roof(2,24,34,8,'dark','soil2'); r(9,29,4,4,'glow'); r(25,29,4,4,'glow'); r(16,34,7,10,'dark')
            r(38,18,12,26,'metal'); r(40,15,8,3,'stone2'); 
            for y in (24,32,40): r(38,y,12,1,'stone2')
            for y in (30,39): wheat(58,y,17,1)
            wheat(58,48,23,1)
            r(52,35,76,2,'water'); r(52,44,100,2,'water')
            for i in range(52,128,13): r(i+int(a*13),35,4,1,'water2'); r(i+int(a*13),44,4,1,'water2')
            r(128,20,18,26,'stone'); r(132,14,10,6,'red2'); r(134,36,6,10,'dark')
            for k in range(4):
                g=2*math.pi*(a/2+k/4)
                for d in range(2,19): r(137+math.cos(g)*d,19+math.sin(g)*d,2,2,'white' if d>5 else 'trunk')
            r(136,18,3,3,'dark')
            man(walk(56,110),35,'blue'); man(walk(72,120,.5),44,'red2')
    if kind=='lumber':
        hills(28); r(0,40,W,12,'grass'); r(0,44,W,1,'hill')
        if stage==1:
            for k in range(11): r(30-k,33+k,1+k*2,1,'cut' if k%3 else 'wall')
            for k in range(5): r(30-k//2,39+k,1+k,1,'dark')
            r(50,42,9,2,'trunk'); r(52,40,2,2,'hat' if int(a*8)%2 else 'glow')
            man(74,44,'red'); tool(79,37,'metal'); tree(90,44,28); tree(116,44,22); tree(138,44,30)
        if stage==2:
            r(10,27,34,17,'wall')
            for y in range(29,44,3): r(8,y,38,1,'trunk')
            roof(6,27,42,7); r(23,33,8,11,'dark'); r(13,32,5,5,'glow')
            r(36,14,5,8,'stone2')
            for k in range(3):
                u=(a+k/3)%1; r(37+u*8,13-u*11,3+u*3,2+u*2,'cloud')
            pile(52,44,4)
            r(84,41,6,3,'trunk'); r(84,40,6,1,'cut'); r(132,41,6,3,'trunk'); r(132,40,6,1,'cut')
            man(96,44,'red'); tool(101,37,'metal'); tree(112,44,28); man(122,44,'blue'); tree(145,44,26)
            x=walk(60,120); r(x,47,14,3,'wood'); r(x+2,49,3,3,'dark'); r(x+9,49,3,3,'dark')
        if stage==3:
            r(0,42,W,10,'water')
            for i in range(0,W,17): r((i+int(a*17))%W,45,6,1,'water2'); r((i+8+int(a*17))%W,50,6,1,'water2')
            r(30,38,90,4,'stone2')
            # the mill house, its wheel in the river
            r(36,18,42,20,'wall')
            for y in range(21,38,4): r(36,y,42,1,'trunk')
            roof(32,18,50,9); r(44,24,6,6,'glow'); r(62,24,6,6,'glow')
            cx,cy=30,37
            for k in range(36):
                g=2*math.pi*k/36; r(cx+math.cos(g)*13-1,cy+math.sin(g)*13-1,3,3,'trunk')
            for k in range(8):
                g=2*math.pi*(a/2+k/8)
                for d in range(2,13): r(cx+math.cos(g)*d,cy+math.sin(g)*d,2,2,'wood')
            r(cx-2,cy-2,5,5,'dark')
            r(82,22,36,3,'red2'); r(84,24,2,14,'trunk'); r(114,24,2,14,'trunk'); r(88,35,24,3,'wood')
            for k in range(8):
                g=2*math.pi*(a+k/8)
                for d in range(2,8): r(99+math.cos(g)*d,33+math.sin(g)*d,2,2,'metal')
            r(98,32,3,3,'dark')
            r(walk(86,104),33,9,3,'cut')
            pile(122,42,3); man(140,42,'blue'); man(walk(48,66),38,'red')
            for o in (0,.5):
                x=((a+o)%1)*(W+20)-14; r(x,46,13,4,'trunk'); r(x+11,46,3,4,'cut')
    if kind=='fishery':
        hills(27)
        # Water with moving ripples.
        def sea(y):
            r(0,y,W,H-y,'water')
            for i in range(0,W,19):
                r((i+int(a*19))%W,y+5,7,1,'water2'); r((i+9+int(a*19))%W,y+12,7,1,'water2')
        if stage==1:
            sea(34)
            for x in range(52): r(x,34+max(0,x-30)*.8,1,20,'sand')
            r(26,37,42,3,'wood')
            for x in (36,48,62): r(x,40,2,8,'trunk')
            r(58,30,5,7,'trunk'); man(46,37,'red')
            r(50,31,12,1,'trunk'); r(62,31,1,12+wave()*2,'white'); r(61,42+wave()*2,3,2,'red')
            r(10,36,8,5,'trunk'); r(11,34,6,2,'wheat2')
            fish(84,0,42)
        if stage==2:
            sea(34); r(0,34,36,18,'sand')
            r(6,23,24,13,'wall'); roof(3,23,30,6); r(15,27,6,9,'dark')
            r(30,37,64,3,'wood')
            for x in range(40,94,11): r(x,40,2,9,'trunk')
            for k in range(3): r(34+k*6,30,3,5,'fish')
            r(32,29,20,1,'trunk'); r(32,29,1,8,'trunk'); r(51,29,1,8,'trunk')
            man(66,37,'red'); r(70,31,10,1,'trunk'); r(80,31,1,13,'white')
            boat(102,40,30); man(106,41,'blue'); fish(84,0,44); fish(136,.5,42)
        if stage==3:
            sea(36)
            # stone quay, fish hall, a lighthouse with a turning beam
            r(0,36,70,6,'stone'); r(0,42,70,2,'stone2')
            for x in range(4,70,10): r(x,37,1,5,'stone2')
            r(2,20,34,16,'wall'); roof(0,20,38,8); 
            for x in (6,15,24): r(x,26,6,6,'glow')
            r(48,12,10,24,'white')
            for y in (18,28): r(48,y,10,4,'red')
            r(49,8,8,4,'glow'); roof(46,8,14,3,'red2','red2')
            d=wave()
            for k in range(2,34,2):
                if d>0: r(57+k*abs(d),9-k//12,2,2+k//8,'sun')
                else: r(48-k*abs(d),9-k//12,2,2+k//8,'sun')
            r(62,22,2,14,'trunk'); r(62,22,14,2,'trunk'); r(74,24,1,6+wave()*3,'dark'); r(71,30+wave()*3,7,5,'fish')
            man(walk(10,34),36,'red'); man(walk(36,44,.5),36,'blue')
            boat(82,42,28); boat(118,38,32); fish(72,0,48); fish(108,.33,48); fish(138,.66,47)
    if kind=='post':
        hills(29); r(0,36,W,16,'grass'); r(0,44,W,6,'path')
        # An emerald.
        def gem(x,y):
            r(x+1,y,3,1,'green'); r(x,y+1,5,3,'green'); r(x+1,y+4,3,1,'emerald'); r(x+3,y+1,2,3,'emerald'); r(x+1,y+1,1,1,'white')
        # A walking pack llama.
        def llama(x,feet,pack='red'):
            y=feet-17
            r(x,y+10,12,6,'cut'); r(x+9,y+2,4,9,'cut'); r(x+12,y+3,3,3,'cut'); r(x+10,y,1,2,'cut'); r(x+11,y+4,1,1,'dark')
            r(x+2,y+8,7,6,pack); s=int(a*8)%2
            for k,o in ((0,s),(3,1-s),(8,s),(11,1-s)): r(x+k,y+16,1,2-o,'trunk')
        # A market stall with its seller.
        def stall(x,col,shirt):
            r(x,24,2,20,'trunk'); r(x+22,24,2,20,'trunk'); man(x+10,41,shirt)
            r(x,37,24,7,'wood'); r(x,37,24,1,'cut')
            for k in range(6): r(x+k*4,20,4,4+(k%2==0),col if k%2==0 else 'white')
            r(x+3,34,4,3,'green'); r(x+17,34,4,3,'glow')
        if stage==1:
            r(52,42,36,8,'red'); r(52,44,36,1,'white'); r(52,48,36,1,'white')
            r(56,39,5,4,'green'); r(65,40,5,3,'fish'); r(74,39,6,4,'glow')
            man(70,40,'emerald'); man(walk(92,120),48,'blue'); gem(68,22+wave()*2)
            r(30,37,10,8,'trunk'); r(32,35,6,2,'wheat2')
        if stage==2:
            stall(12,'red','blue'); stall(50,'blue','red'); stall(88,'emerald','red2')
            man(walk(30,80),48,'blue'); llama(walk(112,134),49); 
            for x in (22,60,98): gem(x,11+wave(x/31)*2)
        if stage==3:
            # the trading hall
            r(22,18,88,26,'stone'); 
            for k in range(11): r(18+k*4,17-k,96-k*8,1,'red' if k%2==0 else 'red2')
            r(20,18,92,2,'stone2')
            for x in (26,44,82,100): r(x,21,6,23,'white'); r(x-1,21,8,2,'stone2'); r(x-1,42,8,2,'stone2')
            r(56,28,20,16,'dark'); r(59,25,14,3,'dark'); r(61,33,10,8,'glow')
            for x in (34,90): r(x,26,7,8,'glow'); r(x+3,26,1,8,'stone2')
            gem(64,10+wave()*1.5); r(62,16,9,1,'glow')
            for x in (12,138): r(x,14,1,30,'trunk'); r(x+1,15,9+round(wave(x/7)*2),7,'green')
            r(114,39,8,5,'wood'); r(123,39,8,5,'wood'); r(118,34,8,5,'wood'); r(4,39,8,5,'wood'); r(115,40,6,1,'cut')
            x=walk(-6,60); llama(x,50); llama(x+22,50,'blue'); man(x+40,49,'emerald')
            man(walk(96,140,.5),49,'red'); man(63,44,'emerald')
    return p


def iron_mine(stage, t):
    """One frame of the iron mine, as rows of palette indexes."""
    p=[[K['sky']]*W for _ in range(H)]
    # Fills a rectangle, clipped to the picture.
    def r(x,y,w,h,c):
        x,y,w,h=round(x),round(y),round(w),round(h)
        for j in range(max(0,y),min(H,y+h)):
            for i in range(max(0,x),min(W,x+w)): p[j][i]=K[c]
    a=(t*stage)%N/N
    r(0,18,W,34,'sky2'); r(140,3,7,7,'sun')
    for base,y in ((8,3),(112,12)):
        x=(base+int(t*W/N))%W
        for s in (0,-W): r(x+s,y+2,15,3,'cloud'); r(x+s+4,y,7,2,'cloud')
    # A miner with a lamp, swinging a pickaxe.
    def miner(x,floor,face=1,work=True,phase=0):
        y=floor-8
        r(x,y,4,2,'hat'); r(x+(2 if face>0 else 1),y,1,1,'glow'); r(x,y+2,4,2,'skin'); r(x,y+4,4,2,'blue')
        r(x,y+6,1,2,'dark'); r(x+3,y+6,1,2,'dark')
        if not work: return
        d=lambda dx,w: x+4+dx if face>0 else x-dx-w
        if (a*2+phase)%1<.5: r(d(0,1),y+1,1,4,'trunk'); r(d(-1,4),y,4,2,'metal')
        else: r(d(0,4),y+4,4,1,'trunk'); r(d(3,2),y+3,2,4,'metal')
    # A mine cart.
    def cart(x,floor,full=True):
        r(x,floor-5,10,4,'steel')
        if full: r(x+1,floor-7,8,2,'ore'); r(x+3,floor-8,3,1,'ore')
        r(x+1,floor-1,2,1,'black'); r(x+7,floor-1,2,1,'black')
    # A length of track.
    def rails(x0,x1,floor):
        r(x0,floor,x1-x0,1,'metal')
        for x in range(x0,x1,5): r(x,floor+1,2,1,'trunk')
    # Ore that glints.
    def veins(spots):
        for i,(x,y) in enumerate(spots):
            r(x,y,3,2,'ore'); r(x+1,y-1,1,1,'glow' if (int(a*8)+i)%4==0 else 'ore')
    # A banded rock slope.
    def mountain(cx,top,flat,slope,base):
        for y in range(top,base):
            half=flat+(y-top)*slope
            r(cx-half,y,half*2,1,'rock' if (y//4)%2 else 'rock2')
    walk=lambda lo,hi,o=0: lo+(hi-lo)*(1-abs(1-2*((a+o)%1)))
    if stage==1:
        r(0,42,W,10,'grass'); r(0,46,W,1,'ground')
        mountain(56,18,8,1.3,42)
        r(47,29,18,13,'cave'); r(45,27,22,2,'trunk'); r(45,29,2,13,'wood'); r(65,29,2,13,'wood')
        miner(70,42,face=-1)
        x=walk(92,112); cart(x,44); miner(x+13,44,work=False)
        r(20,40,5,2,'ore'); r(22,38,2,2,'ore')
    if stage==2:
        r(0,45,W,7,'grass'); r(0,49,W,1,'ground')
        mountain(62,6,16,1.15,45)
        # the front is cut away: two levels joined by a ladder
        for y in (16,32):
            r(28,y,70,11,'cave'); r(28,y,70,2,'cave2')
            for x in (30,62,94): r(x,y,2,11,'wood')
            r(28,y-1,70,1,'trunk')
            for x in (46,78): r(x,y+2,2,2,'glow'); r(x,y+1,2,1,'dark')
        for y in range(16,43,3): r(56,y,5,1,'trunk')
        r(56,16,1,27,'trunk'); r(60,16,1,27,'trunk')
        rails(28,126,43)
        miner(34,27,face=-1); miner(84,27,phase=.5); miner(34,43,face=-1,phase=.5)
        cart(walk(68,112),43); cart(walk(66,82,.3),27)
        veins([(20,30),(24,40),(100,22),(104,36),(50,11),(74,9)])
        r(118,35,20,10,'wood'); r(116,33,24,2,'trunk'); r(121,38,5,7,'dark'); r(130,38,4,3,'glow')
    if stage==3:
        r(0,48,W,4,'grass'); r(0,50,W,1,'ground')
        mountain(58,12,42,.5,48)
        for y in (14,26,38):
            r(20,y,76,9,'cave'); r(20,y,76,1,'cave2'); r(20,y+9,76,1,'steel')
            for x in (22,56,90): r(x,y,1,9,'steel')
            for x in (38,74): r(x,y+1,2,2,'glow')
            rails(20,96,y+8)
        miner(24,22,face=-1); miner(70,22,phase=.3); cart(walk(36,56),22)
        miner(24,34,face=-1,phase=.6); cart(walk(38,78,.4),34); miner(84,34,phase=.1)
        miner(24,46,face=-1,phase=.2); miner(58,46,phase=.7); cart(walk(70,84,.7),46)
        veins([(10,30),(14,42),(100,20),(8,45),(50,24),(66,36),(44,36)])
        # the lift
        r(98,8,14,40,'dark'); r(98,8,1,40,'steel'); r(111,8,1,40,'steel')
        ly=walk(14,37)
        r(104,8,1,ly-8,'metal'); r(100,ly,10,9,'steel'); r(101,ly+1,8,7,'cave2'); r(102,ly+4,6,3,'ore')
        r(96,6,18,2,'steel'); r(102,3,6,4,'steel'); r(104,4,2,2,'metal' if int(a*8)%2 else 'glow')
        # smelter on the summit
        r(34,3,34,10,'brick'); 
        for y in (5,8,11): r(34,y,34,1,'brick2')
        r(32,2,38,1,'brick2')
        for x in (39,55): r(x,6,8,7,'dark'); r(x+1,8+int(a*6+x)%2,6,5-int(a*6+x)%2,'hat'); r(x+3,10,2,3,'glow')
        r(24,0,6,13,'brick2'); r(70,4,4,9,'brick2')
        for k in range(3):
            u=(a+k/3)%1; r(27+u*14,1-u*2,4+u*4,2+u*2,'cloud')
        # ingots out of the lift, stacked in the yard
        # One iron bar.
        def bar(x,y): r(x,y,8,3,'metal'); r(x+1,y,6,1,'iron')
        for row,n in enumerate((4,3,2,1)):
            for i in range(n): bar(114+i*9+row*4,45-row*4)
    return p


def save(path, rows):
    """Writes rows of palette indexes as an RGB PNG."""
    raw = b"".join(b"\x00" + b"".join(TABLE[c] for c in row) for row in rows)

    def chunk(kind, data):
        """One PNG chunk with its length and checksum."""
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    with open(path, "wb") as file:
        header = struct.pack(">IIBBBBB", len(rows[0]), len(rows), 8, 2, 0, 0, 0)
        file.write(b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", header) + chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b""))


def main():
    """Writes every scene's four sprites and their animation files; the fourth repeats the third."""
    places = {"farm": "farm", "lumber_camp": "lumber", "fishery": "fishery", "mine": None, "trading_post": "post"}
    for name, kind in places.items():
        for stage in (1, 2, 3):
            frames = [surface(kind, stage, t) if kind else iron_mine(stage, t) for t in range(N)]
            save(os.path.join(OUT, f"{name}_{stage}.png"), [row for frame in frames for row in frame])
        shutil.copyfile(os.path.join(OUT, f"{name}_3.png"), os.path.join(OUT, f"{name}_4.png"))
        for stage in (1, 2, 3, 4):
            with open(os.path.join(OUT, f"{name}_{stage}.png.mcmeta"), "w", newline="\n") as file:
                file.write('{ "animation": { "width": %d, "height": %d, "frametime": 2 } }\n' % (W, H))


if __name__ == "__main__":
    main()
