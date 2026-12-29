"""Original effects from filtered stochastic impulses, damped modes and room reflections.
Rebuild with Python, NumPy, SciPy and FFmpeg (libvorbis). No sampled recordings.
"""
from pathlib import Path
import subprocess, base64, json
import numpy as np
from scipy.signal import butter, sosfilt, fftconvolve

root=Path(__file__).resolve().parent
sr=44100
def clock(d):return np.arange(round(sr*d))/sr
def band(x,lo,hi):
    return sosfilt(butter(2,[lo,hi],btype='bandpass',fs=sr,output='sos'),x)
def unit(x):return x/(max(abs(x))+1e-10)
def grains(d,lo,hi):
    return unit(band(rng.normal(size=len(clock(d))),lo,hi))
def place(at,x,gain):
    i=round(at*sr)
    n=min(len(x),len(out)-i)
    if n>0:out[i:i+n]+=gain*x[:n]
def dust(at,lo,hi,attack,fall,gain):
    t=clock(attack+fall*6)
    place(at,grains(attack+fall*6,lo,hi)*(1-np.exp(-t/attack))*np.exp(-t/fall),gain)
def chip(at,pitch,gain,length):
    # Inharmonic stone and metal modes with a brief contact transient.
    t=clock(length*7)
    y=np.zeros_like(t)
    for k,ratio in enumerate([1,1.48,2.36,3.74,5.2]):
        f=pitch*ratio*rng.uniform(.97,1.03)
        if f<16000:
            y+=np.sin(2*np.pi*f*t)*np.exp(-t*(1+.56*k)/length)/(1+k*.63)
    place(at,unit(y)*(1-np.exp(-t/.00045)),gain)
    dust(at,600,6900,.00025,.008,gain*.7)
def chamber(x,size,wet):
    t=clock(size)
    h=band(rng.normal(size=len(t)),95,3200)*np.exp(-6.4*t/size)
    h[:int(sr*.034)]=0
    h/=np.linalg.norm(h)
    for at,g in [(.037,.55),(.066,-.41),(.103,.28),(.159,.19)]:
        h[int(at*sr)]+=g
    return x+wet*fftconvolve(x,h)[:len(x)]
def heart(second):
    for i,at in enumerate([.012,.012+(.284 if second else .232)]):
        a=[1,.58][i]
        f=[69,96][i]+(6 if second else 0)
        dust(at,f*.62,f*1.39,.009,.061,a*1.8)
        dust(at+.007,112,217,.004,.034,a*.92)
        dust(at+.012,320,760,.005,.018,a*.22)
        dust(at+.032,40,78,.016,.048,a*.5)
    dust(.04,145,480,.04,.18,.054)
