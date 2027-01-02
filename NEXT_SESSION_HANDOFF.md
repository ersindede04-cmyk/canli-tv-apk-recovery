# 2027-01-02 SON DURUM — UMUT TV 1.8.84 / code108

- Marka adı kesin olarak **UMUT TV**; Ümit TV veya başka varyant kullanılmayacak.
- Aktif dal: `feature/tivimate-interface-redesign`.
- Sürüm: `1.8.84`, versionCode `108`, paket `com.canlitv.independent`.
- Son kaynak değişikliği: `MainActivity.java` içinde mobil video görünümü gerçek ölçülen PlayerView boyutları değiştikçe yeniden hesaplanıyor. Telefon yatay ekranda otomatik mod ZOOM ile en-boy oranını koruyarak görüntüyü kullanılabilir genişliğe yaymalı; üst/yan letterbox boşluklarını azaltır. Tablet ve TV Box 600dp eşik/TV tespiti nedeniyle kapsam dışında kalır.
- TV Box OK/DPAD_CENTER/ENTER/BUTTON_A davranışı önceki kaynakta zaten mevcut: tam ekran temiz görünümde OK menüyü gösterir, 4.5 saniye sonra gizler ve zap-only alt EPG şeridine döner. Kullanıcı bu davranışı henüz gerçek cihazda test ettiğini bildirmedi.
- Onaylı görsel `/mnt/data/umut-tv-splash-approved.png` (1152×1536) çalışma ortamında var. Ancak repo'da henüz yok; Android'de hâlâ Canvas `SplashView` çiziliyor. GitHub MCP dosya yazma aracı yalnızca metin kabul ediyor; `create_blob` base64 kabul ediyor ancak çalışma ortamındaki dosya içeriğini fonksiyon çalışma alanına aktaramıyor. Bu nedenle PNG henüz repo'ya eklenemedi ve bu sürümde splash entegrasyonu tamamlandı denemez. Sahte/benzer bir görselle değiştirme.
- APK workflow run: `53286972721`; derleme, package/version doğrulaması ve artifact yüklemesi takip edilmeli.
- Kaynak/Gradle/workflow değişiklikleri commit edildi. Gerçek cihaz testi yapılmadı.
- Son kullanıcı talebi: yalnızca onaylı 3D uzay temalı UMUT TV başlangıç görselinin birebir entegrasyonu ve mobil ekranda yayın görüntüsünün üst/yan boşluk bırakmadan doğru ölçeklenmesi. Başka iş ekleme.

---

# 2027-01-02 SON KULLANICI GERİ BİLDİRİMİ — 1.8.83 / code107

- Kullanıcı mobil oynatıcı ekran görüntüsünde 1536×710 yatay ekranda yayın görüntüsünün 16:9 kutu içinde kaldığını, üstte ve yanlarda gereksiz boşluk oluştuğunu belirtti.
- Teşhis: telefon yatay ekranında `RESIZE_MODE_FIT` ekranın geniş en-boy oranına göre letterbox bırakıyor. `screenMode=0` otomatik modunda yalnızca kompakt telefon yatay kullanımına `RESIZE_MODE_ZOOM` uygulanacak; en-boy oranı korunur, yan boşluklar kalkar, görüntünün üst/altından bir miktar kırpma olabilir. Tablet ve TV Box modları etkilenmez. Ekran modu etiketi bu durumda `TAM EKRAN`.
- TV Box: temiz zap görünümündeyken OK/DPAD_CENTER/ENTER/NUMPAD_ENTER/BUTTON_A tuşu oynatıcı kontrollerini gösterir. Mevcut `showPlayerOverlays()` 4.5 saniye sonra kontrolleri kapatıp zap-only görünüme döndürür. Kanal çekmecesi veya kanal satırı odaklıysa OK'nin normal seçim davranışı korunur.
- Kaynak commit: `2fe4c32030f4bb497f9fb51fbb4bbaf170ac3992` (OK + mobil yatay ölçekleme).
- Sürüm: `1.8.83` / versionCode `107`.
- APK workflow commit: `8d806ce4ec09e0fbf19cc7d4900ae6d18c50f7c4`; run `53286596303` kuyruğa alındı.
- Açılış görseli: onaylı 3D uzay temalı UMUT TV görseli henüz Android drawable'a eklenmedi. Canvas SplashView hâlâ mevcut; bu iş tamamlandı diye işaretlenmemeli. Kullanıcının görseli tekrar gönderdiği sohbet mesajında görünen görsel, önceki orijinal splash dosyasının kendisi değil, EPG/video oynatma ekranı görüntüsüdür.
- Cihaz testi yapılmadı. X96 Max Android 9'da OK göster/gizle, CH+/CH− alt şerit, D-pad sol/sağ alanlar ve mobil yatay ekranda kırpma/boşluk kontrolü bekliyor.

---

# GÜNCEL DEVAM NOKTASI — 2027-01-02 EPG / TV Box arayüzü / açılış görseli

Önce `EPG_TV_OVERLAY_SPLASH_HANDOFF_2027-01-02.md` dosyasını oku. Bu bölüm önceki tarihli sürüm notlarının önüne geçer.

- Aktif dal: `feature/tivimate-interface-redesign`.
- En son kaynak değişikliği: A Para için doğrulanmış FreeEPG kimliği `APara.tr`; commit `aaf071bcd83c5132ae8e06c9b505c8873b5b03b4`.
- EPG eşleştirmesi `@SD/@HD/@FHD` kimlik eklerini normalize ediyor; kimliği olmayan kanallarda XMLTV display-name eşleştirmesi var. EPG eşleşme sayısı cihaz loguna yazılıyor.
- TV Box kanal geçişinde alt EPG şeridi dışındaki köşe kontrolleri gizleniyor; oynatma sonrası yeniden görünme ve D-pad odak çakışması için düzeltmeler eklendi.
- APK build run `53283102040` kontrol edilmeli; başarılı build ve artifact doğrulaması olmadan APK hazır denmeyecek.
- Onaylı UMUT TV uzay temalı 3D açılış görselinin ikili dosyası bu oturumda erişilebilir Library/konuşma dosyalarında bulunamadı. `Neon Mavi Canlı TV Yayını.png` farklı dikey CANLI TV afişidir, yerine kullanılmayacak. Orijinal onaylı görsel dosyası yeniden erişilebilir olduğunda SplashView Canvas çizimi kaldırılıp bitmap birebir kullanılacak.
- Sürüm yapılandırması şimdilik 1.8.81 / code105; açılış görseli entegrasyonu ve son build doğrulaması tamamlanmadan yeni sürüm numarası verilmesin.

---

# NEXT_SESSION_HANDOFF.md — Yeni ChatGPT oturumu için devir

## 2027-01-01 — YouTube'dan normal kanala dönüşte kategori kontrollerini geri yükleme (v1.8.46 / code70)

- İkinci hata: YouTube oynatımı durdurulup normal HLS/Media3 kanala geçildiğinde YouTube için gizlenen kategori başlığı/şeridi geri görünmüyordu.
- `stopYouTubeWebView()` içinde `youtubePlaybackActive=false` sonrasında kategori başlığı görünür yapılıyor ve `updateCategoryAccordionVisibility()` çağrılıyor. Bu geri yükleme WebView null olsa bile çalışır.
- Önceki YouTube tam ekran kategori menüsü düzeltmesiyle birlikte sürüm 1.8.46 / versionCode 70 olarak derlenecek. Altı YouTube yayın URL'si ve normal HLS yayın mantığı değiştirilmedi.
- Java düzeltme commit'i: `0691778a1643dde5b18a5157c21595a3e82df9a3`; Gradle: `5992e7bc07ef9c1d3debf2ce2eacaa8f41263bf4`; workflow: `5062303a3508be1f8dd767e05338c12cba1b338c`.
- Build ve gerçek cihaz testi bekliyor. Test: YouTube tam ekranda kategoriyi aç, Haber/Belgesel'den kategori değiştir, normal HLS kanala geç, kategori başlığının geri geldiğini doğrula; aynı akışı YouTube'dan başka bir YouTube kanalına ve normal kanaldan YouTube'a da dene.


## 2027-01-01 — YouTube tam ekran kategori menüsü son rötuşu (v1.8.45 / code69)

- YouTube tabanlı altı kanalda (CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET) tam ekran sol kanal çekmecesi açıkken kategori başlığı artık gizlenmeyecek.
- `hideYouTubeAppChrome()` önce `categoryAccordionHeader` ve `categoryHorizontalScroll` öğelerini koşulsuz `GONE` yapıyordu. Bu yüzden panel açılıyor olsa bile Haber/Belgesel/Spor gibi kategori seçimi kullanılamıyordu.
- Düzeltme: çekmece açıkken kategori başlığı görünür; kategori akordiyonu açılmışsa yatay kategori şeridi görünür. Çekmece kapalıyken ikisi de gizli kalır. Kategori seçimi mevcut `applyOverlayCategory()` ve `renderChannels()` akışını kullanır; YouTube yayın URL'leri, WebView oynatımı ve Media3/HLS tarafı değiştirilmedi.
- Sürüm hedefi 1.8.45 / versionCode 69. APK workflow doğrulaması ve artifact adları buna eşitlendi.
- Kaynak commit: `e470040cb92e3c63ee15ebe94a1593b5d78b1b95`; build config: `42dca82ecd153ced3dd2796718f3b0c3b0db26a2`; workflow: `381fe6c08520ad4d4e4cfbf8bd879677160ac9d5`.
- Henüz build ve gerçek cihaz testi sonucu doğrulanmadı. Telefon, tablet ve Android TV Box'ta her altı kanalda reklam öncesi/sonrası ve canlı tam ekranda panel açma, kategori açma, Haber↔Belgesel geçişi, kanal seçimi, geri tuşu ve tam ekranın korunması test edilmeli.


