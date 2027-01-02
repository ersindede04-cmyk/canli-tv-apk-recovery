# SESSION_LOG.md — CANLI TV oturum işlem günlüğü

## 2027-01-01 — YouTube'dan normal kanala dönüşte kategori kontrollerini geri yükleme (v1.8.46 / code70)

- İkinci hata: YouTube oynatımı durdurulup normal HLS/Media3 kanala geçildiğinde YouTube için gizlenen kategori başlığı/şeridi geri görünmüyordu.
- `stopYouTubeWebView()` içinde `youtubePlaybackActive=false` sonrasında kategori başlığı görünür yapılıyor ve `updateCategoryAccordionVisibility()` çağrılıyor. Bu geri yükleme WebView null olsa bile çalışır.
- Önceki YouTube tam ekran kategori menüsü düzeltmesiyle birlikte sürüm 1.8.46 / versionCode 70 olarak derlenecek. Altı YouTube yayın URL'si ve normal HLS yayın mantığı değiştirilmedi.
- Java düzeltme commit'i: `0691778a1643dde5b18a5157c21595a3e82df9a3`; Gradle: `5992e7bc07ef9c1d3debf2ce2eacaa8f41263bf4`; workflow: `5062303a3508be1f8dd767e05338c12cba1b338c`.
- Build ve gerçek cihaz testi bekliyor. Test: YouTube tam ekranda kategoriyi aç, Haber/Belgesel'den kategori değiştir, normal HLS kanala geç, kategori başlığının geri geldiğini doğrula; aynı akışı YouTube'dan başka bir YouTube kanalına ve normal kanaldan YouTube'a da dene.


Bu günlük kronolojik tutulur. Her oturum sonunda yeni bölüm ekle; önceki kayıtları silme. Tarih/saat UTC kabul edilmiştir.

## 2026-12-31 — YouTube oynatma hatası ve hesaplar arası devamlılık

### Kullanıcıdan gelen son test
- Kullanıcı 1.8.28 APK'da YouTube alternatiflerinden birini seçti.
- Ekranda “Bu kanal kullanılmıyor” uyarısı gördü; video açılmadı.
- Kullanıcı, başka bir uygulamanın YouTube bağlantılarını uygulama içinde doğrudan oynattığını belirtti.
- Kullanıcı örnek uygulamanın APK'sını şu an dosya yükleme hakkı olmadığı için gönderemiyor. Hesap değiştirdikten sonra dosyaları göndermek istiyor.
- Örnek uygulamanın adı veya Play Store bağlantısı henüz verilmedi.

### Kod incelemesi
- MainActivity.java'da WebView tabanlı YouTube iframe uygulaması bulundu.
- Iframe `/embed/live_stream?channel=<id>` kullanıyor.
- WebViewClient/hata callback'leri bulunmuyor; WebChromeClient mevcut.
- HLS onarımında YouTube yedeği harici ACTION_VIEW ile açılabiliyor; bu, tek oynatıcı deneyimi hedefiyle çelişiyor.
- Kesin kök neden henüz doğrulanmadı; YouTube iframe kısıtı, canlı yayının embed durumu, kanal URL'si/video ID ayrımı veya WebView yapılandırması araştırılmalı.
- Bu aşamada kod değişikliği yapılmadı.

### Build ve APK durumu
- Kaynak commit: `98b9e30e1f454096e17e25d9c49090ff6a44ec57`
- Sürüm 1.8.28, versionCode 52.
- Son başarılı build run `52880410246`, artifact ID `18293329986`.
- APK SHA-256 `06521b32429a392d3b035fb38f6369a991df50b2ddb3f942f5df5b55f36d05cf`.
- APK daha önce kullanıcıya verilmişti.

### Açık denetim
- Stream audit run `52880410215`, run #146, son kontrolde in_progress.
- Audit job `163707454847`, URL denetim adımı devam ediyordu.
- Yeni oturumda önce bu workflow run kontrol edilmeli.

### Kullanıcının istediği devamlılık
- Kullanıcı yalnızca başka bir geliştiricinin değil, yeni ChatGPT hesabında asistanın tek seferde okuyup nerede kalındığını anlayacağı kalıcı izler istiyor.
- Bu nedenle `CHATGPT_CONTINUITY.md`, `SESSION_LOG.md`, `NEXT_SESSION_HANDOFF.md` ve `DEVELOPMENT_BACKUP_INDEX.md` birbirini tamamlayacak şekilde kullanılmalı.
- Yeni ChatGPT oturumunda kullanıcıya projeyi baştan anlattırma; önce bu dosyaları oku, GitHub durumunu doğrula ve açık işten devam et.

## Günlük kayıt şablonu

```md
## YYYY-MM-DD — Kısa oturum başlığı
### Kullanıcı kararları / testleri
- ...
### Kod ve commit
- ...
### Build / artifact
- ...
### Test sonuçları
- ...
### Açık işler / sıradaki adım
- ...
```

## 2026-12-31 — Kalıcı ChatGPT proje hafızası GitHub'a yazıldı

### Yapılan yedekleme
- `CHATGPT_CONTINUITY.md` oluşturuldu: yeni ChatGPT hesabının projeyi tek dosyada anlayabilmesi için ana hafıza belgesi.
- `NEXT_SESSION_HANDOFF.md` güncellendi: yeni oturumun ilk adımları ve kaldığımız yer.
- `SESSION_LOG.md` oluşturuldu ve bu kayıtla güncellendi.
- `DEVELOPMENT_BACKUP_INDEX.md` güncellendi: belgeler, sürümler, APK hash ve workflow/artifact dizini.
- `README.md` güncellendi: yeni ChatGPT oturumunun ilk okuyacağı dosyalara yönlendirme eklendi.
- Tüm değişiklikler aktif `feature/tivimate-interface-redesign` dalına commit edildi.
- GitHub'dan dosyalar tekrar okunarak varlıkları ve içerikleri doğrulandı.

### Hesap değişimi notu
- Repo Private olduğu için yeni ChatGPT hesabında GitHub bağlantısının aynı depoya erişim izni olmalı. Yeni hesapta GitHub connector/uygulama bağlantısı kurulmalı ve bu depoya erişim yetkilendirilmeli.
- ChatGPT hesapları arasında sohbet geçmişi veya kişisel hafıza otomatik taşınmaz. Bu yedek belgeleri ve GitHub kaynak kodu devamlılık için kalıcı referanstır.
- Kullanıcı yeni oturumda bu depoyu gösterip `CHATGPT_CONTINUITY.md` dosyasını okumasını istemeli; örnek uygulama APK'sını veya mağaza bağlantısını sonra paylaşmalı.


## 2026-12-31 — v1.8.34 APK engeli ve oturumlar arası yedek güncellemesi

### Güncel kaynak durumu
- Sürüm: 1.8.34, versionCode 58, package `com.canlitv.independent`.
- Android proje kökü: `independent-player/`.
- Aktif dal: `feature/tivimate-interface-redesign`.
- Son bilinen HEAD: `b8da27207f06238f8712d067b20f965b380312e8` (oturum başında tekrar doğrulanmalı).
- Build workflow: `.github/workflows/independent-apk.yml`.
- Runner diagnostic workflow: `.github/workflows/runner-diagnostic.yml`.

