# CHATGPT_CONTINUITY.md — CANLI TV proje hafızası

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


> **Bu dosya, yeni bir ChatGPT hesabında projeyi devralmak için hazırlanmıştır.** Yeni oturumdaki asistan önce bu dosyanın tamamını, sonra `NEXT_SESSION_HANDOFF.md` ve `SESSION_LOG.md` dosyalarını okumalıdır. Ardından GitHub'daki güncel dalı/commit'i ve Actions sonuçlarını yeniden doğrulamalıdır. Buradaki eski kayıtlar kanıt yerine geçmez; tarihsel bağlam ve kullanıcı kararlarıdır.

## 2027-01-01 — En güncel devam notu
- Aktif dal: feature/tivimate-interface-redesign.
- YouTube altı kanal grubu: CNN Türk, Sözcü TV, TLC, DMAX, Akit TV, TVNET. Kullanıcı, TLC/DMAX'ta reklam sonrası canlı yayında sol menü tutamacının erişilebilir kaldığını; diğer dört kanalda YouTube sayfası açılınca tutamacın görünmediğini bildirdi.
- Kaynak incelemesinde YouTube onShowCustomView() özel tam ekran görünümünün Android decor üzerine eklendiği; sol kanal tutamacı/çekmecesinin videoFrame içinde kaldığı görüldü. Bu, yerel menünün YouTube katmanının arkasında kalmasını açıklayan kuvvetli teknik neden.
- MainActivity.java güncellendi: özel tam ekran açılırken kanal tutamacı ve çekmece decor üzerine taşınıyor; çıkışta özgün ebeveyn ve layout parametrelerine geri alınıyor. Yayın URL'leri ve FIT/CROP/STRETCH mantığı değiştirilmedi.
- Kaynak sürümü 1.8.43, versionCode 67 olarak artırıldı. APK build sonucu ve artifact henüz doğrulanmalı.
- Bu kod davranışı cihazda kanıtlanmış değildir. Telefon/tablet/TV Box üzerinde altı kanalın reklam öncesi, reklam sonrası ve canlı yayındaki menü testi gereklidir.
- TLC/DMAX sol kenar boşluğu ve DMAX merkez hizası ayrı açık iş olarak kalır.


Son güncelleme: 2026-12-31
Depo: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery
Depo gizliliği: Private
Aktif geliştirme dalı: `feature/tivimate-interface-redesign`
Son bilinen HEAD (31.12.2026): güncel branch HEAD'i GitHub'dan yeniden doğrula.
Güncel kaynak sürümü: `1.8.35` (versionCode 59). APK henüz doğrulanmış değil.
Önceki 1.8.28 / code 52 kaydı tarihsel durumdur.
Package: `com.canlitv.independent`

## 1. Yeni ChatGPT oturumunda ilk yapılacaklar

1. Bu dosyayı oku; kullanıcıdan geçmişi tekrar anlatmasını isteme.
2. `NEXT_SESSION_HANDOFF.md` ve `SESSION_LOG.md` dosyalarını oku.
3. GitHub deposunun güncel durumunu kontrol et. Aktif dalın HEAD SHA'sını ve kaynak dosyaların son halini doğrula; bu belgelerdeki bilgilerden daha yeni commit varsa onu esas al.
4. Son APK workflow run'ını ve artifact'i doğrula. APK'yı indirip hash/metadata kontrolü yapmadan “hazır” deme.
5. Son akış denetimi run ID `52880410215` hâlâ beklemede olabilir; önce durumunu kontrol et. Tamamlanmamış işi tamamlandı gibi gösterme.
6. Kullanıcının göndereceği örnek IPTV uygulamasının adını veya Play Store bağlantısını bekle. Kullanıcı APK'yı daha sonra yükleyebilirse, dosyayı incele; yüklenemiyorsa uygulamanın herkese açık bilgileri ve teknik belgeleri üzerinden araştır.
7. Kullanıcıya Türkçe, saygılı ve doğrudan cevap ver. İlerlemenin hangi kısmı kod, hangi kısmı build, hangi kısmı gerçek cihaz testi olduğunu ayır.

## 2. Ürünün amacı ve temel deneyim

Kullanıcı, telefon/tablet ve Android TV Box üzerinde çalışacak, TiviMate benzeri düzenli ve profesyonel görünümlü bir CANLI TV uygulaması istiyor. Ana hedef tek ve tutarlı bir oynatma deneyimi: kullanıcı kanala dokunduğunda yayın mümkün olduğunca uygulamanın kendi oynatıcısında açılmalı; sebepsiz yere harici tarayıcıya atılmamalı. YouTube kaynakları da destekleniyorsa uygulama içinde açılmalı, ancak bunun teknik olarak gerçekten çalıştığı test edilmeden vaat edilmemeli.

