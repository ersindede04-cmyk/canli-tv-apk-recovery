# Umut TV — Stabilizasyon görev listesi

**Hedef sürüm:** 1.8.75 (1.8.74 sonrası kategori ve açılış stabilizasyonu)
**Branch:** `feature/tivimate-interface-redesign`

## Son kullanıcı bulgusu
- Kategori düğmesine basınca seçim/animasyon vurgusu oluşuyor ancak kategoriye ait kanal listesi gelmiyor.
- Bu durum, görsel seçimin gerçekleştiği fakat `applyOverlayCategory` çağrısının geçiş kilidi nedeniyle erken döndüğü senaryoyla uyumlu.

## 1.8.71 yaması
- [x] Kategori geçişi sürerken yeni kategori tıklamasını sessizce düşürmek yerine son seçimi `pendingOverlayCategory` içinde sakla.
- [x] Mevcut geçiş tamamlandıktan sonra bekleyen son kategori seçimini ana UI kuyruğunda uygula.
- [x] Ana menü geçişi beklerken kategori şeridinden gelen tıklamayı da kaybetme.
- [ ] X96 Max Plus üzerinde Çizgi Film → Animasyon seçimi ve kanal listesinin gerçekten gelmesini doğrula.
- [ ] 143 toplam kanal sayısının kategori sayacıyla karışmadığını; seçilen kategorinin gerçek kanal adedinin gösterildiğini doğrula.
- [ ] Haber/Ulusal/Belgesel/Müzik/Çizgi Film arasında art arda geçişte çökme olmadığını doğrula.
- [ ] Kategori şeridi ve ana menü kartlarından yapılan hızlı ardışık seçimlerde son seçimin ekranda kaldığını doğrula.

## Diğer açık testler
- [ ] ATV yayın adresleri cihazda test edilecek; URL önceliği tek başına yayın başarısını kanıtlamaz.
- [ ] Spor/Müzik kanal geçişlerinde görüntü donması ses ve video ayrımıyla test edilecek.
- [ ] Son seçilen görüntü kalitesinin kanal değişiminde ve uygulama yeniden açıldığında korunduğu TV Box'ta test edilecek.
- [ ] Çizgi Film, Dini ve diğer kategorilerin logo eşleştirmeleri kontrol edilecek.

**Not:** Derleme başarısı fiziksel TV Box testinin yerine geçmez.

## 1.8.75 için yeni ve teyitli kullanıcı bulguları

- [ ] **Açılış çökmesi:** İlk kanal yükleme bekleyişinden sonra uygulama kapanıp Android arayüzüne dönüyor. Başlangıçta kanal listeleme, logo işleri ve UI iş parçacığı yükü incelenecek.
- [ ] **Ulusal yanlış liste:** Ana menüden Ulusal seçildiğinde Haber kanalları açılıyor. Ulusal/Haber seçim ve filtreleme zinciri tek tek izlenecek.
- [ ] **Sayaç ayrımı:** Ulusal ekranında 143 sayısı kalıyor. Benzersiz kanal adedi ile aynı kanalın alternatif çözünürlük/yayın bağlantıları ayrı sayılacak; çözünürlük varyantları kanal adedini artırmayacak.
- [ ] **Pasif kategori vurgusu:** Kategoriye basınca renkli kart/animasyon pasif kalıyor ve liste geçişi gerçekleşmiyor. Görsel odak/seçim efekti ile gerçek kategori uygulaması birbirinden ayrıştırılıp OK/Air Mouse tıklaması aynı merkezi geçişi tamamlamalı.
- [ ] **Dream Türk:** Çalışmadığı kullanıcı tarafından teyit edildi. Müzik kategorisinden ve varsa alternatif yayın varyantlarıyla birlikte kanal kataloğundan tamamen çıkarılacak; Müzik kategori sayısı yeniden hesaplanacak.
- [ ] Ulusal → Haber → Ulusal geçişleri, açılış sonrası tekrar giriş ve uygulamanın kapanmaması TV Box üzerinde ayrı ayrı test edilecek.
- [ ] Kategori sistemi doğrulanmadan kanal değiştirme/oynatma testine geçilmeyecek.


## Kullanıcının teyit ettiği çalışan akışlar (2027-01-02)

