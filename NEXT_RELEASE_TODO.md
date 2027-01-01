# Umut TV — Stabilizasyon görev listesi

**Hedef sürüm:** 1.8.70 (kategori geçiş kilidi düzeltmesi)  
**Mevcut temel:** 1.8.68 / versionCode 92 — GitHub Actions derlemesi başarılı  
**Branch:** `feature/tivimate-interface-redesign`

## A. 1.8.69 doğrulaması

- [x] 1.8.69 / versionCode 93 derlemesi ve APK artifact'i doğrulandı.
- [x] Kullanıcı TV Box testinde Ulusal kategorisinde Haber kanallarının görünmesi ve kategori geçişinde çökme tekrarlandı.

## B. Kategori filtreleme ve geçiş düzeltmesi

- [x] Ana menü kategori kartı tıklamasında `categoryTransitionInProgress` kilidinin hem çağıran hem `applyOverlayCategory` tarafından tutulduğu, bu nedenle kategori uygulamasının erken döndüğü tespit edildi.
- [x] 1.8.70'te ana menü tıklaması için ayrı `homeCategoryTransitionPending` kilidi kullan; `applyOverlayCategory` kendi kilidini yönetsin.
- [ ] Ulusal/Haber filtrelerinin X96 Max Plus üzerinde birbirinden ayrıldığını doğrula.
- [ ] Ana menü → Ulusal → Haber → Ulusal ve kategori şeridi üzerinden geçişleri tekrarla; çökme olmadığını doğrula.
- [ ] Kanal listesi ve kategori değişiminde D-pad odak, logo işleri ve gecikmiş callback'leri regresyon testine al.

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
- [ ] Gradle derlemesi, APK paket adı, versionCode 94 / versionName 1.8.70 ve artifact bütünlüğünü doğrula.
- [ ] Fiziksel cihaz testi tamamlanmadan “sorun çözüldü” deme.

## F. Kullanıcının son seçtiği görüntü kalitesini koruma

- [x] Kaynak kodda `preferred_video_height` tercihi SharedPreferences içine kalıcı kaydediliyor.
- [x] Tercih kanal değişimlerinde aynı uygulama ayarından okunuyor; uygulama yeniden açılsa da korunuyor.
- [x] Yeni kanalın video izleri geldiğinde `onTracksChanged` üzerinden tercih yeniden uygulanıyor.
- [x] İstenen kalite yoksa mevcut desteklenen izler içinden en yüksek daha düşük çözünürlük seçiliyor.
- [x] Kalite menüsünde seçilen değer tüm kanallar için genel tercih olarak kaydediliyor.
- [ ] TV Box üzerinde 360p → farklı kanal → uygulamayı kapat/aç → 360p tercihi testi.
- [ ] 360p bulunmayan kanalda 240p/480p gibi mevcut daha düşük izlerin doğru seçildiğini doğrula.
- [ ] 720p, 1080p ve 2160p tercihlerini farklı yayın profillerinde dene.
- [ ] Hedef kalitenin bulunmadığı ve daha düşük izin de olmadığı kanalda oynatmanın otomatik/uygun kaliteyle devam ettiğini doğrula.

## Uygulama sınırları

- ATV için 1080p adresinin sabitlenmesi, adresin çalıştığının kanıtı değildir; yalnızca otomatik yanlış adres değişimini önler.
- Eski görüntüyü gizlemek görsel yanıltmayı önler; spor/müzik akışındaki gerçek video donmasını tek başına çözmez.
- Ulusal/Haber kademeli çizimi gerçek RecyclerView geri dönüşümü değildir.
- Çalışan Spor, Müzik, Belgesel ve Çizgi Film kategorilerinin mevcut işleyişini koru.
