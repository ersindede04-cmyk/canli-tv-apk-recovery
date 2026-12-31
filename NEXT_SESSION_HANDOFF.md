# NEXT_SESSION_HANDOFF.md — Yeni ChatGPT oturumu için devir

Son güncelleme: 2026-12-31
Depo: https://github.com/ersindede04-cmyk/canli-tv-apk-recovery
Aktif dal: `feature/tivimate-interface-redesign`

## Yeni oturumda ilk talimat

**Kullanıcıya geçmişi tekrar anlattırma.** Önce şu dosyaları GitHub'dan oku:
1. `CHATGPT_CONTINUITY.md` — projenin bütün hafızası, kararlar, kanal testleri ve teknik durum.
2. `NEXT_SESSION_HANDOFF.md` — bu kısa başlangıç talimatı.
3. `SESSION_LOG.md` — kronolojik son işlem günlüğü.
4. `DEVELOPMENT_BACKUP_INDEX.md` — yedek ve artifact dizini.

Ardından GitHub'daki aktif dalın güncel HEAD commit'ini, MainActivity.java'yı, M3U'yu ve son Actions kayıtlarını yeniden kontrol et. Belgelerdeki bilgiler 2026-12-31 itibarıyla kaydedilmiştir; yeni commit varsa güncel GitHub verisi önceliklidir.

## Kaldığımız yer

- Uygulama: CANLI TV, sürüm 1.8.28 / versionCode 52.
- Package: `com.canlitv.independent`.
- Aktif branch: `feature/tivimate-interface-redesign`.
- Son bilinen commit: `98b9e30e1f454096e17e25d9c49090ff6a44ec57`.
- Son başarılı APK build: run `52880410246`, artifact `18293329986`.
- APK SHA-256: `06521b32429a392d3b035fb38f6369a991df50b2ddb3f942f5df5b55f36d05cf`.
- Son kullanıcı testi: YouTube alternatifinde “Bu kanal kullanılmıyor” uyarısı ve oynatma başarısızlığı.
- YouTube iframe/WebView kodu incelendi; henüz düzeltme yapılmadı.
- Örnek uygulamanın APK'sı henüz alınmadı. Kullanıcı hesap değiştirdikten sonra göndermeyi planlıyor.
- Akış denetimi run `52880410215` son kontrolde devam ediyordu; ilk iş sonucunu kontrol et.

## İlk yapılacak teknik işler

1. Akış denetimi run `52880410215` ve artifact'lerini kontrol et.
2. Kullanıcının örnek uygulama adını veya Google Play bağlantısını al; kaynak kodu/oynatma yöntemi hakkında araştır.
3. Kullanıcı örnek APK'yı yükleyince statik olarak incele; mevcut WebView yaklaşımıyla kıyasla.
4. TRT Belgesel ve TV100 kaynaklarını kesinlikle bozma. Tele1'i hiçbir listeye geri ekleme.
5. CNN Türk, Sözcü TV, TLC, DMAX sorunlarını kullanıcının daha önce verdiği M3U kaynakları içinde çözmeye çalış.
6. YouTube'u uygulama içinde açma hedefini ancak teknik ve gerçek cihaz testiyle doğrula. Dış tarayıcıya yönlendirmeyi başarı gibi sunma.
7. Her değişiklikten sonra build/metadata/hash/artifact ve cihaz testini ayrı raporla.

Ayrıntılar ve kesin kurallar `CHATGPT_CONTINUITY.md` dosyasındadır.
