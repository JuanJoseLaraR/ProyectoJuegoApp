import ctypes,sys,time,pathlib
u=ctypes.windll.user32
u.SetProcessDPIAware()
def windows():
    result=[]
    @ctypes.WINFUNCTYPE(ctypes.c_bool,ctypes.c_void_p,ctypes.c_void_p)
    def cb(h,p):
        b=ctypes.create_unicode_buffer(1024);u.GetWindowTextW(h,b,1024)
        if b.value and u.IsWindowVisible(h):result.append((h,b.value))
        return True
    u.EnumWindows(cb,0);return result
if sys.argv[1]=='list':
    for h,t in windows():print(h,t)
elif sys.argv[1]=='focus':
    for h,t in windows():
        if sys.argv[2].lower() in t.lower():u.ShowWindow(h,3);u.SetForegroundWindow(h);break
elif sys.argv[1]=='click':
    u.SetCursorPos(int(sys.argv[2]),int(sys.argv[3]));u.mouse_event(2,0,0,0,0);u.mouse_event(4,0,0,0,0)
elif sys.argv[1]=='shot':
    sys.path.insert(0,str(pathlib.Path(__file__).parent/'.deps'))
    from PIL import ImageGrab
    ImageGrab.grab().save(pathlib.Path(__file__).parent/'evidencias'/sys.argv[2])
elif sys.argv[1]=='studio':
    from ctypes import wintypes
    sys.path.insert(0,str(pathlib.Path(__file__).parent/'.deps'))
    from PIL import Image
    hwnd=next(h for h,t in windows() if t.startswith('ProyectoJuego'))
    rect=wintypes.RECT();u.GetWindowRect(hwnd,ctypes.byref(rect));w=rect.right-rect.left;h=rect.bottom-rect.top
    g=ctypes.windll.gdi32
    u.GetWindowDC.restype=ctypes.c_void_p;g.CreateCompatibleDC.restype=ctypes.c_void_p;g.CreateCompatibleBitmap.restype=ctypes.c_void_p;g.SelectObject.restype=ctypes.c_void_p
    g.CreateCompatibleDC.argtypes=[ctypes.c_void_p];g.CreateCompatibleBitmap.argtypes=[ctypes.c_void_p,ctypes.c_int,ctypes.c_int]
    g.SelectObject.argtypes=[ctypes.c_void_p,ctypes.c_void_p]
    u.PrintWindow.argtypes=[ctypes.c_void_p,ctypes.c_void_p,ctypes.c_uint]
    dc=u.GetWindowDC(hwnd);mem=g.CreateCompatibleDC(dc);bmp=g.CreateCompatibleBitmap(dc,w,h);old=g.SelectObject(mem,bmp)
    ok=u.PrintWindow(hwnd,mem,2)
    class BI(ctypes.Structure):
        _fields_=[('size',wintypes.DWORD),('width',wintypes.LONG),('height',wintypes.LONG),('planes',wintypes.WORD),('bits',wintypes.WORD),('compression',wintypes.DWORD),('sizeImage',wintypes.DWORD),('x',wintypes.LONG),('y',wintypes.LONG),('used',wintypes.DWORD),('important',wintypes.DWORD)]
    info=BI();info.size=ctypes.sizeof(BI);info.width=w;info.height=-h;info.planes=1;info.bits=32
    buf=ctypes.create_string_buffer(w*h*4)
    g.GetDIBits.argtypes=[ctypes.c_void_p,ctypes.c_void_p,ctypes.c_uint,ctypes.c_uint,ctypes.c_void_p,ctypes.c_void_p,ctypes.c_uint]
    g.GetDIBits(mem,bmp,0,h,buf,ctypes.byref(info),0)
    Image.frombuffer('RGB',(w,h),buf,'raw','BGRX',0,1).save(pathlib.Path(__file__).parent/'evidencias'/sys.argv[2])
    g.SelectObject(mem,old)
    g.DeleteObject.argtypes=[ctypes.c_void_p];g.DeleteDC.argtypes=[ctypes.c_void_p];u.ReleaseDC.argtypes=[ctypes.c_void_p,ctypes.c_void_p]
    g.DeleteObject(bmp);g.DeleteDC(mem);u.ReleaseDC(hwnd,dc)
    print('Captured Android Studio',ok,w,h)