Arayüz ve davranış kararları:
- Tek kanal listesinde kanal tek satır görünür; alternatif kaynaklar/çözünürlükler o kanalın altında gruplanır.
- Kategori menüsü ve kategori içinden ana menüye dönme kontrolü uygulama içinde bulunur. Kullanıcı yalnızca telefonun sistem geri tuşuna mahkûm edilmemeli.
- “Tüm Kanallar” menüsü/geri dönüş noktası olmalı.
- Kullanıcı çözünürlüğü değiştirdiğinde seçimi kalıcı olmalı; uygulama yeniden açıldığında veya başka kanala geçildiğinde kendiliğinden başka kaliteye dönmemeli. Kullanıcı değiştirene kadar tercih korunmalı.
- 360p, 480p, 720p, 1080p ve 2160p seçenekleri yalnızca ilgili kanal için gerçekten çalışan akış varsa sunulmalı. Var olmayan kalite seçeneği uydurulmamalı.
- Tablet ve Android TV Box düzenleri desteklenmeli; TV tarafında kumanda/D-pad odağı düzgün olmalı.
- Aynı kanalın alternatif linkleri kanal başlığı altında toplanmalı; kullanıcı URL'leri tek tek görmek zorunda kalmamalı.
- Uygulama içi player tercih edilmeli. Harici browser açılması profesyonel deneyimi bozuyor.
- Kullanıcı özellikle bir kanalın çalıştığını söylediyse onu bozmamak için koruma kuralı uygula.

## 3. Kullanıcının bildirdiği kanal gerçekleri ve koruma kuralları

### Kesin korunacaklar
- **TRT Belgesel:** Kullanıcı cihazında kusursuz çalıştığını söyledi. Kesinlikle değiştirme, yeniden test etmek için gereksiz yere kurcalama.
- **TV100:** `https://tv.ensonhaber.com/tv100/tv100.m3u8` kullanıcının cihazında çalışıyor. URL'yi değiştirme.
- **Tele1:** Kullanıcı talimatıyla tüm listelerden ve denetimlerden kalıcı olarak hariç tutulmalı.

### Kullanıcının cihazında çalışmadığını bildirdiği kaynaklar
- CNN Türk: kullanıcı mevcut doğrudan akışın çalışmadığını söyledi.
- Akit TV: kullanıcı mevcut yayının çalışmadığını bildirdi; resmî YouTube canlı sayfası uygulama içi kaynak olarak eklendi.
- TVNET: kullanıcı mevcut yayının çalışmadığını bildirdi; resmî YouTube canlı sayfası uygulama içi kaynak olarak eklendi.
- Sözcü TV: kullanıcı mevcut doğrudan akışın çalışmadığını söyledi.
- TLC: kullanıcı mevcut doğrudan akışın çalışmadığını söyledi.
- DMAX: kullanıcı mevcut doğrudan akışın çalışmadığını söyledi.
- Kullanıcı, bu kanallar için önceki mesajlarda paylaştığı M3U listelerindeki kaynakların kullanılmasını istedi. Açıkça izin vermedikçe yeni üçüncü taraf listelerden URL ekleme.

### Denetimde görülen adaylar — cihazda çalıştığı doğrulanmış sayılmaz
- CNN Türk:
  - `http://85.117.61.84/cnnturk/index.m3u8` — FFprobe ile erişilebilir, 1080p raporlandı.
  - `http://85.117.61.84/cnnturk/tracks-v1a1/mono.m3u8` — FFprobe ile erişilebilir, 1080p raporlandı.
- Sözcü TV:
  - `https://helga.iptv2022.com/szc_tv/index.m3u8` — FFprobe ile erişilebilir, 720p raporlandı.
  - `https://szctv.daioncdn.net/szctv/master.m3u8` — DNS başarısız.
- TLC:
  - `http://dygvideo.dygdigital.com/live/hls/tlctvdai?m3u8` — FFprobe ile erişilebilir, 360p raporlandı.
  - `https://dogus.daioncdn.net/tlc/tlc.m3u8?ce=3&app=1aca0aa1-06e3-41ff-a8e5-38d7df475469` — FFprobe ile erişilebilir, 720p raporlandı.
  - `https://dogus.daioncdn.net/tlc/tlc_720p.m3u8?ce=3&app=1aca0aa1-06e3-41ff-a8e5-38d7df475469` — FFprobe ile erişilebilir, 720p raporlandı.
  - `https://dogus-blackout.daioncdn.net/tlctv_geoblock.smil/playlist.m3u8` — FFprobe ile erişilebilir, 720p raporlandı.
- DMAX:
  - `http://dygvideo.dygdigital.com/live/hls/dmaxdai?m3u8` — FFprobe ile erişilebilir, 360p raporlandı.
  - `https://dogus.daioncdn.net/dmax/dmax.m3u8?ce=3&app=5a02c599-d17e-4982-9b04-090934d51af7` — FFprobe ile erişilebilir, 720p raporlandı.
  - `https://dogus.daioncdn.net/dmax/dmax_720p.m3u8?ce=3&app=5a02c599-d17e-4982-9b04-090934d51af7` — FFprobe ile erişilebilir, 720p raporlandı.

