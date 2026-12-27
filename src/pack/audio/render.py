"""Original non-musical effects. Regenerate encoded assets using Python, numpy and FFmpeg."""
import numpy as np
import subprocess, pathlib, base64, json
root=pathlib.Path(__file__).resolve().parent
rate=32000
rng=np.random.default_rng(753)
tau=2*np.pi
def noise(t,scale):
    return np.interp(t,np.arange(0,t[-1]+2/scale,1/scale),rng.normal(size=int(np.ceil((t[-1]+2/scale)*scale)))[:len(np.arange(0,t[-1]+2/scale,1/scale))])
def thump(t,pitch,decay):
    u=np.maximum(0,t)
    return (1-np.exp(-u*380))*np.exp(-u*decay)*(np.sin(tau*(pitch*u+1.8*(1-np.exp(-u*40))))+.27*np.sin(tau*1.97*pitch*u)+.16*noise(u,310))
def render(name,duration):
    t=np.arange(int(duration*rate))/rate
    if name=='heartbeat':
        y=thump(t,65,16)+.71*thump(t-.235,81,21)
    if name=='refusal':
        y=.15*noise(t,1200)*np.exp(-((t-.32)/.14)**2)+thump(t-.36,57,4)
        u=np.maximum(0,t-.36)
        for f in (365,977,1748,2563,3360):
            y+=.075*np.sin(tau*f*u)*np.exp(-u*(1.6+f/1800))
    if name=='converge':
        y=(noise(t,220)*.38+noise(t,2400)*.09+np.sin(tau*(49*t+23*t*t))*.26)
        y*=np.exp(-((t-1.64)/.56)**2)
        y+=.75*thump(t-1.66,98,14)
    if name=='zero':
        y=1.35*thump(t,44,3.4)+noise(t,92)*np.exp(-t*2)*.65+noise(t,5400)*np.exp(-t*5)*.27
        for i in range(22):
            u=np.maximum(0,t-rng.uniform(.05,1.1))
            y+=.085*np.sin(tau*rng.uniform(1150,4100)*u)*np.exp(-u*13)
    y*=np.minimum(1,t*700)*np.minimum(1,(duration-t)*8)
    y=np.tanh(y*1.45)
    pcm=(y/np.max(abs(y))*22000).astype('<i2')
    data=subprocess.run(['ffmpeg','-loglevel','error','-f','s16le','-ar',str(rate),'-ac','1','-i','-','-c:a','libvorbis','-q:a','3','-f','ogg','-'],input=pcm.tobytes(),capture_output=True,check=True).stdout
    (root/(name+'.b64')).write_bytes(base64.encodebytes(data))
names={'heartbeat':.63,'refusal':2.1,'converge':2.05,'zero':2.8}
for name,duration in names.items():render(name,duration)
(root/'sounds.json').write_text(json.dumps({n:{'sounds':['absolute:'+n]} for n in names},indent=2))
