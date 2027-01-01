# Umut TV — Kategori Yönetimi ve Kanal Sayacı Görev Listesi

**Öncelik:** Kritik  
**Kapsam:** Tam ekran oynatıcıdaki sol kanal paneli, kategori şeridi, kanal filtreleme ve sayaç gösterimi.  
**Amaç:** Kategori geçişlerini deterministik, anlaşılır ve kumanda/dokunmatik kullanımında güvenilir hale getirmek. Mevcut çalışan oynatma ve kanal gezinme davranışları korunmalıdır.

## 1. Temel davranış kuralları

- [ ] **Kategori ile kanal gezinmesini birbirinden ayır.** Kanal değiştirme işlemi aktif kategoriyi hiçbir koşulda değiştirmemeli.
- [ ] **Açık kategori ilkesi:** Ulusal seçiliyken Haber'e, Haber seçiliyken Ulusal'a kendiliğinden geçilmemeli. Kategori yalnızca kullanıcının açık seçimiyle değişmeli.
- [ ] **Tek doğruluk kaynağı:** Aktif kategori, favori filtresi ve arama filtresi için tek bir merkezi durum modeli kullan.
- [ ] **Odak ile seçimi ayır:** Kumandayla bir kategori düğmesinin üzerine gelmek yalnızca odağı değiştirmeli; kategori ancak OK/Enter veya dokunma ile onaylandığında uygulanmalı.
- [ ] **Son seçim ilkesi:** Geçiş sürerken yeni kategori seçilirse istek kaybolmamalı. Son kullanıcı seçimi uygulanmalı; eski geçiş yeni seçimi ezmemeli.
- [ ] **Kategoriye özel liste:** Her kategori yalnızca kendi üyelik kuralına uyan kanalları göstermeli. Önceki kategorinin satırları yeni listede kalmamalı.
- [ ] **Tüm Kanallar:** Yalnızca bu görünümde tüm uygun kanallar gösterilmeli.
- [ ] **Favoriler ve arama:** Bu filtreler kategori durumuyla çakışmamalı; temizleme/geri dönüş davranışı açık ve tutarlı olmalı.

## 2. Kanal sayacı ve başlık

- [ ] Panel başlığındaki sayı, ekranda aktif filtreye göre gösterilebilen gerçek kanal sayısını göstermeli.
- [ ] Ulusal, Haber, Çizgi Film, Dini vb. kategorilerde yalnızca o kategorinin sayısı gösterilmeli.
- [ ] **Tüm Kanallar** görünümünde toplam kanal sayısı gösterilmeli.
- [ ] Favoriler görünümünde favori sayısı; arama yapıldığında arama sonucunun sayısı gösterilmeli.
- [ ] Kategori değişimi tamamlandığında sayaç ve kategori başlığı aynı durum kaynağından, birlikte güncellenmeli.
- [ ] Eski kategoriye ait sayaç veya toplam sayı geçiş sırasında yeni kategori sayısıymış gibi gösterilmemeli.
- [ ] Sayı, kanal listesi oluşturulmadan önce eski veriden; oluşturulduktan sonra başka bir filtreden hesaplanmamalı.

## 3. Kategori geçişinin güvenli akışı

- [ ] Kullanıcı seçimini doğrula ve istenen kategori kimliğini belirle.
- [ ] Geçişi tek bir merkezi metotta sırala; aynı anda birden fazla liste yenilemesi çalıştırma.
- [ ] Önce aktif filtre durumunu güncelle, ardından eski satırları ve kategoriye bağlı gecikmeli işleri güvenli biçimde temizle.
- [ ] Yeni kategoriye ait görünür kanal listesini bir kez hesapla ve listeyi bu sonuçtan üret.
- [ ] Aşamalı liste oluşturma kullanılıyorsa eski kategoriye ait kuyruk/batch işlemlerinin yeni listeye satır eklemesini engelle.
- [ ] Logo yükleme callback'leri ve gecikmeli UI görevleri eski kategori görünümüne aitse etkisiz bırak.
- [ ] Liste ve sayaç güncellendikten sonra kategori başlığını, görünür paneli ve odak durumunu eşitle.
- [ ] Geçiş sonunda bekleyen son kategori isteği varsa güvenli biçimde sıradaki işlem olarak uygula.
- [ ] Ekran kapanmış/Activity yok edilmişse gecikmeli görevler yeni UI üzerinde işlem yapmamalı.

