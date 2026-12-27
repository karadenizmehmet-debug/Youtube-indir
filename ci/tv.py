# Sahte TV: /check'e anahtar verir, /upload'i saniyede ~1 MB okur
import http.server,time,sys
class H(http.server.BaseHTTPRequestHandler):
    def log_message(s,*a):pass
    def yanit(s,b): s.send_response(200); s.send_header('Content-Length',str(len(b))); s.end_headers(); s.wfile.write(b)
    def do_GET(s): print('   TV: ',s.path,flush=True); s.yanit(b'OK '+b'a'*32)
    def do_PUT(s):
        n=int(s.headers['Content-Length']); d=0; print('   TV: upload basladi',n,flush=True)
        while d<n:
            b=s.rfile.read1(min(100000,n-d))
            if not b: break
            d+=len(b); time.sleep(len(b)/1e6)
        print('   TV: upload bitti',d,'/',n,'TAM' if d==n else 'YARIM',flush=True); s.yanit(b'OK')
http.server.ThreadingHTTPServer(('0.0.0.0',9000),H).serve_forever()
