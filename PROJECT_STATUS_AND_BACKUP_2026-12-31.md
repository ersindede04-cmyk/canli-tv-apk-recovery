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