## 4. Kumanda ve dokunmatik kullanım

- [ ] D-pad ile kategori düğmeleri arasında gezinmek listeyi değiştirmemeli.
- [ ] OK/Enter ile seçilen kategori gerçekten uygulanmalı ve kanal listesi yenilenmeli.
- [ ] Air Mouse ile dokunma/tıklama aynı kategori seçim akışını kullanmalı.
- [ ] Kategori seçildikten sonra odak kaybolmamalı veya eski kanal satırına beklenmedik biçimde atlamamalı.
- [ ] Kategori paneli açıkken kanal listesinde yukarı/aşağı gezinmek aktif kategoriyi korumalı.
- [ ] Hızlı art arda kategori seçimlerinde son seçilen kategori görünür ve aktif olmalı.

## 5. Regresyon ve kabul testleri

- [ ] Ulusal → Haber: Yalnızca Haber listesi açılmalı; Ulusal'a geri dönmemeli.
- [ ] Haber → Ulusal: Yalnızca Ulusal listesi açılmalı.
- [ ] Ulusal içinde kanal değiştirme: Kategori Ulusal olarak kalmalı.
- [ ] Haber içinde kanal değiştirme: Kategori Haber olarak kalmalı.
- [ ] Çizgi Film → Animasyon gibi kategori/alt kategori seçimlerinde doğru kanal listesi yüklenmeli; yalnızca düğme vurgusu değişip eski listenin kalması kabul edilmez.
- [ ] Dini, Müzik, Belgesel, Spor ve daha önce çalışan diğer kategorilerde listeleme ve kanal oynatma bozulmamalı.
- [ ] Tüm Kanallar seçildiğinde toplam sayı ve liste birbiriyle tutarlı olmalı.
- [ ] Her kategori seçildiğinde başlıktaki sayı, o kategoride listelenen kanal adediyle aynı olmalı.
- [ ] Favoriler ve arama sayaçları doğru olmalı.
- [ ] Hızlı kategori geçişleri, geri dönüşler ve tam ekran panelini aç/kapat işlemleri çökme veya donma oluşturmamalı.
- [ ] TV Box (Android 9 / 4 GB RAM / Slim TV Box ROM / MX3 Air Mouse) üzerinde fiziksel kumanda ve Air Mouse ile test edilmeli.
- [ ] Telefon/tablet üzerinde dokunmatik regresyon testi yapılmalı.

## 6. Teknik uygulama ilkeleri

- [ ] Önce mevcut kategori eşleştirme kurallarını incele; kanal sınıflandırmasını gereksiz yere değiştirme.
- [ ] Ulusal/Haber için özel sıralama, kategori üyeliğiyle karıştırılmamalı. Sıralama yalnızca ilgili kategorinin filtrelenmiş sonuçlarına uygulanmalı.
- [ ] Kanal sayacı için ayrı ve tutarsız hesaplamalar yerine merkezi görünür kanal listesinin sonucunu kullan.
- [ ] Mevcut çalışan kanal oynatma, kalite tercihi ve son seçilen çözünürlük davranışına dokunma.
- [ ] Büyük çaplı arayüz/player refaktörü yapma; bu görev kapsamındaki kategori durumunu ve liste yaşam döngüsünü düzelt.
- [ ] Loglarda kategori isteği, uygulanan kategori, görünür kanal sayısı, render edilen satır sayısı ve geçiş süresi izlenebilmeli.