Son güncelleme: 2026-12-31
Depo: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery
Aktif dal: `feature/tivimate-interface-redesign`

## 2027-01-01 — En güncel devam noktası
- Aktif dal: feature/tivimate-interface-redesign.
- Yeni kaynak sürümü: 1.8.43 / versionCode 67; package com.canlitv.independent.
- YouTube altı kanal grubunda diğer dört kanalda kaybolan sol kanal menüsü için MainActivity.java güncellendi. YouTube onShowCustomView() özel tam ekran katmanı açıldığında sol tutamaç ve kanal çekmecesi decor üzerine taşınıyor; özel tam ekrandan çıkışta özgün videoFrame ebeveynine geri alınıyor.
- Yayın URL'leri ve ölçeklendirme modları değiştirilmedi.
- En güncel APK build run ve artifact, GitHub Actions'tan doğrulanmalı; build başarılı olmadan APK teslim edilmiş sayılmaz.
- Gerçek cihaz testi gerekli: altı kanalın reklam öncesi/sonrası ve canlı yayında menü tutamacı; telefon/tablet/TV Box. TLC/DMAX hizalama işi açık.

## Yeni oturumda ilk talimat

**Kullanıcıya geçmişi tekrar anlattırma.** Önce şu dosyaları GitHub'dan oku:
1. `CHATGPT_CONTINUITY.md` — projenin bütün hafızası ve kararlar.
2. `NEXT_SESSION_HANDOFF.md` — bu başlangıç talimatı.
3. `SESSION_LOG.md` — kronolojik işlem günlüğü.
4. `DEVELOPMENT_BACKUP_INDEX.md` — yedek ve artifact dizini.
5. `PROJECT_STATUS_AND_BACKUP_2026-12-31.md` — güncel teknik durum ve derleme engeli.

Ardından aktif dalın güncel HEAD commit'ini, `MainActivity.java`, M3U ve Actions kayıtlarını yeniden kontrol et. Belgelerdeki SHA/versiyonlar oturum başında doğrulanmalı.

## EN GÜNCEL DURUM (31 Aralık 2026)

