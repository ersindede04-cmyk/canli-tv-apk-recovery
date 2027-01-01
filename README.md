# CANLI TV Android uygulaması — geliştirme deposu

Bu özel depo iki ayrı işi içerir:
1. **Bağımsız CANLI TV / Umut TV uygulaması:** Telefon, tablet ve Android TV Box için uygulama içi yayın oynatma deneyimi.
2. **CANLI TV 3.2 APK kurtarma:** Eski APK'dan statik kaynak kurtarma ve inceleme. Bu, bağımsız uygulamanın kaynak projesi değildir.

## Aktif geliştirme durumu
- Aktif dal: feature/tivimate-interface-redesign
- HEAD her oturumda GitHub'dan canlı doğrulanır; son doğrulama ayrıntısı PROJECT_STATUS_AND_BACKUP_2026-12-31.md içindedir.
- Depo görünürlüğü: **Private**
- Package: com.canlitv.independent
- Sürüm hedefi: **1.8.37 / versionCode 61**
- Android proje kökü: independent-player/
- Ana kaynak: independent-player/app/src/main/java/com/canlitv/independent/MainActivity.java
- Kanal listesi: independent-player/app/src/main/assets/channels-tr.m3u
- APK workflow: .github/workflows/independent-apk.yml

### APK durumu
1.8.37 / code 61 için doğrulanmış APK veya tam kaynak ZIP artifact'i yok. Son APK workflow run #292 (52940757881) başarısız oldu; job payload'unda steps/logs yok ve artifact oluşmadı. Önceki #291 ve #290 da aynı şekilde başarısız. Bunlar Gradle derleme hatası kanıtı değildir, runner/job başlangıcı seviyesinde kalmıştır.

Build öncesi zorunlu düzeltme: independent-player/app/build.gradle içinde versionCode 61 olmasına rağmen versionName hâlâ 1.8.36; workflow 1.8.37 bekliyor. GitHub Actions ücretsiz compute kotasının yenilendiği bu oturumda doğrulanamadı. Billing ekranında yenilenme doğrulanmadan yeni build tetiklenmemelidir.

### Son kanal değişikliği
Disney Channel kullanıcı kararıyla channels-tr.m3u listesinden ve yayın URL'siyle birlikte kaldırıldı. M3U tekrar kontrol edildi; Disney Channel girdisi kalmadı. Bu değişiklik henüz yeni APK'ya girmedi, çünkü başarılı build yok.

## Oturumlar arası devamlılık dosyaları
- CHATGPT_CONTINUITY.md: proje kararları, teknik bağlam ve koruma kuralları.
- NEXT_SESSION_HANDOFF.md: bir sonraki oturumun başlangıç sırası.
- SESSION_LOG.md: kronolojik değişiklik günlüğü.
- PROJECT_TODO.md: birleştirilmiş açık işler ve yeni istek kaydı.
- PROJECT_STATUS_AND_BACKUP_2026-12-31.md: teknik durum ve build engeli.
- DEVELOPMENT_BACKUP_INDEX.md: yedek/artifact dizini.

Yeni istekler tek bir birleştirilmiş backlog'a kaydedilmeli; aynı işi farklı başlıklarla çoğaltmak yerine mevcut görevle birleştirilmeli. Tamamlanmamış işler tamamlandı olarak işaretlenmemelidir.

## Açık ürün doğrulamaları
- YouTube uygulama içi siyah ekran sorunu: TLC, DMAX, CNN Türk, Sözcü TV, Akit TV ve TVNET için çözülmedi.
- Kanal yönetimi, kalite ve yayın kalıcılığı, telefon/tablet portre-yatay yerleşimleri, Android TV Box D-pad/CH+/CH-/sayı tuşları/OSD ve tam ekran kategori menüsü gerçek cihaz testlerini bekliyor.
- FFprobe/HTTP erişimi Android cihazda görüntü ve sesin oynadığını kanıtlamaz.

## Güvenlik
- Depo Private kalmalıdır.
- Kullanıcı onayı olmadan ücretli kullanım, ödeme, abonelik veya repo görünürlüğü değişikliği yapılmamalıdır.
- API anahtarı, token, parola, keystore veya kişisel veri commit edilmemelidir.
- APK build başarısı gerçek cihaz oynatımını kanıtlamaz.


## 2027-01-01 uygulanan kaynak güncellemeleri
- Ana ekran ilk altı kategori kullanıcının belirttiği sıraya alındı: Ulusal, Haber, Belgesel, Çizgi Film, Müzik, Spor. Favoriler bu altılıdan sonra gösterilir.
- CNBC-e, Bloomberg HT, Ekotürk, Finans Türk TV ve A Para mevcut Haber kategorilerinden çıkarılmadan Ekonomi kategorisinde de listelenecek şekilde çoklu kategori eşlemesi eklendi.
- Ana ekrana dinamik sürüm numarası gösteren Hakkında alanı ve Umut TV Tüm Hakları Saklıdır © 2027 telif satırı eklendi.
- app/build.gradle versionName 1.8.37 olarak düzeltildi; versionCode 61 korundu. APK derlemesi ve cihaz doğrulaması henüz yapılmadı.
