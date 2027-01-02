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

## KALICI MİMARİ KURALI — Kategori üyeliği ile kişisel sıralama kesin olarak ayrıdır (2027-01-02)

> **Bu kural Umut TV'nin kategori sistemi için bağlayıcıdır.** Yeni oturumlarda ve sonraki sürümlerde bu bölüm, kategori filtreleme/sıralama değişikliklerinden önce okunmalıdır.

### Sahada doğrulanmış kök neden ve sonuç
- [x] Kullanıcının X96 Max Amlogic / Android 9 cihazında Ulusal ve Haber kategorilerinin açılış/yayın akışı sorunları araştırılırken, bu iki kategoriye özgü özel kanal sıralaması ile kategori belirleme/filtreleme yolunun birbirine karıştığı şüphesi ortaya kondu.
- [x] Kullanıcı, diğer kategorilere müdahale etmediği halde onların sorunsuz çalışmasını; Ulusal ve Haber'de özel sıralama değişiklikleri yapıldıktan sonra sorun görülmesini önemli karşılaştırmalı kanıt olarak belirtti.
- [x] Düzeltme sonrasında kullanıcı cihazında **Ulusal ve Haber kategorilerinin de diğer üç kategori gibi sorunsuz yayın akışına başladığını** teyit etti.
- [x] Bu saha sonucu, özel kanal sıralaması ile kategori filtreleme mantığı arasındaki çakışma hipotezini güçlü biçimde doğruladı. Bu bulgu artık yalnızca varsayım olarak değil, kullanıcı cihazında düzeltme öncesi/sonrası gözlemle desteklenen kök neden olarak ele alınacak. Bununla birlikte, test edilmeyen tüm cihazlar için mutlak garanti anlamına gelmez.

### Değiştirilemez tasarım ilkesi
1. **Önce kategori üyeliği:** Kanal kataloğundan seçilen kategoriye gerçekten ait kanallar belirlenir. Kategori üyeliği; kişisel sıralamadan, favorilerden, ekrandaki eski listeden ve render sırasından bağımsız, tek ve güvenilir bir kuralla hesaplanır.
2. **Sonra kişisel sıralama:** Yalnızca kategori filtresinden geçmiş liste, kullanıcının `channel_order` / özel sıralama tercihine göre sıralanır.
3. **Sıralama kategori üyeliğini değiştiremez:** Sıralama fonksiyonu kanal ekleyemez, çıkaramaz, başka kategoriye taşıyamaz ve kategori kararını etkileyemez. Sadece mevcut listenin sırasını değiştirebilir.
4. **Yeni kanallar korunur:** Kişisel sıralamada henüz bulunmayan ama kategoriye ait olan kanallar kaybolmaz; tanımlı sabit kategori sırasına göre sona eklenir.
5. **Tek görünür liste kaynağı:** Sayaç, satır çizimi, kanal gezinmesi ve kategori görünümü aynı filtrelenmiş/sıralanmış görünür listeyi kullanır. Her aşamada farklı filtre veya sıralama uygulanmaz.
6. **Ön hesaplama:** Ad normalizasyonu ve sıra indeksleri mümkünse liste hazırlanırken bir kez hesaplanır; her karşılaştırmada tüm katalog taranmaz.
7. **Çalışan kategorilere dokunma:** Bir kategoriye özgü hata düzeltilirken diğer kategorilerin basit ve çalışan filtreleme davranışı gereksiz yere özel mantığa taşınmaz.

### Zorunlu regresyon ve kabul testleri
- [x] Kullanıcı cihazında Ulusal ve Haber kategorileri düzeltme sonrasında yayın akışına başladı.
- [ ] Ulusal içinde kanal değiştirme ve Haber içinde kanal değiştirme ayrı ayrı doğrulanacak.
- [ ] Ulusal → Haber → Ulusal ve Haber → Ulusal → Haber geçişleri art arda tekrarlanacak.
- [ ] Kişisel sıralama değiştirilecek; kategori kanal sayısı ve kategoriye ait kanal kümesi değişmeden yalnızca sıra değiştiği doğrulanacak.
- [ ] Kişisel sıralamada bulunmayan yeni bir kategori kanalı listede kalmalı ve sona eklenmeli.
- [ ] Müzik, Çizgi Film, Belgesel ve daha önce çalışan diğer kategoriler için açılış, kanal değiştirme ve kategoriler arası geçiş regresyon testi yapılacak.
- [ ] Ana menü sayaçları, kategori içi sayaç, görünür satırlar ve kanal gezinmesi aynı kanal kümesiyle tutarlı olmalı.
- [ ] Testler en az hedef X96 Max Android 9 cihazında yapılmalı; farklı Android TV/TV Box modelleri ayrıca uyumluluk testi gerektirir.