**Önemli:** FFprobe/HTTP erişilebilirliği, Android cihazdaki Media3 oynatımının başarılı olduğunu kanıtlamaz. Bu adayları “çalışıyor” diye etiketleme; yalnızca cihaz testi sonrası doğrula. Akış adresleri geçici olabilir ve üçüncü taraf kaynakların yetki/erişim koşulları ayrıca gözetilmelidir.

## 4. YouTube uygulama içi oynatma sorunu — aktif araştırma

Kullanıcı YouTube alternatiflerini seçtiğinde uygulama “Bu kanal kullanılmıyor” uyarısı görüyor ve video açılmıyor. Kullanıcının aradığı çözüm: YouTube bağlantısı harici tarayıcıya gitmeden, başka bir örnek uygulamada olduğu gibi uygulama içinde oynasın.

Mevcut kaynak incelemesi (1.8.28):
- Ana kaynak: `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java`
- M3U: `independent-player/app/src/main/assets/channels-tr.m3u`
- `playYouTubeInApp(channelName, youtubeUrl)` yaklaşık 2537–2574. WebView oluşturuyor; JS ve DOM storage açık; media playback gesture şartı kapalı; iframe URL'si `https://www.youtube.com/embed/live_stream?channel=<channelId>...` olarak kuruluyor.
- HTML `loadDataWithBaseURL` ile yükleniyor. WebChromeClient var; WebViewClient ve ayrıntılı hata raporlama yok.
- `youtubeChannelId` içinde:
  - CNN Türk: `UCV6zcRug6Hqp1UX_FdyUeBg`
  - Sözcü TV: `UCOulx_rep5O4i9y6AyDqVvw`
  - TLC: `UCFRlf6tcfcWl1R1yQvR1IrA`
  - DMAX: `UCuEgo07zsZr_FTcNTETRS5Q`
- `play(index)` ve kalite alternatifi seçimi YouTube URL'lerinde `playYouTubeInApp` çağırıyor.
- `addYouTubeBackup` kanalın `/live` URL'sini alternatif olarak ekliyor.
- `repairPlayback` HLS hatasında YouTube yedeğini bazı durumlarda harici ACTION_VIEW ile açıyor; bu, uygulama içi oynatma hedefiyle tutarsız.
- `/embed/live_stream?channel=...` tüm kanallar için garanti çalışan bir embed değildir. Kanalın canlı yayın embed izni, o anda canlı yayın bulunması ve YouTube politikaları etkili olabilir. Kanal `/live` sayfası video ID değildir.
- Kullanıcı henüz örnek uygulamanın adını veya Play Store bağlantısını vermedi. Önce bunu al ve incele; varsayımla yeni player yazma.

Araştırma planı:
1. Kullanıcının örnek uygulama adını/Play Store URL'sini öğren.
2. Resmî uygulama sayfası, geliştirici dokümanları, açık kaynak varsa kaynak kodu ve kullanılan player/SDK bilgilerini araştır.
3. Kullanıcı örnek APK'yı daha sonra yüklerse manifest, package, DEX strings, resources, player SDK/iframe entegrasyonu ve WebView ayarlarını incele. Bu, yalnızca teknik davranış incelemesi olsun; DRM/reklam/lisans/erişim kısıtlarını aşmaya çalışma.
4. Mevcut WebView'e körlemesine yama yapma. Önce gerçek YouTube video ID veya desteklenen resmi embed yönteminin bulunup bulunmadığını doğrula; WebViewClient, origin/Referer, hata callback'leri, JS API, cookies ve user agent gereksinimlerini incele.
5. Gerçek cihazda kullanıcı ile test et. Hata mesajının uygulamadan mı YouTube iframe'inden mi geldiğini ayırt et.
6. YouTube reklamlarını atlatma veya reklamları kaldırma sözü verme. YouTube'un kendi oynatıcısı ve reklamları uygulamanın kontrolünde değildir.

## 5. Mevcut kod ve build bilgileri

- Son bilinen aktif commit: `98b9e30e1f454096e17e25d9c49090ff6a44ec57`
- Son bilinen sürüm: 1.8.28 / versionCode 52
- Package: `com.canlitv.independent`
- MainActivity: `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java`
- M3U: `independent-player/app/src/main/assets/channels-tr.m3u`
- Branch: `feature/tivimate-interface-redesign`
- Önceki sürüm 1.8.6/30 ve eski branch notları artık güncel değildir; tarihsel kayıt olarak ele alınmalı.

### Son başarılı APK
- Workflow run ID: `52880410246`
- Run #243 — “Build independent APK”
- Artifact ID: `18293329986`
- Artifact: `CANLI-TV-independent-debug-APK`
- APK: `CanliTV-1.8.28.apk`
- APK boyutu: yaklaşık 4.7 MB
- ZIP SHA-256: `19db6ddaa103def889a0231da8efa276f3f85525c99886f6b68440ce2f63f324`
- APK SHA-256: `06521b32429a392d3b035fb38f6369a991df50b2ddb3f942f5df5b55f36d05cf`
- Önceki sohbet çalışma alanında doğrulanmış yol: `/mnt/data/CanliTV-1.8.28.apk`
- Kullanıcıya daha önce indirme bağlantısı verildi.
- Build ve artifact doğrulaması başarılıydı; bu, tüm kanalların cihazda çalıştığı anlamına gelmez.