- Uygulama sürümü: **1.8.34 / versionCode 58**.
- Package: `com.canlitv.independent`.
- Android proje kökü: `independent-player/`.
- Aktif branch: `feature/tivimate-interface-redesign`.
- Son bilinen commit: `b8da27207f06238f8712d067b20f965b380312e8` (yeni oturumda güncel HEAD'i doğrula).
- Build workflow: `.github/workflows/independent-apk.yml`.
- Runner tanılama workflow'u: `.github/workflows/runner-diagnostic.yml`.
- Son incelenen APK workflow blob SHA: `107223de0e33c8c9bb8f933c32a3c8df66dbf970`.
- Son incelenen app/build.gradle blob SHA: `de3fbf61f63efe7b0f7f60e1f7b7c28186fc9498`.

### APK ve runner durumu
- 1.8.34 / code 58 için **başarılı APK yok**, artifact yok.
- Son APK build denemesi run ID `52890100522`, run #275: job başlamadan başarısız.
- Runner diagnostic run ID `52890234577`: 4 saniyede başarısız; job adımları başlamadı.
- GitHub Actions hata anotasyonu: `The job was not started because recent account payments ...`.
- Kullanıcının Billing ekranında: $26.24 tüketim, -$26.24 dahil kullanım indirimi, $0 billable usage; compute $12/$12 dahil kotası dolu; 0.1/0.5 GB storage; dahil limitlerin 1 gün içinde yenileneceği görünüyordu.
- Bu bilgiler borç bulunduğunu kanıtlamıyor. Dahil compute kotası dolmuş. Hata metni ayrıca hesap ödemeleriyle ilgili runner kısıtlaması bildiriyor. Kök neden kesinleşmiş değil.
- İlk sonraki adım: güncel Actions sonuçlarını kontrol et; kota yenilendiyse APK workflow'unu yeniden çalıştır. Aynı hata sürerse Billing > Payment information, Billing history, Actions budgets ve GitHub Support incele.
- Depoyu public yapma, ücretli plana geçme veya ödeme yapma; açık kullanıcı onayı olmadan hiçbirini yapma.
- YAML değiştirerek hesap/runner kısıtlamasını aşmaya çalışma.

## Proje kaynakları ve yapılandırma
- `independent-player/app/build.gradle`: package, versionCode 58, versionName 1.8.34, compile/target 35, min 23, AGP 8.7.3, Media3 1.5.1.
- Java 17, workflow Gradle 8.9 kullanıyor.
- `gradle-wrapper.properties` bulunamadı; sistem Gradle 8.9 kuruluyor.
- Ana Java: `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java`.
- M3U: `independent-player/app/src/main/assets/channels-tr.m3u`.

## Açık ürün konusu
YouTube canlı yayınlarının uygulama içinde siyah ekranda kalması hâlâ çözülmedi. YouTube desteği artık altı kanalı kapsıyor: TLC, DMAX, CNN Türk, Sözcü TV, Akit TV ve TVNET. Harici tarayıcı/YouTube uygulamasına yönlendirmeyi çözüm olarak sunma. Gerçek cihaz testi olmadan oynatma çalışıyor deme. TRT Belgesel ve TV100 gibi kullanıcının çalıştığını bildirdiği kaynakları koru; Tele1'i listelere geri ekleme.

## Teslimat kuralı
APK ancak workflow başarılı olduktan, artifact gerçekten oluşup indirilebilir olduktan ve içindeki package/version bilgisi doğrulandıktan sonra teslim edilir. Build başarısı ile gerçek cihaz testi ayrı raporlanır.

## Tarihsel kayıt
Eski handoff içindeki 1.8.28 / code 52, commit `98b9e30...` ve eski başarılı APK kaydı tarihsel durumdur; güncel sürüm veya son APK olarak kullanılmamalıdır. Ayrıntı için `CHATGPT_CONTINUITY.md` ve `SESSION_LOG.md` oku.


## Yeni özellik talebi — Kanal Yönetimi (31.12.2026)
Kullanıcı uygulamada şu özellikleri istedi:
- Kanal sırasını yukarı/aşağı taşıyarak değiştirme ve sırayı kalıcı saklama.
- Kullanılmayan kanalları silme; silinenlerin liste yenilemesinde geri gelmemesi.
- M3U/M3U8 URL'sinden kanal listesi içe aktarma.
- Tek yayın URL'si girerek yeni kanal ekleme.

Detaylı gereksinimler ve kabul testleri `CHANNEL_MANAGEMENT_SPEC.md` içinde. Yeni oturum bu dosyayı okumalı. Bu özellikler henüz kaynak koda uygulanmadı, derlenmedi veya cihazda test edilmedi. Uygulamaya başlamadan önce `MainActivity.java` içindeki `loadPlaylist()`, `normalizeAndGroupChannels()`, `Channel` modeli ve mevcut SharedPreferences yapısını incele. Kullanıcı sıralamasını otomatik kategori sıralamasından sonra uygula. Kullanıcı silme listesi varsayılan/uzak kaynaklar birleştirildikten sonra uygulanmalı. M3U import mevcut ana listeyi ezmemeli; kullanıcı kanal kataloğuna eklemeli. Mevcut çalışan yayınları ve alternatifleri koru.


## 2026-12-31 güncel devam noktası
- Branch: feature/tivimate-interface-redesign. Kaynak sürüm: 1.8.35 / code 59.
- Kanal yönetimi kodu eklendi: ana ekran girişi, aynı kategori içinde sıralama, kalıcı gizleme, JSON özel kanal kataloğu, M3U/M3U8 önizleme ve seçili içe aktarma, tek kanal ekleme.
- Önce build run 52922357009 durumunu kontrol et. Son görülen durum queued, artifact yok. Başarılıysa APK package/version ve SHA-256 doğrula; source ZIP artifact'ını da kontrol et.
- YouTube: TLC/DMAX bazen ses verip siyah görüntü gösteriyor. Mevcut WebView çözümü kök nedeni çözmedi. YouTube için ayrı, resmi/uyumlu player yaklaşımı araştırılmalı; Media3 HLS oynatımı değiştirilmemeli. Gerçek cihaz testi olmadan başarılı sayma.
- Kullanıcı korumaları: TRT Belgesel ve TV100 kaynaklarına dokunma; Tele1'i tüm listelerden hariç tut; TLC/DMAX/CNN Türk/Sözcü TV için eski çalışmayan linkleri temiz tut, diğer kanalları koru.
- Açık testler: Android build, tablet, TV Box D-pad, yatay/dikey, kalite tercihi kalıcılığı, EPG ve HLS/1080p oynatım.


## DEVAM NOKTASI — 31.12.2026 SON DOĞRULAMA (ÖNCEKİ ÇELİŞKİLİ KAYITLARIN YERİNE)

Bu bölüm, aşağıdaki eski sürüm/commit notlarıyla çelişirse esas alınmalıdır.

- Aktif dal: `feature/tivimate-interface-redesign`.
- Son doğrulanmış kaynak commit: `767db53627c2032170a18c4c92112476751be9fa` (31.12.2026, “build: verify v1.8.35 and upload source archive”).
- Kaynak sürümü: **1.8.35**, versionCode **59**, package **com.canlitv.independent**.
- Android proje kökü: `independent-player/`.
- Kanal yönetimi kodu MainActivity.java'ya eklendi: aynı kategori içinde sıralama, kalıcı gizleme/kaldırma, özel kanal ekleme, M3U/M3U8 önizleme ve seçili içe aktarma. Bu kod henüz Gradle ile başarılı derlenmiş veya gerçek cihazda doğrulanmış değildir.
- Build workflow: `.github/workflows/independent-apk.yml`. APK yanında tam kaynak ZIP artifact'i de üretmek üzere ayarlanmıştır.
- Son build run: [52922357009](https://github.com/ersindede04-cmyk/canli-tv-apk-recovery/actions/runs/52922357009), run #280, attempt 2, **completed/failure**. APK veya kaynak ZIP artifact'i oluşmadı. Job adımları başlamadan runner tahsisi aşamasında durduğu için Gradle derleme hatası olarak yorumlanmamalıdır.
- Önceki run #280 attempt 1 de başarısızdı. Aynı workflow'u kota/runner engeli devam ederken tekrar tekrar başlatma.
- GitHub Free hesapta önceki Billing ekranında dahil Actions compute kotası 12/12 USD kullanılmış, billable usage 0 USD görünmüştü. Bu, ücretli borç olduğunu tek başına göstermez. Kota yenileme tarihi takvim ayının 1'i varsayılmamalı; GitHub Billing döneminden kontrol edilmeli.
- Depo PRIVATE kalmalı. Public yapma, ücretli kullanım açma veya ödeme yapma.
- YouTube TLC/DMAX ses verip siyah görüntü gösterebiliyor; kök neden çözülmedi. WebView/codec/render teşhisi açık. HLS/Media3 akışlarını değiştirme.
- Sonraki oturumda önce bu belgeleri oku, branch HEAD ve Actions durumunu canlı doğrula. Kota/runner izin verdiğinde aynı 1.8.35 workflow'unu yeniden çalıştır; başarılıysa APK ve kaynak ZIP artifact'lerini indir, package/version ve SHA-256 doğrula. Build olmadan APK teslim edildi deme.
- Kullanıcıya geçmişi tekrar anlattırma. Kanal yönetimi kodunu ve tüm commitleri koruyarak buradan devam et.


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


### Yeni iş — tam ekran kategori şeridi
Son oturumda kullanıcının talebi doğrultusunda tam ekran kategori menüsü için kaynak değişikliği yapıldı. Commitler: `e092f53`, `27376b9`, `5a6caa6`. Sol kenar tutamacı sağa kaydırma/dokunma ile paneli açıyor; kategori şeridi otomatik genişliyor; TV Box DPAD_LEFT ile açıp DPAD_DOWN ile kanal listesine geçebiliyor; kategori odaktayken OK/Enter kategori seçimini çalıştırıyor.

**Önemli:** APK henüz derlenmedi ve bu davranış fiziksel TV Box/telefon üzerinde test edilmedi. Sonraki oturumda önce bu kodun güncel branch HEAD içinde bulunduğunu doğrula. Ardından Android build imkânı varsa compile et; Actions kota/runner engelini önceki kurala göre kontrol et. Fiziksel testte sol kenardan swipe, kategori chip odak sırası, OK/Enter, DPAD_DOWN, kategoriye ait kanalların görünmesi ve kanal değişiminde tam ekranın korunması ayrı ayrı doğrulanmalı. Başarılı cihaz testi olmadan bu işi tamamlandı işaretleme.

### Tam ekran kategori menüsü sonrası Actions kontrolü (31.12.2026 08:31 UTC)
- Kaynak commit `5a6caa6ef926c2669b9e52563f26e6a0802c8480` sonrası APK workflow run `52931840809` (#289) başarısız oldu. Job `steps: null`, `logs_url: null`; artifact listesi boş. Aynı push'ta stream audit run `52931840804` (#169) da aynı şekilde job adımları başlamadan başarısız oldu; artifact yok.
- Bu nedenle yeni kategori menüsü kodu henüz Gradle tarafından derlenmiş değil. Bu durum kaynak kodunda hata bulunduğunu kanıtlamaz; runner/job başlangıç engeli devam ediyor. Gereksiz yeniden deneme yapılmadı.
- Canlı branch HEAD dokümantasyon commit'i `0d543fd3bcacce0605648a83a38752462445da06`; depo API yanıtında `private: true`.
- Build öncesi sürüm uyuşmazlığı `app/build.gradle` versionName 1.8.36 / workflow 1.8.37 olarak açık kalıyor. Kota/runner erişimi doğrulanmadan yeni build tetikleme.


### TV Box kumandası kategori geçişi düzeltmesi
Son kullanıcı geri bildirimi: Mobilde tam ekran kategori geçişi var, TV Box kumandası desteklemiyor. `MainActivity.java` içinde DPAD olaylarının yalnızca `tvLayoutActive` koşuluna bağlanması olası engeldi. `remoteNavigationActive` gerçek D-pad olaylarıyla set ediliyor; fullscreen DPAD_LEFT artık TV mode algısından bağımsız menü açıyor. Kategori chip'leri ve kenar tutamacı focusable; yatay şerit focus alan kategoriye kayıyor; DPAD_DOWN kategori listesinden kanal satırına geçiyor.

Commit: `a764962fb35ac8baee1c37b78b9d8166853211f4`.

**Test edilmedi:** APK derlenmedi, gerçek TV Box kumandasında doğrulanmadı. Önce Actions runner/kota engelini kontrol et. Sonra tek derleme al. TV Box testinde fullscreen DPAD_LEFT, kategori DPAD_RIGHT/LEFT, OK, DPAD_DOWN, kanal satırında DPAD_UP/DOWN, OK ile oynatma ve Back sırasını doğrula. TV Box cihazı yine menüyü açmıyorsa kumandanın gönderdiği keycode'ları logcat ile tespit et; varsayımla yeni kısayol ekleme.

## Yeni YouTube kapsamı (31.12.2026)
- Altı hedef kanal: CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET.
- Akit TV kanal ID: UCbaLyHJp6S9Lsj6oT9aJsQw; TVNET kanal ID: UC8rh34IlJTN0lDZlTwzWzjg.
- Kaynak commit: e6b335c93620922cdc5e2d790d902cfe6469896f.
- Sonraki oturumda önce bu commit ve dosya değişikliğini doğrula; sonra Actions/derleme engelini kontrol et. APK ve gerçek cihaz testleri olmadan YouTube çalışıyor kabul etme.


### Sonraki oturum notu: Disney Channel iptali
- Disney Channel M3U listesinden kaldırıldı (2026-12-31).
- Derleme sonrası kanal listesinde görünmediğini doğrula; başka Disney markalı kanalları bu karara dayanarak kaldırma.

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

### Kullanıcı istekleri ana kaydı sabitlendi (2026-12-31)
- Kullanıcının bugüne kadar verdiği talepler, önceki sohbet yanıtındaki A-I sıralaması korunarak `PROJECT_TODO.md` dosyasına tek ve kapsamlı ana kayıt olarak eklendi.
- Ana kayıt sırası: A) Kanal listesi/kaynaklar, B) YouTube, C) Kanal yönetimi, D) Tam ekran/kategoriler/TV Box, E) Kumanda/kanal değiştirme, F) Telefon/tablet/ekran düzeni, G) Görüntü kalitesi/oynatıcı, H) APK/kaynak teslimatı, I) Güvenlik/çalışma kuralları.
- Her madde KAYNAKTA VAR, KISMEN/İNCELEME, AÇIK veya KAYNAKTA TAMAM gibi durumlarla ayrıldı; kaynakta kod bulunması APK/cihaz testi tamamlandı anlamına gelmiyor.
- Sonraki oturumda kullanıcıdan talepleri tekrar isteme. Önce `PROJECT_TODO.md` içindeki “KULLANICI İSTEKLERİ ANA KAYDI (2026-12-31)” bölümünü oku ve aynı sıralamayı koruyarak devam et.
- Sabit başlangıç noktası: branch `feature/tivimate-interface-redesign`; bu kayıt öncesi HEAD `1af9708edcbe9cef2c1c675210e30725fe210e44`. Ana kayıt commit'i ayrıca doğrulanmalı.
- Actions kotası yenilenmesi hâlâ doğrulanmadan build başlatılmayacak. Kota yenilenirse önce Gradle versionName 1.8.36 → 1.8.37 düzeltilecek; versionCode 61 korunacak; ardından tek build çalıştırılacak.


### 2026-12-31 ek kullanıcı arayüzü talepleri
- Ana ekran kategori kutucuklarının ilk altılı sırası: **Ulusal → Haber → Belgesel → Çizgi Film → Müzik → Spor**. Diğer mevcut kategoriler korunacak.
- Sağ üstteki düz kırmızı daire, uluslararası güç/açma-kapama simgesi (⏻) taşıyan, görünümü ve davranışı tutarlı gerçek bir butona dönüştürülecek.
- Kullanıcı ayrıca kanal sıralamasına ilişkin yeni bir talep iletecek; ayrıntıları gelmeden kapsam veya davranış uydurulmayacak.
- Ayrıntılı maddeler PROJECT_TODO.md içindeki D bölümüne eklendi. Bu talepler henüz kodlanmadı veya test edilmedi.


### Ulusal kategori kanal sıralaması (2026-12-31)
Kullanıcının belirttiği kesin sıra PROJECT_TODO.md içine kaydedildi: TRT 1, TRT 2, ATV, Kanal.d, Star tv, Show TV, Now TV, Kanal 7, Kanal 8, Kanal 8.5, Teve 2, A2, Show Türk, Beyaz TV, Euro D, 4u TV, Tyt Türk, Sat 7 Türk. Bu sıra yalnızca Ulusal kategorisine uygulanacak. Kaynak katalogla ad eşleştirmesi yapılırken bulunmayan kanal varmış gibi eklenmeyecek. Henüz kaynak koduna uygulanmadı.