### Gelecekteki geliştirmelerde hata önleme protokolü
- Kategori sistemi, kanal sıralaması, kanal yönetimi veya katalog normalizasyonu değiştirilecekse önce bu kural ve mevcut uygulama kodu okunacak.
- Sorun yalnızca belirli kategorilerdeyse ilk şüphe, o kategorilere özgü özel filtre/sıralama/normalizasyon yoludur. Yayın URL'leri, ExoPlayer veya cihaz donanımı ilk varsayılan suçlu ilan edilmeyecek; önce çalışan ve bozuk kategorilerin kod yolları karşılaştırılacak.
- Bir değişiklikten sonra birden fazla kategori aynı anda bozulursa yeni değişiklik geri alınmadan önce ortak listeleme/filtreleme/sıralama katmanı incelenecek.
- Sorun giderilirken kanal kaynakları veya alternatif yayınlar topluca silinerek belirti gizlenmeyecek.
- Kaynak kodu incelemesi, CI derlemesi ve gerçek cihaz testi ayrı kanıt türleridir. “Çalışıyor” kabulü yalnızca ilgili cihaz testi kullanıcı tarafından doğrulandığında verilecek.
- Bu ayrım, ileride kategori sayısı, kanal sayısı veya özel sıralama büyüse de korunacak; performans optimizasyonu kategori doğruluğunu değiştirmeyecek.

**Yeni oturum başlangıç notu:** Umut TV'de Ulusal/Haber kategori sorununun temel dersi, kategori üyeliği belirleme ile kişisel kanal sıralamasının aynı işlemde karıştırılmamasıdır. Kullanıcı, bu ayrım gözetilerek yapılan düzeltme sonrasında Ulusal ve Haber'in cihazında yayına sorunsuz başladığını teyit etmiştir. Yeni geliştirme bu doğrulanmış davranışı korumalıdır.


## Son oturum — görsel tasarım ve YouTube menüsü (2027-01-02)

- [x] Kullanıcı 1.8.76 sonrasında Ulusal ve Haber kategorilerinin yayın akışına başladığını teyit etti. Kategori üyeliği ve kişisel sıralama ayrımı kalıcı kuraldır.
- [x] YouTube üzerinden açılan CNN Türk yayınında kanal değiştirme akışı kullanıcıya göre iyi çalışıyor.
- [ ] YouTube yayınına geçildiğinde sol kanal menüsü açık kalıyor. Kullanıcı bunun ikinci tarayıcı/pencere ile ilişkili olabileceğini düşünüyor; henüz doğrulanmadı. YouTube açılışında menünün kapanması ve geri dönüş davranışı incelenecek.
- [ ] Açılış ekranında Umut TV logosu ve yazısı arasındaki boşluk iyileştirilecek; U harfinin ikonla çakışması giderilecek.
- [ ] Daha teknolojik görünümlü yazı tipi değerlendirilecek. Kullanıcı görselleri yeni oturumda gönderecek; görseller birlikte incelenip tasarım kararı verilmeden değişiklik yapılmayacak.
- [ ] Önceki çalışan kategori ve yayın akışları korunacak; görsel değişiklikler oynatıcı ve kategori mantığından ayrı tutulacak.

### Yeni oturum için devir notu
Bu dosyayı baştan sona oku. Önceki görevler ve kalıcı mimari kurallar geçerlidir. Son teyit edilen kategori düzeltmesi 1.8.76'dır; yeni APK veya görsel düzenleme yapılmış varsayma. Kullanıcı yeni oturumda görselleri gönderecek; önce görselleri incele, sonra birlikte karar ver. Gerçek cihaz X96 Max Amlogic, Android 9, Slim TV Box ROM. Kaynak kodu, CI derlemesi ve cihaz testi ayrı ayrı doğrulanmalıdır.


## 1.8.77 — Telefon güvenli alanı ve YouTube kanal tutamacı (2027-01-02)

