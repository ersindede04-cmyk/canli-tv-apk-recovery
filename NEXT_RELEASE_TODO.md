# Umut TV — Stabilizasyon görev listesi

**Hedef sürüm:** 1.8.69 (düzeltme ve teşhis sürümü)  
**Mevcut temel:** 1.8.68 / versionCode 92 — GitHub Actions derlemesi başarılı  
**Branch:** `feature/tivimate-interface-redesign`

## A. 1.8.68 doğrulaması

- [x] GitHub Actions Gradle derlemesi başarılı.
- [x] APK paket adı ve sürüm doğrulaması başarılı: `com.canlitv.independent`, 1.8.68 / 92.
- [x] APK ve kaynak ZIP artifact'leri üretildi.
- [ ] X96 Max Plus / Android 9 üzerinde fiziksel regresyon testi yapılacak; otomatik derleme cihaz kararlılığını kanıtlamaz.

## B. Ulusal ve Haber kategori kararlılığı

- [ ] İlk 15 satırın çizilmesini ve 12. satır civarında sonraki 15 satırın eklenmesini doğrula.
- [ ] D-pad odağı ve parmak kaydırma ile ek grupların yüklenmesini ayrı ayrı dene.
- [ ] Belgesel → Haber → Ulusal → Müzik → Çizgi Film geçişlerini tekrar et.
- [ ] Kategori değişiminde eski logo istekleri, odak referansları ve gecikmiş kanal geçişlerinin yeni listeye taşınmadığını doğrula.
- [ ] Liste oluşturma süresi, UI thread gecikmesi, heap ve logo kuyruğu büyüklüğünü kaydet.
- [ ] Mevcut LinearLayout/ScrollView yapısının 15'erli eklemeyle sınırlı kaldığını, gerçek view recycling olmadığını unutma; uzun vadede RecyclerView seçeneğini değerlendir.
- [ ] Spor, Müzik, Belgesel ve Çizgi Film kategorilerinin mevcut çalışan davranışını koru.

## C. ATV hiç açılmıyor — yayın adresi önceliği

- [x] Kaynak kodda uzaktaki M3U'nun eşleşen kanalın `current.url` alanını değiştirdiği tespit edildi.
- [x] 1.8.69 yamasında ATV ana adresini 1080p olarak sabitle; uzak M3U'dan gelen güvenilir farklı adresi yalnızca alternatif olarak sakla.
- [x] Eski önbellek/uzak kaynak ATV'nin ana adresini sonradan değiştiremesin diye `applyPreferredDirectSources` içinde ATV önceliği uygula.
- [x] 720p adresini alternatif olarak tut.
- [ ] 1080p, 720p ve bulunan uzak M3U alternatiflerini aynı TV Box ve ağ üzerinde sırayla dene.
- [ ] Her adres için ilk görüntü, ses, 2 dakikalık süreklilik ve kanal değişiminden dönüş testlerini kaydet.
- [ ] Yalnızca cihazda gerçekten çalışan adresi doğrulanmış olarak işaretle; şu an hiçbir ATV adresi cihazda doğrulanmış değil.

## D. Spor ve Müzik kanallarında player görüntüsünün donması

- [x] 1.8.68'de eski video karesinin player reset sırasında tutulduğu tespit edildi.
- [x] 1.8.69'da kanal değişiminde eski kareyi tutma davranışını kapat; yeni yayın ilk karesi gelene kadar eski kanal görüntüsü gösterilmesin.
- [x] Video boyutu ve oynatma durumuna ilişkin ek tanılama kayıtları ekle.
- [ ] Testte sesin devam edip etmediğini, görüntünün siyaha dönüp dönmediğini ve ilk kare callback'inin gelip gelmediğini ayırt et.
- [ ] Media3/ExoPlayer, HLS manifest, codec/MediaCodec ve video surface yaşam döngüsünü bu bulgulara göre düzelt.
- [ ] Eski kanalın geç gelen hata/kurtarma callback'inin yeni seçilen kanalı etkilemediğini doğrula.

## E. Regresyon ve yayın

- [ ] ATV, spor, müzik ve yoğun Haber/Ulusal listelerinde tekrar test.
- [ ] Uygulama açılış süresi ve ilk kanal görüntü süresini ölç.
- [ ] Gradle derlemesi, APK paket adı, versionCode 93 / versionName 1.8.69 ve artifact bütünlüğünü doğrula.
- [ ] Fiziksel cihaz testi tamamlanmadan “sorun çözüldü” deme.

## Uygulama sınırları

- ATV için 1080p adresinin sabitlenmesi, adresin çalıştığının kanıtı değildir; yalnızca otomatik yanlış adres değişimini önler.
- Eski görüntüyü gizlemek görsel yanıltmayı önler; spor/müzik akışındaki gerçek video donmasını tek başına çözmez.
- Ulusal/Haber kademeli çizimi gerçek RecyclerView geri dönüşümü değildir.
- Çalışan Spor, Müzik, Belgesel ve Çizgi Film kategorilerinin mevcut işleyişini koru.
