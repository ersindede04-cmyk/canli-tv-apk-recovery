# UMUT TV — Yapılacaklar Listesi

Son güncelleme: 31.12.2026
Depo: ersindede04-cmyk/canli-tv-apk-recovery
Çalışma dalı: feature/tivimate-interface-redesign

Bu dosya, yeni bir ChatGPT oturumunda veya geliştirme ortamında projeye kaldığı yerden devam edilebilmesi için açık işleri ve kabul ölçütlerini tutar. Tamamlanmamış işler tamamlandı olarak işaretlenmemelidir.

## Öncelikli işler

### 1. Kanal yönetimi
Durum: **Yapılacak — henüz kaynak koda uygulanmadı, derlenmedi ve cihazda test edilmedi.**

- [ ] Uygulamaya erişilebilir bir **Kanal Yönetimi** ekranı ekle.
- [ ] Kullanıcı kanalları yukarı/aşağı taşıyarak sıralamayı değiştirebilsin.
- [ ] Kullanıcının özel kanal sıralaması uygulama kapanıp açıldığında korunsun.
- [ ] Kullanıcı istemediği kanalı listeden kaldırabilsin.
- [ ] Kaldırılan kanal, varsayılan M3U veya kaynak listesi yenilendiğinde geri gelmesin.
- [ ] M3U/M3U8 URL'si girerek uzak kanal listesini içe aktarabilsin.
- [ ] M3U içe aktarma öncesinde kanallar önizlenebilsin ve mümkünse seçerek eklenebilsin.
- [ ] Tek kanal ekleme formu bulunsun: kanal adı, HTTP/HTTPS yayın adresi, isteğe bağlı kategori/logo.
- [ ] Yinelenen kanal kontrolü yapılsın; mevcut çalışan yayın adresi ve alternatifleri sessizce ezilmesin.
- [ ] Özel kanallar, gizlenen kanallar ve sıralama cihazda kalıcı saklansın.
- [ ] Ağ hatası veya bozuk M3U durumunda mevcut kanal listesi zarar görmesin.
- [ ] Telefon, tablet ve Android TV kumandasıyla kullanılabilirlik test edilsin.

Teknik ayrıntı ve kabul testleri: [CHANNEL_MANAGEMENT_SPEC.md](CHANNEL_MANAGEMENT_SPEC.md).

### 2. APK derlemesini tamamla
Durum: **Engelli — GitHub-hosted runner hesap/ödeme kısıtlaması nedeniyle job başlatılmıyor.**

- [ ] GitHub Actions kullanım kotası yenilendikten sonra APK workflow'unu tekrar çalıştır.
- [ ] Runner allocation hatası devam ederse GitHub Billing/Support kısıtlamasını çöz.
- [ ] Başarılı derlemede package adı `com.canlitv.independent`, sürüm `1.8.34`, versionCode `58` doğrulansın.
- [ ] APK SHA-256 kaydedilsin ve GitHub Actions artifact olarak yüklensin.
- [ ] Kaynak ZIP ve APK artifact'ları yeni oturum handoff belgelerine işlensin.

**Önemli:** 1.8.34 için doğrulanmış APK henüz yok. Eski APK'lar güncel sürüm yerine sunulmamalı.

### 3. YouTube oynatma sorunu
Durum: **Açık.**

- [ ] TLC, DMAX, CNN Türk, Sözcü TV ve eklenen YouTube alternatiflerinde uygulama içi siyah ekran sorunu çözülmeli.
- [ ] Kullanıcı harici tarayıcıya veya YouTube uygulamasına yönlendirilmemeli.
- [ ] Çözüm gerçek cihazda doğrulanmalı; yalnızca kalite seçeneklerinin görünmesi oynatmanın çalıştığı anlamına gelmez.

## Korunacak mevcut kararlar

- Reklamsız bağımsız Android TV uygulaması.
- Mevcut çalışan HLS kaynakları ve 1080p yayınlar korunacak; daha düşük çözünürlük alternatifleri silinmeyecek.
- Android tablet ve Android TV Box desteği korunacak.
- Mevcut kanal kataloğu, kategori yapısı, yayın alternatifleri ve resmi YouTube bağlantıları bozulmayacak.
- Kanal silme ve sıralama kullanıcı tercihleri varsayılan liste yenilemesinden bağımsız kalıcı olacak.
- Paket: `com.canlitv.independent`.
- Kayıtlı sürüm: `1.8.34`, versionCode `58`.

## Yeni oturum başlangıç talimatı

Önce `README.md`, `CHATGPT_CONTINUITY.md`, `NEXT_SESSION_HANDOFF.md`, `SESSION_LOG.md`, `PROJECT_STATUS_AND_BACKUP_2026-12-31.md`, `CHANNEL_MANAGEMENT_SPEC.md` ve bu dosyayı oku. GitHub dalının güncel HEAD'ini ve Actions durumunu doğrula. Önce kanal yönetimi özelliklerini gerçek kaynak koda uygula, derle ve test et; ardından runner engeli çözüldüğünde APK üret. Yapılmamış işlemleri tamamlandı diye raporlama.
