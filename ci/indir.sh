P=com.karadeniz.indir; . ci/ortak.sh; adb root >/dev/null; sleep 3
ffmpeg -loglevel error -f lavfi -i testsrc=s=640x360:d=40 -f lavfi -i sine=d=40 -c:v libx264 -b:v 2500k -minrate 2500k -maxrate 2500k -bufsize 1M -x264-params nal-hrd=cbr -pix_fmt yuv420p -c:a aac deneme.mp4 -y; ls -l deneme.mp4
python3 ci/sunucu.py > sunucu.log 2>&1 &
for AD in eski yeni; do
 echo "######## $AD"; adb uninstall $P >/dev/null 2>&1; adb install -r $AD.apk | tail -1; adb logcat -b crash -c; adb shell rm -rf /sdcard/Movies/İndir /sdcard/Movies/Indir
 for CIK in HOME BACK; do
  adb shell am force-stop $P; adb shell am start -W -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT "http://10.0.2.2:9000/$AD$CIK.mp4" -n $P/.MainActivity >/dev/null; sleep 12; [ $CIK = HOME ] && yaz
  echo "-- indirirken $CIK"; tap 'Videoyu indir'; sleep 2; [ $AD$CIK = yeniHOME ] && { N=3 tap "Allow" && echo '   izin penceresi cikti, onaylandi'; }; for i in $(seq 20); do grep -q "$AD$CIK basladi" sunucu.log && break; sleep 1; done; sleep 1; echo "   cikista: $(grep $AD$CIK sunucu.log | tr '\n' ';')"
  adb shell input keyevent $CIK; sleep 2; durum "cikinca"; adb shell dumpsys notification --noredact | grep -A25 "pkg=$P" | grep -oP 'android.title=\K.*' | head -1
  adb shell am kill $P; sleep 1; durum "am kill sonrasi"; sleep 22; grep "$AD$CIK" sunucu.log; adb shell "find /sdcard/Movies -type f | xargs ls -l" 2>/dev/null | awk '{print "   dosya",$5,$NF}'; durum "bitince"
  adb shell am start -W -n $P/.MainActivity >/dev/null; sleep 3; yaz
 done
 adb shell screencap -p /sdcard/s.png; adb pull /sdcard/s.png ekran-$AD.png >/dev/null; cokme
done
