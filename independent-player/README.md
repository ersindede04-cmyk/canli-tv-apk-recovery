# Canlı TV Independent

Google Play Billing veya PairIP SDK kullanmayan, Android telefon ve tabletlerde bağımsız kurulabilen M3U/M3U8 oynatıcı.

## Özellikler

- İlk açılışta projedeki kontrollü Türkiye başlangıç listesini yükler.
- Kullanıcı kendi HTTP(S) M3U/M3U8 listesini de girebilir.
- Sol üstte şeffaf, dikey ve parmakla kaydırılabilir kanal paneli.
- Media3/ExoPlayer ile HLS ve desteklenen diğer medya akışları.
- Oynatıcı sağ üstünde kalite menüsü: Otomatik ve yayın tarafından sunulan çözünürlük/bitrate seçenekleri.
- Kalite seçimi yalnızca akışın sunduğu video varyantları için gösterilir; tek kaliteli yayına yapay seçenek eklenmez.
- Kanal değişince yeni yayın için otomatik kalite seçimi yeniden başlar.
- Google Play Store hesabı veya mağaza lisans doğrulaması istemez.

## Türkiye başlangıç listesi

channels-tr.m3u şu an TRT 1, TRT Haber, TRT Spor ve TRT Spor Yıldız için kamuya açık TRT yayın CDN adreslerini içerir. Bu adresler yayıncı tarafından değiştirilebilir veya bölgesel/teknik kısıtlamalara tabi olabilir. Her kanalın cihaz ve ağ üzerinde ayrıca test edilmesi gerekir.

Bu proje eski uygulamanın lisans korumasını değiştirmez veya atlatmaz; bağımsız bir uygulamadır. Yalnızca kullanma hakkınız olan yayınları/listeleri kullanın. Topluluk listelerindeki her URL'nin yayın hakkı veya sürekli çalışması garanti değildir.


## Kanal listesi 1.2.0

- Yerleşik listede 95 farklı kanal bulunur.
- Liste, alpayaydemir-ui/tv-kanal-listesi projesindeki günlük güncellenen ücretsiz Türkiye M3U çalışması incelenerek genişletildi.
- Yalnızca HTTPS ve yayıncı/dağıtım CDN alan adları seçildi; geo-blocked, 7/24 olmayan, abonelikli olduğu bilinen veya kaynağı belirsiz kanallar dışarıda bırakıldı.
- Kaynak listeler topluluk çalışmasıdır; URL'ler yayıncı tarafından değiştirilebilir. Her kanalın bu derlemede fiziksel cihazda oynatıldığı garanti edilmez.


## Sürüm 1.3.0: Tematik kanal grupları

Yerleşik kanal listesi kategoriye göre sıralanır ve `group-title` alanları Türkçe tematik gruplara normalize edilir: Haber, Ulusal, Belgesel ve Kültür, Spor, Müzik, Çocuk, Yerel, Eğitim, Yaşam ve Genel. Toplam kanal sayısı: 95. Kanal sayısı ve yayın erişilebilirliği aynı şey değildir; her URL'nin çalışması ayrıca cihazda doğrulanmalıdır.


## Sürüm 1.4.0: Güncel kanal listesi

- Yerleşik listede 101 benzersiz kanal bulunur.
- Kaynak: alpayaydemir-ui/tv-kanal-listesi; kaynak M3U'da 162 kayıt vardı. Yinelenenler, HTTP adresleri, yayıncı/CDN dışı proxyler, geo-blocked, 7/24 olmayan ve ücretli kanallar elendi.
- Sözcü TV kaydı, upstream listede ATV adresine yönlendiği için çıkarıldı. Sözcü'nün resmi canlı sayfasında M3U/HLS adresi yerine YouTube oynatıcısı bulunduğundan ExoPlayer listesine eklenmedi.
- Koza TV yayıncı CDN adresi korunmuştur.
- Kaynak depo da yayınların anlık test edilmediğini belirtiyor. APK derleme başarısı, her kanalın canlı oynatıldığını kanıtlamaz.
- Kategoriler: Haber 17, Ulusal 22, Belgesel ve Yaşam 3, Spor 6, Müzik 12, Çocuk 5, Yerel 24, Eğitim ve Kamu 5, Genel 7.


## Sürüm 1.5.0: Tam ekran ve ekran yönü

- Oynatıcıya tam ekran düğmesi eklendi; tam ekrana geçerken yatay ekran ve sistem çubuklarını gizleme kullanılır.
- Tam ekrandan çıkınca uygulama normal görünümüne ve cihazın varsayılan ekran yönü davranışına döner.
- Normal kullanımda cihazın dikey/yatay ekran yönü değişiklikleri desteklenir.
- Kalite menüsü, yayın tarafından bildirilen gerçek video çözünürlüklerini gösterir. 240p/360p/480p/720p/1080p seçenekleri yalnızca kaynakta varsa seçilebilir; olmayan çözünürlükler üretilmez.
- Öncelik temel canlı yayın, kanal değiştirme ve kararlı oynatıcıdır. PiP/bölünmüş ekran sonraki sürüm için ertelenmiştir.
- Gerçek cihazda tam ekran, yatay/dikey dönüş ve her kanalın oynatılması ayrıca test edilmelidir.


## Sürüm 1.8.40 — CNN Türk / Sözcü TV canlı yönlendirme düzeltmesi

- CNN Türk ve Sözcü TV, kanal kimliğinden tahminî `embed/live_stream?channel=` adresi üretmek yerine resmî YouTube kanalının `/live` rotasını doğrudan açar.
- YouTube `/watch?v=` ve `/live/VIDEO_ID` yönlendirmeleri, video kimliğini alıp uygulama içi gömülü oynatıcıya taşır.
- TLC, DMAX, Akit TV ve TVNET'in mevcut oynatma rotaları değiştirilmemiştir.
- Kaynak kodu ve APK derlemesi başarılı olsa da, gerçek cihazda CNN Türk ve Sözcü TV'nin ses/görüntü oynatması kullanıcı tarafından ayrıca doğrulanmalıdır.
- Android paket sürümü: **1.8.40 (versionCode 64)**.
