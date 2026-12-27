# ortak yardimcilar
tap(){ # metne dokun
 for i in $(seq ${N:-6}); do adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml u.xml >/dev/null 2>&1
  xy=$(python3 - "$1" <<'P'
import re,sys
s=open('u.xml',encoding='utf-8').read()
for t in re.findall(r'<node [^>]*>',s):
    a=dict(re.findall(r'([\w-]+)="([^"]*)"',t))
    if re.fullmatch(sys.argv[1],a.get('text','')) or re.fullmatch(sys.argv[1],a.get('content-desc','')):
        x=list(map(int,re.findall(r'\d+',a['bounds']))); print((x[0]+x[2])//2,(x[1]+x[3])//2); break
P
)
  [ -n "$xy" ] && { adb shell input tap $xy; return 0; }; [ "$i" = "${N:-6}" ] || sleep 2; done; echo "   (bulunamadi: $1)"; return 1; }
yaz(){ adb shell uiautomator dump /sdcard/u.xml >/dev/null 2>&1; adb pull /sdcard/u.xml u.xml >/dev/null 2>&1; python3 -c "
import re;s=open('u.xml',encoding='utf-8').read();print('   ekran:',' | '.join(t for t in re.findall(r' text=\"([^\"]+)\"',s))[:400])"; }
durum(){ p=$(adb shell pidof $P | tr -d '\r'); [ -z "$p" ] && { echo "   $1: islem YOK"; return; }
 echo "   $1: oom_adj=$(adb shell su 0 cat /proc/$p/oom_score_adj 2>/dev/null | tr -d '\r') onplan_servis=$(adb shell dumpsys activity services $P | grep -c 'isForeground=true')"; }
cokme(){ echo "   cokme: $(adb logcat -d -b crash | grep -c "$P")"; adb logcat -d -b crash | grep -A8 "$P" | head -20; }
