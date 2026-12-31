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
