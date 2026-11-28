# Genera los archivos WAV de música y efectos del juego.
"""Música y efectos retro originales, PCM mono; sin grabaciones ni dependencias externas."""
import math, random, wave, struct
from pathlib import Path
OUT=Path(__file__).resolve().parents[1]/'app/src/main/assets/audio'
OUT.mkdir(parents=True,exist_ok=True)
SR=22050
def save(name,data):
    peak=max(1,max(abs(x) for x in data));gain=.8/peak if peak>.8 else 1
    with wave.open(str(OUT/(name+'.wav')),'wb') as f:
        f.setparams((1,2,SR,0,'NONE','not compressed'))
        f.writeframes(struct.pack('<'+'h'*len(data),*(int(max(-1,min(1,x*gain))*32767) for x in data)))
def tone(buf,start,dur,freq,amp=.15,kind='tri',end=None):
    offset=int(start*SR);count=min(int(dur*SR),len(buf)-offset);phase=0
    for i in range(max(0,count)):
        t=i/SR;f=freq if end is None else freq+(end-freq)*i/max(1,count)
        phase+=f/SR;q=phase%1
        v=math.sin(2*math.pi*q) if kind=='sin' else (1 if q<.25 else -.333) if kind=='pulse' else 1-4*abs(q-.5)
        envelope=min(1,t/.012)*min(1,(dur-t)/.045)
        buf[offset+i]+=v*amp*max(0,envelope)
def noise(buf,start,dur,amp,seed):
    r=random.Random(seed);off=int(start*SR);last=0
    for i in range(min(int(dur*SR),len(buf)-off)):
        last=.65*last+.35*r.uniform(-1,1);buf[off+i]+=last*amp*math.exp(-i/(dur*SR)*5)
def note(n):return 440*2**((n-69)/12)
for name,bpm,progression in [('laboratorio',96,[48,53,57,55]),('batalla',132,[45,41,48,43])]:
    beat=60/bpm;duration=beat*64;data=[0.] * int(duration*SR)
    motif=[0,7,12,16,14,7,4,11] if name=='laboratorio' else [0,12,7,10,0,7,15,12]
    for step in range(128):
        root=progression[(step//8)%4];when=step*beat/2
        tone(data,when,beat*.42,note(root+12+motif[step%8]),.065,'pulse')
        if step%2==0:tone(data,when,beat*.8,note(root),.14,'tri')
        if step%8==0:
            for semitone in [0,3 if name=='batalla' else 4,7]:tone(data,when,beat*3.8,note(root+12+semitone),.025,'sin')
        if name=='batalla':
            if step%4==0:tone(data,when,.14,110,.22,'sin',38)
            if step%4==2:noise(data,when,.13,.32,step)
            noise(data,when,.045,.1,step+99)
    # Entradas/salidas cortas evitan clics al cerrar el bucle.
    for i in range(220):data[i]*=i/220;data[-1-i]*=i/220
    save(name,data)
for name,duration in [('comer',1.4),('beber',1.5),('ducha',2.2),('dormir',1.6),('construir',1.3),('maquina',1.0),('golpe',.45),('impacto',.6),('derrota',1.8),('victoria',1.7),('monkey',1.1),('comprar',.5),('seleccion',.15),('alerta',.8),('curar',.8)]:
    b=[0.]*int(duration*SR)
    if name=='comer':
        for i in range(5):noise(b,i*.25,.12,.5,i);tone(b,i*.25,.1,100,.16,'sin',65)
    elif name=='beber':
        for i in range(7):tone(b,i*.18,.15,260+i%3*90,.2,'sin',110);noise(b,i*.18,.08,.08,i)
    elif name=='ducha':
        for i in range(20):noise(b,i*.1,.25,.18,i)
    elif name=='golpe' or name=='impacto':noise(b,0,.35,.7,42);tone(b,0,.25,180,.4,'sin',35)
    elif name=='construir':
        for i in range(5):tone(b,i*.22,.12,700-i*65,.14,'pulse');noise(b,i*.22,.1,.35,i)
    elif name=='derrota':noise(b,0,.9,.8,9);tone(b,0,1.5,420,.22,'tri',40)
    else:
        melodies={'dormir':[72,67,64,60],'maquina':[48,60,67,72,79],'victoria':[60,64,67,72,79,84],'monkey':[67,72,79,84],'comprar':[76,88],'seleccion':[84],'alerta':[76,64,76,64],'curar':[60,67,72,76]}
        notes=melodies[name];step=duration/len(notes)
        for i,n in enumerate(notes):tone(b,i*step,step*.9,note(n),.2,'tri')
    save(name,b)
for name in ['loro','monkey_saludo','timmy','barba','vuelo','reloj']:
    b=[0.]*int(1.5*SR)
    if name=='loro':
        for i,f in enumerate([1100,1500,950,1700]):tone(b,i*.26,.18,f,.15,'sin',f*.6)
    elif name=='monkey_saludo':
        for i in range(3):tone(b,i*.35,.22,400,.16,'tri',800);tone(b,i*.35+.12,.13,800,.12,'sin',350)
    elif name=='timmy':tone(b,0,.5,180,.2,'tri',950);tone(b,.55,.3,450,.12,'sin',150)
    elif name=='barba':
        for i in range(12):tone(b,i*.1,.12,90+i%3*15,.09,'pulse');noise(b,i*.1,.1,.1,i)
    elif name=='vuelo':noise(b,0,1.4,.4,23);tone(b,0,1.3,110,.18,'tri',420)
    else:
        for i in range(6):tone(b,i*.23,.045,1400 if i%2 else 900,.17,'sin');noise(b,i*.23,.03,.12,i)
    save(name,b)
print('23 WAV originales generados')