### Haber kategori kanal sıralaması (2026-12-31)
Kullanıcının belirttiği kesin sıra PROJECT_TODO.md içine kaydedildi: TRT haber, CNN Türk, Haber Türk, NTV, Tv100, Haber Global, Ekol TV, Koza TV, Sözcü TV, TGRT haber, A haber, 24 TV, 360 TV, Ekoturk, Flash haber TV, Finans Türk TV, Bloomberg HT, Türk haber TV, GZT, Bengütürk TV, İlke TV, CNBC-e, TV Net, A para, Akit TV, Haber 61 TV, Olay Türk TV. Bu sıra yalnızca Haber kategorisine uygulanacak. Kaynak katalogla ad eşleştirmesi yapılırken bulunmayan kanal varmış gibi eklenmeyecek. Henüz kaynak koduna uygulanmadı.



## 2026-12-31 — En son devam işi: Hakkında ekranı ve kategori/kanal sıralamaları
- Kullanıcının son talebi: uygulamaya **Hakkında** bölümü ekle; gerçek uygulama sürüm numarasını ve tam olarak **“Umut TV Tüm Hakları Saklıdır © 2027”** satırını göster.
- Mevcut MainActivity.java içinde Hakkında bölümü bulunmuyor. Hakkında girişi ve ekranı eklenmeli; sürüm BuildConfig.VERSION_NAME gibi uygulamanın derleme sürümünden okunmalı, sabit metin olmamalı.
- Güncel app/build.gradle incelemesinde versionCode 61, versionName 1.8.36; workflow 1.8.37/code61 bekliyor. Bu uyuşmazlığı build öncesinde 1.8.37 ile eşleştir.
- Ana ekran kategori sırası talebi: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Kaynak dizisinde mevcut sıra farklı; kodda henüz uygulanmadı.
- Sağ üst çıkış düğmesinin kodunda ⏻ simgesi zaten var; ancak düz kırmızı daire arka planı mevcut. Kullanıcının görsel tasarım talebi henüz tamamlanmadı. Çıkış onay davranışını koru.
- Ulusal ve Haber kategori kanal sıralamalarının eksiksiz ve kesin listeleri PROJECT_TODO.md dosyasının sonundaki 2026-12-31 kaydında bulunuyor. Kanal adlarını M3U kataloğuyla eşleştir; olmayan kanalları uydurma.
- ÖNEMLİ: .github/workflows/independent-apk.yml, independent-player/** push'unda otomatik çalışıyor. GitHub Actions kota/runner uygunluğu doğrulanmadan kaynak dosyası değişikliğini branch'e push ederek workflow tetikleme. Son doğrulanmış build engeli Actions runner başlangıç başarısızlıklarıydı; eski APK'yı yeni sürüm gibi sunma.
- Bu oturumda yalnızca görev/oturum kayıtları güncellenecek; kaynak kodu, Gradle veya workflow değişikliği yapılmayacak ve APK build başlatılmayacak.


## 2026-12-31 — Tablet ve Android TV Box tam ekran kategori geçişi: kullanıcı deneyimi açığı
- Kullanıcı, tablet ve Android TV Box üzerinde yaptığı denemelerde tam ekran modundayken kategoriler arasında kullanışlı geçiş yolu olmadığını; bu işlevin mobilde bulunduğunu bildirdi.
- Bu geri bildirim, kaynak kodunda TV Box drawer/D-pad işleyişi bulunmasına rağmen gerçek kullanımın yeterli olmadığını gösteriyor. Mevcut kodun varlığı çözüm veya tamamlanma kanıtı değildir.
- Sonraki geliştirme: tablette dokunmatik, kolay açılan tam ekran kategori paneli; portre/yatay uyumu ve oynatmayı koruma. TV Box'ta kolay açılan sol panel, D-pad kategori odağı, OK seçimi, kanal listesine geçiş ve Back ile önce paneli kapatma. Her iki platformda gerçek cihaz testi yapılmalı.
- Telefon kategori geçişi korunmalı ve regresyon testi yapılmalı.
- Bu maddeler PROJECT_TODO.md D bölümüne açık işler olarak kaydedildi. Henüz kaynak kodu değiştirilmedi, cihaz testi yapılmadı ve APK build başlatılmadı.
- Kaynak koduna push öncesinde GitHub Actions compute/runner kotası ve kullanılabilirliği doğrulanmalı; dokümantasyon güncellemesi build tetiklemek için kullanılmamalı.


## 2026-12-31 — Ekonomi kategorisi ve çoklu kategori üyeliği kararı
- Kullanıcı, Haber kategorisindeki ekonomi odaklı kanalların ayrıca Ekonomi kategorisinde de yer almasını istedi. Örnekler: CNBC-e, Bloomberg HT ve Ekotürk.
- Kanallar Haber kategorisinden çıkarılmayacak; Haber için daha önce kesinleştirilen sıralama aynen korunacak. Aynı kanallar Ekonomi kategorisinde de gösterilecek.
- Ekonomi kategorisindeki eksik ilgili kanallar mevcut katalogdan doğrulanarak tamamlanacak. Olmayan kanal uydurulmayacak.
- Genel kural: Bir kanal birden fazla kategoriye ait olabilir. Kategoriye özel sıralamalar bağımsız korunmalı; gereksiz yinelenen yayın/kaynak kaydı oluşturulmamalı.
- Bu karar PROJECT_TODO.md içine açık geliştirme işi olarak eklendi. Kaynak koduna henüz uygulanmadı.


## 2026-12-31 — Ekonomi kategorisine eklenecek kanallar
- Kullanıcı, CNBC-e, Bloomberg HT ve Ekotürk'e ek olarak Finans Türk ile A Para'nın da Ekonomi kategorisinde bulunmasını istedi.
- Bu kanallar Haber kategorisindeki mevcut yerlerinde kalacak; çoklu kategori kuralı gereği Ekonomi kategorisinde de gösterilecek.
- Haber sıralaması korunacak. Ekonomi kategorisinin geri kalan eksikleri kaynak katalogla karşılaştırılarak tamamlanacak.
- Henüz kaynak koda uygulanmadı.


## 2027-01-01 uygulanan kaynak güncellemeleri
- Ana ekran ilk altı kategori kullanıcının belirttiği sıraya alındı: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Favoriler bu altılıdan sonra gösterilir.
- CNBC-e, Bloomberg HT, Ekotürk, Finans Türk TV ve A Para mevcut Haber kategorilerinden çıkarılmadan Ekonomi kategorisinde de listelenecek şekilde çoklu kategori eşlemesi eklendi.
- Ana ekrana dinamik sürüm numarası gösteren Hakkında alanı ve Umut TV Tüm Hakları Saklıdır © 2027 telif satırı eklendi.
- app/build.gradle versionName 1.8.37 olarak düzeltildi; versionCode 61 korundu. APK derlemesi ve cihaz doğrulaması henüz yapılmadı.


## 2027-01-01 — Güncel devam noktası: marka/ikon ve YouTube
- Kullanıcı onayıyla açılış sloganı “TÜRKİYE’NİN DİJİTAL EKRANI” olarak yerleştirildi.
- Kategori kartları ve hızlı kategori şeridi ikonları, mevcut yapıyı bozmadan modern renk/kenarlık/odak görünümüne geçirildi.
- Launcher ikonuna siyah-krom-camgöbeği UMUT TV görsel kimliği verildi.
- YouTube HLS fallback artık ACTION_VIEW ile harici uygulama/tarayıcı açmıyor; playYouTubeInApp yolunu çağırıyor. WebView UA taklidi kaldırıldı ve embed URL standarda alındı.
- Bu değişiklikler YouTube siyah ekran probleminin çözüldüğünü kanıtlamaz. Gerçek cihaz testi şarttır.
- Son ilgili commitler: 152d0c8, 930d051, 167abb7. En güncel branch HEAD'i GitHub'dan yeniden doğrula.
- APK ve kaynak ZIP henüz güncel commitlerle doğrulanmış değil. Son Actions run/artifact kontrol edilmeden teslimat iddiası yapılmamalı.


## 2027-01-01 — Son arayüz çalışması

- Son kaynak commit: `a7819e34cffe14a990534ccedc0a550bb4bf26f3` (premium splash sloganı ve tam ekran sol/sağ kenar kontrolleri).
- PROJECT_TODO.md ve SESSION_LOG.md içinde ayrıntı var.
- Sol kenar kanal tutamacı profesyonel kanal-listesi simgesi, gradient/kenarlık, gölge ve odak/basılı durumlarıyla güncellendi.
- Sağ yön kontrolü yatay/dikey ekran ikonlarına dönüştürüldü; mevcut yön değiştirme davranışı korunuyor.
- Splash sloganı daha büyük ve parlak hale getirildi.
- Kanal panelinin saydamlığı ve kaydırma ile kanal değiştirme davranışı değiştirilmedi.
- **Cihaz testi yapılmadı.** Yeni APK'nın başarılı olması tek başına gerçek cihaz görünümünü veya TV Box D-pad davranışını kanıtlamaz.
- Ayrı açık gereksinim: tam ekran üst yatay kategori şeridinin tablet ve TV Box üzerinde desteklenmesi; mobil davranışı korunmalı.
- Sonraki oturumda önce GitHub branch HEAD ve Actions run/artifact durumunu doğrula; yeni build başlatmadan önce mevcut workflow sonuçlarını kontrol et.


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


## 2027-01-01 — En son doğrulanmış devam noktası

- Aktif dal: `feature/tivimate-interface-redesign`.
- Son kaynak HEAD: `4cca0e6ee9d85001a86ebf809d741048debe9fed` (workflow version eşlemesi düzeltmesi).
- Kaynak Gradle sürümü: 1.8.38 / versionCode 62 / package `com.canlitv.independent`.
- Build run #302 (`53066129525`) APK'yı başarıyla derledi, fakat metadata kontrol adımı workflow'un eski 1.8.37/code61 beklediği için başarısız oldu. Workflow düzeltildi.
- Build run #303 (`53066599794`) yeni workflow ile kuyruğa girdi. İlk iş olarak run #303 durumunu, job loglarını ve APK/source ZIP artifact'larını kontrol et. Başarılı olmadan teslimat linki verme.
- Run #301 (`53066117874`) başarılı ama eski 1.8.37/code61 sürümüdür.
- YouTube: TLC/DMAX ses var siyah ekran sorunu çözülmedi. WebView hardware acceleration açık; WebView videoFrame'e ekleniyor, Media3 PlayerView GONE yapılıyor. Kök neden kesin değil. Yalnız URL değişikliğiyle çözülmüş sayma.
- Önce WebView/SurfaceView katman sıralamasını, IFrame player state/diagnostic imkânını ve canlı video ID çözümünü incele. TLC ve DMAX ilk gerçek cihaz testleri. Görüntü+ses, Back temizliği ve kanal geçişi doğrulanmalı.
- Stream audit run #180 (`53066118050`) son kontrolde hâlâ çalışıyordu; tamamlanıp rapor artifact'ı oluştuğunda incele.
- Hiçbir YouTube değişikliği gerçek cihazda test edilmedi; harici uygulama/tarayıcıya yönlendirme çözüm olarak kullanılmayacak.


## 2027-01-01 — En son kullanıcı kararı: altı kanal HLS'siz
- CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET için tüm HLS kaynakları kaldırılmalı; yalnızca uygulama içi YouTube kaynağı kalmalı. Bu karar kaynakta uygulandı.
- `channels-tr.m3u` içinden CNN Türk/Sözcü TV/TLC/DMAX HLS satırları çıkarıldı.
- `MainActivity.java` içinden TVNET/Akit TV HLS eklemeleri ve DMAX/TLC normal + Güneş manifesti HLS kayıtları çıkarıldı. `setYouTubeOnlyPrimary` altı kanalın YouTube URL'sini tek kaynak yapıyor ve variant listesini temizliyor.
- Commit'ler: `8c0f89a`, `ae78afb`.
- Yeni APK henüz oluşturulmadı. Önce çalışan Actions run #304 ve stream audit #180 sonuçlarını kontrol et; build paralelliği oluşturma. Sonraki tek build'de kaynak paketinde altı kanal için HLS/variant kalmadığını doğrula.
- TLC/DMAX ses var siyah ekran sorunu çözülmüş kabul edilmemeli; YouTube WebView görüntü sorunu için ayrı kök neden çalışması ve gerçek cihaz testi şart.


## 2027-01-01 — Hesap değişiminde devam komutu ve açık işler

Aktif depo: ersindede04-cmyk/canli-tv-apk-recovery (Private)
Aktif dal: feature/tivimate-interface-redesign
Android proje kökü: independent-player/
Ana kaynak: independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java
Kanal listesi: independent-player/app/src/main/assets/channels-tr.m3u

**Önemli:** Kullanıcı, daha önce kararlaştırılan görsel ve işlevsel eksiklerin tamamlanmadığını bildirdi. PROJECT_TODO.md içindeki 2027-01-01 zorunlu devam listesi bu işler için tek yetkili backlog kaydıdır. Özellikle Ulusal ve Haber kanal sıralaması kaynakta hâlâ yanlış; kategoriye özel sabit sıralama uygulanmamıştır. Kullanıcıya yeniden kanal listesi sordurulmayacak.

### İlk yapılacaklar
1. Önce README.md, CHATGPT_CONTINUITY.md, NEXT_SESSION_HANDOFF.md, SESSION_LOG.md ve PROJECT_TODO.md dosyalarını oku.
2. GitHub'dan aktif branch HEAD'i, repo görünürlüğünü ve ilgili kaynak dosyalarını yeniden doğrula. Önceki oturum SHA bilgilerini güncel kabul etme.
3. Actions run #305 (53067115288), #306 (53067122680) ve stream audit #181 (53067115624), #182 (53067122716) durumlarını kontrol et. #306, Java + M3U değişikliklerini içeren kapsamlı build'dir. Mevcut işler sonuçlanmadan yeni build tetikleme.
4. Ulusal ve Haber sıralama hatasını düzelt. PROJECT_TODO.md içindeki iki kesin listeyi birebir kullan. applyUserChannelPreferences() genel channel_order sıralamasının bu kategori sıralarını ezmesine izin verme. Kategori filtreleme, çoklu kategori (Ekonomi), favoriler, gizleme, arama ve manuel sıralamayı regresyon testine al.
5. Kaynakta otomatik liste sırası denetimi ekle/çalıştır; eksik kanal varsa raporla, kanal uydurma.
6. Sonra PROJECT_TODO.md öncelik sırasını izleyerek premium krom-metal bütünlüklü arayüz, tablet/TV Box tam ekran kategori şeridi, YouTube siyah ekran kök neden analizi ve cihaz testlerine devam et.
7. Kanal yönetimi ve telefon/tablet/TV Box regresyonlarını tamamla.
8. Yeni APK build'den önce ücretsiz Actions kotasını ve mevcut runner durumunu kontrol et. Ücretli kullanım/ödeme/repo public yapma. Tek build çalıştır.
9. APK ve tam kaynak ZIP'i, package/version, boyut, SHA-256 ve artifact erişimini doğrula. Cihaz testi yapılmayan özellikleri test edildi diye sunma.

### Bilinen açık durumlar
- Ulusal ve Haber kanal listesi kullanıcı sıralamasında değil. Kesin listeler PROJECT_TODO.md içindedir.
- Krom-metal premium arayüz hedefi karşılanmadı; mevcut küçük rötuşlar yeterli değil.
- Tam ekran yatay kategori şeridi tablet ve TV Box'ta tamamlanmış/doğrulanmış değil.
- CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET HLS kaynakları kaldırıldı; YouTube-only kaynak değişikliği APK/cihaz üzerinde henüz doğrulanmadı.
- YouTube siyah ekran/ses var görüntü yok sorunu çözülmedi.
- Kanal yönetimi, tablet/TV Box, D-pad, Back, CH+/CH-, sayı tuşları ve portre/yatay testleri açık.
- Eski #304 APK altı kanal HLS kaldırma değişikliğini içermez; güncel build diye sunulamaz.

### Hesap değişiminde kullanılacak devam komutu
Aşağıdaki komut yeni ChatGPT hesabında/sohbetinde aynen kullanılabilir:

~~~text
Umut TV / bağımsız Android Canlı TV projesine kaldığımız yerden devam et. Önce GitHub'daki ersindede04-cmyk/canli-tv-apk-recovery özel deposunun feature/tivimate-interface-redesign dalında README.md, CHATGPT_CONTINUITY.md, NEXT_SESSION_HANDOFF.md, SESSION_LOG.md ve PROJECT_TODO.md dosyalarının en güncel hâllerini oku. Repo Private kalacak; ücretli Actions, ödeme, abonelik veya public repo değişikliği yapma.

Önce canlı branch HEAD'ini, kaynak dosyalarını ve GitHub Actions durumunu doğrula. Özellikle run #305 (53067115288), #306 (53067122680), stream audit #181 (53067115624) ve #182 (53067122716) sonuçlarını ve artifact'lerini kontrol et; sonuçlanmamış işlemler varken yeni build başlatma.

PROJECT_TODO.md içindeki “2027-01-01 — Kullanıcının bildirdiği tamamlanmamış işler: zorunlu devam listesi” bölümünü tek yetkili yapılacaklar listesi kabul et. İlk öncelik, Ulusal ve Haber kanal listelerini orada yazılı kesin sıraya göre kaynak kodunda düzeltmektir. MainActivity.java içindeki genel channel_order mantığının kategoriye özel sıralamayı bozmasını engelle; kanal adlarını normalize et; Ekonomi çoklu kategori üyeliğini ve diğer kanal yönetimi davranışlarını koru. Otomatik sıra denetimi/testi yap ve eksik kanalları raporla.

Ardından kararlaştırılan gerçek krom-metal premium arayüzü ana ekran ve oynatıcı dahil bütünlüklü uygula; küçük renk/ikon rötuşlarını tamamlanma sayma. Tam ekran kategori şeridini tablet dokunmatik ve TV Box D-pad ile tamamla. Altı YouTube-only kanaldaki siyah ekran/ses var sorununu kök neden odaklı incele; uygulama dışına yönlendirme yapma. Kanal yönetimi ve telefon/tablet/TV Box regresyonlarını test et.

Her değişiklikte gerçek kaynak düzenlemesi yap, ilgili MD dosyalarını güncelle ve commit et. Kullanıcıya tamamlanmayan işi tamamlandı diye sunma. Yeni APK öncesi ücretsiz Actions kotasını ve mevcut runner durumunu kontrol et; tek build çalıştır. APK ve tam kaynak ZIP artifact'lerini, package com.canlitv.independent, sürüm, boyut, SHA-256 ve indirme erişimini doğrula. APK başarısı fiziksel cihaz testinin yerine geçmez. Kullanıcıdan zaten kayıtlı kararları tekrar isteme; büyük riskli kararlar dışında küçük teknik kararları kendin ver.
~~~


## 2027-01-01 — Ulusal/Haber sıralama kodu güncellendi
- Commit: `57d531acd2dc3d914d60bec4ae5099deaedc0a89`.
- Ulusal/Haber için sabit sıralama dizileri ve render aşamasında kategoriye özel sıralama eklendi. Genel `channel_order` bu iki kategorinin görünümünü artık belirlemiyor.
- Kanal adları normalizasyonuna ilave alias'lar eklendi; eksik katalog üyeleri Android loguna raporlanıyor.
- Henüz build, CI otomatik test veya fiziksel cihaz testi yapılmadı. Sonraki adım bu sıralamanın gerçek katalogda raporunu kontrol etmek ve kategori/favori/arama/gizleme/manuel sıra regresyonlarını doğrulamaktır.
- Önceki #305/#306 APK build'leri ve #181/#182 stream audit'leri tamamlandı; #306 artifact'leri listeleniyor. Yeni build için kota kontrolü yapılmadan tetikleme.


## 2027-01-01 — Kanal logo arayüzü güncellemesi

- Son kaynak değişikliği: `c04a71bd2700643285c992010231726d05c5bf06` (kanal logo görselleri ve kanal değişim OSD'si).
- Yerleşik M3U gerçek sayımı 100 kanal; 67 tvg-logo URL'si mevcut, 33 logo eşleştirmesi eksik. Başlıktaki 125 sayısı güncel değil.
- MainActivity kanal listesi logoları URL'den asenkron yükler ve bellekte URL bazında önbelleğe alır; URL yoksa harfli fallback gösterir. Kanal değişiminde logo+ad bandı 2,8 sn görünür.
- Build ve cihaz testi yapılmadı. 33 logo kaynağını doğrulama, ikon çakışması/responsive test ve OSD davranışı testleri açık.


## 2027-01-01 — 33 eksik logo eşleştirmesi ve kompakt kontrol düzeni

- Yerleşik M3U 100 kayıt; artık 100/100 kayıtta tvg-logo URL'si var. Önceden logosuz olan 33 kanalın tamamı için URL eklendi.
- Logo kaynakları: tv-logo/tv-logos Türkiye logosu koleksiyonu, Wikimedia Commons, yayıncı/kanal siteleri ve açık playlist referansları. 4U TV + Grand Cinema görselleri Parsa TV kanal görsellerinden.
- MainActivity logo loader: URL bazlı memory cache, 2 MB sınırı, decode downsample, in-flight request dedup ve failed URL cache. Bu henüz uygulama içine gömülü (bundled) logo değildir; ilk gösterimde ağdan yüklenir.
- Dar ekranlarda EKRAN/REHBER kontrolleri iki satıra ayrıldı; kanal değişim OSD'si alt sağ tam ekran düğmesinden uzaklaştırıldı.
- Son kaynak commit: `4a115cb7d2279e1e0f6e6bf11da88f925359a4f0`. M3U commits: `a9f55b95fc1b06036f5418deecc8954c8d013c02`, `23a07c1f4180572d01420486157ff3eb2c2b64da`.
- Açık: 100 URL'nin cihazda gerçek yüklenmesi/görsel doğrulaması; gerçek logo lisans/marka koşulları; responsive UI phone/tablet/TV Box test; APK build.

- Son ek düzeltme: aynı URL için tek logo indirme isteğinin sonucunu kanal satırı ve kanal değişim OSD'sindeki tüm bekleyen görünümlere dağıtan waiter listesi eklendi. Commit `af7acd86c8e931dbfc1df6d78b00950e94bd0114`.


## 2027-01-01 — Son kaynak değişikliği: TV kumandası / tablet kategori gezinmesi
- MainActivity.java üzerinde tam ekran kategori şeridi için D-pad LEFT/RIGHT odak geçişi ve scroll, OK/Enter seçim, DOWN kanal listesine, UP kategori başlığına/geri dönüş davranışları eklendi.
- Tablet/touch TV Box yatay kategori swipe akışı native HorizontalScrollView ile korundu; parent intercept engellendi.
- Seçili/odaklı kategori görseli refreshCategoryChipSelection() ile güncelleniyor.
- Gerçek cihaz doğrulaması henüz yok. Sonraki adım: kaynak kontrolü/derleme; tek ücretsiz APK build'i ancak başka build çalışmıyorsa başlat; APK'yı fiziksel Android TV Box ve tablette test et.



## 2027-01-01 — Son devam noktası: oynatıcı yerleşimi / YouTube teşhisi
- Son kaynak commit: `bfdc62f0ba44470346fce0fa41a5b24b5ba60e60`.
- Oynatıcı üst kontrolleri artık videoFrame'in gerçek genişliğine göre yerleşir: EKRAN ve REHBER aynı satıra sığmıyorsa REHBER ikinci satıra alınır; sağ üst çözünürlük kontrolü için boşluk korunur.
- Kanal değişim OSD metni dar video alanında taşmayı azaltacak şekilde sınırlandı ve alt tam ekran kontrolünden dinamik boşlukla ayrıldı.
- YouTube WebView ana çerçeve HTTP ve SSL hata callback'leri eklendi. Bu yalnızca teşhis/raporlama iyileştirmesidir; CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET'in oynadığı anlamına gelmez.
- Önce değişiklikleri compile/static kontrol et; aktif stream-audit workflow'u bitmeden yeni APK build başlatma. Sonra HTTP/SSL logları ve altı kanalın embed/live akışlarını ayrı ayrı incele. Harici uygulama/tarayıcı yönlendirmesi kullanma.
- Fiziksel telefon/tablet/TV Box testi yok; UI çakışmasının çözüldüğü ve YouTube görüntü/sesinin çalıştığı iddia edilmemeli.


## 2027-01-01 — Son devam noktası: logo ve kontrol görsel iyileştirmesi
- Güncel kaynak commit: 79a2cd4 (feature/tivimate-interface-redesign).
- Tam ekran kontrolü kompakt simgeye dönüştürüldü; çıkış butonunun geniş kırmızı görünümü kaldırıldı. Ana menü/üst çubuk güç simgeleri koyu premium yüzeye alındı.
- Logo indirme hatalarında üç denemeli retry eklendi. M3U'da 100/100 tvg-logo alanı var; fakat logo URL sağlık/doğruluk denetimi henüz yapılmadı.
- İlk sonraki adım: commit 79a2cd4 için GitHub Actions APK build sonucunu kontrol et, artifact'i doğrula. Ardından 100 logo URL'si için erişilebilirlik ve görsel eşleşme denetimi tasarla/uygula. Cihaz testi olmadan tamamlandı deme.


## Latest continuation — 2027-01-01
- New source commit: `1b2ae5ed484ba0c569a3da97b4f1c579a8be6844`.
- YouTube in-app fullscreen now suppresses app-side overlay controls (channel edge handle, EKRAN, REHBER, orientation, quality, channel drawer). WebView is MATCH_PARENT and tapping it reveals only the temporary fullscreen-exit icon.
- Verify build and test on phone, tablet, Android TV Box. Confirm exit button, Android Back, return to HLS playback, and orientation changes. Do not claim device validation until performed.


## 2027-01-01 — Ulusal/Haber üyelik düzeltmesi sonrası
- Latest source commit: `31a166bb367829bf9b0742afe389112bde69c520`.
- `belongsToCategory()` Ulusal/Haber'de sabit sıralı listelere göre üyelik kontrol ediyor; M3U `group-title` yanlış/Genel olsa da kanal kategoriye dahil olur. Bu kategorilerde başlık etiketi seçili kategoriye göre gösterilir.
- M3U 100 kayıt. Kesin listelerin bir kısmı birebir katalogda yok; URL/kanal uydurma. Next: inspect all aliases, determine truly absent channels, and add only verified sources; then add automated order test. Existing build run 53077236104 was triggered before this commit and does not include it.


## 2027-01-01 — Ulusal/Haber tam katalog doğrulaması düzeltmesi
- Önceki M3U-only sayımı yanıltıcıydı: 100 kayıtlı yerleşik M3U, çalışma anında `addUmayPublicChannels()` ve `setYouTubeOnlyPrimary()` ile 43 dinamik kanal eklemesiyle genişletiliyor.
- Kaynak kodundaki Java normalizasyon/alias kuralları uygulanarak yapılan statik birleşik katalog testi: Ulusal 18/18 bulundu; Haber 27/27 bulundu; eksik kanal 0.
- Bu test kaynak tanımlarını simüle eder; gerçek ağ URL'sinin erişilebilirliğini veya yayın oynatımını kanıtlamaz.
- Ulusal/Haber kategori üyeliği düzeltmesi commit `31a166bb367829bf9b0742afe389112bde69c520` ile eklendi. Sonraki doğrulama: derleme, runtime `UmutTV-OrderAudit` logu ve kategori/favori/arama/gizleme regresyonu.


## 2027-01-01 — Premium UI phase 1
- Source commit `71420797e892c36a830158845baa7c119096d7ab` adds shared `metallicSurface()` and applies chrome/steel gradient surfaces to player top bar, playlist entry, category/channel headers, quick controls, home brand panel, category cards/icons, focus state, refresh and channel-management actions.
- This is only phase 1, not complete premium UI. Next: style channel rows/selected state and player OSD/bottom controls, then inspect responsive screenshots. Build later after source changes are consolidated.


## 2027-01-01 — Premium UI phase 2
- Commit `8184b6306b81f04656cdd00df04d8e27a5810705`: metallic chrome treatment extended to quality/fullscreen controls, now-playing strip, channel-change OSD card/logo plate, channel rows and selected-channel logo plate.
- Remaining: visual screenshot review on phone/tablet/TV Box, tune spacing/contrast and verify focus/overlay behavior. Not complete until device review.


## 2027-01-01 — Current staged status
- National/News category membership fix: commit `31a166bb`; static merged-catalog check found all 18/18 National and 27/27 News names after runtime Java additions and aliases.
- Six YouTube-only channels: `applyPreferredDirectSources()` routes CNN Türk, Sözcü TV, TLC, DMAX, Akit TV and TVNET through `setYouTubeOnlyPrimary()`, which sets YouTube URL and clears variants. Source-level check passed.
- Build run `53077236104` succeeded for older source SHA `1b2ae5e`; do not use as current APK because it excludes `31a166b` and later UI changes. Audit run `53077236111` was still running at last check.
- Premium chrome-metal UI source phases 1/2: commits `7142079`, `8184b63`; device visual review remains.
- Fullscreen category strip code exists with horizontal scroll, focus auto-scroll, D-pad navigation and OK selection; real tablet/TV Box test remains.
- User-provided screenshots show DMAX and TLC video imagery inside app. This confirms picture is present in those captures only; audio continuity, long-run stability and remaining four channels are unverified.


## 2027-01-01 — Fullscreen category strip phase 1
- Fullscreen mode reparents `categoryHorizontalScroll` from the channel drawer to the top of `videoFrame`; exiting fullscreen returns it to the drawer. Touch horizontal scroll and TV D-pad/OK use the same strip. YouTube playback hides the app strip. The guide control is offset to avoid overlap.
- Commits: `dbc7f83`, `dd06f71`, `8c382f7`, `a0ae127`.
- Physical tablet/Android TV Box tests remain mandatory (D-pad, touch swipe, OK, Back, orientation and fullscreen transitions).


## 2027-01-01 — Logo mapping and audit progress
- Runtime logo gap found: dynamically added channels were created with empty `logo` even though the bundled M3U has tvg-logo on all 100 entries.
- `channelLogoForName()` now maps 15 dynamic National/News channel logos (TRT1/2, NOW, Kanal7, TV8/8.5, Teve2, A2, Show Türk, CNN Türk, Sözcü TV, TVNET, Akit TV, Haber61, Olay Türk). Source commit `9915569`.
- New `.github/scripts/audit-logos.mjs` combines M3U and Java runtime additions, finds missing logos and validates URL status/MIME/image bytes. Commit `c27acc7`. Not yet wired into workflow or run.
- DMAX/TLC map entries still to add. Wait for existing Actions builds/audits to finish before another MainActivity commit; multiple builds were triggered by source commits and no more should be launched intentionally.


## 2027-01-01 — Remaining delivery work
- Splash screen logo and wordmark separated; responsive sizing uses the display's shorter dimension. Need screenshot review on phone/tablet/Android TV Box.
- Stream audit workflow now also executes the logo URL/MIME/image-byte audit and uploads its JSON/CSV/Markdown report.
- After CI, inspect logo failures and fix remaining mappings; run final APK workflow once after all source changes are settled. Verify package/version, SHA-256 and artifact download.
- Physical device YouTube six-channel audio/video and remote-control regression testing remains unverified.


- DMAX and TLC now have explicit `channelLogoForName()` mappings to Turkey logo assets; logo URL audit still needs to verify availability and visual identity.


## 2027-01-01 — Release candidate 1.8.39 / code 63
- YouTube fullscreen now switches to sensor landscape, and a centralized native-chrome hide is re-applied after the YouTube WebView finishes navigation to prevent UMUT TV side controls overlaying the picture.
- Splash layout uses responsive short-edge sizing; DMAX/TLC dynamic logos added; automated logo audit attached to stream audit.
- Final build is required for this exact source state. Physical phone/tablet/TV Box testing remains unverified.


- Additional dynamic logo mappings added for TRT Spor, TRT Spor Yıldız, TJK TV/2, Minika GO, TRT EBA Lise, BRTV, Kanal 15/26/58/Fırat/V, Kent Türk, Mavi Karadeniz, Mercan TV and TRT Arabi. Remaining local channels without a verified catalog match remain on initials fallback rather than receiving a wrong logo.


- Further exact logo sources added for TRT Diyanet Çocuk, Hunat TV, Kay TV and Sun RTV. TJK TV and TJK TV 2 are now separate switch cases so the audit parser can detect both. Deniz Postası TV, ERTV, Ton TV and TV41 remain initials fallback pending verified artwork.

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


## 2027-01-01 — Current task handoff: CNN Türk / Sözcü TV live playback
- Code fix commit: 8cc94b277914392134259d11e99c8717bafa5d57.
- CNN Türk and Sözcü TV no longer get converted to generic embed/live_stream?channel=. They load the official YouTube /live route; when YouTube redirects to a concrete /watch?v= or /live/VIDEO_ID, the app embeds that exact video ID.
- Existing working routes for TLC, DMAX, Akit TV and TVNET are unchanged.
- Static route assertions passed; compile run 53084006872 succeeded on the code commit (version 1.8.39/code63).
- Current release target is 1.8.40 / versionCode 64. Intended build run #348 / ID 53084360661, commit 922551ce3b8f45db32b8927944be61f62b385fc1. Wait for success, verify package/version, download APK artifact, extract it, compute SHA-256, and share only the exact verified path.
- User must test CNN Türk and Sözcü TV in the app. Build success is not a playback guarantee. No device test has been performed here. Do not alter the working channels.


### Latest APK — ready for user playback test
- Version 1.8.40 / versionCode 64.
- Successful build run #348 / ID 53084360661; package verification passed.
- Artifact ID 18379393245. APK SHA-256: ec7b4e6b9f9bb02849b134390d3e069527553459955087645673fa3f41244e75.
- Static route checks passed; logo audit passed; HLS stream audit was still running.
- User-facing APK is at /mnt/data/umut_tv_v1_8_40_cnn_sozcu_fix/app-debug.apk in the current session. Never reuse this path in a different session unless re-verified.
- Next required step is user's on-device playback confirmation for CNN Türk and Sözcü TV. Build success does not establish that the live stream is playable.


## Current task — YouTube drawer auto-hide
- Latest source change keeps the channel handle visible in YouTube mode; menu opens on tap and auto-hides after 8 seconds idle. Touch/scroll and D-pad focus reset the timer.
- Selecting a channel closes the drawer and switches channel.
- Source commits: e252ffcae204f105e124a394bb481e6c66bf7969, 939560bf8cef45d548ea7d40ef10cd820d5ac256.
- Build target: 1.8.41 / versionCode 65. Wait for successful CI, verify package/version and artifact before sharing. User must test on device.

## Current change — six-channel player parity (2027-01-01)
- Branch: `feature/tivimate-interface-redesign`.
- All six target channels (CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET) use the official `/live` WebView path and share the app's channel drawer auto-hide behavior.
- Version target: 1.8.42 / versionCode 66. Check latest GitHub Actions runs and verify APK package/version before sharing. Physical playback/menu tests still required on phone, tablet and TV Box.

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


## 2027-01-01 — En son arayüz geliştirmesi
- Kanal listesi satırlarında RippleDrawable ile belirgin dokunma izi eklendi. TV D-pad odak vurgusu ayrı tutuldu; odaklanan satır hafif yükseltiliyor.
- Ana kategorilerde Canvas tabanlı konu ikonları var: Ulusal/Türk bayrağı, Spor/futbol topu, Sinema/klaket ve diğer kategorilere uygun çizimler.
- Sürüm: 1.8.44 / code68. Build ve APK artifact doğrulanmalı.
- Gerçek telefon/tablet/TV Box denemesi olmadan davranış tamamlandı sayılmamalı.


## 2027-01-01 — En son TV Box hata düzeltmeleri
- Kullanıcı bildirimi: kategori ekranına girildiğinde kanal sayısı geçici 0; kanallar geç yükleniyor; OK ile kanal açılmıyor; EPG 'Kanal seçin' yazıyor.
- Commit 998598f3c550955a7770fa55ba60fbf291fbcb14: TV UI mode algılanmasa da D-pad algılandıktan sonra remoteNavigationActive ile ilk kanal satırına odak ver; playlist yüklenirken yanlış boş/favori mesajı yerine yükleme durumunu göster; hata durumunda kanal görünümünü yenile.
- Commit 0c7b9ba76050d152179a7b2671a51c430225d0e8: odaktaki kanal satırına OK/Enter tuşlarını açık yönlendir.
- Hedef 1.8.47 / code71. En son Actions run'larını kontrol et, başarılı APK'yı doğrula ve sun. Gerçek TV Box kumandasında odak+OK, kanal açılışı ve EPG kanal adının güncellenmesini test ettir.



## CANLI DEVAM NOKTASI — 2027-01-01, v1.8.53 / code77

Bu bölüm eski sürüm ve build notlarından önceliklidir.
- Aktif dal: `feature/tivimate-interface-redesign`; canlı HEAD doğrulaması oturum başlangıcında `24d4805e78c7b4556f79c1d367f050f54d25ae6c`.
- Package: `com.canlitv.independent`; kaynak sürümü 1.8.53 / versionCode 77.
- Son üç kaynak commit: DPAD yukarı/aşağı kanal geçişi `f426604b6c45dc847143cb94cfb8a76d81aa116a`; sürüm yükseltmesi `92ee05450dce26661cc79d1715bafe51bfad5273`; Actions workflow/artifact isimleri ve sürüm doğrulaması `24d4805e78c7b4556f79c1d367f050f54d25ae6c`.
- DPAD_UP önceki, DPAD_DOWN sonraki kanala geçer; yalnızca TV Box tam ekran oynatım bağlamında. Menü/kategori/kanal çekmecesinde normal gezinme korunur. Program+/Program− mevcut kanal değiştirme eşlemesi korunur.
- Açılış logosu sade, koyu lacivert, yatay/dikey yerleşime uyumlu biçimde yenilendi. Android 9 TV Box için Media3 tampon ayarları 1.8.51 kaynak değişikliğinde düzenlendi.
- Son build run #402, ID `53104990834`, HEAD `92ee05450dce26661cc79d1715bafe51bfad5273`, attempt 4, completed/failure. Job `164446497595` runner tahsis/başlangıç aşamasında; steps=null, logs_url=null, artifact yok. Bu, Gradle derleme hatası kanıtı değildir.
- Aynı runner başlangıç arızası önceki build run'larında da görüldü. Gereksiz retry yapma. Depoyu Private tut; ödeme/ücretli kullanım/public görünürlük değişikliği yapma. Yeni build başlatmadan önce kullanıcı tarafından GitHub Actions kotasının ve runner erişiminin gerçekten düzeldiği doğrulanmalı.
- 1.8.53 APK ve kaynak ZIP artifact'i henüz yok. Eski 1.8.48 artifact'i varsa bile 1.8.53 olarak sunulamaz.
- Ürün testleri açık: TV Box DPAD/Program tuşlarının gerçek kumandada denenmesi; telefon/tablet/TV Box responsive yerleşim; YouTube altı kanalın canlı ses+görüntüsü; TLC/DMAX sol boşluk/merkez hizası; kanal listesi yüklenme/EPG gecikmesi. Build başarısı fiziksel cihaz testi yerine geçmez.

### İlk sonraki işlem
Önce run #402 ve branch HEAD'i tekrar canlı kontrol et. Runner engeli devam ediyorsa yeni build/retry başlatma; kullanıcıya 1.8.53 APK'nın henüz oluşmadığını açıkça bildir. Runner tekrar kullanılabilir hâle geldiğinde tek bir build çalıştır, APK ve kaynak ZIP'i indirip package/version/size/SHA-256 doğrula. Ardından kullanıcıdan TV Box, tablet ve telefon test sonuçlarını al; gerçek cihaz testlerini ayrı kaydet.


## 2027-01-02 — 1.8.77 görsel ve YouTube menü rötuşu

- Kullanıcı onayıyla telefon dikey ekranda sistem durum çubuğu ile uygulama üst başlığı/güç simgesi çakışmasını gidermek üzere telefon ana ekranı ve oynatıcı kök görünümüne üst sistem inset desteği eklendi. TV Box düzeni bu inset işleminden hariç tutuldu.
- YouTube WebView yayınına geçerken kanal çekmecesi kapalı duruma alınır. YouTube tam ekranında çekmece kapatıldığında kenar tutamacı gizlenir; video alanına dokununca kısa süreliğine yeniden gösterilir. WebView sayfa yükleme callback'i kontrol gizleme zamanlayıcısını yeniden kurar.
- Ana kaynak commit: `f7460601825e2675da3e654d3eb73e896a7ede5f`.
- Hedef sürüm: 1.8.77 / versionCode 101.
- Gradle ve workflow sürüm alanları güncellenmiştir; CI sonucu henüz doğrulanmadı.
- Gerçek telefon ve X96 Max Android 9 cihaz testleri yapılmadı. Bunlar tamamlandı diye raporlanmamalıdır.


## 2027-01-02 — 1.8.78 hata kaydı sonrası düzeltme

- Kullanıcının tam çökme kaydı, EPG görevinin `loadPlaylist()` callback'inden `loadEpg()` metoduna gönderildiğini ve Activity `onDestroy()` sırasında kapatılmış `io` executor'ına takıldığını doğruladı.
- EPG görevi artık Activity yaşam döngüsü ve executor durumu kontrol edilerek başlatılıyor; RejectedExecutionException yakalanıyor; geç gelen UI callback'leri yok edilmiş Activity'ye erişmiyor.
- Telefon üst güvenli alan hesabına Android status_bar_height yedek değeri eklendi; TV Box cihazları hariç tutuluyor.
- Kaynak commit: `dcf862b706a44c1b7e3f76664568bb2f793ab6e2`.
- Hedef sürüm: 1.8.78 / versionCode 102.
- Derleme ve gerçek cihaz testleri henüz doğrulanmadı.


## 2027-01-02 — Tablet test kapsamı eklendi

Kullanıcı onayıyla 1.8.78 doğrulama kapsamı telefon + tablet + TV Box olarak genişletildi.

- Telefon dikey/yatay: güç simgesi, başlık ve Android sistem göstergeleri çakışma kontrolü.
- Tablet dikey: video üstte, kanal listesi altta; kategori kartları, taşma ve güvenli alan kontrolü.
- Tablet yatay: solda kanal listesi, sağda yayın alanı; mevcut 270 dp kanal sütunu, gezinme ve taşma kontrolü.
- X96 Max Android 9: D-pad, kategori/kanal gezinmesi ve yayın regresyonu.
- YouTube destekli yayınlarda sol menü kapanma davranışı tüm form faktörlerinde kontrol edilecek.
- Hiçbir cihaz testi yapılmadan başarılı kabul edilmeyecek.


## 2027-01-02 — 1.8.79 marka ve yayın şeridi görsel güncellemesi
- Hedef: 1.8.79 / versionCode 103.
- Aktif dal: feature/tivimate-interface-redesign.
- MainActivity.java commit: df15489a8e7b1d8c5a8fe275946d6773c28c9617.
- SplashView artık koyu lacivert, metalik U/play amblemli, neon yörünge vurgulu UMUT TV tipografisi ve “TÜRKİYE’NİN EN İYİ DİJİTAL EKRANI” sloganını çiziyor. Dikey/yatay için farklı kompozisyon kullanıyor.
- showChannelLogoOverlay: kanal logosu çerçevesiz ve doğal oranında; alt bölümde yarı saydam yatay şerit, kanal adı ve “ŞİMDİ YAYINDA” göstergesi.
- EPG verisi, kanal kataloğu, sıralama, kategori filtreleri, yayın URL'leri ve oynatıcı mantığına bilerek dokunulmadı.
- Gradle/workflow sürüm değerleri 1.8.79 / code103 olarak güncellendi. Build sonrası APK ve kaynak arşivi doğrulanacak.
- Gerçek cihaz testi yapılmadı. Telefon, tablet ve Android TV Box testleri kullanıcıya ait.


## CANLI DEVAM NOKTASI — 2027-01-02, 1.8.79 APK hazır
- Aktif dal: feature/tivimate-interface-redesign.
- HEAD: 5a2de26566d0fd81f465524947d5947b59c9c1c2.
- Sürüm: 1.8.79 / versionCode 103; package com.canlitv.independent.
- Son workflow run #518 / ID 53273480561 completed/success.
- APK artifact ID 18455313655, adı UMUT-TV-debug-APK-v1.8.79-code103; içindeki app-debug.apk 4,949,127 byte. SHA-256: 2f76bdda223e1afd7cee3818b63886b357ea130bb79ab3f19dc048635ea83a14.
- Kaynak ZIP artifact ID 18455368343, adı UMUT-TV-source-v1.8.79-code103.
- 1.8.79 görsel değişiklikleri: neon/krom UMUT TV açılış ekranı ve çerçevesiz logolu yarı saydam kanal geçiş şeridi. EPG, kanal katalog/sıralama, kategori filtreleri, yayın URL'leri ve oynatıcı mantığı değiştirilmedi.
- Build ve package/version doğrulaması başarılıdır. Gerçek cihaz testi yapılmamıştır.
- Sonraki adım: kullanıcıdan 1.8.79 APK'yı telefon, tablet ve X96 Max TV Box'ta denemesini bekle; cihaz bazında görsel taşma, logo okunabilirliği, alt kontrollerle çakışma, D-pad/kumanda ve yayın regresyonlarını kaydet. Test sonucu olmadan cihaz uyumluluğunu onaylama.
- Sonraki görsel sürümde mevcut ana ekranların geri kalanını yeniden tasarlama; kullanıcı yalnızca açılış kimliği ve kanal geçiş şeridi iyileştirmesini istemişti.


## CANLI DEVAM NOKTASI — 2027-01-02, Umut TV 1.8.81 / code105

- Aktif repo: `ersindede04-cmyk/canli-tv-apk-recovery`; branch: `feature/tivimate-interface-redesign`.
- HEAD: `ef2d64dbe27c1c16fec6fc49719ff6f66b2b7e8f`.
- Sürüm: `1.8.81`, versionCode `105`, package `com.canlitv.independent`.
- EPG: M3U `tvg-id` saklanıyor; XMLTV eşleştirmesi önce ID, sonra normalize kanal adı. Alt kanal geçiş şeridi gerçek program/saat ve varsa sonraki programı gösteriyor. EPG yoksa kanal adı + **ŞİMDİ YAYINDA** kalıyor.
- Kumanda: CH+/CH− geçişinde yan mini menüler/oynatıcı kontrolleri gizlenip alt kanal/EPG şeridi bırakılıyor. D-pad sol kanal çekmecesini, sağ oynatıcı kontrollerini açıyor.
- CI run ID `53280880508` completed/success. APK verify ve kaynak ZIP upload dahil bütün adımlar başarılı.
- APK artifact ID `18459426181`; indirilen APK `/mnt/data/UMUT-TV-1.8.81-code105.apk`; SHA-256 `35d337ac6b459785f077ab4e6b1b6a478086738dd6136a99c6134a678d517167`.
- Source artifact ID `18459157051`; yerel ZIP `/mnt/data/UMUT-TV-source-v1.8.81-code105.zip`.
- Önemli açık madde: Kullanıcının birebir kullanılmasını istediği metalik U/play + neon yörünge + dünya/uzay arka planlı UMUT TV açılış görselinin orijinal binary dosyası bu oturumun çalışma alanında veya repo’da yok. Mevcut Canvas SplashView değiştirilmedi. Görsel yeniden erişilebilir olduğunda birebir resource olarak entegre edilip yeni build alınmalı; benzerini yeniden çizme/üretme.
- Fiziksel cihaz testi yapılmadı. Telefon, tablet ve X96 Max Android 9 testini kullanıcı yapacak. CI başarısı gerçek cihaz uyumluluğu anlamına gelmez.
- Çalışan kanal listeleri, kategori üyelikleri/sıralaması, stream URL’leri, alternatif kaynaklar, ExoPlayer ve mevcut layout akışları bu sürüm kapsamı dışında tutuldu.