- [x] Telefon arayüzünde Android durum çubuğunun uygulama üst başlığıyla çakışmasını önlemek için gerçek üst sistem inset'i telefon ana ekranına ve oynatıcı kök görünümüne uygulandı.
- [x] Sistem inset uygulaması TV/TV Box cihazlarını kapsam dışında bırakır; X96 Max yatay yerleşimi ve kumanda koordinatları değiştirilmedi.
- [x] YouTube yayınına geçerken kanal çekmecesi kapalı duruma alınır; eski açık çekmece durumu yeni WebView yayınına taşınmaz.
- [x] YouTube tam ekranında kanal çekmecesi kapatıldığında sol kenar tutamacı gizlenir. Video alanına yeniden dokunulduğunda yerel kontroller ve tutamaç kısa süreliğine tekrar gösterilir.
- [x] YouTube sayfası yönlendirme/yükleme callback'i geldiğinde yerel kontrol gizleme zamanlayıcısı yeniden kurulur; eski sayfa callback'inin tutamacı kalıcı açık bırakması önlenir.
- [ ] Gradle/CI derlemesi ve APK paket-sürüm doğrulaması.
- [ ] Telefon dikey kullanımında durum çubuğu, güç simgesi ve üst başlık çakışma testi.
- [ ] X96 Max Android 9 TV Box'ta yatay arayüz ve kumanda regresyon testi.
- [ ] CNN Türk ve diğer YouTube destekli kanallarda tam ekran, kanal çekmecesi aç/kapat, sayfa yönlendirmesi ve HLS kanala dönüş testi.
- [ ] Gerçek cihaz testleri kullanıcı tarafından doğrulanmadan sürüm kararlılığı tamamlandı sayılmayacak.

**Kaynak commit:** `f7460601825e2675da3e654d3eb73e896a7ede5f` (MainActivity.java).
**Hedef sürüm:** 1.8.77 / versionCode 101.


## 1.8.78 — EPG executor yaşam döngüsü ve telefon üst güvenli alanı (2027-01-02)

- [x] Tam kapanma kaydı incelendi: `RejectedExecutionException`, `MainActivity.loadEpg:4368`, çağrı zinciri `loadPlaylist:2116`; IO executor `onDestroy:5024` içinde kapatılmışken gecikmiş playlist callback'i EPG görevini göndermeye çalışıyordu.
- [x] `loadEpg()` Activity kapanıyor/yok edilmişse veya IO executor kapatılmışsa çalışmayı başlatmadan çıkar.
- [x] IO executor kapatma ile görev gönderme arasındaki reddedilme durumu ayrıca yakalanır; uygulamanın kapanmasına neden olmaz.
- [x] EPG tamamlanma/hata callback'leri Activity yok edildiyse UI'ye dokunmaz.
- [x] Telefon üst sistem boşluğu için Android kaynaklarından status bar yüksekliği yedek değer olarak alınır; gerçek WindowInsets daha büyükse o kullanılır. TV Box cihazları kapsam dışıdır.
- [ ] Android derlemesi, APK indirme ve paket/sürüm doğrulaması.
- [ ] HONOR Android 16 açılış/EPG yükleme ve tekrar açma testi.
- [ ] Telefon dikey/yatay güç simgesi ve durum çubuğu çakışma testi.
- [ ] X96 Max Android 9 TV Box kumanda, kategori ve yayın regresyon testi.
- [ ] YouTube destekli kanallarda sol menü otomatik kapanma testi.
- [ ] Gerçek cihaz testleri kullanıcı tarafından doğrulanmadan tamamlandı sayılmayacak.

**Kaynak commit:** `dcf862b706a44c1b7e3f76664568bb2f793ab6e2`.
**Hedef sürüm:** 1.8.78 / versionCode 102.


## 1.8.78 — Çoklu ekran form faktörü doğrulaması (2027-01-02)

- [ ] **Telefon:** Dikey/yatay kullanımda güç simgesi ve uygulama başlığı Android durum çubuğu göstergeleriyle çakışmamalı.
- [ ] **Tablet dikey:** Üstte video, altta kanal listesi yerleşimi; kategori kartı sütunları, okunabilirlik, taşma ve güvenli alan kontrolü.
- [ ] **Tablet yatay:** Solda kanal listesi (mevcut 270 dp sütun tasarımı), sağda yayın alanı; oran, taşma, kumanda/dokunma ve güvenli alan kontrolü.
- [ ] **TV Box (X96 Max / Android 9):** Mevcut geniş ekran yerleşimi, D-pad odağı, kategori/kanal gezinmesi ve yayın oynatma regresyon testi.
- [ ] Telefon için eklenen status bar yüksekliği yedek hesabının tablet dikey/yatay düzenlerini bozmadığı doğrulanmalı.
- [ ] Her form faktöründe YouTube destekli yayınlara geçişte sol kanal menüsünün takılı kalmaması kontrol edilmeli.
- [ ] Gerçek cihaz/emülatör test sonucu alınmadan telefon, tablet veya TV Box uyumluluğu başarılı ilan edilmemeli.