### Devam eden akış denetimi
- Workflow run ID: `52880410215`
- Workflow: “Canli TV stream health audit”
- Run #146, commit `98b9e30e1f454096e17e25d9c49090ff6a44ec57`
- Son kontrol anında status: `in_progress`; audit job ID `163707454847`.
- Son kontrol anında “Audit channel and alternate stream URLs” adımı çalışıyordu.
- Sonuç ve artifact henüz doğrulanmış değil. Yeni oturumda ilk iş bu run'ı kontrol etmek.
- Eski denetim raporu: 1,058 endpoint; 604 erişilebilir, 420 başarısız, 34 timeout, sıfır kalite uyuşmazlığı raporlanmıştı. Bu yalnızca FFprobe/erişim denetimiydi, cihaz oynatma testi değildi.
- Eski rapor dosyası önceki çalışma alanında `/mnt/data/current-audit/report.json`; yeni oturumda dosya mevcut varsayılmamalı. Gerekirse Actions artifact'ten tekrar indir.

## 6. Kullanıcının çalışma tercihleri ve iletişim

- Kullanıcı teknik geliştirici değil; Android telefon ve GitHub üzerinden ilerliyor. Teknik ayrıntıları gerektiğinde açıkla ama yapılacak işi ve sonucu sade biçimde anlat.
- Türkçe konuş; saygılı, samimi ve küfürsüz ol.
- Kullanıcıya tamamlanmamış işleri bitmiş gibi sunma.
- “Build başarılı”, “akış sunucudan yanıt verdi”, “APK kuruldu”, “gerçek cihazda oynatıldı” farklı doğrulama seviyeleridir. Her raporda bunları ayır.
- APK linki, commit, branch, sürüm ve hash bilgilerini net ver.
- Kullanıcı aynı şeyi tekrar tekrar anlatmak istemiyor. Bu dosyaları ve GitHub commit geçmişini kullanarak kaldığı yerden devam et.
- Kullanıcı örnek uygulama APK'sını şu an dosya yükleme hakkı olmadığı için gönderemiyor. Hesap değiştirdikten sonra göndereceğini belirtti; dosyayı gönderdiğinde incele.

## 7. Sıradaki iş sırası

1. Run `52880410215` akış denetimini tamamlandı mı diye kontrol et; rapor artifact'ini indir ve özetle.
2. 1.8.28 kaynak kodunu ve workflow'u mevcut branch HEAD'den tekrar doğrula.
3. Kullanıcının örnek uygulama adını veya Play Store linkini iste; sağladığında araştır.
4. YouTube oynatma hatasının gerçek kaynağını belirle ve örnek uygulamayla karşılaştır.
5. Çalışan TRT Belgesel ve TV100 kaynaklarını koruyarak; CNN Türk, Sözcü TV, TLC, DMAX, Akit TV ve TVNET sorunlarını çöz.
6. UI taleplerini ve kalite tercihi kalıcılığını test et; kullanıcı onayı olmadan çalışan kanalları değiştirme.
7. Her kod değişikliğinde küçük commit; sonra build; sonra APK hash ve artifact doğrulaması; ardından kullanıcı cihazında test.
8. Her yeni oturum sonunda bu dosya, `NEXT_SESSION_HANDOFF.md`, `SESSION_LOG.md` ve `DEVELOPMENT_BACKUP_INDEX.md` güncellensin.

## 8. Güvenlik ve yedekleme

- GitHub deposu Private kalmalı.
- API key, token, parola, keystore, kişisel veri veya gizli yayıncı erişim bilgilerini Markdown'a ya da commit'e koyma.
- Kullanıcının M3U dosyaları ve üçüncü taraf URL'leri gizli/özel erişim bilgisi içerebilir; sadece gerekli olanları ve kullanıcı tarafından sağlananları koru.
- APK/ZIP gibi büyük binary'leri kaynak depoya commit etme; Actions artifact veya güvenli dosya alanı kullan.
- Actions artifact saklama süresi sınırlı olabilir. Kritik APK ve raporların SHA256/metadata bilgilerini burada kaydet; mümkünse kullanıcıya kendi cihazına indirmesini hatırlat.
- Dosya yolunu veya artifact linkini tahmin etme; her zaman GitHub'dan doğrula.

## 9. Bu belgenin kapsamı

Bu dosya CANLI TV projesinin ChatGPT oturumları arasında devamlılığı içindir. MelodiDNA gibi ayrı projelerin ayrıntılarını burada karıştırma. Kullanıcı açıkça diğer projeyi gündeme getirirse o proje için ayrı devam belgesi kullan.


