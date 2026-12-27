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
    t=clock(duration)
    out=band(out,32,12800)*np.clip((duration-t)/.17,0,1)
    pcm=(unit(np.tanh(unit(out)*1.5))*peak*32767).astype('<i2')
    data=subprocess.run(['ffmpeg','-v','error','-f','s16le','-ar',str(sr),'-ac','1','-i','-','-c:a','libvorbis','-q:a','4','-f','ogg','-'],input=pcm.tobytes(),capture_output=True,check=True).stdout
    (root/(name+'.b64')).write_bytes(base64.encodebytes(data))
cues={'heartbeat':(.77,.55),'pulse':(.84,.63),'refusal':(2.05,.71),'converge':(2.52,.66),'zero':(3.45,.77),'relic':(2.1,.51)}
for i,(key,args) in enumerate(cues.items()):render(key,*args,710+i)
(root/'sounds.json').write_text(json.dumps({k:{'sounds':['absolute:'+k]} for k in cues},indent=2))
