# İndir

YouTube, Instagram ve yt-dlp'nin desteklediği diğer sitelerden video/ses indiren Android uygulaması.

- Linki kopyala, uygulamayı aç, ortadaki büyük düğmeye dokun. İstersen uygulamada **Paylaş > İndir** seç.
- Video (MP4, kalite seçimi) veya ses (MP3).
- Dosyalar `Filmler/İndir` ve `Müzik/İndir` klasörüne kaydedilir.
- yt-dlp motoru günde bir kez kendiliğinden güncellenir.
- **Instagram görselleri:** gönderideki fotoğrafları seç, seçtiklerini tek ZIP olarak `İndirilenler/İndir` klasörüne indir. Giriş gerekmez; gizli hesaplar için isteğe bağlı giriş var.

APK: [Releases](https://github.com/karadenizmehmet-debug/youtube-indir/releases/latest) (`main`'e her push'ta GitHub Actions derler).

Yalnızca indirme hakkınız olan içerikler için kullanın.

© Mehmet Karadeniz, 2026-2027

## Güncelleme

Uygulama açılınca yeni sürüme kendisi bakar, APK'yı indirir ve **Güncelle** düğmesini gösterir. Sürüm numarasına dokunmak da denetler. CI her derlemede sürüm kodunu artırır ve Release'e APK ile birlikte `surum.json` koyar. İmza anahtarı değişirse güncelleme kurulamaz.