## 10. GÜNCEL DURUM EKİ — 2026-12-31 (v1.8.34 / code 58)

Bu bölüm önceki sürüm kayıtlarını günceller. Eski kayıtlar tarihsel bağlam olarak korunur.

### Güncel proje kimliği
- Sürüm: **1.8.34**, versionCode **58**.
- Package: `com.canlitv.independent`.
- Aktif dal: `feature/tivimate-interface-redesign`.
- Android proje kökü: `independent-player/`.
- Son bilinen HEAD: `b8da27207f06238f8712d067b20f965b380312e8`; her yeni oturumda branch HEAD tekrar sorgulanmalı.
- Ana uygulama workflow'u: `.github/workflows/independent-apk.yml`.
- Runner tanılama workflow'u: `.github/workflows/runner-diagnostic.yml`.
- Son incelenen workflow blob SHA: `107223de0e33c8c9bb8f933c32a3c8df66dbf970`.
- Son incelenen `app/build.gradle` blob SHA: `de3fbf61f63efe7b0f7f60e1f7b7c28186fc9498`.

### Güncel derleme yapılandırması
- Android Gradle Plugin 8.7.3.
- Java 17.
- Gradle 8.9 workflow üzerinden kuruluyor.
- compileSdk / targetSdk 35; minSdk 23.
- Media3 1.5.1.
- `gradle-wrapper.properties` dosyası bulunamadı; workflow sistem Gradle 8.9 kullanıyor.

