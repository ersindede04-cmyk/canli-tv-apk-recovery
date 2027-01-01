# Umut TV — Sonraki Sürüm Yapılacaklar Listesi

**Hedef sürüm:** 1.8.68 (planlanan)  
**Branch:** `feature/tivimate-interface-redesign`

## 1. Kanal logolarını tamamlama ve düzeltme

- [ ] Çizgi Film kategorisindeki logosu eksik kanalları tespit et ve tamamla.
- [ ] Dini kategorisindeki logosu eksik kanalları tespit et ve tamamla.
- [ ] Diğer kategorileri de tarayarak eksik, yanlış veya eski logoları belirle.
- [ ] TRT Çocuk gibi bilinen kanalların güncel/orijinal logolarını güvenilir kaynaklardan bul.
- [ ] Kanal adı ve alternatif yazımları için doğru logo eşleştirmeleri oluştur; benzer isimli kanalların logolarını birbirine karıştırma.
- [ ] Mümkün olan logoları uygulamaya yerel varlık olarak ekle; böylece ilk açılışta internetten logo indirme zorunluluğunu azalt.
- [ ] Yerel logosu bulunmayan kanallar için mevcut uzaktan logo yükleme yöntemini yedek olarak koru.
- [ ] Logo bulunamadığında bozuk görsel yerine tutarlı bir varsayılan kanal simgesi göster.

## 2. Kontrol ve kabul testleri

- [ ] Her logonun doğru kanal adıyla eşleştiğini kategori kategori doğrula.
- [ ] TRT Çocuk ve Dini kategorisindeki kanalları özellikle kontrol et.
- [ ] Logo dosyalarının Android TV Box, tablet ve telefonda doğru ölçeklendiğini kontrol et.
- [ ] Önbellek temizken ve internet bağlantısı yokken yerel logoların görüntülendiğini doğrula.
- [ ] Logo yükleme iyileştirmelerinin kanal listesi kaydırma, kumanda odağı ve uygulama performansını olumsuz etkilemediğini test et.

## 3. Ulusal ve Haber listelerinde kademeli kanal oluşturma

- [ ] İlk ekranda ilk 15 kanal satırını oluştur.
- [ ] Kullanıcı 12. kanala yaklaşınca sonraki 15 kanalı ekle.
- [ ] Liste sonuna kadar 15'erli grupları otomatik ve ihtiyaç oldukça hazırla.
- [ ] D-pad odağı son satırlara geldiğinde de yeni grubu tetikle; yalnızca parmakla kaydırmaya bağlı kalma.
- [ ] Kanal sırası, seçili kanal, favoriler, arama ve kategori filtresini koru.
- [ ] Kullanıcıya ayrı Ulusal 1 / Ulusal 2 veya Haber 1 / Haber 2 kategorileri gösterme.
- [ ] Satır görünümlerini mümkünse RecyclerView ile geri dönüştür; yalnızca satır ekleyip sonsuza kadar biriktirmenin bellek etkisini ölç.
- [ ] Özellikle X96 Max Plus / Android 9 cihazında uzun listede D-pad, hava faresi ve kanal değişimini test et.

## 4. ATV yayın kaynağını teşhis etme ve sağlam varsayılan seçme

- [ ] Mevcut ana ATV adresini kaydet: `https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_1080p.m3u8`.
- [ ] Mevcut uygulama kodunda ATV için zaten eklenen 720p alternatifi kontrol et: `https://rnttwmjcin.turknet.ercdn.net/lcpmvefbyo/atv/atv_720p.m3u8`.
- [ ] Farklı açık M3U listelerinde aynı yayıncı/CDN adresinin 720p ve genel master varyantlarının yayımlandığını karşılaştır; kaynak listesinde görünmesi tek başına çalıştığı anlamına gelmez.
- [ ] Uygulamanın uzaktan M3U yenilemesi aynı adlı kanalda ana URL'yi otomatik değiştirebiliyor. ATV için bu davranışı incele; doğrulanmamış uzaktan adresin varsayılanı sessizce değiştirmesini önle.
- [ ] ATV'nin 1080p, 720p ve varsa master varyantlarını aynı ağ ve aynı cihazda süreklilik, ilk görüntü süresi, takılma ve yeniden bağlanma açısından test et.
- [ ] Cihazda en stabil doğrulanan HLS adresini varsayılan yap; diğer geçerli adresleri ATV kanalının alternatif yayınları olarak tut.
- [ ] Resmî ATV canlı yayın sayfasını ve yayıncının resmî YouTube canlı yayınını yalnızca uygun yedek seçenek olarak değerlendir; uygulama içi oynatma uyumluluğunu ayrıca test et.
- [ ] Alternatif kaynağa geçişte önceki ExoPlayer/MediaCodec oturumunun tamamen durdurulup temizlendiğini doğrula.
- [ ] ATV testleri tamamlanmadan herhangi bir kaynağı kesin olarak "çalışıyor" veya "sunucu arızalı" diye işaretleme.


## 5. Kategoriler arası donma ve beklenmedik kapanma

- [ ] Belgesel → Haber gibi farklı kategoriler arası geçişi X96 Max Plus / Android 9 üzerinde tekrar üret ve ayrı bir test senaryosu olarak kaydet.
- [ ] Mevcut `applyOverlayCategory()` çağrısının `renderChannels()` üzerinden tüm satırları ana UI thread üzerinde eşzamanlı oluşturduğunu dikkate al; ilk 15 satırla başla ve sonraki grupları gerektiğinde ekle.
- [ ] Kategori değişiminde önceki kategoriye ait gecikmeli logo zamanlayıcısını iptal et; eski kategoriye ait bekleyen logo hedeflerinin yeni satırlarla karışmasını engelle.
- [ ] Listeyi değiştirirken ScrollView konumunu, D-pad odak referanslarını ve bekleyen kanal geçişlerini güvenli biçimde sıfırla/yeniden kur.
- [ ] Kategori değişiminde oynatılan yayını gereksiz yere yeniden başlatma; yalnızca kullanıcı kanal seçtiğinde player oturumunu değiştir.
- [ ] Kategori başına satır oluşturma süresini, UI thread gecikmesini, heap kullanımını ve logo kuyruğu büyüklüğünü logla.
- [ ] Java çökme raporuna ek olarak düşük bellek nedeniyle süreç öldürülmesi (native/OOM/system kill) ihtimalini logcat ve sistem bellek kayıtlarıyla ayırt et.
- [ ] Hızlı kategori geçişleri (Belgesel → Haber → Ulusal → Müzik → Çizgi Film) ve uzun listelerde D-pad/air-mouse testlerini yap.
- [ ] 1.8.68 APK'sını oluşturmadan önce derleme ve sürüm doğrulamasını tamamla; fiziksel cihaz testi yapılmadan stabilite garantisi verme.

## Uygulama notları

- Kullanıcıya gösterilen kategori yapısı değiştirilmeyecek; amaç yalnızca mevcut kanalların logo kalitesini ve kapsamasını iyileştirmektir.
- Logo eşleştirmelerinde kanal adı esas alınmalı; yalnızca listedeki sıra numarasına güvenilmemelidir.
- Kaynağı belirsiz veya yanlış kanala ait olduğu anlaşılan logolar kullanılmamalıdır.
- Bu dosya bir sonraki sürüm için iş listesidir; maddeler tamamlanmadan tamamlandı olarak işaretlenmemelidir.
