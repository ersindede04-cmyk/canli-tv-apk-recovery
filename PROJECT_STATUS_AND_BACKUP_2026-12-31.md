# UMUT TV / Canlı TV Projesi - Durum ve Yedek Kaydı

**Kayıt tarihi:** 31 Aralık 2026  
**Depo:** `ersindede04-cmyk/canli-tv-apk-recovery`  
**Çalışma dalı:** `feature/tivimate-interface-redesign`  
**Uygulama:** Umut TV / bağımsız canlı TV oynatıcı  
**Paket:** `com.canlitv.independent`  
**Son kayıtlı sürüm:** `1.8.34` (**versionCode 58**)

> Bu dosya, yeni bir ChatGPT oturumunda projeye tekrar başlanırken mevcut durumu ve doğrulanmış gerçekleri tek yerde bulmak için tutulur. Tamamlanmamış işler tamamlanmış gibi gösterilmemelidir.

## 1. Kaynak kodunun konumu

Android proje kökü: `independent-player/`

Temel dosyalar:
- `independent-player/settings.gradle`
- `independent-player/build.gradle`
- `independent-player/gradle.properties`
- `independent-player/app/build.gradle`
- `independent-player/app/src/main/AndroidManifest.xml`
- `independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java`
- `independent-player/app/src/main/assets/channels-tr.m3u`

Son doğrulanan yapılandırma:
- Android Gradle Plugin: 8.7.3
- Gradle derleme sürümü: 8.9 (workflow tarafından kuruluyor)
- Java: 17
- compileSdk / targetSdk: 35
- minSdk: 23
- Media3: 1.5.1
- Uygulama kimliği: `com.canlitv.independent`
- versionName: `1.8.34`
- versionCode: `58`
- `gradle-wrapper.properties` dosyası proje içinde bulunamadı; workflow sistem Gradle 8.9 kullanıyor.

## 2. Son kaynak / workflow durumu

Mevcut APK workflow dosyası:
`.github/workflows/independent-apk.yml`

Son incelenen blob SHA:
`107223de0e33c8c9bb8f933c32a3c8df66dbf970`

Workflow Java 17, Android SDK 35, Build Tools 35.0.0 ve Gradle 8.9 kurup `assembleDebug` çalıştırıyor. APK'yı paket adı ve sürüm bilgisiyle doğrulayıp artifact olarak yüklemeyi hedefliyor.

Son uygulama Gradle dosyası blob SHA:
`de3fbf61f63efe7b0f7f60e1f7b7c28186fc9498`

Son doğrulanan tanılama commit'i:
`b8da27207f06238f8712d067b20f965b380312e8`

Commit mesajı: `Add low-cost GitHub hosted runner allocation diagnostic`

Eklenen tanılama workflow'u:
`.github/workflows/runner-diagnostic.yml`

Bu workflow `ubuntu-slim` üzerinde runner tahsisini sınamak için eklendi. **Başarısız oldu; job başlatılamadı.**

## 3. APK derleme engeli: doğrulanmış bulgular

31 Aralık 2026 tarihinde GitHub Actions ekran görüntüsünde şu hata görüldü:

`The job was not started because recent account payments ...`

Tanılama çalışması 4 saniyede başarısız oldu. İş adımları başlamadı. Aynı şekilde APK workflow denemesi de job adımlarına geçemeden başarısız oldu.

GitHub Billing ekranından kullanıcı tarafından paylaşılan değerler:
- GitHub Free aboneliği: $0.00 / ay
- Actions gross consumed usage: yaklaşık $26.24
- Dahil kullanım indirimi: yaklaşık $26.24
- Billable usage: **$0.00**
- Compute: $12.00 / $12.00 dahil kullanım kotası tüketilmiş
- Actions storage: 0.1 GB / 0.5 GB
- Dahil kullanım limitlerinin 1 gün içinde sıfırlanacağı belirtilmiş
- Next payment due alanı boş; Payment history alanında kayıt görünmüyor.

**Yorum / ayrım:** Paylaşılan faturalandırma bilgileri ücretli Actions borcu olduğunu göstermiyor; aylık dahil compute kotasının tamamen kullanıldığını gösteriyor. Ancak Actions hata anotasyonu ayrıca son hesap ödemeleriyle ilgili bir kısıt bildiriyor. Kesin kök nedenin yalnızca bu bilgilerle ödeme borcu olduğu söylenemez. Kota yenilendikten sonra yeniden deneme yapılmalı. Aynı engel sürerse GitHub Billing > Payment information, Billing history, Actions budgets ve GitHub Support incelenmeli.

**Önemli:** YAML değişikliği runner/hesap seviyesindeki ödeme veya kullanım engelini aşamaz. Depoyu herkese açık yapma veya ücretli plana geçme gibi değişiklikler kullanıcı onayı olmadan yapılmamalı.

## 4. Şu anki APK çıktısı