## 7. Tamamlanma ölçütü

Bu görev, yalnızca derleme başarılı olduğunda tamamlanmış sayılmaz. Kaynak kodu kontrolleri, APK derlemesi ve gerçek cihaz testleri ayrı ayrı raporlanmalıdır. Özellikle TV Box üzerinde Ulusal ↔ Haber geçişi, sayaç doğruluğu, hızlı kategori seçimi ve daha önce çalışan kategorilerin regresyonu doğrulanmadan "tamamlandı" olarak işaretlenmemelidir.

**Not:** Bu dosya yapılacak işlerin teknik kabul listesidir; henüz uygulanmış veya cihazda doğrulanmış oldukları anlamına gelmez.


## 8. Son TV Box testinden gelen ek bulgular (2027-01-02)

- [ ] Uygulama ilk açılışta kanal yükleme bekleyişinden sonra Android ana ekranına düşüyor. Açılış/liste oluşturma yaşam döngüsü ayrıca incelenecek; yalnızca kategori tıklaması değil, başlangıçtaki çökme de giderilecek.
- [ ] Uygulama yeniden açıldığında ana menüden **Ulusal** seçilmesine rağmen Haber kanalları geliyor; bu geçiş kesin regresyon testi olacak.
- [ ] Ulusal seçildiğinde panelde **143** sayısı kalıyor. Bu sayının benzersiz kanal sayısı mı yoksa alternatif çözünürlük/stream varyantları dahil bir kayıt sayısı mı olduğu kod üzerinden ayrıştırılacak. Kullanıcıya gösterilen kanal sayısı benzersiz kanal adlarını saymalı; 360p/480p/720p/1080p/2160p gibi varyantlar ayrı kanal sayılmamalı.
- [ ] Kategori kartına/renkli seçeneğe basıldığında görsel vurgu pasif kalıyor; seçili animasyon/odak görünümü tek başına kategori değişikliği sayılmamalı. Tıklama/OK işlemi gerçekten filtrelenmiş listeyi açmalı, sayaç ve başlık değişmeli.
- [ ] Ulusal → Haber → Ulusal testinde her seçimde doğru liste, doğru sayaç ve gerçek kategori geçişi doğrulanmalı; yalnızca renk veya vurgu değişmesi başarısız test sayılmalı.


## 9. Sonraki testte teyit edilen ek davranışlar (2027-01-02)

- [x] Spor, Çizgi Film ve Müzik arasında bazı kategori geçişleri kullanıcı tarafından sorunsuz olarak doğrulandı.
- [ ] Müzik → Haber geçişinde donma ve Haber kategorisinin aktifleşmemesi giderilecek.
- [ ] Müzik → Ulusal geçişinde donma ve Ulusal kategorisinin aktifleşmemesi giderilecek.
- [ ] Kumanda girdisinden sonra uygulamanın tamamen kapanması araştırılacak; ardışık/tekrarlı tuş olayları, odak değişimi, render ve kategori geçişi kuyrukları birlikte incelenecek.
- [ ] Çalışan Spor/Çizgi Film/Müzik akışları her yamadan sonra regresyon testinden geçirilecek.
- [x] Kaynak kodu incelemesi: görünür sayaç visibleChannelOrder().size() ile kanal kayıtlarını sayıyor; aynı kanalın farklı URL'leri variants listesinde tutuluyor. Bu nedenle 143, çözünürlük alternatiflerinin toplamı değil; kategori filtresi uygulanmadığında görünen toplam kanal kaydı sayısı.
- [ ] 143 sayısının Ulusal filtresi sonrasında değişmesi ve Ulusal kanal listesiyle eşleşmesi cihazda doğrulanacak.


## Ana menü sayaçları ve kategori geçişi – sabit katalog kuralı (2027-01-02)