## 1.8.79 — Marka kimliği ve kanal geçişi görsel iyileştirmesi (2027-01-02)
- [x] Açılış ekranı eski sade TV ikonundan neon/krom U-play amblemine ve enerjik UMUT TV tipografisine geçirildi.
- [x] Açılış sloganı “TÜRKİYE’NİN EN İYİ DİJİTAL EKRANI” olarak güncellendi.
- [x] Kanal geçiş logosu iç içe kutu görünümünden çıkarıldı; logo doğrudan, çerçevesiz ve doğal oranında gösteriliyor.
- [x] Kanal geçişi için yarı saydam yatay yayın şeridi, turkuaz ayraç ve canlı yayın etiketi eklendi.
- [ ] Telefon dikey/yatay, tablet dikey/yatay ve Android TV Box üzerinde açılış logosu ölçek/taşma kontrolü.
- [ ] Telefon, tablet ve TV Box üzerinde kanal geçiş şeridi konum, logo okunabilirliği ve alt kontrollerle çakışma kontrolü.
- [ ] EPG verisi, kanal sıralaması, kategori üyeliği, yayın URL'leri, oynatma ve D-pad regresyonları.
- [ ] Gerçek cihaz testi kullanıcı tarafından yapılacak; derleme başarısı cihaz uyumluluğu kanıtı değildir.


## 1.8.79 — CI derlemesi doğrulandı (2027-01-02)
- [x] GitHub Actions run #518 / ID 53273480561 başarılı tamamlandı.
- [x] Kaynak HEAD: 5a2de26566d0fd81f465524947d5947b59c9c1c2.
- [x] APK package/version doğrulama adımı başarılı: com.canlitv.independent, versionName 1.8.79, versionCode 103.
- [x] APK artifact: UMUT-TV-debug-APK-v1.8.79-code103; artifact ID 18455313655; APK 4,949,127 byte; SHA-256 2f76bdda223e1afd7cee3818b63886b357ea130bb79ab3f19dc048635ea83a14.
- [x] Kaynak ZIP artifact: UMUT-TV-source-v1.8.79-code103; artifact ID 18455368343.
- [ ] Telefon dikey/yatay, tablet dikey/yatay ve X96 Max Android 9 gerçek cihaz regresyon testleri kullanıcı tarafından yapılacak.
- [ ] Açılış ekranı ve kanal geçiş şeridi görsel değerlendirmesi kullanıcıdan alınacak.
- [ ] Cihaz testleri gelmeden çoklu ekran uyumluluğu veya yayın kararlılığı tamamlandı sayılmayacak.


## 1.8.81 — EPG ve kumanda kanal geçişi (2027-01-02)

- [x] M3U `tvg-id` alanı kanal modeline alındı ve yerel kanal önbelleğinde saklanıyor.
- [x] EPG eşleştirmesi önce `tvg-id`, eşleşme/saat verisi yoksa normalize kanal adı üzerinden yapılıyor.
- [x] Alt kanal geçiş şeridinde gerçek program başlığı, yayın saat aralığı ve mevcutsa sonraki program gösteriliyor.
- [x] EPG verisi olmayan kanallarda sade **ŞİMDİ YAYINDA** ibaresi ve kanal adı korunuyor; sahte program adı veya hata metni gösterilmiyor.
- [x] Kumandadaki CH+/CH− geçişinde sol/sağ kontrol kutuları ve yan menüler gizlenerek yalnızca alt kanal/EPG şeridi gösteriliyor.
- [x] D-pad sol kanal çekmecesini, sağ oynatıcı kontrollerini yeniden açabiliyor.
- [x] Sürüm 1.8.81 / versionCode 105; package `com.canlitv.independent`.
- [x] GitHub Actions run ID `53280880508` başarılı: derleme, APK paket/sürüm doğrulaması, kaynak ZIP oluşturma ve iki artifact yükleme adımları geçti.
- [x] APK artifact ID `18459426181`; kaynak ZIP artifact ID `18459157051`.
- [ ] Kullanıcının onayladığı özel açılış görselinin orijinal dosyası mevcut çalışma alanında/repo’da bulunamadı. Bu nedenle görselin birebir entegrasyonu henüz yapılmadı; mevcut Canvas tabanlı splash korunuyor. Görsel dosyası olmadan bu madde tamamlandı sayılmayacak.
- [ ] Telefon dikey/yatay, tablet dikey/yatay ve X96 Max Android 9 gerçek cihaz testleri kullanıcı tarafından yapılacak. CI derlemesi cihaz testi değildir.

**Kaynak HEAD:** `ef2d64dbe27c1c16fec6fc49719ff6f66b2b7e8f`.
**APK SHA-256:** `35d337ac6b459785f077ab4e6b1b6a478086738dd6136a99c6134a678d517167`.
**APK:** `UMUT-TV-1.8.81-code105.apk`.
**Kaynak arşivi:** `UMUT-TV-source-v1.8.81-code105.zip`.