- Sürüm 1.8.34 / code 58 için doğrulanmış yeni APK **yok**.
- Başarılı workflow artifact'i **yok**.
- Önceki 1.8.31 / code 55 çıktısı güncel değildir ve YouTube siyah ekran sorununu çözmez.
- APK oluşturuldu veya test edildi şeklinde rapor verilmemeli.
- Başarılı build sonrası APK badging çıktısı, SHA-256 ve artifact bağlantısı doğrulanmalı.

## 5. Sonraki oturumda yapılacaklar

1. Bu dosyayı ve `NEXT_SESSION_HANDOFF.md` dosyasını oku.
2. Depo dalının güncel HEAD commit'ini ve workflow dosyalarını yeniden kontrol et; bu kayıttaki SHA'ların hâlâ güncel olup olmadığını doğrula.
3. Kullanıcının GitHub dahil compute kotasının yenilendiğini söylediği durumda `Build independent APK` workflow'unu yeniden çalıştır. Kota yenilenmediyse bekle; gereksiz tekrar denemeleri yapma.
4. Runner diagnostic ve APK workflow sonuçlarını ayrı ayrı incele.
5. Job başlarsa Gradle/SDK hatalarını gerçek loglardan düzelt; yalnızca varsayım üzerinden YAML değiştirme.
6. APK başarılı üretilirse package=`com.canlitv.independent`, versionCode=`58`, versionName=`1.8.34` doğrula; artifact ve SHA-256 bilgisini kullanıcıya sun.
7. Derleme tamamlanınca bu dosyayı, `NEXT_SESSION_HANDOFF.md`, ilerleme kaydını ve değişiklik günlüğünü güncelle.

## 6. Ürün gereksinimleri ve açık konular

- Reklamsız bağımsız canlı TV uygulaması.
- Çalışan 1080p HLS kaynaklarını koru; uygun olduğunda 360p/480p alternatifleri ekle.
- Dört kanal YouTube canlı yayın alternatifi: TLC, DMAX, CNN Türk, Sözcü TV.
- NOW için HLS ana yayınını koruyup YouTube alternatifi eklenmiş durumda.
- Kudüs TV için eski ölü M3U kaynakları kaldırıldı; resmi yayın sayfası ve YouTube yedeği kayıtlarda.
- Android tablet ve Android TV box desteği, yatay/dikey kullanım, oynatıcı kontrolleri ve kanal kullanılabilirliği testleri takip edilmeli.
- **YouTube uygulama içi oynatma siyah ekran sorunu çözülmüş değildir.** Kullanıcı harici tarayıcı/uygulamaya yönlendirilmesini istemiyor. Bu sorun çözülmüş gibi sunulmamalı.
- Kullanıcı daha önce Umay Multi TV APK'sini teknik referans olarak paylaşmıştı; içindeki YouTube PlayerView yaklaşımının incelenmesi sonraki teknik araştırma için not edilmişti. Bu inceleme tamamlandı varsayılmamalı.

## 7. Değişiklik / kaynak güvenliği

- Stage198 / MelodyDNA projesiyle karıştırma; bu bağımsız Canlı TV deposudur.
- Kullanıcı açıkça istemedikçe repo görünürlüğünü değiştirme, ödeme yapma, abonelik yükseltme veya kişisel anahtar ekleme.
- Mevcut çalışan HLS bağlantılarını ve kanal listesini koru.
- Her kaynak değişikliğinden sonra derleme ve mümkünse cihaz testi yap.
- Başarısız veya hiç başlamamış workflow'u başarılı build olarak raporlama.


## Son eklenen durum (31.12.2026)
- Kanal yönetimi kodu eklendi ve commit edildi. Ayrıntı CHANNEL_MANAGEMENT_SPEC.md ve PROJECT_TODO.md içinde.
- Sürüm 1.8.35 / versionCode 59. APK workflow'u APK ve tam kaynak ZIP artifact üretmek üzere güncellendi.
- Build run 52922357009 son kontrolde queued, henüz APK veya ZIP artifact yok.
- YouTube ses var/görüntü siyah hatası açık; cihaz teşhisi ve player değişikliği tamamlanmadı.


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


### Tam ekran kategori menüsü sonrası Actions kontrolü (31.12.2026 08:31 UTC)
- Kaynak commit `5a6caa6ef926c2669b9e52563f26e6a0802c8480` sonrası APK workflow run `52931840809` (#289) başarısız oldu. Job `steps: null`, `logs_url: null`; artifact listesi boş. Aynı push'ta stream audit run `52931840804` (#169) da aynı şekilde job adımları başlamadan başarısız oldu; artifact yok.
- Bu nedenle yeni kategori menüsü kodu henüz Gradle tarafından derlenmiş değil. Bu durum kaynak kodunda hata bulunduğunu kanıtlamaz; runner/job başlangıç engeli devam ediyor. Gereksiz yeniden deneme yapılmadı.
- Canlı branch HEAD dokümantasyon commit'i `0d543fd3bcacce0605648a83a38752462445da06`; depo API yanıtında `private: true`.
- Build öncesi sürüm uyuşmazlığı `app/build.gradle` versionName 1.8.36 / workflow 1.8.37 olarak açık kalıyor. Kota/runner erişimi doğrulanmadan yeni build tetikleme.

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