- [ ] Kategori kutuları ve adları uygulama açılır açılmaz sabit görünür; kanal listesinin yüklenmesini beklemez.
- [ ] Her kartta önceden tanımlı, gerçek katalogla doğrulanmış sabit kanal adedi gösterilir. Örnek olarak konuşmada geçen 20/25/8/4 gibi sayılar kullanıcı tarafından özellikle afaki örnek olarak belirtildi; aynen kullanılmayacak.
- [ ] Sayılar her açılışta tüm `channels` listesini tarayarak hesaplanmayacak. Nihai katalog değiştiğinde sürüm verisiyle güncellenecek.
- [ ] Ana menüde tüm kanal satırlarını çizmek yerine yalnızca sabit kategori kartları çizilecek.
- [ ] Kategori seçilince yalnızca o kategori görünümü oluşturulacak. Kategoriler arası geçişte M3U yeniden yüklenmeyecek ve bütün katalog silinip baştan oluşturulmayacak.
- [ ] Katalog aynı Activity oturumunda bellekte korunacak; kategori değişimi yalnızca filtre/ekran çizimini değiştirecek.
- [ ] Katalog yenileme, kategori geçişinden ayrılacak. Açık yenileme eylemi dışında kategori tıklaması kaynak indirme/yeniden ayrıştırma başlatmayacak.
- [ ] 15'li batch çizimi mevcut özelliktir; tekrar tasarım maddesi değil, ölçümlenecek mevcut davranıştır.
- [ ] Test: Uygulama açılışı → kategori kartları anında görünür; Haber → Ulusal → Müzik → Çizgi Film geçişlerinde tam katalog yeniden yükleme yapılmaz; kategori sayıları sabit kalır ve yalnızca ilgili kanal satırları gösterilir.


## X96 Max Amlogic / Android 9 cihaz profili ve güvenli çizim

- [ ] Hedef profil: X96 Max Amlogic, Android 9 (daha önce bildirilen Slim TV Box ROM); düşük/orta kaynaklı TV Box olarak optimize et.
- [x] Ana menü açıkken kanal satırlarının gereksiz yere çizilip hemen kaldırılması engellendi.
- [x] Tüm kategoriler için 15 satırlı artımlı çizim açıldı; büyük listeler tek UI döngüsünde kurulmayacak.
- [x] Ana menü kategori geçişindeki çift kilit temizleme yarışı giderildi.
- [ ] Kumanda/air mouse hızlı OK-D-pad tekrarları, odak değişimi ve kategori kuyrukları gerçek cihazda doğrulanacak.
- [ ] Uygulama kapanma/crash kayıtları, bellek tepe kullanımı ve ana iş parçacığı takılmaları X96 Max üzerinde ölçülecek.
- [ ] Sabit kategori sayaçları gerçek kanal kataloğundan çıkarılıp derleme zamanı verisi olarak tanımlanacak.
- [ ] Çizgi Film, Müzik ve Spor çalışan akışları; Haber/Ulusal geçişleri; çözünürlük tercihi ve oynatıcı stabilitesi ayrı ayrı regresyon test edilecek.


## 1.8.76 — kişisel sıralama ve filtreleme ayrımı (2027-01-02)

- [x] Ulusal/Haber özel sıralaması, kategori filtresinden sonra yalnızca ilgili kategori kayıtlarına uygulanır.
- [x] Kullanıcının kaydettiği kişisel kanal sırası bu iki kategoride varsayılan sabit sıralamadan önce gelir; yeni/kişisel sırada bulunmayan kanallar varsayılan sırayı izler.
- [x] Sabit sıra rank eşleştirmeleri önceden hazırlanır; karşılaştırma sırasında tekrar tekrar dizi taraması yapılmaz.
- [x] Render batch'leri önceden filtrelenmiş görünür sıra listesini kullanır; aynı filtreler her satırda tekrar uygulanmaz.
- [ ] X96 Max üzerinde gerçek cihaz testi bekleniyor; bu yama derleme ve kaynak kodu düzeyinde doğrulanmıştır, cihazda doğrulanmış değildir.
