# SESSION_LOG.md — CANLI TV oturum işlem günlüğü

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
