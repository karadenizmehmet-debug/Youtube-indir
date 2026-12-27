import http.server,time
V=open('deneme.mp4','rb').read()
class H(http.server.BaseHTTPRequestHandler):
    def log_message(s,*a):pass
    def bas(s,n,kod=200): s.send_response(kod); s.send_header('Content-Type','video/mp4'); s.send_header('Content-Length',str(n)); s.end_headers()
    def do_HEAD(s): s.bas(len(V))
    def do_GET(s):
        ad=s.path[1:].split('.')[0]; s.bas(len(V)); d=0
        try:
            while d<len(V):
                s.wfile.write(V[d:d+60000]); s.wfile.flush(); d+=60000
                if d==600000: print('  ',ad,'basladi',flush=True)
                time.sleep(.06)
            print('  ',ad,'sunucu tamamini verdi',flush=True)
        except Exception as e: print('  ',ad,'baglanti koptu',d,'/',len(V),flush=True)
http.server.ThreadingHTTPServer(('0.0.0.0',9000),H).serve_forever()