- [x] Uygulama açıldıktan sonra **Çizgi Film** kategorisine giriş ve bu kategori içinde kanal değiştirme sorunsuz çalışıyor.
- [x] **Çizgi Film → Müzik** kategori geçişi sorunsuz çalışıyor.
- [x] Müzik kategorisi açılıyor ve kullanıcı bu geçişte sorun yaşamıyor.
- [ ] Bu çalışan akışlar 1.8.75 değişikliklerinde regresyon testleri olarak korunacak. Çizgi Film ve Müzik kategorilerinin çalışan geçiş/kanal gezinme davranışına gereksiz müdahale edilmeyecek.
- [ ] Dream Türk'ün çıkarılması yalnızca ilgili kanal kaydını/alternatiflerini etkilemeli; Müzik kategorisinin geri kalan listeleme ve gezinme davranışı korunmalı.


## Ek kullanıcı testi — kategori geçişleri ve kumanda çökmesi (2027-01-02)

- [x] Kullanıcı, Spor, Çizgi Film ve Müzik kategorileri arasında bazı geçişlerin sorunsuz çalıştığını teyit etti; bu akışlar regresyon kapsamına alındı.
- [ ] Müzik → Haber ve Müzik → Ulusal geçişlerinde donma/kategorinin aktifleşmemesi giderilecek.
- [ ] Kumanda girdisi sonrasında uygulamanın tamamen kapanması yeniden üretilebilirlik ve çökme kaydı üzerinden incelenecek. Hızlı/tekrarlı OK-D-pad olayları ile devam eden kategori/UI işleri arasındaki olası çakışma kontrol edilecek.
- [ ] Spor/Çizgi Film/Müzik çalışan akışları korunacak; düzeltme bu kategorilerin listeleme ve kanal gezinmesini bozmamalı.
- [ ] Haber ve Ulusal geçişleri düzelmeden oynatıcı veya yayın kaynağı tarafında ilgisiz değişiklik yapılmayacak.

## Sayaç kod incelemesi

- [x] Kod incelemesinde visibleChannelOrder().size() sayacının filtrelenmiş Channel kayıtlarını saydığı; normalizeAndGroupChannels() işleminin aynı kanal adına ait farklı URL'leri Channel.variants altında birleştirdiği görüldü. Dolayısıyla 143 sayısı çözünürlük varyantlarının toplamı olarak hesaplanmıyor.
- [ ] Ulusal seçildiğinde 143 görünmeye devam ediyorsa kategori filtresi uygulanmıyor veya UI eski liste/sayaç durumunu koruyor; cihaz loglarıyla geçiş zinciri doğrulanacak.


## Kanal kaynaklarını koruyarak kararlılık ilkesi (2027-01-02)

- [ ] Tüm M3U/stream alternatiflerini topluca silme veya sadeleştirme yapılmayacak; kanal çeşitliliği ve çalışan yedek yayınlar korunacak.
- [ ] Aynı kanalın farklı çözünürlükteki (360p/480p/720p/1080p/2160p) ve farklı sağlayıcılardaki alternatifleri, doğrulanmadan kaldırılmayacak.
- [ ] Bozuk/pasif/tekrarlı olduğu düşünülen bağlantılar önce kaynak kodu ve mümkün olan güvenilir testlerle tespit edilecek; yalnızca kesinleşen gereksiz kayıtlar temizlenecek.
- [ ] Haber ve Ulusal kategorilerinin yüksek kanal adedinin liste oluşturma/UI yüküne etkisi ölçülecek; gerekirse küçük parçalar halinde render ve eski callback iptali uygulanacak. Kategori kanal sayısı veya çeşitliliği azaltılarak sorun gizlenmeyecek.
- [ ] Çalışan Spor, Çizgi Film ve Müzik akışları korunacak; Dream Türk yalnızca kullanıcının açık talebi doğrultusunda Müzik kataloğundan kaldırılacak.


## Sabit kategori kartları ve kalıcı katalog davranışı (2027-01-02)

