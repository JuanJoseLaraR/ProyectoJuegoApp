import subprocess, sys, pathlib, time, xml.etree.ElementTree as ET
ROOT=pathlib.Path(__file__).parent
ADB=r'C:\Users\lalog\AppData\Local\Android\Sdk\platform-tools\adb.exe'
def adb(*a): return subprocess.run([ADB,*a],capture_output=True,check=True).stdout
if sys.argv[1]=='abrir':
    print(adb('shell','am','start','-n','com.actividad.proyectojuego/.PortadaActivity').decode())
elif sys.argv[1]=='tap':
    adb('shell','input','tap',sys.argv[2],sys.argv[3])
elif sys.argv[1]=='back': adb('shell','input','keyevent','4')
elif sys.argv[1]=='captura':
    name=sys.argv[2]
    (ROOT/'evidencias'/f'{name}.png').write_bytes(adb('exec-out','screencap','-p'))
    adb('shell','uiautomator','dump','/sdcard/doc_ui.xml')
    data=adb('shell','cat','/sdcard/doc_ui.xml')
    (ROOT/'evidencias'/f'{name}.xml').write_bytes(data)
    for n in ET.fromstring(data).iter('node'):
        if n.get('text') or n.get('content-desc'):
            print(n.get('text') or n.get('content-desc'), n.get('bounds'))
