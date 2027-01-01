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

## Uygulama notları

- Kullanıcıya gösterilen kategori yapısı değiştirilmeyecek; amaç yalnızca mevcut kanalların logo kalitesini ve kapsamasını iyileştirmektir.
- Logo eşleştirmelerinde kanal adı esas alınmalı; yalnızca listedeki sıra numarasına güvenilmemelidir.
- Kaynağı belirsiz veya yanlış kanala ait olduğu anlaşılan logolar kullanılmamalıdır.
- Bu dosya bir sonraki sürüm için iş listesidir; maddeler tamamlanmadan tamamlandı olarak işaretlenmemelidir.