- [ ] Ana menü kategori kartları ve kategori sırası sabit/ön tanımlı olacak; kartlarda kanal sayıları her açılışta `channels` üzerinde döngü kurularak hesaplanmayacak.
- [ ] Kartlarda gösterilecek sayılar rastgele örnek değerler olmayacak. Nihai, normalize edilmiş kanal kataloğundan doğrulanmış gerçek kategori adetleri çıkarılıp sürümle birlikte sabit katalog metadatası olarak tanımlanacak; yeni kanal ekleme/çıkarma olduğunda bu metadata bilinçli olarak güncellenecek.
- [ ] Ana menü açılışında kanal listesinin tamamı için `renderChannels()` çağrısı yapılmayacak. Kategori kartları ve sabit sayaç etiketleri katalog satırlarını oluşturmadan gösterilecek.
- [ ] Kategoriye ilk girişte yalnızca o kategori için satırlar hazırlanacak. Aynı uygulama oturumu içinde kategori değiştirirken M3U yeniden ayrıştırılmayacak, bütün kanal kataloğu baştan yüklenmeyecek; mevcut katalog bellekte korunup yalnızca görünüm filtrelenip yeniden çizilecek.
- [ ] Katalog yenileme yalnızca kullanıcının açıkça “Kanal listesini yenile” eylemiyle veya belirlenmiş arka plan güncelleme süreciyle yapılacak; kategori geçişi yenileme tetiklemeyecek.
- [ ] Sabit kategori sayıları ile gerçek kategori listesi arasında sürüm içi tutarlılık kontrolü eklenecek. Sayı değişikliği ancak katalog içeriği değiştiğinde yapılacak.
- [ ] İlk açılışta 10–15 saniyelik bekleme için ayrı zaman ölçümü yapılacak: yerleşik M3U okuma/normalize, ilk ana menü çizimi, ilk kategori satırlarının çizimi, logo indirmeleri ve arka plan kaynak güncellemesi ayrı loglanacak.
- [ ] 15'erli aşamalı çizim zaten mevcut (özellikle Haber/Ulusal); bu özellik yeniymiş gibi yeniden önerilmeyecek. Sorun mevcut mekanizmanın neden açılışta yeterli hız sağlamadığının ölçülmesiyle çözülecek.


## X96 Max / Amlogic / Android 9 hedef cihaz optimizasyonu (2027-01-02)

- [ ] Hedef cihaz: X96 Max Amlogic TV Box, Android 9; kullanıcı cihazında Slim TV Box ROM bulunduğu daha önce bildirildi. Düşük/orta bellekli Android TV kutusu olarak ele alınacak; telefon sınıfı performans varsayılmayacak.
- [x] Ana menü gösterilecekken kanal satırlarını önce oluşturup sonra ana menüyü çizme şeklindeki gereksiz çift UI işi kaldırıldı (1.8.75 kaynak yaması).
- [x] Kanal kategorisi listelerinde tek seferde tüm satırları kurmak yerine ortak 15 satırlı batch çizimi etkinleştirildi (1.8.75 kaynak yaması).
- [x] Ana menüden kategoriye geçişte geçiş kilidini iki ayrı finally bloğunun temizlemesi kaldırıldı; kilit sahibi applyOverlayCategory olarak bırakıldı.
- [x] Dream Türk ve Dream Türk TV kayıtları normalize aşamasında engellenerek Müzik kataloğundan ve varyantlarından çıkarıldı.
- [ ] Ana menü kart sayaçları için gerçek katalogdan doğrulanmış compile-time sabit adetler tanımlanacak; örnek/uydurma sayılar kullanılmayacak.
- [ ] Android 9 üzerinde Activity/Window lifecycle, kumanda tuş tekrarı, heap kullanımı, UI thread süreleri ve ExoPlayer kaynak bırakma davranışı cihaz loglarıyla test edilecek.
- [ ] Logo indirme ve EPG/ağ işlemleri UI thread dışında kalacak; görünür alan dışındaki logo istekleri sınırlandırılacak.
- [ ] Gerçek X96 Max cihaz testi yapılmadan kararlılık tamamlandı olarak işaretlenmeyecek.


## 1.8.76 — kişisel Haber/Ulusal sıralaması ve hafif kategori filtresi (2027-01-02)

- [x] Ulusal/Haber kanal listesi önce kategori üyeliğine göre filtreleniyor; kategori dışı tüm katalog sıralama karşılaştırmalarına sokulmuyor.
- [x] Kullanıcının Kanal Yönetimi'nde kaydettiği `channel_order` sırası Ulusal/Haber içinde öncelikli; kişisel sırada bulunmayan yeni kanallar sabit kategori sırasına göre sona ekleniyor.
- [x] Varsayılan Ulusal/Haber sıra haritaları tek sefer hazırlanıyor; her karşılaştırmada 18/27 kanal adını yeniden normalize etme döngüsü kaldırıldı.
- [x] Kategori üyeliği ve sıralama birbirinden ayrıldı; filtrelenmiş görünür sıra render batch'lerine tek kaynak olarak veriliyor, batch içinde aynı kategori/favori/arama filtreleri yeniden çalıştırılmıyor.
- [x] Kategori geçişinde sayaç, render için hazırlanan aynı görünür liste uzunluğunu kullanıyor; gereksiz tekrar liste hesaplaması azaltıldı.
- [ ] Gerçek X96 Max cihazında Ulusal/Haber açılış, kişisel sıralama, kanal geçişi ve Müzik/Belgesel/Spor/Çizgi Film regresyon testleri yapılacak.
- [ ] Gerçek cihaz çökme kaydı ve UI takılma süresi görülmeden kök neden kesinleşmiş veya kararlılık tamamlanmış sayılmayacak.