### Runner / billing engeli
- APK build run `52890100522` (#275): job başlamadan başarısız.
- Runner diagnostic run `52890234577`: 4 saniyede başarısız, job adımları başlamadı.
- Kullanıcının GitHub Actions ekran görüntüsünde: `The job was not started because recent account payments ...`.
- Kullanıcının Billing ekranı: $26.24 consumed usage, -$26.24 included discounts, $0 billable usage; compute $12/$12 dahil kota tüketilmiş; storage 0.1/0.5 GB; kota 1 gün içinde yenilenecek görünüyordu.
- Bu, dahil compute kotasının tükendiğini doğrular; $0 billable usage nedeniyle bu ekran tek başına ödenmemiş borç kanıtı değildir. Runner annotation son hesap ödemeleriyle ilgili bir engel bildiriyor; kök neden kesin değil.
- Kota yenilendikten sonra APK workflow'u tekrar denenmeli. Aynı engel sürerse Payment information, Billing history, Actions budgets ve GitHub Support incelenmeli.
- Depo görünürlüğü, abonelik veya ödeme değişikliği için kullanıcıdan açık onay al.
- YAML değişikliği hesap seviyesindeki runner engelini çözmez.

### APK teslimat durumu
- 1.8.34 / code 58 için doğrulanmış APK ve artifact **yok**.
- Eski 1.8.28 / code 52 artifact'i güncel değildir.
- Build başarılı olduktan sonra APK package/version bilgisi, artifact ve SHA-256 kontrol edilmeden teslim edildi denmemeli.

### Devamlılık dosyaları
- `PROJECT_STATUS_AND_BACKUP_2026-12-31.md`: güncel teknik durum ve doğrulanmış build engeli.
- `NEXT_SESSION_HANDOFF.md`: yeni oturumun ilk adımları.
- `SESSION_LOG.md`: bu tarihteki olayların kronolojisi.
- `DEVELOPMENT_BACKUP_INDEX.md`: yedeklerin ve artifact kayıtlarının indeksi.

### Açık ürün sorunu
YouTube canlı yayınlarının uygulama içinde siyah ekranda kalması hâlâ çözülmemiştir. Harici tarayıcıya yönlendirmeyi çözüm olarak sunma; gerçek cihaz testi olmadan başarılı de. TRT Belgesel ve TV100 gibi kullanıcının çalıştığını bildirdiği yayınları koru; Tele1'i geri ekleme.


## 11. KANAL YÖNETİMİ TALEBİ — 2026-12-31

Kullanıcı yeni özellik olarak kanal sıralamasını değiştirme (yukarı/aşağı), kullanılmayan kanalları silme, M3U/M3U8 URL'sinden yeni kanal listesi içe aktarma ve tek yayın URL'siyle kanal ekleme istedi.

Ayrıntılı teknik gereksinimler: `CHANNEL_MANAGEMENT_SPEC.md`.
Yeni oturum başlangıç adımları: `NEXT_SESSION_HANDOFF.md`.

**Durum:** Bu özellik henüz kaynak koda uygulanmadı, build edilmedi ve gerçek cihazda test edilmedi. Talep proje hafızasına kaydedildi. Uygularken mevcut çalışan yayınları ve alternatifleri koru; kullanıcı sıralamasını kategori otomatik sıralamasından sonra uygula; silinen kanalları yerel gizleme listesinde tut; M3U içe aktarmayı varsayılan listeyi ezmeden kullanıcı listesine ekle. Kabul testleri spec dosyasındadır.


## 2026-12-31 ek devam notu
- Kanal yönetimi kodu eklendi. Önce PROJECT_TODO.md ve CHANNEL_MANAGEMENT_SPEC.md durumunu oku.
- Build run 52922357009 queued olarak son görüldü; APK/source ZIP artifact yok. Run durumunu ve artifact'ları kontrol et.
- TLC/DMAX YouTube bazen ses verip görüntü siyah kalıyor. Akit TV ve TVNET de YouTube uygulama içi kaynak kapsamına eklendi; bu iki kanalın cihaz oynatım testi henüz yapılmadı. Kök neden çözülmedi. WebView mevcut; YouTube için ayrı resmi player/embed yaklaşımını araştır, Media3 HLS'ye dokunma.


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


### Tam ekran kategori şeridi — 31.12.2026 ek not
Kullanıcı, TV Box'ta soldaki kategori menüsünün daha kolay açılmasını ve tam ekrandan çıkmadan Haber / Ulusal / Çizgi Film / Belgesel kategorileri arasında geçişi; telefonda da soldan sağa kaydırma hareketini istedi. Kaynakta:
- Tam ekran kanal tutamacı sol kenara taşındı; sağa kaydırma veya dokunma paneli açıyor.
- Panel açılırken kategori akordiyonu otomatik genişletiliyor.
- Kategori chip'leri D-pad odağı alabiliyor. TV Box'ta DPAD_LEFT paneli açıyor; DPAD_DOWN kategori şeridinden ilk kanal satırına geçiriyor; kategori odaktayken OK/Enter kategori seçimini çalıştırıyor.
- Kanal seçimi mevcut oynatma akışını kullanıyor; tam ekranı kapatmadan kanal değiştirmesi bekleniyor.
- Kaynak commitleri: `e092f53`, `27376b9`, `5a6caa6`.
- Build ve gerçek cihaz doğrulaması henüz yapılmadı. Özellikle DPAD sağ/sol odak geçişi, dokunmatik swipe hit-area ve kategori filtre eşleşmesi kontrol edilmeli. Bu nedenle özellik kaynak koduna uygulanmış, test edilmemiş durumdadır.

### Tam ekran kategori menüsü sonrası Actions kontrolü (31.12.2026 08:31 UTC)
- Kaynak commit `5a6caa6ef926c2669b9e52563f26e6a0802c8480` sonrası APK workflow run `52931840809` (#289) başarısız oldu. Job `steps: null`, `logs_url: null`; artifact listesi boş. Aynı push'ta stream audit run `52931840804` (#169) da aynı şekilde job adımları başlamadan başarısız oldu; artifact yok.
- Bu nedenle yeni kategori menüsü kodu henüz Gradle tarafından derlenmiş değil. Bu durum kaynak kodunda hata bulunduğunu kanıtlamaz; runner/job başlangıç engeli devam ediyor. Gereksiz yeniden deneme yapılmadı.
- Canlı branch HEAD dokümantasyon commit'i `0d543fd3bcacce0605648a83a38752462445da06`; depo API yanıtında `private: true`.
- Build öncesi sürüm uyuşmazlığı `app/build.gradle` versionName 1.8.36 / workflow 1.8.37 olarak açık kalıyor. Kota/runner erişimi doğrulanmadan yeni build tetikleme.


### TV Box kategori menüsü kumanda düzeltmesi
31.12.2026'da kullanıcı, mobilde çalışan tam ekran kategori geçişinin TV Box kumandasında çalışmadığını belirtti. Kaynakta D-pad işlemlerinin yalnızca `tvLayoutActive` koşuluna bağlı olması muhtemel engel olarak bulundu. `remoteNavigationActive` alanı eklendi; gerçek DPAD olayları bu bayrağı etkinleştiriyor. Tam ekranda DPAD_LEFT kategori panelini TV UI mode algısından bağımsız açıyor. Kategori chip'leri ve kenar tutamacı focusable; yatay kategori şeridi odaklanan chip'e kayıyor; DPAD_DOWN kategori şeridinden kanal satırına geçiyor. Commit: `a764962fb35ac8baee1c37b78b9d8166853211f4`.

Önemli: Bu düzeltme kaynak seviyesinde. Android build, emulator veya fiziksel TV Box testi yapılmadı. Sonraki oturumda build runner/kota durumu kontrol edilmeli, ardından gerçek kumanda ile kategori odağı, OK, kanal oynatma, Back ve tam ekran korunumu test edilmeli.

## 31.12.2026 — YouTube kapsamı altı kanala genişletildi
- Kullanıcının isteğiyle Akit TV ve TVNET, mevcut CNN Türk, Sözcü TV, TLC ve DMAX listesine eklendi.
- Akit TV resmî YouTube kanal kimliği: UCbaLyHJp6S9Lsj6oT9aJsQw.
- TVNET resmî YouTube kanal kimliği: UC8rh34IlJTN0lDZlTwzWzjg.
- MainActivity.java içindeki applyPreferredDirectSources bu iki kanalı da YouTube canlı sayfasını ana kaynak olarak kullanacak şekilde güncellendi. Mevcut setYouTubeOnlyPrimary davranışı ilgili kanalın eski alternatiflerini temizler.
- Değişiklik commit: e6b335c93620922cdc5e2d790d902cfe6469896f.
- Derleme ve fiziksel cihaz testi yapılmadı. Altı kanalın tamamında ses ve görüntü ayrı ayrı doğrulanmalı. YouTube siyah ekran sorunu açık kalıyor.


### Kanal listesi güncellemesi
- 2026-12-31: Disney Channel kullanıcı talebiyle iptal edildi. `channels-tr.m3u` içindeki kanal kaydı ve akış URL'si kaldırıldı. APK derlemesi/cihaz testi henüz yapılmadı.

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

## 2027-01-01 uygulanan kaynak güncellemeleri
- Ana ekran ilk altı kategori kullanıcının belirttiği sıraya alındı: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Favoriler bu altılıdan sonra gösterilir.
- CNBC-e, Bloomberg HT, Ekotürk, Finans Türk TV ve A Para mevcut Haber kategorilerinden çıkarılmadan Ekonomi kategorisinde de listelenecek şekilde çoklu kategori eşlemesi eklendi.
- Ana ekrana dinamik sürüm numarası gösteren Hakkında alanı ve Umut TV Tüm Hakları Saklıdır © 2027 telif satırı eklendi.
- app/build.gradle versionName 1.8.37 olarak düzeltildi; versionCode 61 korundu. APK derlemesi ve cihaz doğrulaması henüz yapılmadı.


## 2027-01-01 — Zorunlu devam ilkeleri ve kullanıcı tarafından bildirilen açık eksikler
- Kullanıcı, Ulusal ve Haber kanal sıralamasının hâlâ istediği gibi olmadığını ve kararlaştırılan premium krom-metal arayüzün ortaya çıkmadığını bildirdi. Bu işler tamamlanmış kabul edilmez.
- PROJECT_TODO.md içindeki “Kullanıcının bildirdiği tamamlanmamış işler: zorunlu devam listesi” bölümü tek yetkili backlog'dur; kesin kanal sıraları oradadır. Yeni hesapta/sohbette kullanıcıya bu listeleri yeniden sordurma.
- Kaynak incelemesi: applyUserChannelPreferences() genel channel_order sıralamasını uyguluyor, renderChannels() kategori filtresini daha sonra yapıyor; Ulusal/Haber için ayrı sabit sıralama kuralı yok. Önce bu kök neden düzeltilmeli.
- Premium arayüz yalnız logo/splash veya renk değişikliği değildir: ana ekran, kanal listesi, kategori kartları, oynatıcı ve tam ekran kontrollerini kapsayan tutarlı krom-metal tasarım gerekir.
- Tablet/TV Box tam ekran kategori şeridi, altı YouTube-only kanalın siyah ekran sorunu, kanal yönetimi ve fiziksel cihaz regresyonları açık kalır.
- Altı kanal HLS kaldırma değişikliği kaynakta yapılmıştır ancak ilgili Actions build/audit ve gerçek cihaz testi doğrulanmadan teslim edilmiş sayılmaz.
- Hesap değişiminde başlangıç adımları ve kopyalanabilir devam komutu NEXT_SESSION_HANDOFF.md içindedir.


## 2027-01-01 — Kanal logo arayüzü

- Kanal listesi ve kanal değişim OSD'si için son kaynak değişikliği: `1c19749ab86297121597e25a3e5d7ad45b913451` (logo indirme boyutu sınırı + küçültülmüş bitmap önbelleği).
- Önceki UI commit'i: `c04a71bd2700643285c992010231726d05c5bf06`.
- Yerleşik M3U: 100 gerçek kanal kaydı; 67 tvg-logo URL'si mevcut, 33 kanalın logosu eksik.
- Liste satırlarında kanal logosu, logo bulunamazsa baş harf fallback'i; kanal değişiminde 2,8 sn logo + ad OSD'si var.
- 2 MB indirme sınırı ve 216x168 hedefe göre bitmap downsample eklendi. Henüz APK build veya cihaz testi yapılmadı. Eksik 33 logoyu doğrulama ve ikon çakışmalarını test etme açık.


## 2027-01-01 — 33 eksik logo eşleştirmesi

- M3U'daki 100 kanalın 100'ünde artık tvg-logo URL'si var; 33 eksik kanalın URL'leri bulundu ve eklendi. Bu logolar uygulama içine gömülü değil, ilk kullanımda internetten yükleniyor ve bellek önbelleğine alınıyor.
- Loader: 2 MB indirme limiti, 216×168 hedef boyuta downsample, URL bazlı memory cache, aynı URL için tek aktif istek ve başarısız URL cache.
- Responsive UI: 420dp altı ekranlarda EKRAN/REHBER düğmeleri dikey iki satır; kanal OSD alt sağ tam ekran düğmesinden uzaklaştırıldı.
- Son commit: `4a115cb7d2279e1e0f6e6bf11da88f925359a4f0`; M3U logosu için `23a07c1f4180572d01420486157ff3eb2c2b64da`.
- APK build ve cihaz testi henüz yapılmadı.

- Logo loader race fix: aynı URL için tek indirme sonucunu bekleyen tüm ImageView hedeflerine dağıtan waiter listesi eklendi. Commit `af7acd86c8e931dbfc1df6d78b00950e94bd0114`.



## 2027-01-01 — Son kaynak iyileştirmesi
- `bfdc62f0ba44470346fce0fa41a5b24b5ba60e60`: player kontrol yerleşimi videoFrame genişliğine göre dinamikleştirildi; kanal OSD taşma/alt kontrol çakışması azaltıldı; YouTube WebView HTTP/SSL ana çerçeve hata teşhisi eklendi.
- Bu commit APK'ya henüz alınmadı; build ve gerçek cihaz testi yapılmadı. Altı YouTube-only kanalın siyah ekran sorunu çözülmüş değildir.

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


## 2027-01-01 — CNN Türk / Sözcü TV live route correction
- User retested the previous APK and both channels still showed an unavailable warning.
- Root cause found in playYouTubeInApp(): even when passed the correct official channel /live URL, it mapped the channel ID to the generic embed/live_stream?channel= URL. That is not equivalent to resolving the publisher's current live video.
- Commit 8cc94b277914392134259d11e99c8717bafa5d57 now passes CNN Türk and Sözcü TV's official /live channel URL directly into the in-app WebView. The navigation handler converts a real YouTube /watch?v= or /live/VIDEO_ID redirect into an exact /embed/VIDEO_ID; the official /channel/UC.../live landing route is allowed.
- Other YouTube channels retain their existing behavior. TLC, DMAX, Akit TV and TVNET were not changed.
- Static source assertions passed and first build run 53084006872 succeeded for the code fix (but still version 1.8.39/code63).
- Build version was then bumped to 1.8.40/code64. Intended current build: run 53084360661 (#348), head commit 922551ce3b8f45db32b8927944be61f62b385fc1. Inspect completion and download its artifact.
- Do not claim the channels are fixed until user tests actual audio/video on device. Do not revert to embed/live_stream?channel= for CNN/Sözcü or hardcode stale video IDs. User wants playback inside app, not publisher website redirection.


### v1.8.40 APK build result
- Intended build run #348 / ID 53084360661 completed successfully from commit 922551ce3b8f45db32b8927944be61f62b385fc1.
- Package verification passed: com.canlitv.independent, version 1.8.40, code 64.
- APK artifact ID 18379393245; SHA-256 ec7b4e6b9f9bb02849b134390d3e069527553459955087645673fa3f41244e75; extracted APK is 4,928,947 bytes.
- Static route checks and logo asset audit passed. Stream audit run 53084006866 was still in progress.
- Next: user installs this APK and reports whether CNN Türk and Sözcü TV play both picture and sound. Do not claim the bug is resolved until that device test is positive.


## 2027-01-01 — YouTube channel drawer behavior update
- User clarified that the channel menu should open on demand and automatically hide again after a short idle period.
- The YouTube player now retains a small left-side channel drawer handle while other app chrome remains hidden. Opening it displays the channel list; idle timeout is 8 seconds, reset by touch/scroll and D-pad focus movement. Selecting a channel hides the drawer and switches playback.
- Source commits: e252ffcae204f105e124a394bb481e6c66bf7969, 939560bf8cef45d548ea7d40ef10cd820d5ac256.
- Build version is 1.8.41 / code 65. Check GitHub Actions and artifact; device testing remains required.

### 2027-01-01 — Six-channel player behavior
- Unified official YouTube `/live` routing for CNN Türk, Sözcü TV, TLC, DMAX, Akit TV and TVNET. This avoids using the generic `embed/live_stream?channel=` path for these six channels.
- All six share the existing WebView fullscreen layout and persistent channel drawer handle with 8-second idle auto-hide. Version target 1.8.42 / code 66; CI/device verification pending.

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


## 2027-01-01 — Son arayüz isteği ve uygulananlar
- Kullanıcı kanal listesinde bir kanal satırına basıldığında belirgin, profesyonel bir basılma/ripple izi istedi. Kanal satırlarına RippleDrawable dokunma efekti ve TV kumandası için ayrı odak/yükselme vurgusu eklendi.
- Ana kategori kartlarında metin/emoji yerine konuya uygun çizim ikonları istendi. Canvas ikonları eklendi: Ulusal için Türk bayrağı, Spor için futbol topu, Sinema için klaket; diğer kategori adlarına göre de ikon çiziliyor.
- Kaynak sürümü 1.8.44 / versionCode 68. Build doğrulaması ve artifact bekleniyor.
- Gerçek cihaz testi henüz yapılmadı. Telefon/tablet/Android TV Box'ta ikonların görünümü, dokunma izi, kumanda odağı ve kart yerleşimi kontrol edilmeli.