### Actions denemeleri ve engel
- APK workflow run `52890100522` (#275) job başlamadan başarısız oldu.
- Runner diagnostic run `52890234577` 4 saniyede başarısız oldu; adımlar başlamadı.
- Kullanıcının ekran görüntüsündeki hata: `The job was not started because recent account payments ...`.
- Kullanıcı Billing ekranından $26.24 Actions tüketimi, -$26.24 dahil kullanım indirimi, $0 billable usage, $12/$12 compute kotası ve 1 gün içinde kota yenileme bilgisini paylaştı.
- Sonuç: aylık dahil compute kotası dolu; billable usage $0. Bu veri tek başına borç/başarısız ödeme kanıtı değildir. Runner anotasyonu ayrıca son ödemelerle ilgili kısıt bildiriyor. Kök neden henüz kesinleşmedi.
- Kota yenilendikten sonra workflow yeniden denenmeli. Aynı hata sürerse Billing > Payment information, Billing history, Actions budgets ve GitHub Support incelenmeli.

### APK teslimat durumu
- 1.8.34 / code 58 için başarılı build veya artifact yok.
- APK'nın oluşturulduğu ya da cihazda test edildiği iddia edilmemeli.
- Eski 1.8.28 / code 52 artifact'i güncel teslimat değildir.

### Kalıcı dokümantasyon
- `PROJECT_STATUS_AND_BACKUP_2026-12-31.md` oluşturuldu.
- `NEXT_SESSION_HANDOFF.md` v1.8.34 ve runner engeliyle yenilendi.
- `SESSION_LOG.md` bu kayıtla güncellendi.
- `CHATGPT_CONTINUITY.md` ve `DEVELOPMENT_BACKUP_INDEX.md` yeni sürüm ve build durumu ile senkronize edilmeli/edildiğinde doğrulanmalı.
- Tüm belgeler aktif geliştirme dalında tutulur. Yeni oturumda önce belgeler, sonra canlı GitHub durumu okunur.

### Sıradaki işlem
1. Kota yenilenme durumunu ve son Actions annotation'ını doğrula.
2. Uygunsa mevcut APK workflow'unu yeniden çalıştır.
3. Build loglarında gerçek hata varsa düzelt.
4. Artifact, package/version ve SHA-256 doğrulaması yap.
5. YouTube siyah ekran sorununu ayrı açık iş olarak koru; çözülmüş sayma.


## 2026-12-31 — Kanal yönetimi özellik talebi
Kullanıcı uygulamada kanal sıralamasını yukarı/aşağı değiştirme, kullanılmayan kanalları silme, M3U/M3U8 adresinden kanal listesi ekleme ve tek kanal yayın adresiyle yeni kanal oluşturma istedi.
- Gereksinim belgesi: `CHANNEL_MANAGEMENT_SPEC.md`.
- `NEXT_SESSION_HANDOFF.md` ve `CHATGPT_CONTINUITY.md` güncellendi.
- Bu aşamada kaynak kodu değiştirilmedi; özellik henüz uygulanmadı, derlenmedi veya cihazda test edilmedi.
- Uygulama sırasında mevcut yayınlar ve alternatif kaynaklar korunmalı; özel sıralama, gizleme/silme ve özel kanal kayıtları uygulama yeniden başlatıldığında ve varsayılan liste yenilendiğinde kalıcı olmalı.


## 2026-12-31 devam oturumu: YouTube ses var / siyah görüntü gözlemi
- Kullanıcı TLC ve DMAX YouTube canlı yayınlarında bazı denemelerde görüntü olmadan ses duyduğunu bildirdi.
- Bu belirti, YouTube sayfasının/akışının kısmen çalıştığını düşündürür; video yüzeyi, WebView/Chromium, donanım hızlandırma veya codec çözümleme olasılıkları ayrıştırılmalı. Tek başına kök nedeni kanıtlamaz.
- PROJECT_TODO.md içine ses/video ayrımıyla teşhis ve HLS/Media3 oynatımını koruyan test adımları eklendi.
- Kanal yönetimi kaynak koduna henüz yazılmadı; önceki patch denemesi araç kodu sözdizimi hatası nedeniyle uygulanmadı. APK/derleme sonucu iddia edilmiyor.


## 2026-12-31: Birleşik görevlerin uygulanması
- Önceki proje görevleri ile son YouTube ses/görüntü gözlemi tek PROJECT_TODO.md altında tutuldu.
- MainActivity.java: Kanal Yönetimi ekranı, aynı kategori içinde kalıcı sıralama, kaldırma/gizleme, yerel özel kanal JSON kataloğu, HTTP/HTTPS M3U önizleme/seçim ve tek kanal ekleme eklendi.
- Mevcut kanal ve alternatif akışlar sessizce değiştirilmeden, özel kanal aynı ada farklı URL ile eklenirse alternatif olarak saklanıyor.
- Uygulama sürümü 1.8.35 / versionCode 59'a yükseltildi. APK workflow'u tam kaynak ZIP üretip APK ve kaynak ZIP artifact olarak yükleyecek şekilde güncellendi.
- Workflow run 52922357009 queued; build sonucu ve artifact henüz yok. Run 52922311042 (audit) ve 52922311074 (önceki build) failure oldu.
- YouTube ses var/siyah görüntü sorununun kök nedeni henüz çözülmedi. WebView mevcut; cihaz testi ve uygun resmi embed/player yaklaşımı açık.
- Tablet, Android TV D-pad, kalite kalıcılığı, HLS ve 1080p koruma, gerçek cihaz oynatımı hâlâ doğrulanmalı.

- APK workflow run 52922357009 ilk denemede failure oldu ve artifact üretmedi. Failed job yeniden çalıştırıldı; attempt 2 queued olarak son görüldü. Sonuç bekleniyor.


## 2026-12-31 — Yeni hesapta kaldığı yerden devam için son durum sabitlendi

- Kullanıcı, 1 Ocak sonrasında yeni ChatGPT oturumundan projeye bağlandığında önceki çalışmaların kaybolmamasını ve aynı noktadan devam edilmesini istedi.
- GitHub aktif dalı `feature/tivimate-interface-redesign` üzerinde son kaynak commit'i doğrulandı: `767db53627c2032170a18c4c92112476751be9fa`.
- Son kaynak sürümü 1.8.35 / versionCode 59. Kanal yönetimi kodu ve APK + kaynak ZIP workflow'u korunuyor.
- Build run `52922357009` (#280) attempt 2 tamamlandı/başarısız oldu; artifact yok. Job adımları başlamadan runner tahsisi aşamasında durdu. Gradle kaynak hatası olduğu söylenemez.
- `CHATGPT_CONTINUITY.md`, `NEXT_SESSION_HANDOFF.md`, `PROJECT_STATUS_AND_BACKUP_2026-12-31.md` ve `DEVELOPMENT_BACKUP_INDEX.md` dosyalarına en güncel devam noktası eklendi. Eski sürüm/commit satırları tarihsel olarak korunuyor; yeni “DEVAM NOKTASI” bölümü güncel gerçekleri belirliyor.
- GitHub Free Actions compute kotası önceki Billing görüntüsünde 12/12 USD doluydu, billable usage 0 USD idi. Yenilenme tarihi hesap faturalandırma döneminden kontrol edilmeli; 1 Ocak kesin varsayılmamalı.
- Yeni oturum talimatı: önce beş devamlılık belgesini oku, branch HEAD ve son Actions run/artifact durumunu canlı doğrula, kullanıcıya geçmişi tekrar anlattırma, mevcut kodu/commitleri koru. Kota/runner izin verdiğinde aynı workflow'dan APK ve kaynak ZIP üret; artifact, package/version ve SHA-256 doğrula.
- Açık işler: APK build, YouTube siyah görüntü teşhisi, tablet/TV Box/D-pad, HLS ve kalite kalıcılığı gerçek cihaz testleri. Bunlar tamamlandı olarak işaretlenmedi.


## 2026-12-31 TV kumandasıyla kanal değiştirme güncellemesi
- Kullanıcı TV Box üzerinde uygulamayı denedi; kullanımın iyi olduğunu, kumandadaki CH+/CH- veya yön tuşlarıyla kanal sıralı geçişi istediğini belirtti.
- `MainActivity.java` içine uzaktan kumanda kanal geçişi eklendi: CH+/CH-, Page Up/Down ve Media Previous/Next önceki/sonraki kanala geçer; tam ekran TV modunda kanal çekmecesi kapalıyken DPAD yukarı/aşağı anında kanal değiştirir. Çekmece açıkken DPAD yukarı/aşağı mevcut kanal seçimini sürdürür; OK/Enter seçimi oynatır.
- Kanal listesi başı/sonunda geçiş döngüseldir. Tuş basılı tutulduğunda repeat olayları yoksayılır; her fiziksel basış bir kanal ilerletir.
- Sürüm hedefi 1.8.36, versionCode 60 olarak yükseltildi; APK workflow sürüm doğrulaması ve artifact adları eşitlendi.
- İlgili kaynak commitleri: `7d571772386bea7e97c2fe27929c70ba99f34ab0`, `918ec278d97d98e6043c115552328ac961e60553`, `0227653da2ec1fbf65fcf12c4322de96cd4f83ac`.
- ÖNEMLİ: Bu değişiklik kaynakta commit edilmiştir; henüz APK derlemesi ve fiziksel TV Box kumandası testi yapılmamıştır. Sonraki oturumda önce Android build ve gerçek kumanda tuş eşlemesi doğrulanmalı; cihazın CH tuşları farklı keycode gönderiyorsa logcat ile tespit edilmelidir.


## 2026-12-31 Sayısal kumanda ile kanal seçimi
- Kullanıcı TV Box kumandasında sayı tuşlarıyla doğrudan kanal numarası seçimi istedi (ör. 1, ardından 2 = 12. kanal).
- `MainActivity.java` içine hem standart sayı tuşları hem NUMPAD 0-9 tuş kodları eklendi. Çok haneli numara için 1,2 saniyelik giriş aralığı kullanılır; her yeni basış süreyi yeniler. Enter/OK, bekleyen numarayı hemen onaylar. Kanal numaraları 1 tabanlıdır; 12 = channels listesindeki 12. kayıt. Geçersiz numara için kısa Toast uyarısı verilir.
- Sürüm hedefi 1.8.37 / versionCode 61 olarak yükseltildi; APK workflow doğrulama ve artifact adları güncellendi.
- Kaynak commit: `b0831af44d9bcde41cf698057e3d7696bc3f9573`; build config commit: `e3664a6dcd9875c8616adce1614173ec9fc799c9`; workflow commit: `608ee7b4d53bd16b21d32e60cbef9f2058a000f7`.
- Henüz derleme ve fiziksel TV Box testi yapılmadı. Özellikle cihazın rakam tuşlarının Android KeyEvent kodları ve kanal listesinin görünen sırası ile indeks sırası eşleşmesi doğrulanmalı.


## CANLI DURUM DOĞRULAMASI — 31.12.2026 (bu oturum)
Bu bölüm, aynı dosyadaki daha eski sürüm/commit/Actions kayıtlarıyla çelişirse önceliklidir.

- GitHub API üzerinden aktif dal doğrulandı: `feature/tivimate-interface-redesign`.
- Branch HEAD: `f833c4a450a402ad58b697f58453182801e829c0` — `docs: add mandatory TV remote channel tasks`.
- HEAD'in ebeveyni: `00b8fe3bd7b5ff492ba26f47a90dabc5cfadbdfb`.
- Güncel özellik kaynak commit'i: `b0831af44d9bcde41cf698057e3d7696bc3f9573` (sayı tuşlarıyla kanal seçimi). Sürüm yapılandırma commit'i: `e3664a6dcd9875c8616adce1614173ec9fc799c9`. Workflow commit'i: `608ee7b4d53bd16b21d32e60cbef9f2058a000f7`.
- Güncel kaynak hedefi: versionCode 61. Workflow 1.8.37 bekliyor ve artifact adları 1.8.37/code61. **ÖNEMLİ TESPİT:** `independent-player/app/build.gradle` dosyasındaki `versionName` hâlâ `1.8.36`; 1.8.37 olarak düzeltilmesi gerekiyor. Bu nedenle runner açıldığında mevcut workflow APK doğrulama adımında başarısız olacaktır. Kota/runner engeli sürerken yeni push/build tetikleyip boşuna deneme yapılmadı; bu düzeltme ilk build öncesi yapılmalı.
- Repo API yanıtında `private: true`; gizlilik korunuyor.
- Son iki build run: `52931038359` (#285, commit `e3664a6...`) ve `52931045052` (#286, commit `608ee7b...`). İkisi de completed/failure. Her ikisinde de job `steps: null`, `logs_url: null`; artifact listesi boş. Job log indirme isteği de kullanılabilir log döndürmedi. Önceki run `52930945132` de aynı şekilde başarısız ve artifactsiz.
- Bu kayıtlar Gradle derlemesinin başladığını değil, job'ın runner/başlangıç aşamasında kesildiğini gösteriyor. Kesin yeni hata metni alınamadı. Önceki kullanıcı Billing ekranında Actions compute kotası 12/12 USD dolu görünüyordu; bugünkü canlı veride kotanın yenilendiğine dair kanıt yok. Tarih 31 Aralık 2026 olduğundan yeni build başlatılmadı. 1 Ocak'ta yenilenme varsayım değil, Billing ekranından doğrulanacak.
- Güncel APK ve kaynak ZIP artifact'i yok. Eski artifact'ler 1.8.37 build çıktısı değildir ve bu sürüm için teslimat olarak kullanılamaz.
- Açık ürün işleri korunuyor: YouTube siyah ekran/ses var görüntü yok; kanal yönetimi cihaz testleri; tablet/yatay-dikey; TV Box D-pad/CH+/CH-; sayısal kanal seçimi; kanal numarası + ad OSD bandı; yayın/kalite kalıcılığı.
- Sonraki işlem sırası: (1) Actions kotasının gerçekten yenilendiğini kontrol et; (2) build.gradle versionName değerini 1.8.37 yap ve workflow ile tutarlılığı doğrula; (3) tek APK build başlat; (4) package/version, APK boyutu, SHA-256 ve tam kaynak ZIP artifact'ini doğrula; (5) TV Box fiziksel kumanda testini ayrı kaydet.
- Repo Private kalmalı; ücretli kullanım açma, ödeme yapma veya repo görünürlüğünü değiştirme.


### Actions kontrolünün son genişletmesi (31.12.2026)
- Son beş run listesinde build run #284 `52931025307` (source commit `b0831af...`) da failure; job `steps: null`, log URL yok, artifact yok.
- Aynı committe stream audit run #166 `52931025374` da failure; audit job adımları başlamamış, artifact yok.
- Böylece sayısal kanal seçimi kaynak commitinden sonra tetiklenen APK run #284, #285 ve #286 üçü de runner/job başlangıç aşamasında başarısız; hiçbiri APK üretmedi. Bu durum Gradle kaynak hatası olarak teşhis edilemez.
- Dokümantasyon güncellemeleri sonrasında branch HEAD `60d1d2f26863139de198a724beaf73d06c82591a` olarak tekrar doğrulandı. Repo Private.
- `app/build.gradle` sürüm uyuşmazlığı hâlâ açık: versionCode 61 ama versionName 1.8.36; workflow 1.8.37 bekliyor. Ücretsiz kota yenilenmeden yeni push/build tetiklenmeyecek; düzeltme build öncesinde yapılacak.


### Tam ekran kategori menüsü / TV Box gezinmesi (31.12.2026)
- Kullanıcı isteği: TV Box'ta sol kategori menüsünün kolay açılması; tam ekrandan çıkmadan Haber, Ulusal, Çizgi Film, Belgesel gibi gruplara geçiş; telefonda soldan sağa kaydırma.
- Kaynakta tam ekran kanal çekmecesi tutamacı sağdan sola taşındı. Sol kenardaki tutamaca sağa kaydırma veya dokunma paneli açıyor. Panel açılınca kategori akordiyonu otomatik genişliyor.
- Kategori chip'leri TV kumandası için focusable yapıldı. Tam ekran TV modunda DPAD_LEFT paneli açıyor; DPAD_DOWN kategori şeridinden ilk kanal satırına odak geçiriyor. OK/Enter kategori chip'inin click işlemini çalıştıracak şekilde korundu.
- Kanal seçimi mevcut `play(index)` akışını kullanıyor; tam ekran durumunu koruyarak yayın değiştirme davranışı mevcut kodda kalıyor.
- Kaynak commitleri: `e092f53`, `27376b9`, `5a6caa6`. Bu değişiklikler kaynakta; henüz APK build, emülatör veya fiziksel telefon/TV Box testi yapılmadı. Dokunmatik/player çakışması ve kumanda odak sırası gerçek cihazda doğrulanmalı.

### Tam ekran kategori menüsü sonrası Actions kontrolü (31.12.2026 08:31 UTC)
- Kaynak commit `5a6caa6ef926c2669b9e52563f26e6a0802c8480` sonrası APK workflow run `52931840809` (#289) başarısız oldu. Job `steps: null`, `logs_url: null`; artifact listesi boş. Aynı push'ta stream audit run `52931840804` (#169) da aynı şekilde job adımları başlamadan başarısız oldu; artifact yok.
- Bu nedenle yeni kategori menüsü kodu henüz Gradle tarafından derlenmiş değil. Bu durum kaynak kodunda hata bulunduğunu kanıtlamaz; runner/job başlangıç engeli devam ediyor. Gereksiz yeniden deneme yapılmadı.
- Canlı branch HEAD dokümantasyon commit'i `0d543fd3bcacce0605648a83a38752462445da06`; depo API yanıtında `private: true`.
- Build öncesi sürüm uyuşmazlığı `app/build.gradle` versionName 1.8.36 / workflow 1.8.37 olarak açık kalıyor. Kota/runner erişimi doğrulanmadan yeni build tetikleme.


### TV Box kumanda uyumluluğu düzeltmesi (31.12.2026)
Kullanıcı, mobilde tam ekran kategori geçişi mümkünken TV Box kumandasıyla çalışmadığını bildirdi. Kaynak incelemesinde DPAD_LEFT/UP/DOWN/OK yakalamanın `tvLayoutActive` algısına bağlı olduğu görüldü. Bazı Android TV Box cihazları UI mode veya touchscreen feature bilgisini doğru bildirmeyebileceği için gerçek D-pad olayından `remoteNavigationActive` algılaması eklendi. Fullscreen DPAD_LEFT paneli artık TV algısından bağımsız açıyor; UP/DOWN/OK remoteNavigationActive veya TV layout koşulunda işleniyor. Kategori chip'leri ve kenar tutamacı focusable yapıldı; kategori odak değişiminde yatay şerit ilgili öğeye kayıyor.

Kaynak commit: `a764962fb35ac8baee1c37b78b9d8166853211f4`. APK build ve fiziksel TV Box testi yapılmadı; bu nedenle cihaz desteği henüz doğrulanmış değil.

## 2026-12-31 — YouTube kapsamı Akit TV ve TVNET ile genişletildi
- Kullanıcı, önceki dört YouTube kanalına Akit TV ve TVNET'in de eklenmesini istedi.
- Resmî YouTube kanal kimlikleri doğrulandı: Akit TV UCbaLyHJp6S9Lsj6oT9aJsQw; TVNET UC8rh34IlJTN0lDZlTwzWzjg.
- MainActivity.java applyPreferredDirectSources içine iki kanal eklendi; her ikisi de uygulama içi WebView oynatıcısına yönlendirilecek YouTube /live URL'sini kullanır.
- Commit: e6b335c93620922cdc5e2d790d902cfe6469896f.
- Build/cihaz testi yapılmadı; YouTube siyah ekran ve ses-görüntü doğrulaması açık.


## 2026-12-31 | Disney Channel kaldırıldı
- Kullanıcı kararı: Disney Channel iptal edilecek/silinecek.
- `independent-player/app/src/main/assets/channels-tr.m3u` içindeki tek Disney Channel girdisi ve hemen altındaki M3U8 URL'si kaldırıldı.
- Proje TODO, continuity ve handoff belgeleri güncellendi.
- APK derlemesi ve fiziksel cihaz doğrulaması yapılmadı.


## 2026-12-31 13:12 Türkiye — canlı doğrulama ve backlog birleştirme

## CANLI DOĞRULAMA EKİ — 31.12.2026 13:12 Türkiye saati
Bu ek, önceki sürüm/commit/Actions kayıtlarıyla çelişirse önceliklidir.

- Aktif dal: feature/tivimate-interface-redesign.
- Bu oturumun başlangıç HEAD doğrulaması: 5285568684f1d46e9e98db11094092b42adc5476 (ardından yalnızca dokümantasyon commit'leri eklendi).
- Depo görünürlüğü: Private.
- Son kaynak değişikliği: 4fbd5325464e9d41d497483a39dec531e39d6d44. Disney Channel M3U kaydı ve yayın URL'si kaldırıldı.
- Bu kontrolün başında görülen HEAD: 5285568684f1d46e9e98db11094092b42adc5476; aşağıdaki belge güncellemeleri sonrasında branch HEAD yeniden doğrulanmalıdır.
- M3U yeniden okundu; Disney Channel adı veya akış URL'si kalmadı. Başka Disney markalı kanalları kaldırma kararı yoktur.
- Sürüm hedefi: 1.8.37 / versionCode 61; package com.canlitv.independent.
- Açık sürüm uyuşmazlığı: independent-player/app/build.gradle içinde versionCode 61, versionName 1.8.36. Workflow 1.8.37 bekliyor. Build öncesi düzeltilecek.

### Actions canlı durumu
- En yeni APK workflow run #292, ID 52940757881, kaynak commit 4fbd5325464e9d41d497483a39dec531e39d6d44; 31.12.2026 09:35:34 UTC. Sonuç failure.
- Run #292 job ID 163906091375; steps null ve logs_url null. Artifact listesi boş. Gradle adımlarının başladığına dair kanıt yok; APK üretilmedi.
- Önceki APK run #291 (52940426272) ve #290 (52934586190) da failure; job adımları null ve artifact yok.
- Son stream audit run #172 (52940757886) failure; yeni audit rapor artifact'i yok.
- 1.8.37/code61 için doğrulanmış APK ve tam kaynak ZIP artifact'i yok. Eski 1.8.27 ve daha eski artifact'ler güncel sürüm değildir.

### Kota / build kararı
- Önceki kullanıcı Billing ekranında Actions compute dahil kotası 12/12 USD dolu, billable usage 0 USD görünüyordu; runner hatası ayrıca hesap ödemeleriyle ilgili kısıt bildirmişti.
- Bu oturumda GitHub connector üzerinden güncel Billing/Actions kullanım ekranına erişilemedi. Ücretsiz compute kotasının yenilendiği doğrulanamadı.
- Kota yenilenmesi Billing ekranında doğrulanmadan yeni build tetiklenmeyecek. Tekrarlı deneme yapılmayacak.
- Ödeme, ücretli plan, public repo veya görünürlük değişikliği yapılmayacak.

### Korunan açık işler
- YouTube uygulama içi siyah ekran/ses var görüntü yok sorunu çözülmedi. Kapsam: TLC, DMAX, CNN Türk, Sözcü TV, Akit TV, TVNET. Harici tarayıcı/YouTube uygulamasına yönlendirme çözüm sayılmayacak.
- Kanal yönetimi, telefon/tablet yerleşimleri, yatay/dikey kullanım ve Android TV Box kumanda/D-pad, CH+/CH-, sayı tuşları, OSD ve tam ekran kategori menüsü fiziksel cihazlarda doğrulanmayı bekliyor.
- Disney Channel kaldırma değişikliği kaynakta yapıldı; başarılı APK ve cihaz testi henüz yok.
- Gelecekteki her yeni kullanıcı ihtiyacı PROJECT_TODO.md içindeki tek birleştirilmiş backlog'a eklenmeli. Yinelenen maddeler mevcut görevle birleştirilmeli; devamlılık belgeleri yalnızca kısa özet taşımalı.

### Sıradaki güvenli işlem sırası
1. GitHub Billing > Actions ekranında dahil compute kotasının yenilendiğini doğrula; doğrulanmadıysa build başlatma.
2. Kota yenilendikten sonra app/build.gradle versionName değerini 1.8.37 yap; versionCode 61 ve workflow ile eşleştir.
3. Tek APK workflow çalıştırması başlat; job adımları, loglar ve artifact'leri incele.
4. Başarılıysa package, versionName, versionCode, APK boyutu, SHA-256 ve tam kaynak ZIP'i doğrula.
5. YouTube ve cihaz testlerini APK build başarısından ayrı doğrula; fiziksel cihaz testi olmadan oynatma/uzaktan kumanda başarısı iddia etme.

## 2026-12-31 — Kullanıcı istekleri ana kaydı
- Kullanıcının bugüne kadarki talepleri, önceki yanıtın A-I başlık ve madde sırası korunarak `PROJECT_TODO.md` içine tek kapsamlı ana kayıt olarak işlendi.
- Kaynak kodunda bulunan özellikler ile APK/cihaz testleri ayrı durumlandı.
- Sonraki oturumun başlangıç noktası ve Actions kota engeli `NEXT_SESSION_HANDOFF.md` dosyasına da eklendi.
- Ana kayıt commit'i: `1d1e643ebc2a2965182eaa66167d93f8cd186262`.
- Devamlılık kaydı commit'i: `e8671c5f3217ee323e20dfe0fa914c2ce0261514`.
- Build başlatılmadı; Actions kotasının yenilendiği doğrulanmış değil.


## 2026-12-31 — Ana ekran kategori sırası ve güç butonu talebi
- Kullanıcının ekran görüntüsüne göre ana ekran kategori kutucuklarının ilk altılı sırası PROJECT_TODO.md D bölümüne eklendi: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor.
- Sağ üstteki düz kırmızı dairenin uluslararası güç/açma-kapama simgeli (⏻), işleviyle tutarlı bir butona dönüştürülmesi talebi kaydedildi.
- Kullanıcıdan ayrıca gelecek kanal sıralama isteği için yer tutucu not eklendi; ayrıntılar varsayılmadı.
- Bu oturumda uygulama kaynak kodu değiştirilmedi, APK build başlatılmadı; talepler yalnızca GitHub görev ve devamlılık kayıtlarına işlendi.


## 2026-12-31 — Ulusal kategori kanal sırası
- Kullanıcının Ulusal kategorisi için verdiği 18 kanallık sıralama PROJECT_TODO.md içine aynen kaydedildi.
- Sıralama yalnızca Ulusal kategorisine uygulanacak; diğer kategoriler etkilenmeyecek.
- Kaynak katalogdaki adlarla eşleştirme ve sıralamanın koda uygulanması sonraki geliştirme adımıdır. Bu işlem henüz yapılmadı; build başlatılmadı.


## 2026-12-31 — Haber kategori kanal sırası
- Kullanıcının Haber kategorisi için verdiği 27 kanallık sıralama PROJECT_TODO.md içine aynen kaydedildi.
- Sıralama yalnızca Haber kategorisine uygulanacak; diğer kategoriler etkilenmeyecek.
- Kaynak katalogdaki adlarla eşleştirme ve sıralamanın koda uygulanması sonraki geliştirme adımıdır. Bu işlem henüz yapılmadı; build başlatılmadı.



## 2026-12-31 — Hakkında ekranı talebi ve kaynak incelemesi
- Kullanıcı önceki Umut TV sohbetinden devam edilmesini istedi; son uygulama işi Hakkında bölümünün oluşturulması olarak netleştirildi.
- Hakkında ekranında gerçek uygulama sürüm numarası ve tam olarak “Umut TV Tüm Hakları Saklıdır © 2027” metni gösterilecek.
- GitHub branch kaynakları yeniden incelendi. MainActivity.java içinde mevcut Hakkında ekranı/menüsü bulunmadı.
- app/build.gradle içinde versionCode 61, versionName 1.8.36; independent-apk.yml içinde beklenen versionName 1.8.37/code61. Bu uyuşmazlık Hakkında ekranı uygulanırken düzeltilmeli.
- Ana ekranda kategori dizisi hâlâ önceki sırada; kullanıcının istediği ilk altılı sıra Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Ulusal ve Haber kanal sıralamaları PROJECT_TODO.md içine tam liste olarak kaydedildi.
- Sağ üst çıkış düğmesinde ⏻ karakteri mevcut; arka plan hâlâ kırmızı daire. Simgeden ziyade butonun görsel tasarımı açık.
- APK workflow push ile independent-player/** değişikliklerinde tetikleniyor. Bu nedenle bu oturumda kaynak koduna dokunulmadı, build tetiklenmedi. Actions compute/runner durumu doğrulanmadan kaynak commit'i atılmayacak.


## 2026-12-31 — Tablet ve Android TV Box tam ekran kategori geçişi kaydı
- Kullanıcının cihaz denemesi geri bildirimi: tablet ve Android TV Box tam ekranda kategoriler arasında kullanışlı geçiş sağlamıyor; mobilde bu işlev mevcut.
- PROJECT_TODO.md D bölümüne tablet ve TV Box için ayrı açık işler eklendi. TV Box kaynak kodunda drawer/D-pad bulunması tamamlandı kabul edilmeyecek; kullanılabilirlik ve gerçek cihaz testi şart.
- Tablet için dokunmatik panel, portre/yatay uyumu ve oynatmayı koruma; TV Box için sol panel, D-pad, OK, Back davranışı ve odak görünürlüğü netleştirildi. Telefon davranışı korunacak.
- Bu işlem yalnızca Markdown dokümantasyon kaydıdır. Java/Gradle kaynakları değiştirilmedi, APK derlenmedi ve Actions build tetiklenmedi.


## 2026-12-31 — Ekonomi kategorisi kapsamı ve Haber sıralamasını koruma
- Kullanıcının kararı kaydedildi: CNBC-e, Bloomberg HT ve Ekotürk Haber kategorisindeki mevcut yerlerinde kalacak, ayrıca Ekonomi kategorisinde de gösterilecek.
- Haber kategorisinin önceden belirlenmiş kanal sıralaması bozulmayacak. Ekonomi kategorisi katalogda bulunan ilgili kanallarla tamamlanacak; kanal uydurulmayacak.
- Çoklu kategori üyeliği genel kuralı PROJECT_TODO.md içine eklendi. Kaynak kodu değişikliği veya APK derlemesi bu kayıt sırasında yapılmadı.


## 2026-12-31 — Ekonomi kategorisi kanal listesi genişletildi
- Ekonomi kategorisine CNBC-e, Bloomberg HT, Ekotürk, Finans Türk ve A Para dahil edilecek.
- Finans Türk ve A Para da Haber kategorisindeki yerlerinden çıkarılmadan Ekonomi kategorisinde ayrıca gösterilecek.
- PROJECT_TODO.md ve NEXT_SESSION_HANDOFF.md güncellendi. Bu karar henüz kaynak koda uygulanmadı.


## 2027-01-01 uygulanan kaynak güncellemeleri
- Ana ekran ilk altı kategori kullanıcının belirttiği sıraya alındı: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Favoriler bu altılıdan sonra gösterilir.
- CNBC-e, Bloomberg HT, Ekotürk, Finans Türk TV ve A Para mevcut Haber kategorilerinden çıkarılmadan Ekonomi kategorisinde de listelenecek şekilde çoklu kategori eşlemesi eklendi.
- Ana ekrana dinamik sürüm numarası gösteren Hakkında alanı ve Umut TV Tüm Hakları Saklıdır © 2027 telif satırı eklendi.
- app/build.gradle versionName 1.8.37 olarak düzeltildi; versionCode 61 korundu. APK derlemesi ve cihaz doğrulaması henüz yapılmadı.


## 2027-01-01 — Umut TV marka ve ikon yenilemesi / YouTube uygulama içi yönlendirme
### Kullanıcı kararları
- Açılış sloganı: “TÜRKİYE’NİN DİJİTAL EKRANI”.
- Uygulamanın mevcut kategori ve gezinme yapısı korunacak; ikonlar modernleştirilecek.
- YouTube yayınları uygulama dışına değil uygulama içindeki oynatma alanına yönlendirilecek.
### Kod ve commit
- 152d0c8: açılış sloganı, RadialGradient import ve LinearGradient constructor derleme düzeltmeleri.
- 930d051: kategori kartı/şerit ikon stilleri güncellendi; HLS alternatifi sonrası YouTube harici ACTION_VIEW kaldırılıp playYouTubeInApp çağrıldı; WebView UA taklidi kaldırıldı; resmi embed URL standarda alındı.
- 167abb7: launcher icon siyah/krom/camgöbeği kimliğiyle yenilendi.
### Test durumu
- Kod değişiklikleri GitHub'a commit edildi.
- APK derlemesi ve fiziksel cihaz testi henüz doğrulanmadı.
- YouTube siyah ekran/ses var sorunu açık. Embed izni, canlı yayın durumu, WebView/codec davranışı altı kanalda ayrı ayrı test edilmeli.
### Sıradaki adım
- Güncel Actions sonuçlarını kontrol et, build başarısızsa gerçek compiler/log hatasını düzelt.
- APK başarılı olursa package/version/artifact/hash doğrula.
- Gerçek cihazda ikon, açılış sloganı, kategori ikonları ve YouTube CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET testlerini yap.


## 2027-01-01 — Premium açılış ve tam ekran kenar kontrolleri

### Kullanıcı kararı
- Mevcut arayüz ve oynatıcı düzeni bozulmadan görsel kalite yükseltilecek.
- Başlangıç ekranında krom-metal UMUT TV kimliği ve “TÜRKİYE’NİN DİJİTAL EKRANI” sloganı premium biçimde korunacak.
- Tam ekranda kanal panelinin mevcut saydamlığı ve kaydırma davranışı değişmeyecek; sol kanal açma ve sağ ekran yönü kontrolleri daha profesyonel ikon/geri bildirim kazanacak.
- Tam ekran kategori şeridi desteği mobildeki gibi tablet ve TV Box'a da getirilecek.

### Kaynak değişikliği
- Splash sloganı daha okunaklı, daha güçlü ve hafif cyan ışık vurgulu hale getirildi.
- Sol kanal tutamacına kanal listesi simgesi, gradient/kenarlık ve basılı/odaklı durum stilleri eklendi.
- Sağ yön düğmesi yatay/dikey ekran simgeleri, erişilebilir açıklama ve kısa basma animasyonu kazandı.
- Kanal panelinin mevcut saydamlığı ve kenardan kaydırma açma hareketi korundu.
- Commit: `a7819e34cffe14a990534ccedc0a550bb4bf26f3`.

### Doğrulama ve açık işler
- Kaynak metni üzerinde değişiklik kontrolü yapıldı.
- APK derleme sonucu ve gerçek cihaz görünümü henüz doğrulanmadı.
- Sol/sağ kenar kontrolleri telefon, tablet ve TV Box üzerinde ayrıca test edilmeli.
- Tam ekran üst kategori şeridinin tablet dokunmatik ve TV Box D-pad davranışı henüz uygulanmış/kanıtlanmış kabul edilmemeli; ayrı açık iş olarak kalır.


## 2027-01-01 — Altı YouTube canlı kanalının uygulama içi oynatımı

### Kanallar ve resmî kanal kimlikleri
1. CNN Türk — `UCV6zcRug6Hqp1UX_FdyUeBg`
2. Sözcü TV — `UCOulx_rep5O4i9y6AyDqVvw`
3. TLC Türkiye — `UCFRlf6tcfcWl1R1yQvR1IrA`
4. DMAX Türkiye — `UCuEgo07zsZr_FTcNTETRS5Q`
5. Akit TV — `UCbaLyHJp6S9Lsj6oT9aJsQw`
6. TVNET — `UC8rh34IlJTN0lDZlTwzWzjg`

### Kod değişikliği
- Altı kanalın da mevcut `setYouTubeOnlyPrimary` yapılandırması korunarak YouTube kanal kimlikleri üzerinden doğrudan canlı embed URL'si oluşturuluyor: `youtube.com/embed/live_stream?channel=...`.
- Normal YouTube kanal ana sayfası/`/live` yönlendirmesine güvenme ihtiyacı kaldırıldı. Böylece ana sayfa/öneri arayüzü yerine YouTube'un resmî gömülü canlı oynatıcısı açılacak.
- Akit TV ve TVNET için `youtubeChannelId` içinde açık kimlik eşlemesi eklendi.
- Geri tuşu akışı korunuyor: YouTube WebView önce durdurulup kaldırılıyor; ardından mevcut oynatıcı/kanal arayüzü geri geliyor. Başka kanala geçerken eski WebView temizleniyor.
- YouTube için harici ACTION_VIEW yönlendirmesi eklenmedi.
- Resmî yayıncı sayfaları web araştırmasıyla kontrol edildi: CNN Türk doğrulanmış kanal; DMAX Türkiye doğrulanmış kanal; TVNET doğrulanmış kanal ve canlı yayın; TLC/DMAX resmî hesapları Warner Bros. Discovery yayıncı sayfasında listeleniyor; Akit TV kanalının doğrulanmış hesabı ve YouTube canlı yayın yaptığına ilişkin yayıncı haberi mevcut; Sözcü TV'nin resmî canlı yayın sayfası YouTube oynatıcı içeriyor.
- Not: Kanalın YouTube'da canlı yayında olması, o anda kesintisiz yayın bulunması veya her cihazda embed iznine sahip olması garanti değildir. Reklamlar YouTube tarafından gösterilebilir; engelleme vaadi yoktur.
- Kod commit: `42daaf7da6d423659f93039395cf2ad0a449e8c2`.
- Sürüm: `1.8.38`, versionCode `62`.
- Durum: kaynak güncellendi; gerçek cihazda altı kanalın görüntü/ses, geri tuşu ve ardışık kanal geçişi testleri henüz yapılmadı. Yeni APK derlemesi bekleniyor.


## 2027-01-01 — YouTube siyah ekran teşhisi ve 1.8.38 build doğrulaması

### GitHub kontrolü
- Branch HEAD önce `38b9fd4429965454f23505e7cdca98dd8705a126` idi; ardından APK workflow düzeltmesi commit edildi.
- 1.8.38 / versionCode 62 build run #302 (`53066129525`) Gradle derlemesini başarıyla tamamladı. APK metadata doğrulaması adımı, workflow hâlâ 1.8.37 / code61 beklediği için başarısız oldu. Bu bir Java/Gradle derleme hatası değildir.
- `.github/workflows/independent-apk.yml` içindeki beklenen package/version ve artifact/source ZIP adları 1.8.38 / code62 ile eşitlendi.
- Workflow düzeltme commit'i: `4cca0e6ee9d85001a86ebf809d741048debe9fed`.
- Bu commit ile build run #303 (`53066599794`) kuyruğa girdi. Sonuç ve artifact henüz doğrulanmadı.
- Önceki run #301 (`53066117874`) başarılıdır fakat 1.8.37 / code61 kaynak commit'ine aittir; 1.8.38 teslimatı yerine geçmez.

### YouTube kod incelemesi
- `playYouTubeInApp` şu anda kanal kimliğiyle `/embed/live_stream?channel=...` URL'sini yüklemektedir.
- Manifest uygulama düzeyinde hardware acceleration etkin; WebView'e ayrıca HARDWARE layer atanıyor. Bu nedenle rastgele software rendering'e geçilmeyecek.
- WebView `videoFrame` içine index 0 ile ekleniyor ve Media3 PlayerView GONE yapılıyor. Katman sıralaması, SurfaceView/overlay etkileşimi ve gerçek cihaz davranışı ayrıca incelenmeli.
- Mevcut WebChromeClient konsol mesajlarını kaydediyor; sayfa hatası ve renderer kapanması callback'leri mevcut. Ancak video frame ilerlemesini doğrulayan IFrame player-state/oynatıcı tanısı henüz yok.
- Yalnızca URL'yi değiştirmek kök neden çözümü sayılmayacak. Standart video ID embed yolu, canlı yayın ID çözümlemesi, WebView video katmanı ve kanal değişiminde temizlik birlikte değerlendirilecek.
- TLC ve DMAX ilk kabul testleri olacak. Sesin gelmesi tek başına başarı değildir; hareketli görüntü + ses, Back ile çıkış, eski sesin durması ve sonraki kanala geçiş ayrı ayrı doğrulanmalı.
- Fiziksel Android cihaz testi yapılmadı; YouTube sorunu çözülmüş değildir.


## 2027-01-01 — Kullanıcı kararı: altı kanal YouTube-only
- Kullanıcı, CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET'in çalışmadığını belirttiği HLS kaynaklarının tamamen kaldırılmasını istedi.
- `MainActivity.java`: TVNET/Akit TV HLS eklemeleri, DMAX/TLC HLS kayıtları ve Güneş TV içe aktarımındaki DMAX/TLC HLS satırları silindi. Altı kanalın `setYouTubeOnlyPrimary` düzeni korunuyor ve eski variant listesi temizleniyor.
- `channels-tr.m3u`: CNN Türk, Sözcü TV, TLC ve DMAX HLS kayıtları silindi.
- Başka kanalların kaynakları değiştirilmedi. YouTube kanal kimlikleri, YouTube WebView oynatma akışı ve diğer altı kanal dışı YouTube alternatifleri korunuyor.
- Commit: `8c0f89a` (Java) ve `ae78afb` (M3U).
- Henüz APK derlenmedi ve cihazda test edilmedi. Altı kanal YouTube-only kabulü ve gerçek oynatma ayrı doğrulanacak.


## 2027-01-01 — Eksiklerin toplu kaydı ve hesap değişiminde devam noktası
- Kullanıcının geri bildirimi: Ulusal ve Haber kanal sıralamaları hâlâ istenen sırada değil; premium krom-metal arayüz hedefi karşılanmadı; önceki görsel değişiklikler küçük rötuş düzeyinde kaldı.
- MainActivity.java incelendi. applyUserChannelPreferences() genel kategori grubu sırası ve genel channel_order kaydını kullanıyor; renderChannels() kategori filtresini daha sonra uygulıyor. Ulusal/Haber için bağımsız kesin sıralama karşılaştırıcısı bulunmadığından kaydedilmiş sıra kullanıcı talebini garanti etmiyor.
- PROJECT_TODO.md içine iki kesin kanal listesi, sıralama kök nedeni ve çözüm şartları; premium arayüz, tablet/TV Box tam ekran kategori şeridi, YouTube siyah ekran, altı kanal HLS build doğrulaması, kanal yönetimi, cihaz regresyonları ve teslimat disiplini eklendi.
- NEXT_SESSION_HANDOFF.md içine hesap değişiminde kullanılacak eksiksiz devam komutu eklendi.
- Bu oturumda kaynak kodunda işlevsel değişiklik yapılmadı ve yeni APK build başlatılmadı. Bu commit yalnızca dokümantasyon/iş takibi içindir.


## 2027-01-01 — Ulusal ve Haber sabit sıralama düzeltmesi
- Aktif dalın HEAD'i `318b8886fff30e36acbc9a6eea11d1d0aa2f05ab` olarak doğrulandı. `MainActivity.java` dosyası bu dalın güncel içeriğinden düzenlendi.
- `normalizeChannelName()` içindeki kanal alias eşlemeleri genişletildi.
- Ulusal ve Haber kesin sıraları sabit dizilere taşındı; `renderChannels()` yalnız bu kategoriler seçiliyken ayrı indeks listesi sıralıyor. Ana `channels` dizisi değiştirilmedi; genel kanal yönetimi sırası ve kategori dışı sıralama korunuyor.
- Kategori bazlı eksik kanal denetimi Android loguna rapor yazacak şekilde eklendi.
- Commit: `57d531acd2dc3d914d60bec4ae5099deaedc0a89`.
- Derleme, CI sıra testi ve fiziksel cihaz doğrulaması henüz yapılmadı.

### Önceki build/audit kontrolü
- APK run #305 (53067115288): success; Java değişikliğini içeren commit `8c0f89a`, yani 1.8.38/code62 build.
- APK run #306 (53067122680): success; commit `ae78afb`, artifact APK 4,609,074 byte ve source ZIP 19,670,103 byte. Artifact'ler 31.01.2027'ye kadar listede mevcut.
- Stream audit #181 (53067115624): artık completed/success.
- Stream audit #182 (53067122716): success; rapor CSV/JSON/MD artifact'i indirildi. FFprobe denetimi HTTP/akış erişimi ve codec bilgisi sağlar; Android cihazda görüntü/ses oynatma kanıtı değildir.
- Bu oturumda yeni APK build başlatılmadı.

- Ek katalog varyantı kontrolünde A2 TV, Koza TV SD ve TürkHaber TV adlarının kesin sıra anahtarına bağlanması gerektiği görüldü; ek alias düzeltmesi commit'i: `cad95ba4d94b8666c231b8d29b0fa28c42ac5b0c`.


## 2027-01-01 — Kanal logoları ve kanal değişim bandı

- Kullanıcı, mevcut kanalların tamamında gerçek logoların kullanılmasını ve kanal değişiminde logo + adın ekranda görünmesini istedi.
- Güncel yerleşik M3U incelendi: 100 adet EXTINF kanal kaydı var (M3U üst bilgisindeki 125 sayısı güncel değil); 67 kayıtta tvg-logo URL'si, 33 kayıtta logo URL'si yok.
- MainActivity.java içinde logo alanı ImageView + harfli fallback olarak değiştirildi. Mevcut M3U logo URL'leri asenkron yükleniyor, URL bazında bellek önbelleği kullanılıyor.
- Kanal değişiminde video alanının alt-orta bölümünde logo ve kanal adını gösteren animasyonlu OSD eklendi; 2,8 saniye sonra kapanıyor. Kanal oynatma mantığı değiştirilmedi.
- Kaynak commit: c04a71bd2700643285c992010231726d05c5bf06. Henüz APK build'i veya gerçek cihaz testi yapılmadı.
- Açık: 33 logosuz kanal için doğrulanmış logo kaynağı bulup eşleştir; ikon çakışmalarını telefon/tablet/TV Box üzerinde denetle; logo önbelleği ve OSD'yi gerçek cihazda test et.


## 2027-01-01 — Eksik 33 kanal logosu tamamlandı ve dar ekran kontrol yerleşimi

- Yerleşik M3U'daki 33 eksik logo tespit edildi: .
- Bu 33 kaydın tamamına tvg-logo URL'si eklendi; M3U'da artık 100/100 kanal kaydında logo adresi var. Kaynaklar: tv-logo/tv-logos Türkiye koleksiyonu, Wikimedia Commons, yayıncıların kendi siteleri ve diğer açık M3U logo referansları. 4U TV ve Grand Cinema için Parsa TV kanal görsel URL'leri kullanıldı.
- MainActivity logo yükleyicisine URL başına tek aktif istek ve başarısız URL için tekrar denememe önbelleği eklendi.
- Player üst sol kontrollerinde dar ekran (420dp altı) için EKRAN/REHBER düğmeleri ayrı satırlara alındı. Kanal değişim OSD bandı alt sağ tam ekran düğmesinden uzaklaştırıldı.
- Kaynak değişiklikleri: M3U logosu `a9f55b95fc1b06036f5418deecc8954c8d013c02`, son iki eksik logo `23a07c1f4180572d01420486157ff3eb2c2b64da`, logo istek koruması `f149cd36862362012b706faf0e2c7d9897a9bddf`, dar ekran kontrolleri `4a115cb7d2279e1e0f6e6bf11da88f925359a4f0`.
- Henüz APK build veya gerçek cihaz testi yapılmadı. Bazı logolar üçüncü taraf arşiv/M3U kaynaklıdır; her URL'nin canlı erişimi, görselin kanal kimliğiyle eşleşmesi ve kullanım koşulları ayrıca doğrulanmalıdır.


### Logo yükleyici yarış durumu düzeltmesi
- Aynı logo URL'sini bekleyen farklı ImageView'lar (kanal satırı + kanal değişim OSD'si) için tek indirme sonucunu tüm bekleyen görünümlere dağıtan waiter listesi eklendi. Böylece ilk görünüm indirmeyi başlattığında OSD'nin aynı URL için sessizce harfli fallback'te kalması engellendi.
- Kaynak commit: `af7acd86c8e931dbfc1df6d78b00950e94bd0114`.


## 2027-01-01 — Tam ekran kategori şeridi ve TV kumanda gezinmesi
- `MainActivity.java`: kategori HorizontalScrollView Activity alanına alındı; D-pad LEFT/RIGHT odak geçişi, otomatik yatay scroll, OK/Enter seçim, DOWN kanal listesine ve UP kategori başlığına/geri dönüş davranışları eklendi.
- Kategori odağı ve seçili kategori görsel vurgusu güncelleniyor.
- Tablet/dokunmatik TV Box için native yatay swipe korunup parent touch interception engellendi.
- Fiziksel cihaz testi henüz yapılmadı; gerçek TV Box ve tablet kabul kriterleri açık kalıyor.



## 2027-01-01 — Oynatıcı üst üste binme önlemleri ve YouTube teşhis kayıtları
- `MainActivity.java` içinde EKRAN/REHBER kontrolleri gerçek videoFrame genişliğine göre konumlandırılıyor. İki kontrol ve sağdaki çözünürlük düğmesi aynı satıra sığmıyorsa REHBER ikinci satıra taşınıyor.
- Kanal değişim logo/ad OSD metni video genişliğine göre kısıtlandı; tam ekran kontrolü görünürken OSD'nin alt boşluğu kontrol yüksekliğine göre hesaplanıyor.
- YouTube WebView ana sayfa HTTP hataları ve SSL hataları ayrı ayrı loglanıyor; SSL hatasında bağlantı iptal ediliyor. Bu teşhis desteğidir, oynatma düzeltmesi değildir.
- Kaynak commit: `bfdc62f0ba44470346fce0fa41a5b24b5ba60e60`.
- Henüz APK build, otomatik Android compile veya gerçek cihaz testi yok. Altı YouTube kanalında siyah ekran/ses var sorunu çözülmüş sayılmaz.


## 2027-01-01 — Logo yükleme ve simge tabanlı kontrol düzenlemesi
- Kullanıcı video incelemesinde eksik görünen kanal logolarının tamamlanmasını ve kırmızı geniş tam ekran çıkış butonunun profesyonel simgeye dönüştürülmesini onayladı.
- M3U'da 100 kanalın tamamında tvg-logo alanı bulunduğu doğrulandı. Bu yalnızca alanların varlığını gösterir; URL erişilebilirliği ve logonun doğru kanala ait olması ayrıca doğrulanmalı.
- MainActivity.java: logo yükleme hatalarında en fazla üç deneme; başarıda önbelleğe alma, kalıcı başarısızlıkta fallback; log kaydı eklendi.
- Tam ekran butonu metinli kırmızı geniş butondan kompakt koyu simge kontrolüne çevrildi; tam ekran durumunda simge/açıklama değişir.
- Üst çubuk ve ana ekrandaki güç kontrolleri koyu premium yüzey ve turkuaz kenarla sadeleştirildi; çıkış onay diyaloğu korundu.
- Kaynak commit: 79a2cd4. APK build ve fiziksel cihaz testi henüz doğrulanmadı.


## 2027-01-01 — YouTube fullscreen overlay fix
- Kullanıcının iki ekran görüntüsünde YouTube videosu oynarken uygulamanın sol kanal kenar tutamacı, sağ yön kontrolü ve EKRAN düğmesinin görünür kaldığı doğrulandı.
- `MainActivity.java` commit `1b2ae5ed484ba0c569a3da97b4f1c579a8be6844`: YouTube oynatma durumu eklendi; YouTube aktifken uygulama overlay kontrolleri gizleniyor, WebView tam videoFrame ölçüsüne yerleştiriliyor ve dokunmada yalnızca kısa süreli çıkış simgesi gösteriliyor.
- Bu kaynak değişikliği henüz fiziksel cihazda doğrulanmadı. Tablet/TV Box ölçekleme, geri tuşu ve normal HLS'e dönüş testleri açık.


## 2027-01-01 — Ulusal/Haber kategori üyeliği düzeltmesi
- İnceleme, `fixedCategoryRank()` ile sıralama tanımlı olmasına rağmen `belongsToCategory()` fonksiyonunun yalnızca M3U `group-title` değerini esas aldığını gösterdi. Örneğin M3U'da Genel olarak etiketlenmiş NTV/Bengü Türk/GZT/TYT Türk gibi kanallar Haber/Ulusal görünümüne giremiyordu.
- `belongsToCategory()` Ulusal/Haber'de sabit listedeki normalize kanal adını kategori üyeliği için esas alacak şekilde düzeltildi. Kategori görünümünde grup başlığı da seçilen kategori adını kullanıyor.
- Commit: `31a166bb367829bf9b0742afe389112bde69c520`.
- M3U statik karşılaştırması 100 kayıt içeriyor; iki kesin listenin bazı adları yerleşik katalogda birebir yok. Bunlar için yayın URL'si uydurulmayacak. Otomatik test/build/device verification pending.


## 2027-01-01 — Ulusal/Haber tam katalog doğrulaması düzeltmesi
- Önceki M3U-only sayımı yanıltıcıydı: 100 kayıtlı yerleşik M3U, çalışma anında `addUmayPublicChannels()` ve `setYouTubeOnlyPrimary()` ile 43 dinamik kanal eklemesiyle genişletiliyor.
- Kaynak kodundaki Java normalizasyon/alias kuralları uygulanarak yapılan statik birleşik katalog testi: Ulusal 18/18 bulundu; Haber 27/27 bulundu; eksik kanal 0.
- Bu test kaynak tanımlarını simüle eder; gerçek ağ URL'sinin erişilebilirliğini veya yayın oynatımını kanıtlamaz.
- Ulusal/Haber kategori üyeliği düzeltmesi commit `31a166bb367829bf9b0742afe389112bde69c520` ile eklendi. Sonraki doğrulama: derleme, runtime `UmutTV-OrderAudit` logu ve kategori/favori/arama/gizleme regresyonu.


## 2027-01-01 — Premium krom-metal arayüz fazı 1
- Ortak `metallicSurface()` GradientDrawable helper eklendi; çelik/gümüş üst highlight, koyu mavi metal alt katman, ince metal çerçeve ve odak halinde turkuaz vurgulu görünüm sağlıyor.
- Oynatıcı üst barı, liste URL giriş paneli, kategori/kanal panel başlıkları, favori/arama/rehber/ayar ve ekran modu kontrolleri; ana ekran marka paneli/kategori kartları/simge plakaları/yenile/yönetim düğmeleri bu sisteme taşındı.
- Commit `71420797e892c36a830158845baa7c119096d7ab`.
- Bu yalnız ilk tasarım fazıdır. Kanal satırları ve oynatıcı OSD/alt kontrolleri, ayrıca gerçek cihaz görüntü doğrulaması hâlâ açık.


## 2027-01-01 — Premium krom-metal arayüz fazı 2
- Çözünürlük/tam ekran kontrolleri, şimdi yayında şeridi, kanal değişim OSD kartı, OSD logo plakası, kanal satırları ve seçili kanal logo plakaları metalik yüzey sistemine geçirildi.
- Seçili kanal satırı çelik gradient + turkuaz-metal stroke kullanıyor; diğer satırlar koyu çelik geçişle tutarlı.
- Commit `8184b6306b81f04656cdd00df04d8e27a5810705`.
- Cihaz ekran görüntüsü, responsive layout ve TV kumanda focus testi yapılmadı; UI fazı açık.


## 2027-01-01 — Aşama 1–5 ilerleme kontrolü
- Ulusal/Haber sabit sıra üyeliği `31a166b` ile düzeltildi; birleşik katalog simülasyonu 18/18 ve 27/27 eşleşti.
- Altı YouTube-only kanalın kaynak fonksiyonu incelendi: `setYouTubeOnlyPrimary()` YouTube URL'sini tek kaynak yapıyor ve `variants.clear()` ile HLS/alternatifleri temizliyor.
- APK build run `53077236104` başarılı; fakat commit `1b2ae5e` kaynak HEAD'inde ve `31a166b` + premium UI değişikliklerinden önce. Artifact mevcut ancak güncel APK olarak kullanılmayacak.
- Stream audit run `53077236111` hâlâ in progress.
- Premium UI faz 1 ve 2 tamamlandı (kaynakta): `7142079`, `8184b63`. Cihaz görüntüsü doğrulaması açık.
- Tablet/TV Box kategori şeridi kodu incelendi: yatay scroll, odak kaydırma, D-pad ve OK akışı mevcut; gerçek cihaz testi açık.
- Kullanıcının son ekran görüntüleri DMAX ve TLC için uygulama içi video görüntüsünün geldiğini gösteriyor. Ses/kararlılık ve kalan dört kanal test edilmedi.


## 2027-01-01 — Tam ekran üst kategori şeridi fazı 1
- `categoryHorizontalScroll` fullscreen modda `overlayPanel` içinden çıkarılıp `videoFrame` üstüne yatay bar olarak taşınıyor; fullscreen kapanınca tekrar overlayPanel'e geri ekleniyor.
- Şerit top controls altına yerleştirildi; dar ekranlarda REHBER kontrolü şeridin altına taşınıyor. Gizlenince REHBER kontrolü eski konumuna dönüyor.
- Drawer açılıp kapanırken kontrol zamanlayıcısı yenileniyor; YouTube aktifken uygulama kategori barı gizli tutuluyor.
- Kategori chip'leri metalik gradient ve focus stroke kullanıyor; ana ekrandaki yinelenen Belgesel kartı kaldırıldı.
- Commits: `dbc7f83`, `dd06f71`, `8c382f7`, `a0ae127`.
- Cihaz doğrulaması bekliyor.


## 2027-01-01 — Logo kök neden ve audit aracı
- M3U 100/100 tvg-logo alanı taşısa da, `addUmayPublicChannels()` / `setYouTubeOnlyPrimary()` ile eklenen runtime kanalların bir kısmı `logo=""` ile oluşturuluyordu. Bu, logo alanı tam olmasına rağmen uygulamada fallback harflerinin görünmesinin ikinci nedeni.
- `channelLogoForName()` ile Ulusal/Haber dinamik kanallarına 15 logo URL eşleştirmesi eklendi. DMAX/TLC henüz map'te değil; tamamlanacak.
- Commit `99155692f3d9bbdffc1556f896a50800e939d666`.
- `.github/scripts/audit-logos.mjs` oluşturuldu: runtime M3U + Java dinamik kanal tanımlarını birleştirir, logo eksiklerini bulur, URL'leri GET/Range ile sınar, MIME ve dosya imzası kontrol eder, JSON/CSV/Markdown rapor yazar. Commit `c27acc7f06269cf2c6f0971d2ef5db097f4a494f`.
- Script henüz workflow'a bağlanmadı/çalıştırılmadı. Önce mevcut Actions run'ları tamamlanmalı.


## 2027-01-01 — Splash ekranı ve logo denetimi
- `SplashView` yeniden ölçeklendi: simge ve wordmark artık ayrı dikey bölgelerde; ölçüler kısa ekran kenarına göre ayarlanıyor, slogan ve alt çizgi de buna göre konumlanıyor.
- `.github/workflows/stream-audit.yml` içine `audit-logos.mjs` çağrısı ve logo raporu artifact yüklemesi eklendi.
- Gerçek cihaz görsel testi ve audit sonuçları bekleniyor.


## 2027-01-01 — DMAX / TLC logo eşleştirmeleri
- `channelLogoForName()` içine DMAX ve TLC Türkiye logo URL'leri eklendi; YouTube-only kanalların kanal listesi/OSD logo alanı artık boş kalmamalı.
- Gerçek URL audit ve görsel kimlik kontrolü bekliyor.


## 2027-01-01 — YouTube overlay and release candidate
- Added hideYouTubeAppChrome() and reapply it after YouTube page load/layout changes, so app-native EKRAN/channel/quality/category controls cannot remain over the embedded video. The temporary fullscreen exit control remains available only during its short timeout.
- YouTube fullscreen requests sensor landscape; video keeps aspect ratio to avoid distortion/cropping.
- Bumped app to 1.8.39 / code 63 for the final release candidate.


## 2027-01-01 — Ek dinamik logolar
- tv-logo/tv-logos Türkiye kataloğunda karşılığı bulunan 15 dinamik kanal daha logo eşleştirmesi aldı. ERTV, Deniz Postası, Hunat, Kay, Sun RTV, Ton TV, TV41 ve TRT Diyanet Çocuk gibi katalogda net eşleşmesi bulunmayanlar yanlış logo atanmaması için fallback'te bırakıldı.


## 2027-01-01 — Logo kaynaklarının genişletilmesi
- TRT Diyanet Çocuk için Wikimedia Commons; Hunat TV için açık M3U katalog varlığı; Kay TV ve Sun RTV için yayın kataloglarında listelenen logo dosyaları eklendi.
- TJK TV/TJK TV 2 switch etiketleri ayrı satırlara bölündü; audit parser artık ikisini de okuyabilir.
- Deniz Postası TV, ERTV, Ton TV ve TV41 için doğrulanmış dosya URL'si bulunmadığından rastgele logo atanmıyor.

## 2027-01-01 — Fullscreen category drawer regression correction
- User feedback: the category strip permanently appearing across the top during fullscreen was less suitable than the previous hidden-tab/drawer behavior. Preserve the hidden drawer and adapt it to tablet touch and Android TV Box remote navigation.
- Source commit `d3eb551336b3f57231ae02e28cd16d78455d30bf`: entering fullscreen now collapses the category accordion; categoryHorizontalScroll stays inside the channel drawer rather than being reparented over videoFrame; categoryAccordionHeader remains available in the drawer. Opening the hidden drawer no longer forces the category strip visible; TV/remote focus starts at the category header so DPAD_DOWN opens it, then LEFT/RIGHT moves across categories and DOWN enters channel rows.
- This is a source-code correction only. No build or physical-device verification yet. Check touch access to the category header, TV D-pad focus/Back, landscape/tablet and overscan before marking complete.
- The APK workflow run `53080440323` was triggered for parent source `99a14fa774c99d8db560655555e01b34529bb71e`, so its artifact will NOT contain this correction. Do not present that artifact as containing commit `d3eb551`.

## 2027-01-01 — Build failure diagnosed and compile fix committed
- Actions run `53080440323` (#339) failed during `:app:compileDebugJavaWithJavac`; no APK/source artifacts were uploaded. Exact compiler error: `MainActivity.java:3904` passed float `2.2f` to integer-only `dp(int)` in `PowerIconView.setStrokeWidth`.
- Fixed by using display density multiplication (`getResources().getDisplayMetrics().density * 2.2f`) in source commit `0f41764333e1e40d170f01a56efa4857822f3156`.
- This correction has not yet been built. Do not mark the power icon as compile-verified. Run one consolidated APK build after checking active workflows/quota; this build must include current branch HEAD and the fullscreen hidden-category-drawer correction.

## 2027-01-01 — CNN Türk / Sözcü TV YouTube playback fallback
- User reported DMAX and TLC play, while Sözcü TV and CNN Türk show YouTube's `Bu video kullanılamıyor` screen (uploaded screenshot). This is a playback-source/embedding issue, not the scaling issue.
- Source inspection confirms the configured official channel IDs are correct: CNN Türk `UCV6zcRug6Hqp1UX_FdyUeBg`; Sözcü `UCOulx_rep5O4i9y6AyDqVvw`. DMAX/TLC use the same `/embed/live_stream?channel=` approach and reportedly work.
- Web verification: both YouTube channel IDs resolve to the verified official channels. Sözcü's official live page `https://www.szctv.com.tr/canli-yayin-izle` exposes a YouTube player; its player link resolved to an embed URL. CNN Türk's live stream reference is `https://video.cnnturk.com/canli-yayin`.
- Source commit `e72ceeaaa199caad5fbd461ae636188d17a246eb`: route Sözcü TV and CNN Türk to their official live pages inside the existing in-app WebView instead of forcing the generic YouTube `live_stream?channel=` endpoint. Other YouTube channels (including DMAX/TLC) keep their existing route. This is a source-level fallback, not yet built or device-tested; verify that the official pages load and preserve app fullscreen/overlay handling on phone, tablet and TV Box.
- Keep YouTube scaling/fullscreen as a separate open task. Do not claim this fixes the screenshot until the new APK is installed and tested.

## 2027-01-01 — TVNET / Akit TV layout and rotation feedback
- User supplied two screenshots: TVNET live page appears as a full publisher page in portrait, with the actual 16:9 video occupying only a central band and large black areas above/below; app fullscreen sizing is not filling the screen. A second screenshot (likely Akit TV) shows a 16:9 programme player centered in a large black publisher page, with publisher-native playback controls and app overlay controls. User reports TVNET opens but fullscreen scaling is poor; app orientation/rotation buttons do not work. Akit TV is a probable additional affected channel, not yet confirmed by user.
- Diagnosis: publisher-page fallback is rendering the broadcaster's whole web page, so the publisher's own responsive CSS/player determines video size and page margins. This is distinct from native ExoPlayer aspect-ratio scaling. Do not stretch/crop blindly; investigate official direct embed/player URLs and use only publisher-authorized playback.
- Source commit `929c8f68c9369934c7ac8c66618017246d3ff240`: keep the app's native portrait/landscape toggle visible during embedded YouTube/publisher playback on phone/tablet; it is no longer hidden with the other app chrome. TV layout still hides orientation toggle because TV screens are landscape. This should allow Activity orientation change to trigger WebView re-layout; not yet built or physically verified.
- WebView fullscreen lifecycle must keep `onShowCustomView` / `onHideCustomView` paired and attach/remove the supplied view; Android/Chromium docs confirm this is the host app's responsibility. References: Android WebChromeClient API and Chromium WebView full-screen guide.
- Remaining: test TVNET and probable Akit TV on portrait/landscape, test native rotation button and WebView reflow; find whether official player exposes a direct embed URL. Avoid treating the screenshots as proof that Akit TV is confirmed or that a fix is complete.

## 2027-01-01 — User retest: TVNET and likely Akit TV
- User retested the two channels shown in the latest screenshots: tapping the player causes the device/player to rotate to landscape and both channels otherwise work. Therefore do NOT classify these channels as playback failures or broken sources.
- Remaining issue is minor fullscreen/video scaling or aspect-fit behavior after rotation. Keep the focus on sizing/layout in landscape, not replacing the stream source or changing channel routing unless later evidence requires it.
- Rotation control is now reported as working on tap for these two channels; earlier observation that rotation buttons did not work should be treated as superseded for this retest. Still verify app orientation buttons and WebView layout across phone/tablet/TV Box separately.

## 2027-01-01 — Scope narrowed to CNN Türk and Sözcü TV
- User confirmed remaining playback failures are only CNN Türk and Sözcü TV. TVNET and likely Akit TV work and rotate to landscape; their only remaining issue is minor scaling. TLC and DMAX also work; retain their existing playback route.
- Current `MainActivity.java` already routes Sözcü TV to `https://www.szctv.com.tr/canli-yayin-izle` and CNN Türk to `https://video.cnnturk.com/canli-yayin` (source commit `e72ceea`). Sözcü's official page is confirmed to contain a YouTube player; its current page exposes an embed link. Do not replace this with a guessed static video ID because live video IDs can change. CNN direct page was not accessible to the web inspection tool; keep the official URL as an unverified route until on-device testing.
- Immediate work scope: diagnose/fix only CNN Türk and Sözcü TV playback; do not disturb working DMAX, TLC, TVNET, Akit TV. After they play, return to the separate minor landscape scaling work.
- No new APK has yet been built from current HEAD. Physical-device confirmation remains outstanding.

## 2027-01-01 — CNN Türk / Sözcü TV routing bug fixed
- Critical source inspection finding: `playYouTubeInApp()` selected the official CNN/Sözcü fallback using `normalize(channelName)`, while the rest of MainActivity consistently uses `normalizeChannelName(...)`. That inconsistent call meant the special-case routing was not reliably using the project's canonical Turkish-name normalization; it is now corrected to `normalizeChannelName(channelName)` in source commit `2f11a68046073a9d96060e7fe5b3ca55c6724de2`.
- This makes the intended route selection deterministic: Sözcü TV -> `https://www.szctv.com.tr/canli-yayin-izle`; CNN Türk -> `https://video.cnnturk.com/canli-yayin`. Other YouTube channels remain on their existing embed route.
- Current live official Sözcü page confirms a YouTube video player and its current embed link resolves to a specific live-video embed; do not hardcode that ephemeral video ID. Official channel page confirms the correct verified Sözcü account. CNN official live URL is referenced as `video.cnnturk.com/canli-yayin`, but web inspection cannot access it, so it remains device-validation required.
- This is a source-level fix only; no APK built or device-tested yet. Next: run one APK build from latest branch HEAD, inspect compiler/build results, then user retests only CNN Türk and Sözcü TV. Preserve working TLC/DMAX/TVNET/Akit TV paths.

## 2027-01-01 — CNN Türk and Sözcü TV returned to the same YouTube embed path as TLC/DMAX
- User clarified the prior fix was wrong: CNN Türk and Sözcü TV opened their own publisher websites in the in-app browser instead of playing like TLC/DMAX or TVNET/Akit TV. User wants both to use the same in-app YouTube live player; no publisher-site navigation.
- Removed the special-case routes to `szctv.com.tr` and `video.cnnturk.com` from `playYouTubeInApp()` in source commit `0decb75483e0c88f560c12c4cf12611f6f9a3738`.
- Confirmed `youtubeChannelId()` already maps CNN Türk to `UCV6zcRug6Hqp1UX_FdyUeBg` and Sözcü TV to `UCOulx_rep5O4i9y6AyDqVvw`, and uses the same `https://www.youtube.com/embed/live_stream?channel=...&autoplay=1&playsinline=1&controls=1...` pattern used by TLC and DMAX. Thus both now take the common YouTube IFrame route, with no publisher site URL.
- Web evidence confirms both IDs correspond to the verified official YouTube channels and both channels currently show live content. CNN channel description explicitly identifies its 24/7 live stream. Sözcü official live page embeds a YouTube player, while its official channel lists current live content. Sources: CNN verified channel ref `turn298103youtube24`; Sözcü verified channel ref `turn298103youtube25`; Sözcü official live page `turn298103search0`; CNN channel evidence `turn298103search3`.
- Source-only change. Await APK build and then on-device user test. YouTube live_stream embed may still be refused by channel/player restrictions; do not claim playback fixed until confirmed. Preserve TLC/DMAX/TVNET/Akit routes.


## 2027-01-01 — CNN Türk / Sözcü TV route fix and v1.8.40 build
- Inspected MainActivity.java: both channels were forced to YouTube and playYouTubeInApp() was converting their channel IDs into generic embed/live_stream?channel= URLs.
- Fixed with commit 8cc94b277914392134259d11e99c8717bafa5d57: for CNN Türk and Sözcü TV, pass official /live route through unchanged; convert concrete /watch?v= and /live/VIDEO_ID redirects to exact embed video; allow official channel /live landing paths.
- Static route assertions passed. Android compile and package/version checks passed in run 53084006872 for source code (version 1.8.39/code63).
- Bumped build to version 1.8.40/code64. Intended final build run 53084360661 (#348) from commit 922551ce3b8f45db32b8927944be61f62b385fc1.
- Real device playback still requires user confirmation; do not equate APK build success with CNN/Sözcü stream success.


### v1.8.40 APK built and verified
- GitHub Actions run #348 / ID 53084360661 succeeded.
- Package verification passed: com.canlitv.independent / 1.8.40 / code64.
- APK artifact ID 18379393245; size 4,928,947 bytes; SHA-256 ec7b4e6b9f9bb02849b134390d3e069527553459955087645673fa3f41244e75.
- Static route checks passed; logo audit passed. Stream health audit was still in progress.
- Device playback is not yet verified. Await user confirmation for CNN Türk and Sözcü TV picture + sound.


## 2027-01-01 — YouTube channel menu accessibility
- Implemented persistent left channel handle during YouTube playback; channel drawer auto-hides after 8 seconds of inactivity.
- Touch/scroll and D-pad focus reset the timeout; selecting a channel closes the drawer and switches channels.
- Commits: e252ffcae204f105e124a394bb481e6c66bf7969 and 939560bf8cef45d548ea7d40ef10cd820d5ac256.
- Version bumped to 1.8.41/code65; build pending verification.

## 2027-01-01 — Six-channel player parity
- Extended official `/live` routing from CNN Türk/Sözcü TV/TLC/DMAX to include Akit TV and TVNET. All six now share the same WebView fullscreen and channel drawer behavior.
- Target build: 1.8.42 / code 66; CI and device verification pending.

- Shared FIT / CROP / STRETCH setting is now exposed for YouTube WebView playback too; the selected mode is applied to the publisher's HTML video element and persisted with the existing screen-mode preference. The same control is available to all six target channels.


## 2027-01-01 — TLC / DMAX fullscreen kenar boşluğu netleştirildi
- User clarification: TLC ve DMAX'ta Sığdır/Kırp eşlemesi ters değil; tam ekran açıldığında yalnızca sol kenarda bir miktar boşluk kalıyor. Bunun dışında oynatma davranışı sorunsuz.
- Bu nedenle TLC/DMAX için ekran modu eşlemesi tersine çevrilmeyecek. Diğer dört kanalın ölçekleme davranışına dokunulmayacak.
- Düzeltme hedefi: TLC ve DMAX WebView video/player alanını yatayda doğru hizalayıp sol kenardaki boşluğu gidermek; DMAX ayrıca hem yatay hem dikey eksende tam merkezlenmeli. Çalışan yayın URL'leri ve oynatma akışı korunmalı.
- Henüz kaynak koduna hizalama düzeltmesi uygulanmadı; WebView video öğesi ve kapsayıcı ölçüleri doğrulanmadan rastgele piksel kaydırması veya genel CSS transform eklenmeyecek. Sonraki adım: yalnızca TLC/DMAX için kanal bazlı hizalama uygulamasını güvenli biçimde tasarlayıp build ile doğrulamak; fiziksel cihaz testi kullanıcıda.


## 2027-01-01 — Telefon / tablet / Android TV Box uyumluluğu zorunlu kapsam
- User explicitly requires UMUT TV to be developed and verified for Android phones, tablets, and Android TV Box devices; this is a product requirement, not an optional later polish.
- Responsive layout must adapt to available window size, aspect ratio, orientation, density and TV safe areas rather than fixed phone-sized pixel assumptions. Tablet landscape should balance video and channel drawer/layout.
- Android TV Box must support D-pad navigation, visible focus distinct from selected-channel state, OK/Back behavior, remote-friendly control sizing/spacing, and no touch-only interactions. Channel drawer, fullscreen, screen mode and exit actions must remain reachable by remote.
- TLC/DMAX fullscreen alignment must be channel-specific where needed but responsive across all three device classes; do not use a fixed horizontal offset that only fits one phone resolution.
- Add build/source checks plus a device test matrix for phone, tablet and Android TV Box. Do not mark device compatibility complete based only on a successful APK build; physical/emulator tests on each form factor remain required.


## 2027-01-01 — Android TV Box görüntü modu kumanda erişimi
- Fix commit 4c14bf5321dcd586f0a4d1bd5e4ce6ce41e737c6: TV Box'ta YouTube oynatımında ekran modu kontrolü otomatik kontrol gizleme zamanlayıcısından sonra da görünür ve odaklanabilir kalır; tam ekran yerleşimi ve sayfa yüklenmesi sırasında TV modunda gizlenmez.
- Telefon davranışı korunur: YouTube oynatımında uygulama kontrolleri gerektiğinde gizlenir; TV Box için kalıcı erişim istisnası uygulanır.
- Bu kaynak değişikliği henüz derleme ve cihaz testiyle doğrulanmadı. Yeni ücretsiz Actions APK derlemesi bekleniyor. Gerçek TV kumandasıyla odak geçişi/OK/geri ve tablet/telefon yerleşimi ayrıca denenmeli.


## 2027-01-01 — YouTube özel tam ekranında kanal menüsü katman düzeltmesi

### Kullanıcı testi / gözlem
- Kullanıcı, altı YouTube kanalından TLC ve DMAX'ta reklam sonrası canlı yayında sol menü tutamacının aktif kaldığını; CNN Türk, Sözcü TV, Akit TV ve TVNET'te YouTube sayfasına geçince sol menünün gizlendiğini bildirdi.
- İstenen davranış: altı kanalın tamamında canlı yayın açıldıktan sonra sol kanal menüsü erişilebilir kalmalı; menüden diğer kanallara geçiş yapılabilmeli.

### Kod incelemesi ve değişiklik
- MainActivity.java içindeki YouTube WebChromeClient.onShowCustomView() özel tam ekran video görünümünü Android decor üzerine ekliyordu. Yerel channelEdgeToggle ve overlayPanel ise videoFrame içinde kalıyordu; özel tam ekran katmanı bunların üstünü örtebiliyordu.
- Özel tam ekran açıldığında kanal tutamacı ve çekmece decor üzerine taşınacak; çıkışta özgün ebeveynlerine ve layout parametrelerine döndürülecek şekilde düzeltme eklendi.
- YouTube yayın URL'leri ve FIT/CROP/STRETCH ölçeklendirme davranışı değiştirilmedi.
- Sürüm 1.8.43, versionCode 67 yapıldı.

### Build / test
- APK build ve artifact doğrulaması bekleniyor.
- Gerçek telefon, tablet ve Android TV Box testi yapılmadı. Altı kanal için reklam öncesi, reklam sonrası ve canlı yayın aşamalarında menü davranışı doğrulanmalı.
- TLC/DMAX sol kenar boşluğu ve DMAX merkez hizalama işi açık kalıyor.


## 2027-01-01 — Kanal seçimi ripple efekti ve kategori ikonları
- Kullanıcı, kanal listesinde yukarı/aşağı gezinirken kanala basıldığında şeffaf/koyu bir basılma izi ve profesyonel tuş hissi istedi.
- Kanal satırları RippleDrawable dokunma efektiyle güncellendi; Android TV kumandası odak durumu farklı ve daha belirgin çerçeve/yükselme efektiyle korundu.
- Ana menü kategori ikonları metin/emoji karakterlerinden Canvas çizimlerine geçirildi. Ulusal: Türk bayrağı; Spor: futbol topu; Sinema: klaket. Diğer kategoriler için de uygun ikon çizimleri eklendi.
- Sürüm 1.8.44 / versionCode 68.
- Build ve gerçek cihaz testleri bekleniyor.

## 2027-01-01 — YouTube tam ekran kategori menüsü son rötuşu (v1.8.45 / code69)

- YouTube tabanlı altı kanalda (CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET) tam ekran sol kanal çekmecesi açıkken kategori başlığı artık gizlenmeyecek.
- `hideYouTubeAppChrome()` önce `categoryAccordionHeader` ve `categoryHorizontalScroll` öğelerini koşulsuz `GONE` yapıyordu. Bu yüzden panel açılıyor olsa bile Haber/Belgesel/Spor gibi kategori seçimi kullanılamıyordu.
- Düzeltme: çekmece açıkken kategori başlığı görünür; kategori akordiyonu açılmışsa yatay kategori şeridi görünür. Çekmece kapalıyken ikisi de gizli kalır. Kategori seçimi mevcut `applyOverlayCategory()` ve `renderChannels()` akışını kullanır; YouTube yayın URL'leri, WebView oynatımı ve Media3/HLS tarafı değiştirilmedi.
- Sürüm hedefi 1.8.45 / versionCode 69. APK workflow doğrulaması ve artifact adları buna eşitlendi.
- Kaynak commit: `e470040cb92e3c63ee15ebe94a1593b5d78b1b95`; build config: `42dca82ecd153ced3dd2796718f3b0c3b0db26a2`; workflow: `381fe6c08520ad4d4e4cfbf8bd879677160ac9d5`.
- Henüz build ve gerçek cihaz testi sonucu doğrulanmadı. Telefon, tablet ve Android TV Box'ta her altı kanalda reklam öncesi/sonrası ve canlı tam ekranda panel açma, kategori açma, Haber↔Belgesel geçişi, kanal seçimi, geri tuşu ve tam ekranın korunması test edilmeli.



## 2027-01-01 — TV Box kumandası kanal açma sorunu
- Kullanıcı, TV Box'ta kanal listesinin göründüğünü ancak kumandadan OK ile kanalın açılmadığını bildirdi.
- MainActivity.java içinde odaktaki kanal satırına DPAD_CENTER / ENTER / NUMPAD_ENTER / BUTTON_A için açık performClick() yönlendirmesi eklendi.
- Kaynak commit: 0c7b9ba76050d152179a7b2671a51c430225d0e8.
- Hedef sürüm 1.8.47 / code71; GitHub Actions derlemeleri başlatıldı. APK henüz teslim edilmedi; başarılı build ve artifact doğrulaması bekleniyor.
- Cihaz testi: kanal satırında odak görünürken OK ile kanal açılması, kategori/favori kontrollerinin kendi işlevlerini koruması, telefon/tablet davranışının bozulmaması.


## 2027-01-01 — TV Box kategori/kanal seçimi sorunu
- Kullanıcı bildirimi: kategoriye girince kanal sayısı başlangıçta 0, bir süre sonra kanallar geliyor; OK ile kanal seçimi çalışmıyor ve EPG 'Kanal seçin' diyor.
- Kaynak commit 998598f3c550955a7770fa55ba60fbf291fbcb14: playlist yüklenirken loading metni; remoteNavigationActive ile ilk kanal satırına odak; hata durumunda ekran yenileme.
- Önceki kumanda OK yönlendirmesi commit 0c7b9ba76050d152179a7b2671a51c430225d0e8: DPAD_CENTER / ENTER / NUMPAD_ENTER / BUTTON_A -> odaktaki kanal satırında performClick.
- Sürüm hedefi 1.8.47 / code71. Actions sonucu/artifact henüz doğrulanmadı; TV Box'ta gerçek kumanda testi bekleniyor.



## 2027-01-01 — v1.8.53 / code77 devam kontrolü
- Aktif branch HEAD canlı olarak `24d4805e78c7b4556f79c1d367f050f54d25ae6c` doğrulandı.
- Kaynak sürümü 1.8.53 / versionCode 77; package `com.canlitv.independent`.
- DPAD yukarı/aşağı kanal geçişi, sürüm yükseltmesi ve workflow eşitlemesi commitleri doğrulandı.
- APK workflow run #402 (ID `53104990834`) attempt 4 completed/failure. Job steps ve logs_url yok; artifact oluşmadı. Build'in Gradle aşamasına ulaştığına dair kanıt yok.
- Yeni build/retry tetiklenmedi; runner engeli çözülmeden tekrarlı deneme yapılmaması ve ücretli/public değişiklik yapılmaması korundu.
- 1.8.53 APK teslimatı ve gerçek cihaz testleri hâlâ açık.


## 2027-01-02 — Umut TV 1.8.81 / code105 EPG + remote zap build

- Source HEAD: `ef2d64dbe27c1c16fec6fc49719ff6f66b2b7e8f`.
- MainActivity changes: Channel model now retains M3U `tvg-id`; channel snapshot cache preserves it; zap strip displays channel name, live status, current programme/time and next programme when available. EPG-unavailable state remains clean and retains **ŞİMDİ YAYINDA**.
- EpgGuide changes: match XMLTV by tvg-id first, fall back to normalized channel name if the ID has no usable schedule.
- Remote UX: CH+/CH− hides side mini menus and upper player controls, leaving the bottom channel/EPG strip. D-pad left/right reveal the corresponding navigation/control area.
- Gradle/workflow set to versionName 1.8.81 and versionCode 105. Workflow artifact names and source archive check synchronized.
- GitHub Actions run 53280880508 succeeded. Build, package/version verify, source archive, APK upload and source ZIP upload all passed.
- APK artifact ID 18459426181; APK size 4,950,226 bytes; local file `UMUT-TV-1.8.81-code105.apk`; SHA-256 `35d337ac6b459785f077ab4e6b1b6a478086738dd6136a99c6134a678d517167`.
- Source artifact ID 18459157051; source ZIP size 19,787,128 bytes.
- No real phone/tablet/TV Box test performed. User will perform physical testing.
- Approved exact splash image binary could not be located in this session or repository. Existing Canvas SplashView is unchanged; exact image integration remains open and must not be marked complete.