def render(name,duration,peak,seed):
    global out,rng
    rng=np.random.default_rng(seed)
    out=np.zeros_like(clock(duration))
    if name in ('heartbeat','pulse'):
        heart(name=='pulse')
    elif name=='refusal':
        # A metal catch gives way, then the surrounding stone shifts.
        chip(.008,805,.35,.061)
        chip(.053,483,.48,.094)
        dust(.06,130,1100,.003,.084,.94)
        dust(.086,49,148,.012,.25,1.1)
        dust(.12,260,2600,.046,.21,.49)
        for at in sorted(rng.uniform(.16,.94,13)):
            chip(at,rng.uniform(445,2240),.22*np.exp(-at*2),rng.uniform(.012,.062))
        out=chamber(out,1.9,.32)
    elif name=='converge':
        # Seven unequal passing edges, the last latching at 1.70 seconds.
        for i,at in enumerate([.018,.386,.708,.988,1.248,1.461,1.629]):
            gain=.19+.063*i
            dust(at,230,1320,.036,.109,gain*.82)
            dust(at+.031,1100,4900,.026,.061,gain*.41)
            chip(at+.071,rng.uniform(920,1640),gain*.48,.048)
        chip(1.70,531,.73,.11)
        dust(1.71,96,355,.002,.09,.95)
        out=chamber(out,1.14,.21)
    elif name=='zero':
        # Surface snap, pressure front, rolling rubble, sparse late impacts.
        dust(.003,760,8000,.0004,.031,.91)
        dust(.007,175,1900,.0015,.116,1.5)
        dust(.024,48,144,.003,.292,1.42)
        dust(.055,30,78,.021,.48,.86)
        dust(.133,84,365,.014,.36,.89)
        for at in [.18,.31,.57,.93,1.35]:
            dust(at,80,570,.012,.19,.55*np.exp(-at))
        for at in rng.uniform(.11,1.95,46):
            chip(at,rng.uniform(200,1920),rng.uniform(.09,.35)*np.exp(-at*1.25),rng.uniform(.009,.052))
        out=chamber(out,2.75,.43)
    elif name=='relic':
        # Broken blade lands edge first and rocks to a stop.
        for at,g in [(.02,1),(.211,.47),(.341,.24),(.407,.12)]:
            chip(at,733,.49*g,.24)
            chip(at+.004,1171,.27*g,.13)
            dust(at,140,650,.001,.044,.79*g)
        dust(.37,560,3900,.021,.087,.09)
        out=chamber(out,1.7,.25)
    elif name=='energy':
        # A short ionising arc followed by a spray of tiny sparks.
        dust(.004,500,6200,.0006,.023,.78)
        dust(.009,110,405,.003,.066,.95)
        for at in rng.uniform(.02,.32,33):
            dust(at,1800,8500,.0002,.003,.33*np.exp(-at*5))
        dust(.025,650,1950,.017,.086,.37)
        out=chamber(out,.48,.17)
    elif name=='gravity':
        # Inward pressure, silence at the catch, then a low double impact.
        t=clock(.21)
        place(0,grains(.21,80,490)*(t/.21)**2*np.clip((.21-t)/.012,0,1),.62)
        for at,g in [(.242,1),(.321,.46)]:
            dust(at,45,106,.005,.125,g*1.25)
            dust(at,97,285,.001,.065,g)
            dust(at,320,1520,.001,.024,g*.35)
        out=chamber(out,.79,.18)
    elif name=='matter':
        for at,g in [(.003,1),(.052,.8),(.149,.55),(.26,.29)]:
            chip(at,rng.uniform(190,305),g*.3,.026)
            dust(at,90,700,.001,.046,g)
            dust(at+.007,500,5000,.004,.036,g*.52)
        for at in rng.uniform(.06,.47,22):
            chip(at,rng.uniform(380,2170),.15*np.exp(-at*3),.013)
        out=chamber(out,.51,.14)
    elif name=='space':
        # Air drawn through a narrowing slit and a cloth-like tear.
        for i in range(9):
            dust(i*.014,230+i*i*24,700+i*i*59,.009,.024,.15+i*.036)
        for at in rng.uniform(.126,.177,11):
            dust(at,620,7400,.00025,.007,.45)
        dust(.153,105,485,.003,.077,.86)
        dust(.17,820,3800,.012,.071,.28)
        out=chamber(out,.61,.22)
    elif name=='time':
        # Brass escapement and a reversed reflection.
        for at,f,g in [(.004,1210,.46),(.041,670,.29),(.31,935,.52),(.333,1910,.19)]:
            chip(at,f,g,.026)
            dust(at,160,680,.0007,.019,g*1.5)
        t=clock(.238)
        place(.07,grains(.238,490,1970)*np.exp((t-.238)*15)*np.clip((.238-t)/.005,0,1),.32)
        out=chamber(out,.38,.12)
    elif name=='dimensions':
        dust(.004,57,202,.004,.162,.93)
        for i,at in enumerate([.012,.065,.148,.277,.445]):
            dust(at,185,1180,.013,.064,.77*.76**i)
            dust(at+.01,1370,4950,.006,.048,.43*.78**i)
        out=chamber(out,.95,.37)
    elif name=='causality':
        # A single strike with its own precursor, cut short on impact.
        chip(.247,418,.38,.065)
        dust(.245,97,427,.0006,.102,1)
        dust(.245,740,5200,.0007,.036,.83)
        place(.013,out[round(.245*sr):round(.455*sr)][::-1].copy(),.59)
        chip(.371,1450,.16,.037)
        out=chamber(out,.73,.19)
    elif name=='seam':
        # A stone joint tears open, with air drawn into the gap.
        dust(.005,125,770,.001,.103,.95)
        dust(.025,43,138,.021,.42,.93)
        for at in sorted(rng.uniform(.04,2.66,40)):
            chip(at,rng.uniform(265,1850),.19*(1-at/3),rng.uniform(.01,.062))
        t=clock(2.8)
        place(.015,grains(2.8,134,1460)*np.sin(np.pi*t/2.8)**1.4,.68)
        dust(2.62,76,330,.012,.061,.59)
        out=chamber(out,1.18,.26)
    elif name=='hollow':
        # Wind moving past broken stone, with a diffuse return from the chasm.
        dust(.012,42,148,.017,.46,1.14)
        dust(.01,145,670,.002,.167,.83)
        for i,at in enumerate([.07,.54,1.27,2.2]):
            dust(at,151+i*48,885+i*230,.16,.36,.45-i*.072)
        for at in rng.uniform(.29,1.78,9):
            chip(at,rng.uniform(520,1250),.052,.13)
        out=chamber(out,2.63,.53)
    t=clock(duration)
    out=band(out,32,12800)*np.clip((duration-t)/.17,0,1)
    pcm=(unit(np.tanh(unit(out)*1.5))*peak*32767).astype('<i2')
    data=subprocess.run(['ffmpeg','-v','error','-f','s16le','-ar',str(sr),'-ac','1','-i','-','-c:a','libvorbis','-q:a','4','-f','ogg','-'],input=pcm.tobytes(),capture_output=True,check=True).stdout
    (root/(name+'.b64')).write_bytes(base64.encodebytes(data))
cues={'heartbeat':(.77,.55),'pulse':(.84,.63),'refusal':(2.05,.71),'converge':(2.52,.66),'zero':(3.45,.77),'relic':(2.1,.51)}
casts={'energy':(.56,.51),'gravity':(.94,.61),'matter':(.68,.52),'space':(.66,.49),
       'time':(.61,.47),'dimensions':(1.06,.57),'causality':(.85,.54)}
cues.update(casts)
realm={'seam':(2.94,.54),'hollow':(3.64,.49)}
cues.update(realm)
import sys
for i,(key,args) in enumerate(cues.items()):
    if '--casts-only' in sys.argv and key not in casts:continue
    if '--realm-only' in sys.argv and key not in realm:continue
    render(key,*args,710+i)
(root/'sounds.json').write_text(json.dumps({k:{'sounds':['absolute:'+k]} for k in cues},indent=2))
